import { readFileSync } from 'node:fs';
import { Ajv2020 } from 'ajv/dist/2020.js';
import { describe, expect, it } from 'vitest';
import { supportsContractVersion } from '@genesis-local/core';

const schema = JSON.parse(readFileSync('contracts/poc-1/metadata.schema.json', 'utf8'));
const fixture = JSON.parse(readFileSync('contracts/poc-1/fixtures/minimal-form.json', 'utf8'));
const validate = new Ajv2020({ strict: true, allErrors: true }).compile(schema);

describe('experimental contract', () => {
  it('accepts the shared fixture and optional property absence', () => {
    expect(validate(fixture)).toBe(true);
  });

  it.each([
    { ...fixture, schemaVersion: 'poc-2' },
    { ...fixture, schemaVersion: null },
    { ...fixture, schemaVersion: undefined },
    { ...fixture, javaClass: 'secret.Customer' },
    { ...fixture, resource: '../secret' },
    { ...fixture, title: null },
    { ...fixture, viewType: 'table' },
    { ...fixture, fields: [{ ...fixture.fields[0], nullable: null }] },
    { ...fixture, fields: [{ ...fixture.fields[0], required: 'true' }] },
    { ...fixture, fields: [{ ...fixture.fields[0], expression: 'eval()' }] },
    { ...fixture, fields: [{ ...fixture.fields[0], type: 'java.lang.String' }] },
    { ...fixture, fields: Array.from({ length: 101 }, () => fixture.fields[0]) },
  ])('rejects malformed or unsupported metadata: %j', (value) => {
    expect(validate(value)).toBe(false);
  });

  it('accepts the size boundary', () => {
    expect(validate({ ...fixture, fields: Array.from({ length: 100 }, () => fixture.fields[0]) })).toBe(true);
  });

  it.each(readFileSync('contracts/poc-1/fixtures/versions.csv', 'utf8').trimEnd().split('\n'))(
    'uses the cross-language compatibility fixture: %s',
    (line) => {
      const [version, expected] = line.split(',');
      expect(supportsContractVersion(version)).toBe(expected === 'true');
    },
  );
});
