// @vitest-environment jsdom
import { readFileSync } from 'node:fs';
import type { ReactElement } from 'react';
import { expect, it, vi } from 'vitest';
import type { MetadataLoader } from '@genesis-local/react';
const mocks=vi.hoisted(()=>{const nodes:unknown[]=[];return {nodes,createRoot:vi.fn(()=>({render:(node:unknown)=>{nodes.push(node);}}))};});
vi.mock('react-dom/client',()=>({createRoot:mocks.createRoot}));
it('mounts the browser application and wires the real HTTP client and versioned decoder',async()=>{
 const root=document.createElement('div');root.id='root';document.body.append(root);
 const json=readFileSync('contracts/poc-3/fixtures/customer.json','utf8');const fetcher=vi.fn(async()=>new Response(json,{headers:{'content-type':'application/json'}}));vi.stubGlobal('fetch',fetcher);
 await import('../src/main.js');expect(mocks.createRoot).toHaveBeenCalledWith(root);expect(mocks.nodes).toHaveLength(1);
 const element=mocks.nodes[0] as ReactElement<{load:MetadataLoader}>;const signal=new AbortController().signal;const value=await element.props.load(signal);
 expect(value.schemaVersion).toBe('poc-3');expect(value.resource).toBe('customer');expect(value.fields.some(field=>field.name==='password')).toBe(false);
 expect(fetcher).toHaveBeenCalledWith('/api/ui/v1/resources/customer/views/form',{method:'GET',headers:{Accept:'application/json'},credentials:'same-origin',redirect:'error',cache:'no-store',signal});
 vi.unstubAllGlobals();root.remove();
});
