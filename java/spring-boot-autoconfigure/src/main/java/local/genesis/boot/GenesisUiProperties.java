package local.genesis.boot;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("genesis.ui")
public record GenesisUiProperties(List<ResourceDefinition> resources) {
  public GenesisUiProperties {
    resources = resources == null ? List.of() : List.copyOf(resources);
  }

  public record ResourceDefinition(String id, Class<?> type, Set<String> excluded) {
    public ResourceDefinition {
      id = id == null ? "" : id;
      Objects.requireNonNull(type, "Tipo de recurso obrigatório.");
      excluded = excluded == null ? Set.of() : Set.copyOf(excluded);
    }
  }
}
