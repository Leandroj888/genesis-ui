package local.genesis.core.metadata;

public class IgnoredBean {
  public IgnoredBean() {
    throw new AssertionError("Não construir instância.");
  }

  public String getValue() {
    throw new AssertionError("Não executar getter.");
  }
}
