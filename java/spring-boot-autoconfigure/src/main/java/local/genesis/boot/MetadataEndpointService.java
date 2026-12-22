package local.genesis.boot;

import java.util.List;
import local.genesis.contract.SchemaGenerator;
import local.genesis.core.metadata.MetadataInstrumentation;
import local.genesis.core.metadata.MetadataObserver;
import local.genesis.core.metadata.ResourceRegistry;
import local.genesis.json.MetadataJsonCodec;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class MetadataEndpointService {
  private final ResourceRegistry registry;
  private final SchemaGenerator generator;
  private final MetadataJsonCodec codec;
  private final MetadataAccessPolicy access;
  private final MetadataContextSource contexts;
  private final List<ContextualMetadataConfigurator> configurators;
  private final MetadataInstrumentation instrumentation;

  public MetadataEndpointService(
      ResourceRegistry registry,
      SchemaGenerator generator,
      MetadataJsonCodec codec,
      MetadataAccessPolicy access,
      MetadataContextSource contexts,
      List<ContextualMetadataConfigurator> configurators,
      MetadataObserver observer) {
    this.registry = registry;
    this.generator = generator;
    this.codec = codec;
    this.access = access;
    this.contexts = contexts;
    this.configurators = List.copyOf(configurators);
    instrumentation = new MetadataInstrumentation(observer);
  }

  public String resources() {
    return instrumentation.measure(
        "genesis.metadata.rest",
        () -> {
          var authentication = authentication();
          var visible =
              registry.registeredIds().stream()
                  .filter(id -> access.isAllowed(authentication, id))
                  .toList();
          return codec.writeCatalog(visible);
        });
  }

  public String resource(String resource) {
    return view(resource, "form");
  }

  public String view(String resource, String view) {
    return instrumentation.measure(
        "genesis.metadata.rest",
        () -> {
          var authentication = authentication();
          if (!registry.registeredIds().contains(resource)
              || !access.isAllowed(authentication, resource)
              || !"form".equals(view)) {
            throw new MetadataAccessException(404);
          }
          var metadata =
              registry.contextualMetadata(
                  resource, contexts.context(authentication), List.copyOf(configurators));
          return codec.writeMetadata(generator.generate(metadata));
        });
  }

  private Authentication authentication() {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null
        || !authentication.isAuthenticated()
        || authentication instanceof AnonymousAuthenticationToken) {
      throw new MetadataAccessException(401);
    }
    return authentication;
  }
}
