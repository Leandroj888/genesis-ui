package local.genesis.core.metadata;

import java.util.HashSet;
import java.util.List;

public record ResourceMetadata(String id, List<PropertyMetadata> properties) {
  public ResourceMetadata {
    requireName(id);
    properties = List.copyOf(properties);
    var names = new HashSet<String>();
    for (var property : properties) {
      if (!names.add(property.name())) {
        throw new IllegalArgumentException("Propriedades duplicadas.");
      }
    }
  }

  static String requireName(String value) {
    if (!value.matches("[A-Za-z][A-Za-z0-9]*")) {
      throw new IllegalArgumentException("Identificador inválido.");
    }
    return value;
  }
}
