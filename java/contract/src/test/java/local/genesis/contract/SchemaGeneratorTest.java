package local.genesis.contract;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import local.genesis.core.metadata.*;
import org.junit.jupiter.api.Test;

class SchemaGeneratorTest {
  @Test
  void emitsAnExplicitPortableConstraint() {
    var document =
        new SchemaGenerator()
            .generate(
                new ResourceMetadata(
                    "customer",
                    List.of(
                        new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of())
                            .withNotEmpty())));
    var field = (Map<?, ?>) ((List<?>) document.get("fields")).getFirst();
    assertEquals(true, field.get("required"));
    assertEquals(false, field.get("nullable"));
    assertEquals(Map.of("kind", "not-empty"), field.get("validation"));
  }

  @Test
  void generatesCanonicalTypesAndIndependentImmutableLabels() {
    var generator = new SchemaGenerator();
    var expected =
        Map.of(
            ValueType.TEXT,
            List.of("string", "string"),
            ValueType.BOOLEAN,
            List.of("boolean", "boolean"),
            ValueType.INTEGER,
            List.of("integer", "integer-string"),
            ValueType.DECIMAL,
            List.of("decimal", "decimal-string"),
            ValueType.DATE,
            List.of("date", "iso-date"),
            ValueType.TIME,
            List.of("time", "iso-time"),
            ValueType.DATE_TIME,
            List.of("datetime", "iso-datetime"),
            ValueType.ENUM,
            List.of("enum", "enum-string"));
    expected.forEach(
        (type, pair) -> {
          var options = type == ValueType.ENUM ? List.of("ACTIVE", "INACTIVE") : List.<String>of();
          var result =
              generator.generate(
                  new ResourceMetadata(
                      "customer",
                      List.of(
                          new PropertyMetadata("value", type, type.component(), true, options))));
          assertEquals("poc-3", result.get("schemaVersion"));
          assertEquals("customer", result.get("resource"));
          assertEquals("form", result.get("view"));
          assertEquals("form", result.get("viewType"));
          assertEquals(
              Map.of("key", "customer.title", "defaultValue", "customer"), result.get("title"));
          var fields = (List<?>) result.get("fields");
          var field = (Map<?, ?>) fields.getFirst();
          assertEquals("value", field.get("name"));
          assertEquals(pair.getFirst(), field.get("type"));
          assertEquals(pair.get(1), field.get("valueEncoding"));
          assertEquals(type.component(), field.get("component"));
          assertEquals(true, field.get("nullable"));
          assertEquals(false, field.get("required"));
          assertEquals(
              Map.of("key", "customer.value.label", "defaultValue", "value"), field.get("label"));
          if (type == ValueType.ENUM) {
            assertEquals(
                List.of(
                    Map.of(
                        "value",
                        "ACTIVE",
                        "label",
                        Map.of("key", "enum.customer.value.ACTIVE", "defaultValue", "ACTIVE")),
                    Map.of(
                        "value",
                        "INACTIVE",
                        "label",
                        Map.of("key", "enum.customer.value.INACTIVE", "defaultValue", "INACTIVE"))),
                field.get("options"));
          } else assertFalse(field.containsKey("options"));
          assertThrows(UnsupportedOperationException.class, () -> result.clear());
          assertThrows(UnsupportedOperationException.class, () -> fields.clear());
          assertThrows(UnsupportedOperationException.class, () -> field.clear());
        });
  }

  @Test
  void rejectsUnsupportedCanonicalTypesAndObservesFailuresWithoutPayloads() {
    var events = new ArrayList<String>();
    var successes = new ArrayList<Boolean>();
    var generator =
        new SchemaGenerator(
            (op, ns, success) -> {
              events.add(op);
              successes.add(success);
            });
    assertEquals(
        List.of(), generator.generate(new ResourceMetadata("empty", List.of())).get("fields"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            generator.generate(
                new ResourceMetadata(
                    "custom",
                    List.of(
                        new PropertyMetadata(
                            "value", ValueType.CUSTOM, "custom", true, List.of())))));
    assertEquals(List.of("genesis.metadata.schema", "genesis.metadata.schema"), events);
    assertEquals(List.of(true, false), successes);
    var field =
        (Map<?, ?>)
            ((List<?>)
                    new SchemaGenerator()
                        .generate(
                            new ResourceMetadata(
                                "primitive",
                                List.of(
                                    new PropertyMetadata(
                                        "value", ValueType.INTEGER, "integer", false, List.of()))))
                        .get("fields"))
                .getFirst();
    assertEquals(false, field.get("nullable"));
  }
}
