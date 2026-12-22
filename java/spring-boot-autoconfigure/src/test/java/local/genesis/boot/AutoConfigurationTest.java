package local.genesis.boot;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import local.genesis.contract.SchemaGenerator;
import local.genesis.core.metadata.*;
import local.genesis.json.MetadataJsonCodec;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.*;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

class AutoConfigurationTest {
  record Customer(String name, String password) {}

  record Other(int amount) {}

  private final WebApplicationContextRunner runner =
      new WebApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(GenesisUiAutoConfiguration.class));

  @Test
  void backsOffOutsideServletApplications() {
    new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(GenesisUiAutoConfiguration.class))
        .run(context -> assertNull(context.getStartupFailure()));
  }

  @Test
  void isSafeAndOperationalWithoutTelemetryInfrastructure() {
    runner.run(
        context -> {
          assertNull(context.getStartupFailure());
          var registry = context.getBean(ResourceRegistry.class);
          assertTrue(registry.registeredIds().isEmpty());
          assertInstanceOf(
              OpenTelemetryMetadataObserver.class, context.getBean(MetadataObserver.class));
          assertFalse(
              context
                  .getBean(MetadataAccessPolicy.class)
                  .isAllowed(
                      UsernamePasswordAuthenticationToken.authenticated("admin", "", List.of()),
                      "customer"));
          assertEquals(Map.of(), context.getBean(MetadataContextSource.class).context(null));
          assertNotNull(context.getBean(MetadataController.class));
          assertNotNull(context.getBean(MetadataErrorHandler.class));
        });
  }

  @Test
  void discoversBeansAndBindsExplicitDeclarationsBeforePrewarming() {
    runner
        .withUserConfiguration(Extensions.class)
        .withPropertyValues(
            "genesis.ui.resources[0].type=" + Customer.class.getName(),
            "genesis.ui.resources[0].excluded[0]=password",
            "genesis.ui.resources[1].type=" + Other.class.getName(),
            "genesis.ui.resources[1].id=renamed")
        .run(
            context -> {
              assertNull(context.getStartupFailure());
              var registry = context.getBean(ResourceRegistry.class);
              assertEquals(
                  List.of("Customer", "programmatic", "renamed"), registry.registeredIds());
              assertEquals(
                  "static", registry.metadata("Customer").properties().getFirst().component());
              assertEquals(
                  "numeric", registry.metadata("renamed").properties().getFirst().component());
              assertEquals(
                  List.of("name"),
                  registry.metadata("Customer").properties().stream()
                      .map(PropertyMetadata::name)
                      .toList());
              assertEquals(
                  List.of(),
                  registry
                      .contextualMetadata(
                          "Customer",
                          Map.of(),
                          List.of(context.getBean(ContextualMetadataConfigurator.class)))
                      .properties());
            });
  }

  @Configuration(proxyBeanMethods = false)
  static class Extensions {
    @Bean
    ResourceRegistration registration() {
      return registry -> registry.register("programmatic", Other.class, Set.of());
    }

    @Bean
    MetadataContributor contributor() {
      return (owner, name, type) ->
          name.equals("amount")
              ? Optional.of(
                  new PropertyMetadata(name, ValueType.INTEGER, "numeric", false, List.of()))
              : Optional.empty();
    }

    @Bean
    MetadataConfigurator staticConfig() {
      return (metadata, context) ->
          new ResourceMetadata(
              metadata.id(),
              metadata.properties().stream()
                  .map(field -> field.name().equals("name") ? field.withComponent("static") : field)
                  .toList());
    }

    @Bean
    ContextualMetadataConfigurator contextualConfig() {
      return (metadata, context) -> new ResourceMetadata(metadata.id(), List.of());
    }
  }

  @Test
  void rejectsDuplicatesAndUnsupportedContractsAtStartup() {
    runner
        .withBean(
            ResourceRegistration.class,
            () ->
                registry -> {
                  registry.register(Customer.class);
                  registry.register(Customer.class);
                })
        .run(context -> assertNotNull(context.getStartupFailure()));
    runner
        .withBean(ResourceRegistration.class, () -> registry -> registry.register(Customer.class))
        .withBean(
            MetadataContributor.class,
            () ->
                (owner, name, type) ->
                    Optional.of(
                        new PropertyMetadata(name, ValueType.CUSTOM, "custom", true, List.of())))
        .run(context -> assertNotNull(context.getStartupFailure()));
  }

  @Test
  void supportsOverridesAndPropertiesAreDefensive() {
    var observer = MetadataObserver.none();
    var generator = new SchemaGenerator();
    var codec = new MetadataJsonCodec();
    var registry = new ResourceRegistry();
    var policy = (MetadataAccessPolicy) (a, r) -> true;
    var contexts = (MetadataContextSource) a -> Map.of("trusted", "true");
    runner
        .withBean(MetadataObserver.class, () -> observer)
        .withBean(SchemaGenerator.class, () -> generator)
        .withBean(MetadataJsonCodec.class, () -> codec)
        .withBean(ResourceRegistry.class, () -> registry)
        .withBean(MetadataAccessPolicy.class, () -> policy)
        .withBean(MetadataContextSource.class, () -> contexts)
        .run(
            context -> {
              assertSame(observer, context.getBean(MetadataObserver.class));
              assertSame(generator, context.getBean(SchemaGenerator.class));
              assertSame(codec, context.getBean(MetadataJsonCodec.class));
              assertSame(registry, context.getBean(ResourceRegistry.class));
              assertSame(policy, context.getBean(MetadataAccessPolicy.class));
              assertSame(contexts, context.getBean(MetadataContextSource.class));
            });
    assertTrue(new GenesisUiProperties(null).resources().isEmpty());
    var items = new ArrayList<GenesisUiProperties.ResourceDefinition>();
    items.add(new GenesisUiProperties.ResourceDefinition(null, Customer.class, null));
    var properties = new GenesisUiProperties(items);
    items.clear();
    assertEquals(1, properties.resources().size());
    var definition = properties.resources().getFirst();
    assertEquals("", definition.id());
    assertEquals(Customer.class, definition.type());
    assertEquals(Set.of(), definition.excluded());
    assertThrows(UnsupportedOperationException.class, () -> properties.resources().clear());
    assertThrows(
        NullPointerException.class,
        () -> new GenesisUiProperties.ResourceDefinition("id", null, Set.of()));
    var excluded = new HashSet<>(Set.of("password"));
    var defensive = new GenesisUiProperties.ResourceDefinition("id", Customer.class, excluded);
    excluded.clear();
    assertEquals(Set.of("password"), defensive.excluded());
    assertThrows(UnsupportedOperationException.class, () -> defensive.excluded().clear());
  }
}
