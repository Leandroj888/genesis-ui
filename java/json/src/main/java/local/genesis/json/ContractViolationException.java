package local.genesis.json;

public final class ContractViolationException extends IllegalArgumentException {
  private static final long serialVersionUID = 1L;

  public ContractViolationException() {
    super("Contrato de metadados inválido.");
  }
}
