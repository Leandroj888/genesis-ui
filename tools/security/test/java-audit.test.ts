import { expect, it } from 'vitest';
import { scanInventory } from '../java-audit.mjs';
const component = (name: string) => ({ group: 'org.example', version: '1.0', purl: 'pkg:maven/org.example/' + name + '@1.0' });
const bom = { bomFormat: 'CycloneDX', components: [component('one'), component('one'), { group: 'local.genesis' }] };
it('audits resolved public Maven coordinates and follows all pages', async () => {
  const bodies: unknown[] = [];
  const result = await scanInventory(bom, async (body: unknown) => { bodies.push(body); return bodies.length === 1 ? { results: [{ next_page_token: 'next' }] } : { results: [{ vulns: [{ id: 'GHSA-example' }], next_page_token: '' }] }; });
  expect(result.packages).toEqual(['pkg:maven/org.example/one@1.0']);
  expect(result.findings).toEqual([{ purl: 'pkg:maven/org.example/one@1.0', id: 'GHSA-example' }]);
  expect(bodies).toEqual([{ queries: [{ package: { purl: 'pkg:maven/org.example/one@1.0' } }] }, { queries: [{ package: { purl: 'pkg:maven/org.example/one@1.0' }, page_token: 'next' }] }]);
  expect(Number.isNaN(Date.parse(result.checkedAt))).toBe(false);
  expect(result.source).toBe('https://api.osv.dev/v1/querybatch');
  const many = await scanInventory({ bomFormat: 'CycloneDX', components: Array.from({ length: 81 }, (_, i) => component(String(i))) }, async (body: { queries: unknown[] }) => ({ results: body.queries.map(() => ({})) }));
  expect(many.packages).toHaveLength(81); expect(many.findings).toEqual([]);
});
it('fails closed for invalid inventories, service responses and pagination loops', async () => {
  for (const inventory of [{}, { bomFormat: 'CycloneDX', components: [] }, { bomFormat: 'CycloneDX', components: [{}] }, { bomFormat: 'CycloneDX', components: [{ group: 'local.genesis' }] }, { bomFormat: 'CycloneDX', components: [{ ...component('one'), version: '' }] }, { bomFormat: 'CycloneDX', components: [{ ...component('one'), purl: 'pkg:npm/x@1' }] }]) await expect(scanInventory(inventory, async () => ({}))).rejects.toThrow();
  for (const response of [{}, { results: [] }, { results: [null] }, { results: [{ vulns: {} }] }, { results: [{ vulns: [{}] }] }, { results: [{ vulns: [{ id: '' }] }] }, { results: [{ next_page_token: 3 }] }, { results: [{ next_page_token: 'same' }] }]) await expect(scanInventory(bom, async () => response)).rejects.toThrow();
  await expect(scanInventory(bom, async () => { throw new Error('offline'); })).rejects.toThrow('offline');
});
