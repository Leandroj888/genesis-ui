// @vitest-environment jsdom
import { readFileSync } from 'node:fs';
import { useState } from 'react';
import { act, fireEvent, render, screen, within } from '@testing-library/react';
import { expect, it } from 'vitest';
import { ComponentRegistry, createFormStore, createTranslator, createUiInstrumentation } from '@genesis-local/core';
import type { MetadataDocument } from '@genesis-local/core';
import { DynamicForm } from '../src/index.js';
import type { FieldControlProps } from '../src/index.js';
import { createNativeRegistry } from '@genesis-local/native';
import { createAntdRegistry } from '@genesis-local/antd';
const metadata=():MetadataDocument=>JSON.parse(readFileSync('contracts/poc-3/fixtures/customer.json','utf8')) as MetadataDocument;
const translate=createTranslator('pt-BR',{'pt-BR':{'customer.name.label':'Nome','customer.creditLimit.label':'Limite','customer.status.label':'Situação','enum.customer.status.ACTIVE':'Ativo','enum.customer.status.INACTIVE':'Inativo'}});
it('associates labels, requirements and accessible errors, focusing the first invalid control',()=>{
 const store=createFormStore(metadata());const events:unknown[][]=[];const instrumentation=createUiInstrumentation((...event)=>events.push(event),()=>1);
 const saved:unknown[]=[];
 render(<DynamicForm store={store} registry={createNativeRegistry()} translate={translate} instanceLabel="Cadastro principal" instrumentation={instrumentation} onValid={values=>saved.push(values)}/>);
 const form=screen.getByRole('form',{name:'Cadastro principal'});const name=screen.getByRole('textbox',{name:'Nome'});
 expect(form.className).toBe('genesis-form');expect(form.querySelector('.genesis-grid')).not.toBeNull();expect(form.querySelectorAll('.genesis-field')).toHaveLength(3);
 expect(name.getAttribute('aria-required')).toBe('true');expect(name.getAttribute('aria-invalid')).toBe('false');
 expect(document.getElementById(name.getAttribute('aria-describedby')!)?.textContent).toBe('Obrigatório');expect(screen.getAllByText('Opcional')).toHaveLength(2);
 expect(form.querySelector('label span')?.getAttribute('aria-hidden')).toBe('true');expect(form.querySelector('label span')?.textContent).toBe(' *');expect(form.querySelectorAll('label span')).toHaveLength(1);
 expect(fireEvent.submit(form)).toBe(false);expect(screen.getByRole('alert').textContent).toBe('Informe um valor.');expect(name.getAttribute('aria-invalid')).toBe('true');expect(document.activeElement).toBe(name);expect(saved).toEqual([]);expect(screen.queryByRole('status')).toBeNull();
 fireEvent.change(name,{target:{value:'Ana'}});expect(screen.queryByRole('alert')).toBeNull();expect(screen.queryByRole('status')).toBeNull();
 fireEvent.submit(form);expect(saved).toEqual([{name:'Ana'}]);expect(screen.getByRole('status').textContent).toBe('Formulário válido. Nenhum dado foi enviado.');
 expect(events.length).toBeGreaterThan(0);expect(events.every(event=>event.length===3&&event[0]==='genesis.ui.render'&&event[1]===0&&event[2]===true)).toBe(true);
});
it('preserves independent stores when changing adapters and translating enums',()=>{
 const first=createFormStore(metadata());const second=createFormStore(metadata());const view=(antd:boolean)=><><DynamicForm store={first} registry={antd?createAntdRegistry():createNativeRegistry()} translate={translate} instanceLabel="Primeiro"/><DynamicForm store={second} registry={createNativeRegistry()} translate={translate} instanceLabel="Segundo"/></>;
 const rendered=render(view(false));const one=within(screen.getByRole('form',{name:'Primeiro'}));const two=within(screen.getByRole('form',{name:'Segundo'}));
 fireEvent.change(one.getByRole('textbox',{name:'Nome'}),{target:{value:'Ana'}});fireEvent.change(one.getByRole('combobox',{name:'Situação'}),{target:{value:'ACTIVE'}});
 expect(first.getSnapshot().values).toEqual({name:'Ana',status:'ACTIVE'});expect(two.getByRole('textbox',{name:'Nome'})).toHaveProperty('value','');
 const ids=Array.from(document.querySelectorAll('input,select')).map(input=>input.id);expect(new Set(ids).size).toBe(ids.length);
 rendered.rerender(view(true));expect(one.getByRole('textbox',{name:'Nome'})).toHaveProperty('value','Ana');expect(one.getByText('Ativo')).toBeTruthy();
 rendered.rerender(view(false));expect(one.getByRole('combobox',{name:'Situação'})).toHaveProperty('value','ACTIVE');
 fireEvent.change(one.getByRole('combobox',{name:'Situação'}),{target:{value:''}});expect(first.getSnapshot().values.status).toBeNull();
});
it('blocks updates from misbehaving extensions while readonly or disabled',()=>{
 const store=createFormStore(metadata());function Probe(props:FieldControlProps){return <button type="button" onClick={()=>props.onChange('forged')}>Extension</button>;}
 const registry=createNativeRegistry().replace('currency',Probe);
 const view=(readOnly:boolean,disabled:boolean)=><DynamicForm store={store} registry={registry} translate={translate} instanceLabel="Locked" readOnly={readOnly} disabled={disabled}/>;
 const rendered=render(view(true,false));const form=screen.getByRole('form');expect(screen.getByRole('button',{name:'Validar formulário'})).toHaveProperty('disabled',true);
 fireEvent.click(screen.getByText('Extension'));fireEvent.submit(form);expect(store.getSnapshot().values).toEqual({});expect(store.getSnapshot().validated).toBe(false);expect(screen.getByRole('textbox',{name:'Nome'})).toHaveProperty('readOnly',true);
 rendered.rerender(view(false,true));expect(screen.getByRole('button',{name:'Validar formulário'})).toHaveProperty('disabled',true);fireEvent.click(screen.getByText('Extension'));fireEvent.submit(form);expect(store.getSnapshot().values).toEqual({});expect(screen.getByRole('textbox',{name:'Nome'})).toHaveProperty('disabled',true);
 rendered.rerender(view(false,false));expect(screen.getByRole('button',{name:'Validar formulário'})).toHaveProperty('disabled',false);fireEvent.click(screen.getByText('Extension'));expect(store.getSnapshot().values.creditLimit).toBe('forged');
});
it('renders metadata and translations as text and fails safely for unknown components',()=>{
 const original=metadata();const unsafe='<img src=x onerror=alert(1)>';const store=createFormStore({...original,title:{key:'title',defaultValue:unsafe},fields:[{...original.fields[1]!,label:{key:'label',defaultValue:unsafe}}]});
 const rendered=render(<DynamicForm store={store} registry={createNativeRegistry()} translate={label=>label.defaultValue} instanceLabel={unsafe}/>);
 expect(document.querySelector('img')).toBeNull();expect(screen.getAllByText(unsafe)).toHaveLength(3);
 rendered.rerender(<DynamicForm store={store} registry={new ComponentRegistry()} translate={label=>label.defaultValue} instanceLabel="Unsupported"/>);
 expect(screen.getByRole('alert').textContent).toBe('Este formulário contém um componente indisponível.');expect(screen.queryByRole('form')).toBeNull();
});
it('handles valid submissions without callbacks and a callback that replaces the visual registry',()=>{
 const store=createFormStore(metadata(),{name:'Ana'});
 const rendered=render(<DynamicForm store={store} registry={createNativeRegistry()} translate={translate} instanceLabel="No callback"/>);fireEvent.submit(screen.getByRole('form'));expect(screen.getByRole('status')).toBeTruthy();rendered.unmount();
 function Changing(){const [registry,setRegistry]=useState(createNativeRegistry());return <DynamicForm store={store} registry={registry} translate={translate} instanceLabel="Changing" onValid={()=>setRegistry(new ComponentRegistry())}/>;}
 render(<Changing/>);fireEvent.submit(screen.getByRole('form'));expect(screen.getByRole('alert')).toBeTruthy();
});
it('supports empty views and clears errors without moving focus for ordinary edits',()=>{
 const store=createFormStore({...metadata(),fields:[]});render(<DynamicForm store={store} registry={createNativeRegistry()} translate={translate} instanceLabel="Empty"/>);
 act(()=>{store.validate();});expect(screen.getByRole('status')).toBeTruthy();expect(screen.queryByRole('textbox')).toBeNull();
});

it('honors UI translation keys and the empty-options extension contract',()=>{
 const store=createFormStore(metadata());const received:unknown[]=[];
 function Currency(props:FieldControlProps){received.push(props.options);return <input id={props.id} aria-describedby={props.descriptionId}/>;}
 const registry=createNativeRegistry().replace('currency',Currency);
 const english=createTranslator('en',{en:{'ui.required':'Required','ui.optional':'Optional','ui.choose':'Choose','ui.validate':'Validate','ui.valid':'Valid','ui.unsupported':'Unavailable'}});
 const view=render(<DynamicForm store={store} registry={registry} translate={english} instanceLabel="English"/>);
 expect(screen.getByRole('option',{name:'Choose'})).toBeTruthy();expect(screen.getByRole('button',{name:'Validate'})).toBeTruthy();expect(screen.getByText('Required')).toBeTruthy();expect(screen.getAllByText('Optional')).toHaveLength(2);expect(received).toEqual([[]]);
 act(()=>store.set('name','Ana'));fireEvent.submit(screen.getByRole('form'));expect(screen.getByRole('status').textContent).toBe('Valid');
 view.rerender(<DynamicForm store={store} registry={new ComponentRegistry()} translate={english} instanceLabel="English"/>);expect(screen.getByRole('alert').textContent).toBe('Unavailable');view.unmount();
 render(<DynamicForm store={store} registry={createNativeRegistry()} translate={translate} instanceLabel="Default"/>);expect(screen.getByRole('option',{name:'Selecione uma opção'})).toBeTruthy();
});
it('only moves focus after a user submission, including prevalidated state and later external validation',()=>{
 const store=createFormStore(metadata());store.validate();
 const outside=document.createElement('input');document.body.append(outside);outside.focus();
 render(<DynamicForm store={store} registry={createNativeRegistry()} translate={translate} instanceLabel="Focus"/>);expect(document.activeElement).toBe(outside);
 expect(fireEvent.submit(screen.getByRole('form'))).toBe(false);const name=screen.getByRole('textbox',{name:'Nome'});expect(document.activeElement).toBe(name);
 outside.focus();act(()=>store.validate());expect(document.activeElement).toBe(outside);outside.remove();
});
