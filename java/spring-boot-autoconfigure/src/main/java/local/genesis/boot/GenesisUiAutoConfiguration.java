package local.genesis.boot;

import io.opentelemetry.api.OpenTelemetry;
import java.util.Map;
import local.genesis.contract.SchemaGenerator;
import local.genesis.core.metadata.MetadataConfigurator;
import local.genesis.core.metadata.MetadataContributor;
import local.genesis.core.metadata.MetadataObserver;
import local.genesis.core.metadata.ResourceRegistry;
import local.genesis.json.MetadataJsonCodec;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(GenesisUiProperties.class)
public class GenesisUiAutoConfiguration {
  @Bean
  @ConditionalOnMissingBean(MetadataObserver.class)
  MetadataObserver metadataObserver(ObjectProvider<OpenTelemetry> telemetry) {
    return new OpenTelemetryMetadataObserver(telemetry.getIfAvailable(OpenTelemetry::noop));
  }

  @Bean
  @ConditionalOnMissingBean
  SchemaGenerator schemaGenerator(MetadataObserver observer) {
    return new SchemaGenerator(observer);
  }

  @Bean
  @ConditionalOnMissingBean
  MetadataJsonCodec metadataJsonCodec(MetadataObserver observer) {
    return new MetadataJsonCodec(observer);
  }

  @Bean
  @ConditionalOnMissingBean
  MetadataAccessPolicy metadataAccessPolicy() {
    return (authentication, resource) -> false;
  }

  @Bean
  @ConditionalOnMissingBean
  MetadataContextSource metadataContextSource() {
    return authentication -> Map.of();
  }

  @Bean
  @ConditionalOnMissingBean
  ResourceRegistry resourceRegistry(
      GenesisUiProperties properties,
      ObjectProvider<MetadataContributor> contributors,
      ObjectProvider<MetadataConfigurator> configurators,
      ObjectProvider<ResourceRegistration> registrations,
      MetadataObserver observer,
      SchemaGenerator generator,
      MetadataJsonCodec codec) {
    var staticConfigurators =
        configurators
            .orderedStream()
            .filter(configurator -> !(configurator instanceof ContextualMetadataConfigurator))
            .toList();
    var registry =
        new ResourceRegistry(contributors.orderedStream().toList(), staticConfigurators, observer);
    for (var resource : properties.resources()) {
      if (resource.id().isEmpty()) registry.register(resource.type(), resource.excluded());
      else registry.register(resource.id(), resource.type(), resource.excluded());
    }
    registrations.orderedStream().forEach(registration -> registration.register(registry));
    registry
        .registeredIds()
        .forEach(id -> codec.writeMetadata(generator.generate(registry.metadata(id))));
    return registry;
  }

  @Bean
  @ConditionalOnMissingBean
  MetadataEndpointService metadataEndpointService(
      ResourceRegistry registry,
      SchemaGenerator generator,
      MetadataJsonCodec codec,
      MetadataAccessPolicy access,
      MetadataContextSource contexts,
      ObjectProvider<ContextualMetadataConfigurator> configurators,
      MetadataObserver observer) {
    return new MetadataEndpointService(
        registry,
        generator,
        codec,
        access,
        contexts,
        configurators.orderedStream().toList(),
        observer);
  }

  @Bean
  @ConditionalOnMissingBean
  MetadataController metadataController(MetadataEndpointService service) {
    return new MetadataController(service);
  }

  @Bean
  @ConditionalOnMissingBean
  MetadataErrorHandler metadataErrorHandler(MetadataJsonCodec codec) {
    return new MetadataErrorHandler(codec);
  }
}
