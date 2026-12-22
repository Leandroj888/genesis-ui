package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MetadataUsageTest {
  enum Status {
    ACTIVE,
    INACTIVE
  }

  @UiResource("customer")
  record CustomerDTO(
      String name, int age, BigDecimal creditLimit, Status status, String password) {}

  record LegacyDTO(boolean active, Long count, LocalDate birthDate) {}

  @Test
  void documentsAnExecutableAnnotatedResourceAndContextualOverride() {
    MetadataContributor currency =
        (owner, name, type) -> {
          if (name.equals("creditLimit")) {
            return Optional.of(
                new PropertyMetadata(name, ValueType.DECIMAL, "currency", true, List.of()));
          }
          return Optional.empty();
        };
    var registry = new ResourceRegistry(List.of(currency), List.of(), MetadataObserver.none());
    registry.register(CustomerDTO.class, Set.of("password"));
    var shared = registry.metadata("customer");
    assertEquals(
        List.of(
            new PropertyMetadata("age", ValueType.INTEGER, "integer", false, List.of()),
            new PropertyMetadata("creditLimit", ValueType.DECIMAL, "currency", true, List.of()),
            new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of()),
            new PropertyMetadata(
                "status", ValueType.ENUM, "select", true, List.of("ACTIVE", "INACTIVE"))),
        shared.properties());
    MetadataConfigurator localizedCurrency =
        (metadata, context) ->
            new ResourceMetadata(
                metadata.id(),
                metadata.properties().stream()
                    .map(
                        property ->
                            property.name().equals("creditLimit")
                                ? property.withComponent(context.get("currencyComponent"))
                                : property)
                    .toList());
    var contextual =
        registry.contextualMetadata(
            "customer", Map.of("currencyComponent", "currency-brl"), List.of(localizedCurrency));
    assertEquals("currency-brl", contextual.properties().get(1).component());
    assertEquals("currency", registry.metadata("customer").properties().get(1).component());
    assertSame(shared, registry.metadata("customer"));
  }

  @Test
  void documentsExternalRegistrationWithoutAnnotations() {
    var registry = new ResourceRegistry();
    registry.register("legacy", LegacyDTO.class);
    assertEquals(
        new ResourceMetadata(
            "legacy",
            List.of(
                new PropertyMetadata("active", ValueType.BOOLEAN, "boolean", false, List.of()),
                new PropertyMetadata("birthDate", ValueType.DATE, "date", true, List.of()),
                new PropertyMetadata("count", ValueType.INTEGER, "integer", true, List.of()))),
        registry.metadata("legacy"));
  }
}
