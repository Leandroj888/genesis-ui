package local.genesis.core.metadata;

public enum ValueType {
  TEXT("text"),
  BOOLEAN("boolean"),
  INTEGER("integer"),
  DECIMAL("decimal"),
  DATE("date"),
  TIME("time"),
  DATE_TIME("datetime"),
  ENUM("select"),
  CUSTOM("custom");

  private final String component;

  ValueType(String component) {
    this.component = component;
  }

  public String component() {
    return component;
  }
}
