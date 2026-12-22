package local.genesis.core.metadata;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class MetadataPipeline {
  private final PropertyIntrospector introspector = new PropertyIntrospector();
  private final TypeInference inference = new TypeInference();
  private final List<MetadataContributor> contributors;
  private final List<MetadataConfigurator> configurators;
  private final MetadataInstrumentation instrumentation;

  MetadataPipeline(
      List<MetadataContributor> contributors,
      List<MetadataConfigurator> configurators,
      MetadataInstrumentation instrumentation) {
    this.contributors = List.copyOf(contributors);
    this.configurators = List.copyOf(configurators);
    this.instrumentation = instrumentation;
  }

  ResourceMetadata build(String id, Class<?> type, Set<String> excluded) {
    var discovered =
        instrumentation.measure("genesis.metadata.discover", () -> introspector.discover(type));
    if (!discovered.keySet().containsAll(excluded)) {
      throw new IllegalArgumentException("Exclusão referencia propriedade inexistente.");
    }
    var properties = new ArrayList<PropertyMetadata>();
    discovered.forEach(
        (name, javaType) -> {
          if (!excluded.contains(name)) {
            properties.add(
                instrumentation.measure(
                    "genesis.metadata.contribute", () -> resolve(type, name, javaType)));
          }
        });
    return configure(new ResourceMetadata(id, properties), configurators, Map.of());
  }

  private PropertyMetadata resolve(Class<?> owner, String name, Class<?> javaType) {
    for (var contributor : contributors) {
      var result = Objects.requireNonNull(contributor.contribute(owner, name, javaType));
      if (result.isPresent()) {
        var property = result.orElseThrow();
        if (!property.name().equals(name)) {
          throw new IllegalArgumentException("Contributor alterou o nome da propriedade.");
        }
        return property;
      }
    }
    return inference.infer(name, javaType);
  }

  ResourceMetadata configure(
      ResourceMetadata metadata,
      List<MetadataConfigurator> extensions,
      Map<String, String> context) {
    var current = metadata;
    for (var extension : extensions) {
      var input = current;
      current =
          instrumentation.measure(
              "genesis.metadata.configure",
              () -> {
                var result = Objects.requireNonNull(extension.configure(input, context));
                validate(input, result);
                return result;
              });
    }
    return current;
  }

  private void validate(ResourceMetadata input, ResourceMetadata result) {
    if (!input.id().equals(result.id())) {
      throw new IllegalArgumentException("Configurator alterou a identidade do recurso.");
    }
    var allowed =
        input.properties().stream()
            .collect(Collectors.toMap(PropertyMetadata::name, Function.identity()));
    for (var property : result.properties()) {
      var original = allowed.get(property.name());
      if (original == null
          || property.type() != original.type()
          || property.nullable() != original.nullable()
          || property.notEmpty() != original.notEmpty()
          || !property.options().equals(original.options())) {
        throw new IllegalArgumentException("Configurator ampliou ou alterou a estrutura canônica.");
      }
    }
  }
}
