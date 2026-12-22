import { readFileSync } from 'node:fs';
import { expect, it } from 'vitest';

it('requires every generated frontend mutant to be killed without errors or timeouts', () => {
  const report = JSON.parse(readFileSync('reports/mutation/mutation.json', 'utf8'));
  const mutants = Object.values(report.files).flatMap((file) => (file as { mutants: { status: string }[] }).mutants);
  expect(mutants.length).toBeGreaterThan(0);
  expect(mutants.every((mutant) => mutant.status === 'Killed')).toBe(true);
});

it('requires every generated backend mutant to be killed without errors or timeouts', () => {
  for (const module of ['java/core', 'java/contract', 'java/jakarta-validation', 'java/json', 'java/spring-boot-autoconfigure', 'examples/rest-demo']) {
  const xml = readFileSync(module + '/target/pit-reports/mutations.xml', 'utf8');
  const statuses = [...xml.matchAll(/<mutation\s[^>]*status=['"]([^'"]+)['"]/g)].map((match) => match[1]);
  expect(statuses.length).toBeGreaterThan(0);
  expect(statuses.every((status) => status === 'KILLED')).toBe(true);
  }
});
