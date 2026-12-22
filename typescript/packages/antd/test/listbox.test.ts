// @vitest-environment jsdom
import { expect, it } from 'vitest';
import { labelListbox } from '../src/accessible-listbox.js';
it('labels semantic popup content without private selectors, safely handling absent content',()=>{
 expect(()=>labelListbox(null,'Value')).not.toThrow();const container=document.createElement('div');expect(()=>labelListbox(container,'Value')).not.toThrow();
 const listbox=document.createElement('div');listbox.setAttribute('role','listbox');container.append(listbox);const label='<img src=x onerror=alert(1)>';labelListbox(container,label);expect(listbox.getAttribute('aria-label')).toBe(label);expect(container.querySelector('img')).toBeNull();labelListbox(container,'Situação');expect(listbox.getAttribute('aria-label')).toBe('Situação');
});
