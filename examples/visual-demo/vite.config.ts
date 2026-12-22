import { defineConfig } from 'vite';
import { fileURLToPath } from 'node:url';
const source=(name:string,entry:string)=>fileURLToPath(new URL('../../typescript/packages/'+name+'/src/'+entry,import.meta.url));
export default defineConfig({resolve:{alias:{'@genesis-local/core':source('core','index.ts'),'@genesis-local/contract':source('contract','metadata-decoder.ts'),'@genesis-local/react':source('react','index.ts'),'@genesis-local/native':source('native','index.tsx'),'@genesis-local/antd':source('antd','index.tsx')}},build:{outDir:'dist'}});
