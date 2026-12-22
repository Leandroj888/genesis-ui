import { expect, it } from 'vitest';
import { createMetadataClient, MetadataClientError } from '../src/metadata-client.js';
import type { MetadataDecoder, MetadataDocument, ResourceCatalog, MetadataFetch } from '../src/metadata-client.js';
const metadata: MetadataDocument = { schemaVersion: 'poc-3', resource: 'customer', view: 'form', viewType: 'form', title: { key: 'customer.title', defaultValue: 'customer' }, fields: [] };
const catalog: ResourceCatalog = { schemaVersion: 'poc-3', resources: ['customer'] };
const decoder: MetadataDecoder = { metadata: () => metadata, catalog: () => catalog };
const response = (value: unknown, status = 200, type: string | null = 'application/json') => new Response(JSON.stringify(value), { status, headers: type === null ? {} : { 'content-type': type } });
it('requests all versioned routes with explicit browser security options', async () => {
  const calls: { url: string; init: RequestInit }[] = [];
  const fetcher: MetadataFetch = async (url, init) => { calls.push({ url, init }); return response(metadata); };
  const client = createMetadataClient(fetcher, decoder);
  expect(await client.resources()).toEqual(catalog);
  expect(await client.resource('customer')).toEqual(metadata);
  const signal = new AbortController().signal;
  expect(await client.view('customer', 'form', signal)).toEqual(metadata);
  expect(calls.map(call => call.url)).toEqual(['/api/ui/v1/resources', '/api/ui/v1/resources/customer', '/api/ui/v1/resources/customer/views/form']);
  expect(calls[0]?.init).not.toHaveProperty('signal');
  expect(calls[0]?.init).toEqual({ method: 'GET', headers: { Accept: 'application/json' }, credentials: 'same-origin', redirect: 'error', cache: 'no-store' });
  expect(calls[2]?.init.signal).toBe(signal);
  const custom = createMetadataClient(fetcher, decoder, '/custom/v1');
  await custom.resource('customer', signal); expect(calls[3]?.url).toBe('/custom/v1/resources/customer'); expect(calls[3]?.init.signal).toBe(signal);
  await client.resources(signal); expect(calls[4]?.init.signal).toBe(signal);
  expect(new MetadataClientError('network').name).toBe('MetadataClientError');
  expect(new MetadataClientError('network').message).toBe('Metadata request failed: network');
});
it('rejects untrusted paths before issuing requests', async () => {
  const fetcher: MetadataFetch = async () => { throw new Error('must not call'); };
  for (const path of ['', '/', '//other', 'https://other', '/api/', '/api/../x', '/api?x', '/api#x']) expect(() => createMetadataClient(fetcher, decoder, path)).toThrow(expect.objectContaining({ code: 'invalid-request' }));
  const client = createMetadataClient(fetcher, decoder);
  for (const id of ['', '1customer', '../private', 'customer/name', 'customer?role=admin', 'a_b']) {
    await expect(client.resource(id)).rejects.toMatchObject({ code: 'invalid-request' });
    await expect(client.view(id, 'form')).rejects.toMatchObject({ code: 'invalid-request' });
    await expect(client.view('customer', id)).rejects.toMatchObject({ code: 'invalid-request' });
  }
});
it('conceals network and HTTP details, including aborted requests', async () => {
  const failing: MetadataFetch = async () => { throw new Error('private token'); };
  const client = createMetadataClient(failing, decoder);
  await expect(client.resources()).rejects.toMatchObject({ code: 'network' });
  const controller = new AbortController();
  await expect(client.resources(controller.signal)).rejects.toMatchObject({ code: 'network' });
  controller.abort(); await expect(client.resources(controller.signal)).rejects.toMatchObject({ code: 'aborted' });
  for (const [status, code] of [[401, 'not-authorized'], [403, 'not-authorized'], [404, 'not-found'], [500, 'http-error'], [302, 'http-error']] as const) {
    await expect(createMetadataClient(async () => response({ secret: 'private' }, status), decoder).resources()).rejects.toMatchObject({ code });
  }
});
it('validates media type, JSON and returned identifiers', async () => {
  await expect(createMetadataClient(async () => new Response(null), decoder).resources()).rejects.toMatchObject({ code: 'invalid-contract' });
  for (const type of [null, 'text/html', 'application/jsonp', 'text/application/json']) await expect(createMetadataClient(async () => response(metadata, 200, type), decoder).resource('customer')).rejects.toMatchObject({ code: 'invalid-contract' });
  for (const type of ['application/json; charset=utf-8', 'application/json ; charset=utf-8', 'APPLICATION/JSON']) expect(await createMetadataClient(async () => response(metadata, 200, type), decoder).resource('customer')).toEqual(metadata);
  await expect(createMetadataClient(async () => new Response('invalid', { headers: { 'content-type': 'application/json' } }), decoder).resources()).rejects.toMatchObject({ code: 'invalid-contract' });
  await expect(createMetadataClient(async () => response(metadata), decoder).resource('other')).rejects.toMatchObject({ code: 'invalid-contract' });
  await expect(createMetadataClient(async () => response(metadata), decoder).view('customer', 'grid')).rejects.toMatchObject({ code: 'invalid-contract' });
  const invalid: MetadataDecoder = { catalog: () => { throw new MetadataClientError('incompatible-version'); }, metadata: () => { throw new MetadataClientError('invalid-contract'); } };
  const client = createMetadataClient(async () => response(metadata), invalid);
  await expect(client.resources()).rejects.toMatchObject({ code: 'incompatible-version' });
  await expect(client.resource('customer')).rejects.toMatchObject({ code: 'invalid-contract' });
});
