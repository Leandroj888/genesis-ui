package local.genesis.json;

import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.dialect.Dialects;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import local.genesis.core.metadata.MetadataInstrumentation;
import local.genesis.core.metadata.MetadataObserver;
import tools.jackson.databind.json.JsonMapper;

public final class MetadataJsonCodec {
  private final JsonMapper mapper = JsonMapper.builder().build();
  private final Schema metadata;
  private final Schema catalog;
  private final Schema problem;
  private final MetadataInstrumentation instrumentation;

  public MetadataJsonCodec() {
    this(MetadataObserver.none());
  }

  public MetadataJsonCodec(MetadataObserver observer) {
    this(observer, MetadataJsonCodec.class::getResourceAsStream);
  }

  MetadataJsonCodec(MetadataObserver observer, Function<String, InputStream> resources) {
    instrumentation = new MetadataInstrumentation(observer);
    var registry = SchemaRegistry.withDialect(Dialects.getDraft202012());
    metadata = load(registry, "metadata", resources);
    catalog = load(registry, "catalog", resources);
    problem = load(registry, "problem", resources);
  }

  private Schema load(
      SchemaRegistry registry, String name, Function<String, InputStream> resources) {
    try (var input =
        Objects.requireNonNull(
            resources.apply("/genesis-contract/" + name + ".schema.json"),
            "Contrato indisponível.")) {
      return registry.getSchema(
          new String(input.readAllBytes(), StandardCharsets.UTF_8), InputFormat.JSON);
    } catch (IOException failure) {
      throw new UncheckedIOException("Contrato indisponível.", failure);
    }
  }

  public String writeMetadata(Map<String, Object> document) {
    return instrumentation.measure(
        "genesis.metadata.serialize",
        () -> {
          String json = checked(document, metadata);
          var node = mapper.readTree(json);
          var names = new HashSet<String>();
          for (var field : node.get("fields")) {
            if (!names.add(field.get("name").stringValue())) throw new ContractViolationException();
            if (field.has("options")) {
              var values = new HashSet<String>();
              for (var option : field.get("options")) {
                if (!values.add(option.get("value").stringValue()))
                  throw new ContractViolationException();
              }
            }
          }
          return json;
        });
  }

  public String writeCatalog(List<String> resources) {
    return checked(Map.of("schemaVersion", "poc-3", "resources", List.copyOf(resources)), catalog);
  }

  public String writeProblem(int status) {
    var data =
        switch (status) {
          case 401 -> Map.of("title", "Unauthorized", "code", "metadata.unauthorized");
          case 404 -> Map.of("title", "Not Found", "code", "metadata.not-found");
          default -> Map.of("title", "Internal Server Error", "code", "metadata.unavailable");
        };
    return checked(
        Map.of(
            "type",
            "about:blank",
            "title",
            data.get("title"),
            "status",
            status,
            "code",
            data.get("code")),
        problem);
  }

  private String checked(Object document, Schema schema) {
    String json = mapper.writeValueAsString(document);
    if (!schema.validate(json, InputFormat.JSON).isEmpty()) throw new ContractViolationException();
    return json;
  }
}
