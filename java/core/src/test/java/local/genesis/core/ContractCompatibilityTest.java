package local.genesis.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

class ContractCompatibilityTest {
  private final ContractCompatibility compatibility = new ContractCompatibility();

  @ParameterizedTest
  @CsvFileSource(
      resources = "/versions.csv",
      emptyValue = "",
      ignoreLeadingAndTrailingWhitespace = false)
  void usesSharedCompatibilityFixture(String version, boolean expected) {
    org.junit.jupiter.api.Assertions.assertEquals(expected, compatibility.supports(version));
  }

  @Test
  void acceptsExperimentalVersion() {
    assertTrue(compatibility.supports("poc-1"));
  }

  @Test
  void rejectsMissingVersion() {
    assertFalse(compatibility.supports(null));
  }

  @Test
  void rejectsUnsupportedVersions() {
    assertFalse(compatibility.supports(""));
    assertFalse(compatibility.supports("poc-2"));
    assertFalse(compatibility.supports("POC-1"));
    assertFalse(compatibility.supports(" poc-1"));
  }
}
