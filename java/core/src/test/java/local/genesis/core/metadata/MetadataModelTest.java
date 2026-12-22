package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MetadataModelTest {
  @Test
  void protectsCanonicalNotEmptyConstraints() {
    var original = new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of());
    assertFalse(original.notEmpty());
    var required = original.withNotEmpty();
    assertTrue(required.notEmpty());
    assertFalse(required.nullable());
    assertEquals(ValueType.TEXT, required.type());
    assertTrue(required.withComponent("custom").notEmpty());
    assertFalse(required.withComponent("custom").nullable());
    assertThrows(
        IllegalArgumentException.class,
        () -> new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of(), true));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PropertyMetadata("active", ValueType.BOOLEAN, "boolean", false, List.of(), true));
    var registry =
        new ResourceRegistry(
            List.of((owner, name, type) -> java.util.Optional.of(required)),
            List.of(
                (metadata, context) ->
                    new ResourceMetadata(
                        metadata.id(),
                        List.of(
                            new PropertyMetadata(
                                "name", ValueType.TEXT, "text", false, List.of())))),
            MetadataObserver.none());
    record Customer(String name) {}
    registry.register(Customer.class);
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("Customer"));
  }

  @Test
  void providesAllCanonicalTypeNames() {
    assertEquals(9, ValueType.values().length);
    for (var type : ValueType.values()) assertSame(type, ValueType.valueOf(type.name()));
    assertThrows(IllegalArgumentException.class, () -> ValueType.valueOf("UNKNOWN"));
  }

  @Test
  void preservesCanonicalPropertiesAndCopiesInputs() {
    var options = new ArrayList<>(List.of("ACTIVE", "INACTIVE"));
    var property = new PropertyMetadata("status", ValueType.ENUM, "select", true, options);
    var properties = new ArrayList<>(List.of(property));
    var metadata = new ResourceMetadata("CustomerDTO", properties);
    options.clear();
    properties.clear();
    assertEquals("CustomerDTO", metadata.id());
    assertEquals(List.of(property), metadata.properties());
    assertEquals("status", property.name());
    assertEquals(ValueType.ENUM, property.type());
    assertEquals("select", property.component());
    assertTrue(property.nullable());
    assertEquals(List.of("ACTIVE", "INACTIVE"), property.options());
    assertThrows(UnsupportedOperationException.class, () -> metadata.properties().clear());
    assertThrows(UnsupportedOperationException.class, () -> property.options().clear());
    var replacement = property.withComponent("status-picker");
    assertEquals(
        new PropertyMetadata(
            "status", ValueType.ENUM, "status-picker", true, List.of("ACTIVE", "INACTIVE")),
        replacement);
    assertEquals("select", property.component());
    assertEquals("custom", ValueType.CUSTOM.component());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "1name", "a.b", "a/b", "a_b", "á", "<script>"})
  void rejectsInvalidIdentifiers(String value) {
    assertThrows(IllegalArgumentException.class, () -> new ResourceMetadata(value, List.of()));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PropertyMetadata(value, ValueType.TEXT, "text", true, List.of()));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"Bad", "a.b", "text box", "<input>", "https://bad"})
  void rejectsInvalidComponents(String value) {
    assertThrows(
        RuntimeException.class,
        () -> new PropertyMetadata("name", ValueType.TEXT, value, true, List.of()));
  }

  @Test
  void rejectsInvalidCanonicalModels() {
    var property = new PropertyMetadata("name", ValueType.TEXT, "text", false, List.of());
    assertFalse(property.nullable());
    assertThrows(
        IllegalArgumentException.class,
        () -> new ResourceMetadata("customer", List.of(property, property)));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PropertyMetadata("status", ValueType.ENUM, "select", true, List.of("A", "A")));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of("A")));
    assertThrows(NullPointerException.class, () -> new ResourceMetadata(null, List.of()));
    assertThrows(NullPointerException.class, () -> new ResourceMetadata("customer", null));
    assertThrows(
        NullPointerException.class,
        () -> new ResourceMetadata("customer", java.util.Arrays.asList((PropertyMetadata) null)));
    assertThrows(
        NullPointerException.class,
        () -> new PropertyMetadata(null, ValueType.TEXT, "text", true, List.of()));
    assertThrows(
        NullPointerException.class,
        () -> new PropertyMetadata("name", null, "text", true, List.of()));
    assertThrows(
        NullPointerException.class,
        () -> new PropertyMetadata("name", ValueType.TEXT, "text", true, null));
    assertThrows(
        NullPointerException.class,
        () ->
            new PropertyMetadata(
                "name", ValueType.ENUM, "select", true, java.util.Arrays.asList((String) null)));
    assertEquals(List.of(), new ResourceMetadata("A", List.of()).properties());
    assertEquals(
        List.of(),
        new PropertyMetadata("empty", ValueType.ENUM, "select", true, List.of()).options());
  }
}
