// @vitest-environment jsdom
import { fireEvent, render, screen, within } from '@testing-library/react';
import { expect, it } from 'vitest';
import type { FieldControlProps } from '@genesis-local/react';
import { NativeControl, createNativeRegistry } from '../src/index.js';
import { AntdControl, createAntdRegistry } from '@genesis-local/antd';
const base:FieldControlProps={id:'field',label:'Value',descriptionId:'help',field:{name:'value',type:'string',valueEncoding:'string',component:'text',required:false,nullable:true,label:{key:'label',defaultValue:'Value'}},value:undefined,required:false,readOnly:false,disabled:false,invalid:false,placeholder:'Choose',options:[{value:'A',label:'Active'},{value:'B',label:'Inactive'}],onChange:()=>{}};
for(const [kind,Control,registry] of [['native',NativeControl,createNativeRegistry],['antd',AntdControl,createAntdRegistry]] as const) {
 it(kind+' exposes all defaults and text/boolean/date inputs with their native accessibility contract',()=>{
  const defaults=registry();for(const name of ['text','integer','decimal','date','time','datetime','boolean','select','currency']) expect(defaults.resolve(name)).toBe(Control);
  for(const [type,encoding,inputMode,inputType] of [['string','string','text','text'],['integer','integer-string','numeric','text'],['decimal','decimal-string','decimal','text'],['date','iso-date','text','date'],['time','iso-time','text','time'],['datetime','iso-datetime','text','text']] as const) {
   const values:unknown[]=[];const props={...base,field:{...base.field,type,valueEncoding:encoding},onChange:(value:unknown)=>values.push(value)};
   const view=render(<><label htmlFor="field">Value</label><p id="help">Help</p><Control {...props}/></>);const input=document.querySelector('input')!;
   expect(input.id).toBe('field');expect(input.name).toBe('value');expect(input.type).toBe(inputType);expect(input.getAttribute('type')).toBe(inputType);expect(input.inputMode).toBe(inputMode);expect(input.value).toBe('');expect(input.getAttribute('aria-describedby')).toBe('help');expect(input.getAttribute('aria-invalid')).toBe('false');expect(input.getAttribute('aria-required')).toBe('false');expect(input.getAttribute('aria-readonly')).toBe('false');
   const value=type==='date'?'2026-12-21':type==='time'?'12:30':'safe';fireEvent.change(input,{target:{value}});expect(values).toEqual([value]);
   view.rerender(<><label htmlFor="field">Value</label><p id="help">Help</p><Control {...props} value={value} required readOnly disabled invalid/></>);expect(input.value).toBe(value);expect(input.disabled).toBe(true);expect(input.readOnly).toBe(true);expect(input.getAttribute('aria-invalid')).toBe('true');expect(input.getAttribute('aria-required')).toBe('true');expect(input.getAttribute('aria-readonly')).toBe('true');
   view.unmount();
  }
  const changes:unknown[]=[];const bool={...base,field:{...base.field,type:'boolean' as const,valueEncoding:'boolean' as const},onChange:(value:unknown)=>changes.push(value)};
  const view=render(<Control {...bool}/>);const input=screen.getByRole('checkbox');expect(input).toHaveProperty('checked',false);expect(input).toHaveProperty('disabled',false);fireEvent.click(input);expect(changes).toEqual([true]);view.rerender(<Control {...bool} value={true} readOnly/>);expect(input).toHaveProperty('disabled',true);expect(input).toHaveProperty('checked',true);view.rerender(<Control {...bool} value={true}/>);fireEvent.click(input);expect(changes).toEqual([true,false]);view.rerender(<Control {...bool} disabled/>);expect(input).toHaveProperty('disabled',true);view.unmount();
 });
}
it('native select preserves canonical values and supports unset and locked selection',()=>{
 const changes:unknown[]=[];const props={...base,field:{...base.field,type:'enum' as const,valueEncoding:'enum-string' as const},onChange:(value:unknown)=>changes.push(value)};
 const view=render(<NativeControl {...props}/>);const select=screen.getByRole('combobox');expect(select).toHaveProperty('value','');expect(select).toHaveProperty('disabled',false);expect(screen.getByRole('option',{name:'Choose'})).toHaveProperty('value','');
 fireEvent.change(select,{target:{value:'A'}});fireEvent.change(select,{target:{value:''}});expect(changes).toEqual(['A',null]);
 view.rerender(<NativeControl {...props} value="B" readOnly/>);expect(select).toHaveProperty('value','B');expect(select).toHaveProperty('disabled',true);view.rerender(<NativeControl {...props} disabled/>);expect(select).toHaveProperty('disabled',true);
});
it('Ant Design select dispatches canonical and empty options with translated labels',()=>{
 const changes:unknown[]=[];const props={...base,field:{...base.field,type:'enum' as const,valueEncoding:'enum-string' as const},onChange:(value:unknown)=>changes.push(value)};
 const view=render(<AntdControl {...props}/>);const input=screen.getByRole('combobox');expect(screen.getByText('Choose')).toBeTruthy();expect(input.hasAttribute('aria-owns')).toBe(false);expect(input.hasAttribute('aria-controls')).toBe(false);expect(input.hasAttribute('aria-activedescendant')).toBe(false);fireEvent.mouseDown(input);const listbox=screen.getByRole('listbox',{name:'Value'});expect(within(listbox).getAllByRole('option')).toHaveLength(3);fireEvent.click(document.querySelector('.ant-select-item-option[title="Active"]')!);expect(changes).toEqual(['A']);
 view.rerender(<AntdControl {...props} value="A"/>);expect(document.querySelector('.ant-select-selection-item')?.textContent).toBe('Active');fireEvent.mouseDown(input);fireEvent.click(document.querySelector('.ant-select-item-option[title="Choose"]')!);expect(changes).toEqual(['A',null]);
 view.rerender(<AntdControl {...props} value="B" readOnly/>);expect(document.querySelector('.ant-select-disabled')).not.toBeNull();view.rerender(<AntdControl {...props} disabled/>);expect(document.querySelector('.ant-select-disabled')).not.toBeNull();
});

it('treats non-string control values safely in both adapters',()=>{
 for(const Control of [NativeControl,AntdControl]) {
  const view=render(<Control {...base} value={true}/>);expect(document.querySelector('input')?.value).toBe('');view.unmount();
  const select=render(<Control {...base} value={false} field={{...base.field,type:'enum',valueEncoding:'enum-string'}}/>);
  expect(screen.getByText('Choose')).toBeTruthy();select.unmount();
 }
});
