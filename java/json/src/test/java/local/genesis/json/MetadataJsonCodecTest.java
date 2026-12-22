package local.genesis.json;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import local.genesis.contract.SchemaGenerator;
import local.genesis.core.metadata.*;
import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

class MetadataJsonCodecTest {
  private final JsonMapper mapper = JsonMapper.builder().build();
  private final MetadataJsonCodec codec = new MetadataJsonCodec();

  private Map<String, Object> document() {
    return new SchemaGenerator()
        .generate(
            new ResourceMetadata(
                "customer",
                List.of(
                    new PropertyMetadata(
                        "creditLimit", ValueType.DECIMAL, "currency", true, List.of()),
                    new PropertyMetadata("name", ValueType.TEXT, "text", true, List.of())
                        .withNotEmpty(),
                    new PropertyMetadata(
                        "status", ValueType.ENUM, "select", true, List.of("ACTIVE", "INACTIVE")))));
  }

  @Test
  void validatesSharedPositiveNegativeAndBoundaryCorpus() throws IOException {
    for (var name : List.of("maximum-fields.json", "maximum-options.json")) {
      var maximum =
          mapper.readValue(
              getClass().getResourceAsStream("/" + name),
              new TypeReference<Map<String, Object>>() {});
      assertDoesNotThrow(() -> codec.writeMetadata(maximum));
    }
    var allTypes =
        mapper.readValue(
            getClass().getResourceAsStream("/all-types.json"),
            new TypeReference<Map<String, Object>>() {});
    assertDoesNotThrow(() -> codec.writeMetadata(allTypes));
    var invalid =
        mapper.readValue(
            getClass().getResourceAsStream("/invalid-metadata.json"),
            new TypeReference<List<Map<String, Object>>>() {});
    for (var value : invalid)
      assertThrows(RuntimeException.class, () -> codec.writeMetadata(value));
  }

  @Test
  void producesTheCrossLanguageFixtureAndValidatesCatalogAndProblems() throws IOException {
    assertEquals(
        mapper.readTree(getClass().getResourceAsStream("/customer.json").readAllBytes()),
        mapper.readTree(codec.writeMetadata(document())));
    assertEquals(
        mapper.readTree(getClass().getResourceAsStream("/catalog.json").readAllBytes()),
        mapper.readTree(codec.writeCatalog(List.of("customer"))));
    assertEquals(
        mapper.readTree(getClass().getResourceAsStream("/not-found.json").readAllBytes()),
        mapper.readTree(codec.writeProblem(404)));
    for (int status : List.of(401, 404, 500)) {
      var node = mapper.readTree(codec.writeProblem(status));
      assertEquals(status, node.get("status").intValue());
      assertEquals("about:blank", node.get("type").stringValue());
      assertEquals(
          status == 401
              ? "metadata.unauthorized"
              : status == 404 ? "metadata.not-found" : "metadata.unavailable",
          node.get("code").stringValue());
      assertEquals(
          status == 401 ? "Unauthorized" : status == 404 ? "Not Found" : "Internal Server Error",
          node.get("title").stringValue());
    }
    assertThrows(ContractViolationException.class, () -> codec.writeProblem(200));
    assertThrows(
        ContractViolationException.class,
        () -> codec.writeCatalog(List.of("duplicate", "duplicate")));
    assertThrows(
        ContractViolationException.class, () -> codec.writeCatalog(List.of("invalid.path")));
  }

  @Test
  void rejectsInvalidAndIncompatibleDocumentsWithoutExposingTheirContents() {
    var incompatible = new HashMap<>(document());
    incompatible.put("schemaVersion", "poc-1");
    var failure =
        assertThrows(ContractViolationException.class, () -> codec.writeMetadata(incompatible));
    assertEquals("Contrato de metadados inválido.", failure.getMessage());
    var unknown = new HashMap<>(document());
    unknown.put("javaClass", "private.Secret");
    assertThrows(ContractViolationException.class, () -> codec.writeMetadata(unknown));
    var missing = new HashMap<>(document());
    missing.remove("title");
    assertThrows(ContractViolationException.class, () -> codec.writeMetadata(missing));
    var nullValue = new HashMap<>(document());
    nullValue.put("title", null);
    assertThrows(ContractViolationException.class, () -> codec.writeMetadata(nullValue));
  }

  @Test
  void rejectsDuplicateNamesAndEnumValuesEvenWhenItemsDiffer() {
    var field =
        Map.of(
            "name",
            "state",
            "type",
            "enum",
            "valueEncoding",
            "enum-string",
            "component",
            "select",
            "nullable",
            true,
            "required",
            false,
            "label",
            Map.of("key", "state.label", "defaultValue", "State"),
            "options",
            List.of(
                Map.of("value", "A", "label", Map.of("key", "a", "defaultValue", "A")),
                Map.of("value", "A", "label", Map.of("key", "b", "defaultValue", "B"))));
    var duplicateValues = new HashMap<>(document());
    duplicateValues.put("fields", List.of(field));
    assertThrows(ContractViolationException.class, () -> codec.writeMetadata(duplicateValues));
    var duplicates = new HashMap<>(document());
    var fields = (List<?>) document().get("fields");
    duplicates.put("fields", List.of(fields.getFirst(), fields.getFirst()));
    assertThrows(ContractViolationException.class, () -> codec.writeMetadata(duplicates));
    assertDoesNotThrow(
        () ->
            codec.writeMetadata(
                new SchemaGenerator().generate(new ResourceMetadata("empty", List.of()))));
    assertDoesNotThrow(
        () ->
            codec.writeMetadata(
                new SchemaGenerator()
                    .generate(
                        new ResourceMetadata(
                            "enumEmpty",
                            List.of(
                                new PropertyMetadata(
                                    "state", ValueType.ENUM, "select", true, List.of()))))));
  }

  @Test
  void failsStartupIfBundledSchemasCannotBeRead() {
    assertThrows(
        NullPointerException.class,
        () -> new MetadataJsonCodec(MetadataObserver.none(), name -> null));
    var failure =
        assertThrows(
            UncheckedIOException.class,
            () ->
                new MetadataJsonCodec(
                    MetadataObserver.none(),
                    name ->
                        new InputStream() {
                          @Override
                          public int read() throws IOException {
                            throw new IOException("private-configuration");
                          }
                        }));
    assertEquals("Contrato indisponível.", failure.getMessage());
  }

  @Test
  void observesSerializationWithoutRecordingTheDocument() {
    var events = new ArrayList<String>();
    var success = new ArrayList<Boolean>();
    var observed =
        new MetadataJsonCodec(
            (operation, duration, successful) -> {
              events.add(operation);
              success.add(successful);
            });
    assertNotNull(observed.writeMetadata(document()));
    assertThrows(ContractViolationException.class, () -> observed.writeMetadata(Map.of()));
    assertEquals(List.of("genesis.metadata.serialize", "genesis.metadata.serialize"), events);
    assertEquals(List.of(true, false), success);
  }
}
