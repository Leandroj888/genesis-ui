package local.genesis.core.metadata;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ResourceRegistry {
  private record Registration(Class<?> type, Set<String> excluded) {}

  private final Map<String, Registration> registrations = new ConcurrentHashMap<>();
  private final Map<String, ResourceMetadata> cache = new ConcurrentHashMap<>();
  private final MetadataPipeline pipeline;
  private final MetadataInstrumentation instrumentation;

  public ResourceRegistry() {
    this(List.of(), List.of(), MetadataObserver.none());
  }

  public ResourceRegistry(
      List<MetadataContributor> contributors,
      List<MetadataConfigurator> configurators,
      MetadataObserver observer) {
    this(contributors, configurators, new MetadataInstrumentation(observer));
  }

  ResourceRegistry(
      List<MetadataContributor> contributors,
      List<MetadataConfigurator> configurators,
      MetadataInstrumentation instrumentation) {
    this.instrumentation = instrumentation;
    this.pipeline = new MetadataPipeline(contributors, configurators, instrumentation);
  }

  public void register(Class<?> type) {
    register(type, Set.of());
  }

  public void register(Class<?> type, Set<String> excluded) {
    var annotation = type.getAnnotation(UiResource.class);
    String id = type.getSimpleName();
    if (annotation != null && !annotation.value().isEmpty()) {
      id = annotation.value();
    }
    register(id, type, excluded);
  }

  public void register(String id, Class<?> type) {
    register(id, type, Set.of());
  }

  public void register(String id, Class<?> type, Set<String> excluded) {
    instrumentation.run(
        "genesis.metadata.register",
        () -> {
          ResourceMetadata.requireName(id);
          Objects.requireNonNull(type);
          if (type.isInterface() || type.isPrimitive() || type.isArray() || type.isEnum()) {
            throw new IllegalArgumentException("Tipo de recurso não suportado.");
          }
          var exclusions = Set.copyOf(excluded);
          exclusions.forEach(ResourceMetadata::requireName);
          if (registrations.putIfAbsent(id, new Registration(type, exclusions)) != null) {
            throw new IllegalArgumentException("Identificador de recurso duplicado.");
          }
        });
  }

  public List<String> registeredIds() {
    return registrations.keySet().stream().sorted().toList();
  }

  public ResourceMetadata metadata(String id) {
    return instrumentation.measure(
        "genesis.metadata.lookup",
        () -> {
          var registration = registrations.get(ResourceMetadata.requireName(id));
          if (registration == null) {
            throw new IllegalArgumentException("Recurso não registrado.");
          }
          return cache.computeIfAbsent(
              id,
              key ->
                  instrumentation.measure(
                      "genesis.metadata.build",
                      () -> pipeline.build(key, registration.type(), registration.excluded())));
        });
  }

  public ResourceMetadata contextualMetadata(
      String id, Map<String, String> context, List<MetadataConfigurator> configurators) {
    return instrumentation.measure(
        "genesis.metadata.contextualize",
        () -> {
          var snapshot = Map.copyOf(context);
          var extensions = List.copyOf(configurators);
          return pipeline.configure(metadata(id), extensions, snapshot);
        });
  }
}
