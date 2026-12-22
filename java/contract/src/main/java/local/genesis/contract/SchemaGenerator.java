package local.genesis.contract;

import java.util.LinkedHashMap;
import java.util.Map;
import local.genesis.core.metadata.MetadataInstrumentation;
import local.genesis.core.metadata.MetadataObserver;
import local.genesis.core.metadata.PropertyMetadata;
import local.genesis.core.metadata.ResourceMetadata;
import local.genesis.core.metadata.ValueType;

public final class SchemaGenerator {
  private record WireType(String type, String encoding) {}

  private final MetadataInstrumentation instrumentation;

  public SchemaGenerator() {
    this(MetadataObserver.none());
  }

  public SchemaGenerator(MetadataObserver observer) {
    instrumentation = new MetadataInstrumentation(observer);
  }

  public Map<String, Object> generate(ResourceMetadata metadata) {
    return instrumentation.measure(
        "genesis.metadata.schema",
        () ->
            Map.of(
                "schemaVersion",
                "poc-3",
                "resource",
                metadata.id(),
                "view",
                "form",
                "viewType",
                "form",
                "title",
                label(metadata.id() + ".title", metadata.id()),
                "fields",
                metadata.properties().stream()
                    .map(property -> field(metadata.id(), property))
                    .toList()));
  }

  private Map<String, Object> field(String resource, PropertyMetadata property) {
    var type = wireType(property.type());
    var field = new LinkedHashMap<String, Object>();
    field.put("name", property.name());
    field.put("type", type.type());
    field.put("valueEncoding", type.encoding());
    field.put("component", property.component());
    field.put("required", property.notEmpty());
    if (property.notEmpty()) field.put("validation", Map.of("kind", "not-empty"));
    field.put("nullable", property.nullable());
    field.put("label", label(resource + "." + property.name() + ".label", property.name()));
    if (property.type() == ValueType.ENUM) {
      field.put(
          "options",
          property.options().stream()
              .map(
                  value ->
                      Map.of(
                          "value",
                          value,
                          "label",
                          label("enum." + resource + "." + property.name() + "." + value, value)))
              .toList());
    }
    return Map.copyOf(field);
  }

  private WireType wireType(ValueType type) {
    return switch (type) {
      case TEXT -> new WireType("string", "string");
      case BOOLEAN -> new WireType("boolean", "boolean");
      case INTEGER -> new WireType("integer", "integer-string");
      case DECIMAL -> new WireType("decimal", "decimal-string");
      case DATE -> new WireType("date", "iso-date");
      case TIME -> new WireType("time", "iso-time");
      case DATE_TIME -> new WireType("datetime", "iso-datetime");
      case ENUM -> new WireType("enum", "enum-string");
      case CUSTOM -> throw new IllegalArgumentException("Tipo sem contrato canônico.");
    };
  }

  private Map<String, String> label(String key, String fallback) {
    return Map.of("key", key, "defaultValue", fallback);
  }
}
