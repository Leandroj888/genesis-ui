package local.genesis.core;

public final class ContractCompatibility {
  public boolean supports(String version) {
    if (version == null) {
      return false;
    }
    return version.equals("poc-1");
  }
}
