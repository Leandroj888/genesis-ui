import { Ajv2020 } from 'ajv/dist/2020.js';
import { MetadataClientError } from '@genesis-local/core';
import type { MetadataDecoder, MetadataDocument, ResourceCatalog } from '@genesis-local/core';

export function createMetadataDecoder(metadataSchema: object, catalogSchema: object): MetadataDecoder {
  const ajv = new Ajv2020({ strict: true, ownProperties: true });
  const metadata = ajv.compile<MetadataDocument>(metadataSchema);
  const catalog = ajv.compile<ResourceCatalog>(catalogSchema);
  function version(value: unknown): void {
    if (typeof value === 'object' && value !== null && 'schemaVersion' in value && typeof value.schemaVersion === 'string' && value.schemaVersion !== 'poc-3') {
      throw new MetadataClientError('incompatible-version');
    }
  }
  return {
    metadata(value: unknown): MetadataDocument {
      version(value);
      if (!metadata(value)) throw new MetadataClientError('invalid-contract');
      const names = new Set<string>();
      for (const field of value.fields) {
        if (names.has(field.name)) throw new MetadataClientError('invalid-contract');
        names.add(field.name);
        const options = new Set<string>();
        if (field.options !== undefined) for (const option of field.options) {
          if (options.has(option.value)) throw new MetadataClientError('invalid-contract');
          options.add(option.value);
        }
      }
      return value;
    },
    catalog(value: unknown): ResourceCatalog {
      version(value);
      if (!catalog(value)) throw new MetadataClientError('invalid-contract');
      return value;
    },
  };
}
