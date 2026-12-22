package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenTelemetryCompatibilityTest {
  record Customer(String name) {}

  @Test
  void bridgesObserverToStandardApiWithoutSdkCollectorOrGlobalConfiguration() {
    var histogram =
        OpenTelemetry.noop()
            .getMeter("genesis-poc")
            .histogramBuilder("genesis.metadata.duration")
            .setUnit("s")
            .build();
    var attributes = new ArrayList<Attributes>();
    MetadataObserver observer =
        (operation, nanos, successful) -> {
          var event =
              Attributes.of(
                  AttributeKey.stringKey("operation"),
                  operation,
                  AttributeKey.booleanKey("successful"),
                  successful);
          histogram.record(nanos / 1_000_000_000.0, event);
          Span.current().addEvent("genesis.metadata.completed", event);
          attributes.add(event);
        };
    var registry = new ResourceRegistry(List.of(), List.of(), observer);
    registry.register(Customer.class);
    registry.contextualMetadata("Customer", Map.of("tenant", "private-tenant"), List.of());
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("missing"));
    assertFalse(attributes.isEmpty());
    assertTrue(attributes.stream().allMatch(value -> value.size() == 2));
    assertTrue(
        attributes.stream()
            .anyMatch(
                value -> Boolean.FALSE.equals(value.get(AttributeKey.booleanKey("successful")))));
    assertTrue(
        attributes.stream()
            .anyMatch(
                value -> Boolean.TRUE.equals(value.get(AttributeKey.booleanKey("successful")))));
    assertFalse(attributes.toString().contains("private-tenant"));
    assertEquals(
        List.of(new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of())),
        registry.metadata("Customer").properties());
  }
}
