package local.genesis.core.metadata;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public record PropertyMetadata(
    String name,
    ValueType type,
    String component,
    boolean nullable,
    List<String> options,
    boolean notEmpty) {
  public PropertyMetadata(
      String name, ValueType type, String component, boolean nullable, List<String> options) {
    this(name, type, component, nullable, options, false);
  }

  public PropertyMetadata {
    ResourceMetadata.requireName(name);
    Objects.requireNonNull(type);
    if (!component.matches("[a-z][a-z0-9-]*")) {
      throw new IllegalArgumentException("Componente semântico inválido.");
    }
    if (notEmpty && (type != ValueType.TEXT || nullable)) {
      throw new IllegalArgumentException("Restrição de texto não vazio inválida.");
    }
    options = List.copyOf(options);
    if (new HashSet<>(options).size() != options.size()) {
      throw new IllegalArgumentException("Opções duplicadas.");
    }
    if (type != ValueType.ENUM && !options.isEmpty()) {
      throw new IllegalArgumentException("Opções requerem tipo enum.");
    }
  }

  public PropertyMetadata withNotEmpty() {
    return new PropertyMetadata(name, type, component, false, options, true);
  }

  public PropertyMetadata withComponent(String replacement) {
    return new PropertyMetadata(name, type, replacement, nullable, options, notEmpty);
  }
}
