import { describe, expect, it } from 'vitest';
import { supportsContractVersion } from '../src/contract-compatibility.js';

describe('supportsContractVersion', () => {
  it('accepts the experimental version', () => {
    expect(supportsContractVersion('poc-1')).toBe(true);
  });

  it.each([undefined, null, '', 'poc-2', 'POC-1', ' poc-1', 1, {}, ['poc-1']])(
    'rejects an unsupported value: %j',
    (version) => {
      expect(supportsContractVersion(version)).toBe(false);
    },
  );
});
