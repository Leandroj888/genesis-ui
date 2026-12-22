package local.genesis.validation;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.*;
import jakarta.validation.constraints.*;
import java.util.*;
import local.genesis.core.metadata.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class JakartaValidationContributorTest {
  interface CustomGroup {}

  record Customer(
      @NotEmpty String name,
      @NotEmpty String password,
      String plain,
      @Size(min = 2) String sized,
      @NotEmpty(groups = CustomGroup.class) String custom) {}

  record Unsupported(@NotEmpty List<String> items) {}

  @Test
  void matchesTheSharedCorpusUsingTheActualProvider() throws Exception {
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      var validator = factory.getValidator();
      var contributor = new JakartaValidationContributor(validator);
      var property = contributor.contribute(Customer.class, "name", String.class).orElseThrow();
      assertEquals("name", property.name());
      assertEquals(ValueType.TEXT, property.type());
      assertEquals("text", property.component());
      assertFalse(property.nullable());
      assertTrue(property.notEmpty());
      assertEquals(List.of(), property.options());
      var cases =
          JsonMapper.builder().build().readTree(getClass().getResourceAsStream("/not-empty.json"));
      for (var item : cases) {
        var value = item.get("value").isNull() ? null : item.get("value").stringValue();
        assertEquals(
            item.get("valid").booleanValue(),
            validator.validateValue(Customer.class, "name", value).isEmpty());
      }
      assertTrue(contributor.contribute(Customer.class, "plain", String.class).isEmpty());
      assertTrue(contributor.contribute(Customer.class, "missing", String.class).isEmpty());
      assertTrue(contributor.contribute(Customer.class, "sized", String.class).isEmpty());
      assertTrue(contributor.contribute(Customer.class, "custom", String.class).isEmpty());
      assertThrows(
          IllegalArgumentException.class,
          () -> contributor.contribute(Unsupported.class, "items", List.class));
      assertThrows(NullPointerException.class, () -> new JakartaValidationContributor(null));
    }
  }

  @Test
  void preservesExclusionsAndStaticConstraints() {
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      var contributor = new JakartaValidationContributor(factory.getValidator());
      var seen = new ArrayList<String>();
      MetadataContributor tracking =
          (owner, name, type) -> {
            seen.add(name);
            return contributor.contribute(owner, name, type);
          };
      var registry = new ResourceRegistry(List.of(tracking), List.of(), MetadataObserver.none());
      registry.register("customer", Customer.class, Set.of("password"));
      assertFalse(
          registry.metadata("customer").properties().stream()
              .anyMatch(property -> property.name().equals("password")));
      assertFalse(seen.contains("password"));
      assertTrue(
          registry.metadata("customer").properties().stream()
              .filter(property -> property.name().equals("name"))
              .findFirst()
              .orElseThrow()
              .notEmpty());
    }
  }
}
