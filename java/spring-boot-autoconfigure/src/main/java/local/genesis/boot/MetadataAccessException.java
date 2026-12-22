package local.genesis.boot;

public final class MetadataAccessException extends RuntimeException {
  private static final long serialVersionUID = 1L;
  private final int status;

  public MetadataAccessException(int status) {
    super("Metadados indisponíveis.");
    this.status = status;
  }

  public int status() {
    return status;
  }
}
