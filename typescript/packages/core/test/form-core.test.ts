import { readFileSync } from 'node:fs';
import { expect, it } from 'vitest';
import { ComponentRegistry, createFormStore, createTranslator, createUiInstrumentation, ownValue } from '../src/index.js';
import type { ControlValue, MetadataDocument, UiOperation } from '../src/index.js';
const document = (): MetadataDocument => JSON.parse(readFileSync('contracts/poc-3/fixtures/customer.json','utf8')) as MetadataDocument;
it('registers and deliberately replaces components with immutable snapshots',()=>{
  const empty=new ComponentRegistry<number>();expect(empty.has('text')).toBe(false);expect(()=>empty.resolve('text')).toThrow('Componente não registrado.');expect(()=>empty.replace('text',1)).toThrow('Componente não registrado.');
  const seed:[string,number][]=[['text',0],['select',2]];const original=new ComponentRegistry(seed);seed[0]=['text',9];
  expect(original.resolve('text')).toBe(0);expect(original.has('select')).toBe(true);
  const extended=original.register('custom-button1',3);expect(extended.resolve('custom-button1')).toBe(3);expect(original.has('custom-button1')).toBe(false);
  const replacement=extended.replace('text',4);expect(replacement.resolve('text')).toBe(4);expect(replacement.resolve('select')).toBe(2);expect(extended.resolve('text')).toBe(0);
  for(const name of ['', 'A','1text','text_bad','/text','text/',' text','text ']) expect(()=>empty.register(name,1)).toThrow('Registro de componente inválido.');
  expect(()=>original.register('text',1)).toThrow();expect(()=>new ComponentRegistry([['text',1],['text',2]])).toThrow();
});
it('isolates form instances, copies inputs and publishes immutable state',()=>{
  const source=document();const initial={name:'Ana'};const first=createFormStore(source,initial);const second=createFormStore(source);
  initial.name='mutated';expect(first.getSnapshot().values.name).toBe('Ana');
  const observed:unknown[]=[];const stop=first.subscribe(()=>observed.push(first.getSnapshot()));
  const untouched=first.getSnapshot();expect(untouched).toEqual({values:{name:'Ana'},errors:{},dirty:false,validated:false});
  first.set('name','Ana');expect(observed).toHaveLength(0);expect(first.getSnapshot()).toBe(untouched);
  first.set('name','Beatriz');expect(first.getSnapshot().dirty).toBe(true);expect(first.getSnapshot().validated).toBe(false);expect(second.getSnapshot().values).toEqual({});expect(observed).toHaveLength(1);
  first.set('name','Ana');expect(first.getSnapshot().dirty).toBe(false);
  first.set('creditLimit','9007199254740993.123456789');expect(first.getSnapshot().values.creditLimit).toBe('9007199254740993.123456789');
  first.set('status','ACTIVE');expect(first.getSnapshot().values.status).toBe('ACTIVE');first.set('status',null);expect(first.getSnapshot().values.status).toBeNull();
  expect(()=>first.set('password','secret')).toThrow('Propriedade não registrada.');expect(()=>first.set('name',false)).toThrow('Tipo de valor inválido.');expect(()=>first.set('status','Ativo')).toThrow('Opção canônica inválida.');
  expect(()=>createFormStore(document(),{private:'secret'})).toThrow();
  const before=observed.length;stop();first.reset();expect(observed).toHaveLength(before);expect(first.getSnapshot()).toEqual(untouched);
  expect(()=>{first.getSnapshot().values.name='changed';}).toThrow();expect(()=>{first.metadata.fields.length=0;}).toThrow();expect(()=>{first.metadata.fields[0]!.label.key='changed';}).toThrow();
  (source.fields as {name:string}[])[0]!.name='changed';expect(first.metadata.fields[0]?.name).toBe('creditLimit');
  const booleanDocument={...document(),fields:[{...document().fields[0]!,name:'active',type:'boolean' as const,valueEncoding:'boolean' as const}]};const booleanStore=createFormStore(booleanDocument,{active:false});booleanStore.set('active',true);expect(booleanStore.getSnapshot().values.active).toBe(true);expect(()=>booleanStore.set('active','true')).toThrow();
  const missingOptions={...document(),fields:[{...document().fields[0]!,name:'status',type:'enum' as const,valueEncoding:'enum-string' as const}]};expect(()=>createFormStore(missingOptions).set('status','ACTIVE')).toThrow('Opção canônica inválida.');
});
it('matches the Jakarta NotEmpty corpus without trimming or changing canonical values',()=>{
  const cases=JSON.parse(readFileSync('contracts/poc-3/fixtures/not-empty.json','utf8')) as {value:ControlValue;valid:boolean}[];
  const store=createFormStore(document());expect(store.validate()).toBe(false);expect(store.getSnapshot().errors).toEqual({name:'validation.notEmpty'});expect(store.getSnapshot().validated).toBe(true);
  for(const item of cases) {store.set('name',item.value);expect(store.getSnapshot().errors).toEqual({});expect(store.validate()).toBe(item.valid);expect(store.getSnapshot().values.name).toBe(item.value);expect(store.getSnapshot().validated).toBe(true);}
  const inherited={...document(),fields:[{...document().fields.find(field=>field.name==='name')!,name:'constructor'}]};const isolated=createFormStore(inherited);expect(isolated.validate()).toBe(false);isolated.set('constructor','safe');expect(isolated.validate()).toBe(true);isolated.reset();expect(isolated.getSnapshot().validated).toBe(false);
  expect(ownValue({safe:'value'},'safe')).toBe('value');expect(ownValue({},'constructor')).toBeUndefined();
});
it('translates labels with explicit precedence, safe ownership and fallback',()=>{
  const label={key:'customer.name.label',defaultValue:'name'};const dictionaries={'pt-BR':{'customer.name.label':'Nome'},en:{'customer.name.label':'Name'}};
  expect(createTranslator('pt-BR',dictionaries)(label)).toBe('Nome');expect(createTranslator('en',dictionaries)(label)).toBe('Name');expect(createTranslator('missing',dictionaries)(label)).toBe('name');
  const calls:unknown[]=[];const custom=createTranslator('pt-BR',dictionaries,(key,locale)=>{calls.push([key,locale]);return 'Personalizado';});expect(custom(label)).toBe('Personalizado');expect(calls).toEqual([['customer.name.label','pt-BR']]);
  for(const value of [undefined,'','  ']) expect(createTranslator('pt-BR',dictionaries,()=>value)(label)).toBe('Nome');
  for(const value of ['',' ']) expect(createTranslator('pt-BR',{'pt-BR':{'customer.name.label':value}})(label)).toBe('name');
  expect(createTranslator('pt-BR',dictionaries)({key:'constructor',defaultValue:'Safe'})).toBe('Safe');expect(createTranslator('constructor',dictionaries)(label)).toBe('name');
  const malicious='<img src=x onerror=alert(1)>';expect(createTranslator('pt-BR',{},()=>malicious)(label)).toBe(malicious);
});
it('observes milliseconds and outcomes without data or mandatory infrastructure',()=>{
  const events:unknown[][]=[];const times=[10,30,40,35,50,70];const telemetry=createUiInstrumentation((...event)=>events.push(event),()=>times.shift()!);
  const finish=telemetry.start('genesis.ui.metadata');finish(true);finish(false);
  telemetry.start('genesis.ui.render')(false);telemetry.start('genesis.ui.render')(true);
  expect(events).toEqual([['genesis.ui.metadata',20,true],['genesis.ui.render',0,false],['genesis.ui.render',20,true]]);
  expect(()=>createUiInstrumentation().start('genesis.ui.render')(true)).not.toThrow();
  expect(()=>createUiInstrumentation(()=>{throw new Error('private');},()=>0).start('genesis.ui.metadata')(false)).not.toThrow();
  const operation:UiOperation='genesis.ui.render';expect(operation).toBe('genesis.ui.render');
});

it('preserves errors in other fields and measures actual default-clock durations',()=>{
 const source=document();const name=source.fields.find(field=>field.name==='name')!;
 const store=createFormStore({...source,fields:[name,{...name,name:'alias'}]});store.validate();store.set('name','Ana');expect(store.getSnapshot().errors).toEqual({alias:'validation.notEmpty'});
 const durations:number[]=[];createUiInstrumentation((_operation,duration)=>durations.push(duration)).start('genesis.ui.render')(true);expect(durations).toHaveLength(1);expect(Number.isFinite(durations[0])).toBe(true);expect(durations[0]).toBeGreaterThanOrEqual(0);
});
