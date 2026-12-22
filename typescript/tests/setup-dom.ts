import { afterEach, vi } from 'vitest';
import { cleanup } from '@testing-library/react';
afterEach(cleanup);
if(typeof window !== 'undefined') {
  window.matchMedia = query => ({matches:false,media:query,onchange:null,addListener:vi.fn(),removeListener:vi.fn(),addEventListener:vi.fn(),removeEventListener:vi.fn(),dispatchEvent:()=>false});
  globalThis.ResizeObserver=class {observe(){} unobserve(){} disconnect(){}};
}
