import { useCallback, useEffect, useMemo, useState } from 'react';
import { createFormStore, createTranslator, createUiInstrumentation } from '@genesis-local/core';
import type { MetadataDocument, Translator, UiInstrumentation } from '@genesis-local/core';
import { DynamicForm, useMetadata } from '@genesis-local/react';
import type { MetadataLoader, VisualRegistry } from '@genesis-local/react';
import { createNativeRegistry } from '@genesis-local/native';
import { createAntdRegistry } from '@genesis-local/antd';
import { CurrencyControl } from './currency-control.js';
import { dictionaries } from './dictionaries.js';
const registries: Readonly<Record<string,VisualRegistry>>={native:createNativeRegistry().replace('currency',CurrencyControl),antd:createAntdRegistry().replace('currency',CurrencyControl)};
export function FormInstances({metadata,registry,translate,readOnly,disabled,instrumentation}:{metadata:MetadataDocument;registry:VisualRegistry;translate:Translator;readOnly:boolean;disabled:boolean;instrumentation:UiInstrumentation}) {
  const stores=useMemo(()=>[createFormStore(metadata),createFormStore(metadata)] as const,[metadata]);
  return <div className="forms-grid">{stores.map((store,index)=><DynamicForm key={index} store={store} registry={registry} translate={translate} instanceLabel={translate({key:index===0?'demo.primary':'demo.secondary',defaultValue:metadata.title.defaultValue})} readOnly={readOnly} disabled={disabled} instrumentation={instrumentation}/>)}</div>;
}
const unobserved=createUiInstrumentation();
export function App({load,instrumentation=unobserved}:{load:MetadataLoader;instrumentation?:UiInstrumentation}) {
  const [adapter,setAdapter]=useState('native');const [locale,setLocale]=useState('pt-BR');
  const [readOnly,setReadOnly]=useState(false);const [disabled,setDisabled]=useState(false);const [reload,setReload]=useState({});
  const translate=useMemo(()=>createTranslator(locale,dictionaries),[locale]);
  const text=(key:string)=>translate({key,defaultValue:key});
  const loader=useCallback((signal:AbortSignal)=>{return load(signal);},[load,reload]);
  const state=useMetadata(loader,instrumentation);
  useEffect(()=>{document.documentElement.lang=locale;},[locale]);
  return <><header className="site-header"><a href="/"><span className="brand-mark" aria-hidden="true">G</span>Genesis UI</a><span>{text('demo.lab')}</span></header>
    <main><section className="intro"><p className="eyebrow">GENESIS UI</p><h1>{text('demo.title')}</h1><p>{text('demo.subtitle')}</p></section>
    <section className="toolbar" aria-label={text('demo.adapter')}>
      <label>{text('demo.adapter')}<select value={adapter} onChange={event=>setAdapter(event.target.value)}><option value="native">{text('demo.native')}</option><option value="antd">Ant Design</option></select></label>
      <label>{text('demo.locale')}<select value={locale} onChange={event=>setLocale(event.target.value)}><option value="pt-BR">Português</option><option value="en">English</option></select></label>
      <label className="toggle"><input type="checkbox" checked={readOnly} onChange={event=>setReadOnly(event.target.checked)}/>{text('demo.readOnly')}</label>
      <label className="toggle"><input type="checkbox" checked={disabled} onChange={event=>setDisabled(event.target.checked)}/>{text('demo.disabled')}</label>
      <button type="button" onClick={()=>setReload({})}>{text('demo.retry')}</button>
    </section>
    {state.status==='loading' && <p role="status" className="message">{text('demo.loading')}</p>}
    {state.status==='error' && <p role="alert" className="message error">{text('error.'+state.code)}</p>}
    {state.status==='ready' && <><div className="connection"><span>{text('demo.connected')}</span><span>{text('demo.custom')}</span></div><FormInstances metadata={state.metadata} registry={registries[adapter]!} translate={translate} readOnly={readOnly} disabled={disabled} instrumentation={instrumentation}/></>}
    <footer>{text('demo.footer')}</footer></main></>;
}
