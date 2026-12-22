import { readFileSync } from 'node:fs';
import { expect, it } from 'vitest';
import { createMetadataDecoder } from '../src/metadata-decoder.js';
import { createMetadataClient } from '@genesis-local/core';
const fixture = (path: string): unknown => JSON.parse(readFileSync('contracts/poc-3/' + path, 'utf8')) as unknown;
const decoder = createMetadataDecoder(fixture('metadata.schema.json') as object, fixture('catalog.schema.json') as object);
const customer = () => decoder.metadata(fixture('fixtures/customer.json'));
it('validates shared Java and TypeScript fixtures and transport integration', async () => {
  expect(customer().fields.map(field => field.type)).toEqual(['decimal', 'string', 'enum']);
  expect(decoder.catalog(fixture('fixtures/catalog.json')).resources).toEqual(['customer']);
  const client = createMetadataClient(async () => new Response(JSON.stringify(customer()), { headers: { 'content-type': 'application/json' } }), decoder);
  expect(await client.view('customer', 'form')).toEqual(customer());
  expect(decoder.metadata({ ...customer(), fields: [] }).fields).toEqual([]);
  expect(decoder.metadata({ ...customer(), fields: [{ ...customer().fields[2], options: [] }] }).fields).toHaveLength(1);
});
it('rejects incompatible versions and malformed or incomplete contracts', () => {
  for (const value of [null, false, 3, 'document', {}, { schemaVersion: null }, { schemaVersion: 2 }, { schemaVersion: 'poc-3' }]) {
    expect(() => decoder.metadata(value)).toThrow(expect.objectContaining({ code: 'invalid-contract' }));
    expect(() => decoder.catalog(value)).toThrow(expect.objectContaining({ code: 'invalid-contract' }));
  }
  for (const schemaVersion of ['poc-1', 'poc-2', 'poc-4', '']) {
    expect(() => decoder.metadata({ ...customer(), schemaVersion })).toThrow(expect.objectContaining({ code: 'incompatible-version' }));
    expect(() => decoder.catalog({ schemaVersion, resources: [] })).toThrow(expect.objectContaining({ code: 'incompatible-version' }));
  }
  for (const value of [{ ...customer(), javaClass: 'private.Secret' }, { ...customer(), title: null }, { ...customer(), fields: [{ ...customer().fields[0], valueEncoding: 'string' }] }, { ...customer(), fields: [{ ...customer().fields[1], options: [] }] }, { ...customer(), fields: [{ ...customer().fields[2], options: undefined }] }]) expect(() => decoder.metadata(value)).toThrow(expect.objectContaining({ code: 'invalid-contract' }));
  expect(() => decoder.catalog({ schemaVersion: 'poc-3', resources: ['customer', 'customer'] })).toThrow(expect.objectContaining({ code: 'invalid-contract' }));
  expect(() => decoder.metadata({ ...customer(), fields: [customer().fields[0], customer().fields[0]] })).toThrow(expect.objectContaining({ code: 'invalid-contract' }));
  const option = { value: 'ACTIVE', label: { key: 'a', defaultValue: 'A' } };
  expect(() => decoder.metadata({ ...customer(), fields: [{ ...customer().fields[2], options: [option, { ...option, label: { key: 'b', defaultValue: 'B' } }] }] })).toThrow(expect.objectContaining({ code: 'invalid-contract' }));
});

it('requires strict schemas and inspects only own JSON members', () => {
  expect(() => createMetadataDecoder({ type: 'object', unknownKeyword: true }, {})).toThrow();
  const inherited = Object.assign(Object.create({ javaClass: 'private.Secret' }) as object, customer());
  expect(decoder.metadata(inherited)).toEqual(customer());
  expect(() => decoder.metadata(Object.create(customer()) as object)).toThrow();
});

it('validates the shared positive, negative and boundary corpus', () => {
  expect(decoder.metadata(fixture('fixtures/all-types.json')).fields).toHaveLength(8);
  expect(decoder.metadata(fixture('fixtures/maximum-fields.json')).fields).toHaveLength(100);
  expect(decoder.metadata(fixture('fixtures/maximum-options.json')).fields[0]?.options).toHaveLength(100);
  for (const value of fixture('fixtures/invalid-metadata.json') as unknown[]) expect(() => decoder.metadata(value)).toThrow();
});

it('keeps the documented OpenAPI routes, schemas and examples synchronized', () => {
  const specification = fixture('openapi.json') as { openapi: string; jsonSchemaDialect: string; paths: Record<string, { get: { operationId: string; responses: Record<string, { content: Record<string, { schema: { $ref: string }; example: unknown }> }> } }> };
  expect(specification.openapi).toBe('3.1.0');
  expect(specification.jsonSchemaDialect).toBe('https://json-schema.org/draft/2020-12/schema');
  expect(Object.keys(specification.paths)).toEqual(['/api/ui/v1/resources', '/api/ui/v1/resources/{resource}', '/api/ui/v1/resources/{resource}/views/{view}']);
  for (const [path, definition] of Object.entries(specification.paths)) {
    expect(Object.keys(definition)).toEqual(['get']); expect(definition.get.operationId).toBeTruthy();
    const success = definition.get.responses['200']?.content['application/json'];
    expect(success).toBeDefined();
    if (path === '/api/ui/v1/resources') expect(decoder.catalog(success?.example).resources).toEqual(['customer']);
    else expect(decoder.metadata(success?.example)).toEqual(customer());
    expect(success?.schema.$ref).toBe(path === '/api/ui/v1/resources' ? './catalog.schema.json' : './metadata.schema.json');
    for (const status of ['401', '404', '500']) expect(definition.get.responses[status]?.content['application/problem+json']?.schema.$ref).toBe('./problem.schema.json');
  }
});

it('rejects malformed and weakened portable constraints', () => {
  const value=customer();const name=value.fields.find(field=>field.name==='name');
  expect(name?.validation).toEqual({kind:'not-empty'});expect(name?.required).toBe(true);expect(name?.nullable).toBe(false);
  for(const field of [{...name,required:false},{...name,nullable:true},{...name,type:'boolean',valueEncoding:'boolean'},{...name,validation:{kind:'script',code:'private'}},{...name,validation:null}]) expect(()=>decoder.metadata({...value,fields:[field]})).toThrow();
});
