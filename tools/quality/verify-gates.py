"""Comprova bloqueios em cópias temporárias, preservando os arquivos do projeto."""

import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
REPORT = ROOT / "reports" / "gate-probes"
REPORT.mkdir(parents=True, exist_ok=True)
JAVA_SOURCE = Path("java/core/src/main/java/local/genesis/core/ContractCompatibility.java")
JAVA_TEST = Path("java/core/src/test/java/local/genesis/core/ContractCompatibilityTest.java")
TS_SOURCE = Path("typescript/packages/core/src/contract-compatibility.ts")
RESULTS = []


def copy_project(destination):
    shutil.copytree(
        ROOT,
        destination,
        ignore=shutil.ignore_patterns(
            ".git", ".agents", ".codex", ".aws", "node_modules", "target", "dist",
            "coverage", "reports", ".stryker-tmp", "*.tsbuildinfo", "__pycache__",
        ),
    )
    (destination / "node_modules").symlink_to("typescript/node_modules", target_is_directory=True)
    for package in [ROOT / "typescript", ROOT / "examples/toolchain-check"]:
        modules = package / "node_modules"
        if modules.exists():
            target = destination / package.relative_to(ROOT) / "node_modules"
            target.symlink_to(modules, target_is_directory=True)


def probe(name, command, change, marker):
    if len(sys.argv) > 1 and name not in sys.argv[1:]:
        return
    with tempfile.TemporaryDirectory(prefix="genesis-gate-") as temporary:
        project = Path(temporary) / "project"
        copy_project(project)
        change(project)
        result = subprocess.run(
            command, cwd=project, text=True, stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT, timeout=180,
            env={**os.environ, "NO_COLOR": "1"},
        )
        (REPORT / f"{name}.log").write_text(result.stdout)
        detected = result.returncode != 0 and marker in result.stdout
        RESULTS.append({"gate": name, "exitCode": result.returncode, "detected": detected, "marker": marker})
        print(f"{name}: exit={result.returncode}, detected={detected}", flush=True)
        if not detected:
            raise RuntimeError(f"Gate não comprovado: {name}; consulte o log.")


def append(path, content):
    return lambda project: (project / path).write_text((project / path).read_text() + content)


def replace(path, old, new):
    def change(project):
        file = project / path
        original = file.read_text()
        if old not in original:
            raise RuntimeError(f"Preparação inválida da violação: {path}")
        file.write_text(original.replace(old, new))
    return change


def weaken_java(project):
    (project / JAVA_TEST).write_text("""package local.genesis.core;

import org.junit.jupiter.api.Test;

class ContractCompatibilityTest {
  @Test
  void executesWithoutCheckingResults() {
    var compatibility = new ContractCompatibility();
    compatibility.supports(null);
    compatibility.supports("poc-1");
    compatibility.supports("poc-2");
  }
}
""")


def weaken_typescript(project):
    for path in ["typescript/packages/core/test/contract-compatibility.test.ts", "typescript/packages/contract/test/contracts.test.ts"]:
        file = project / path
        file.write_text(re.sub(
            r"expect\(supportsContractVersion\((.*?)\)\)\.toBe\((.*?)\);",
            r"supportsContractVersion(\1);", file.read_text(),
        ))


def tamper_reports(project, backend=False):
    for path in ["reports/mutation/mutation.json"] + [str(path.relative_to(ROOT)) for path in ROOT.glob("**/target/pit-reports/mutations.xml")]:
        target = project / path
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(ROOT / path, target)
    if backend:
        target = project / "java/core/target/pit-reports/mutations.xml"
        target.write_text(target.read_text().replace("status='KILLED'", "status='TIMED_OUT'", 1))
    else:
        target = project / "reports/mutation/mutation.json"
        report = json.loads(target.read_text())
        next(iter(report["files"].values()))["mutants"][0]["status"] = "Timeout"
        target.write_text(json.dumps(report))


MAVEN = ["sh", "java/mvnw", "-f", "java/pom.xml", "-B", "-ntp", "-o", "-pl", "core"]
try:
    probe("java-tests", MAVEN + ["test"], replace(JAVA_SOURCE, 'version.equals("poc-1")', 'version.equals("poc-2")'), "Failures:")
    probe("java-coverage", MAVEN + ["verify"], replace(JAVA_SOURCE, "public final class ContractCompatibility {", "public final class ContractCompatibility {\n  public boolean uncovered() {\n    return true;\n  }\n"), "Coverage checks have not been met")
    probe("java-mutation", MAVEN + ["verify"], weaken_java, "Test strength score of")
    probe("java-architecture", MAVEN + ["test"], replace(JAVA_SOURCE, "    if (version == null)", '    java.net.URI.create("https://example.invalid");\n    if (version == null)'), "Architecture Violation")
    probe("java-style", MAVEN + ["validate"], replace(JAVA_SOURCE, "    if (version == null)", " if(version==null)"), "format violations")
    probe("java-dependencies", MAVEN + ["validate"], replace(Path("java/core/pom.xml"), "<scope>test</scope>", "<scope>compile</scope>"), "BannedDependencies")
    probe("metadata-exclusions", MAVEN + ["test"], replace(Path("java/core/src/main/java/local/genesis/core/metadata/MetadataPipeline.java"), "if (!excluded.contains(name))", "if (true)"), "Failures:")
    probe("metadata-contributor-names", MAVEN + ["test"], replace(Path("java/core/src/main/java/local/genesis/core/metadata/MetadataPipeline.java"), "if (!property.name().equals(name))", "if (false)"), "Failures:")
    probe("metadata-configurator-security", MAVEN + ["test"], replace(Path("java/core/src/main/java/local/genesis/core/metadata/MetadataPipeline.java"), "validate(input, result);", "input.id();"), "Failures:")
    probe("metadata-defensive-copy", MAVEN + ["test"], replace(Path("java/core/src/main/java/local/genesis/core/metadata/ResourceMetadata.java"), "properties = List.copyOf(properties);", "properties = java.util.Collections.unmodifiableList(properties);"), "Failures:")
    probe("typescript-tests", ["npm", "test"], replace(TS_SOURCE, "=== 'poc-1'", "=== 'poc-2'"), "FAIL")
    probe("typescript-coverage", ["npm", "test"], append(TS_SOURCE, "\nexport function uncovered(): boolean { return true; }\n"), "does not meet global threshold")
    probe("typescript-mutation", ["npm", "run", "mutation", "--", "--mutate", "typescript/packages/core/src/contract-compatibility.ts"], weaken_typescript, "under breaking threshold")
    probe("typescript-architecture", ["npm", "run", "architecture"], append(TS_SOURCE, "\nimport 'node:http';\n"), "core-is-independent")
    probe("typescript-lint", ["npm", "run", "lint"], append(TS_SOURCE, "\neval('1');\n"), "no-eval")
    probe("typescript-build", ["npm", "run", "build"], append(TS_SOURCE, "\nexport const invalid: number = 'invalid';\n"), "TS2322")
    probe("typescript-dependencies", ["npm", "run", "dependencies"], replace(Path("typescript/packages/core/package.json"), '"private": true', '"dependencies": {"genesis-deliberately-missing": "0.0.0"}, "private": true'), "ELSPROBLEMS")
    probe("frontend-mutation-errors", ["npm", "run", "verify:reports"], tamper_reports, "expected false to be true")
    probe("backend-mutation-errors", ["npm", "run", "verify:reports"], lambda project: tamper_reports(project, backend=True), "expected false to be true")
    probe("rest-default-deny", ["sh", "java/mvnw", "-f", "java/pom.xml", "-B", "-ntp", "-pl", "spring-boot-autoconfigure", "-am", "test"], replace(Path("java/spring-boot-autoconfigure/src/main/java/local/genesis/boot/GenesisUiAutoConfiguration.java"), "(authentication, resource) -> false", "(authentication, resource) -> true"), "Failures:")
    probe("rest-authorization", ["sh", "java/mvnw", "-f", "java/pom.xml", "-B", "-ntp", "-pl", "spring-boot-autoconfigure", "-am", "test"], replace(Path("java/spring-boot-autoconfigure/src/main/java/local/genesis/boot/MetadataEndpointService.java"), "|| !access.isAllowed(authentication, resource)", "|| access.isAllowed(authentication, resource)"), "Failures:")
    probe("visual-label-association", ["npm", "test"], replace(Path("typescript/packages/react/src/dynamic-form.tsx"), "<label htmlFor={id}>", "<label>"), "FAIL")
    probe("visual-state-isolation", ["npm", "test"], replace(Path("examples/visual-demo/src/app.tsx"), "[createFormStore(metadata),createFormStore(metadata)] as const", "[createFormStore(metadata),createFormStore(metadata)].fill(createFormStore(metadata))"), "FAIL")
    probe("jakarta-constraint", ["sh", "java/mvnw", "-f", "java/pom.xml", "-B", "-ntp", "-pl", "contract", "-am", "test"], replace(Path("java/contract/src/main/java/local/genesis/contract/SchemaGenerator.java"), 'field.put("required", property.notEmpty());', 'field.put("required", false);'), "Failures:")
    probe("contract", ["npm", "run", "contracts"], replace(Path("contracts/poc-1/fixtures/minimal-form.json"), '"schemaVersion": "poc-1"', '"schemaVersion": "poc-2"'), "FAIL")
finally:
    (REPORT / "results.json").write_text(json.dumps(RESULTS, indent=2) + "\n")
