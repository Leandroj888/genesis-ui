// @vitest-environment jsdom
import { readFileSync } from 'node:fs';
import { act, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { expect, it } from 'vitest';
import { MetadataClientError, createUiInstrumentation } from '@genesis-local/core';
import type { MetadataDocument, ClientErrorCode } from '@genesis-local/core';
import { App } from '../src/app.js';
const metadata=():MetadataDocument=>JSON.parse(readFileSync('contracts/poc-3/fixtures/customer.json','utf8')) as MetadataDocument;
it('uses actual adapter registries, custom currency and isolated forms while switching language and controls',async()=>{
 const events:unknown[][]=[];const telemetry=createUiInstrumentation((...event)=>events.push(event),()=>0);let calls=0;
 const load=async()=>{calls++;return metadata();};render(<App load={load} instrumentation={telemetry}/>);
 expect(screen.getByRole('status').textContent).toBe('Carregando formulários…');
 await waitFor(()=>expect(screen.getAllByRole('form')).toHaveLength(2));expect(calls).toBe(1);expect(screen.getByRole('region',{name:'Aparência'}).className).toBe('toolbar');expect(screen.getByText('Conectado ao servidor')).toBeTruthy();
 const first=within(screen.getByRole('form',{name:'Cadastro principal'}));const second=within(screen.getByRole('form',{name:'Cadastro independente'}));
 fireEvent.change(first.getByRole('textbox',{name:'Nome'}),{target:{value:'Ana'}});fireEvent.change(first.getByRole('textbox',{name:'Limite de crédito'}),{target:{value:'9007199254740993.12345'}});
 expect(second.getByRole('textbox',{name:'Nome'})).toHaveProperty('value','');expect(document.querySelectorAll('.currency-control>span')[0]?.textContent).toBe('R$');
 fireEvent.change(screen.getByRole('combobox',{name:'Aparência'}),{target:{value:'antd'}});expect(first.getByRole('textbox',{name:'Nome'})).toHaveProperty('value','Ana');expect(document.querySelector('.ant-input')).not.toBeNull();
 fireEvent.change(screen.getByLabelText('Idioma'),{target:{value:'en'}});expect(document.documentElement.lang).toBe('en');expect(screen.getByRole('heading',{level:1}).textContent).toBe('Customer registration');
 expect(screen.getByRole('option',{name:'Native HTML',exact:true})).toHaveProperty('value','native');expect(screen.getByText('Visual lab')).toBeTruthy();
 const primary=within(screen.getByRole('form',{name:'Primary registration'}));expect(primary.getByRole('textbox',{name:'Credit limit'})).toHaveProperty('value','9007199254740993.12345');
 fireEvent.click(screen.getByLabelText('Read only'));expect(primary.getByRole('textbox',{name:'Name'})).toHaveProperty('readOnly',true);fireEvent.click(screen.getByLabelText('Read only'));expect(primary.getByRole('textbox',{name:'Name'})).toHaveProperty('readOnly',false);
 fireEvent.click(screen.getByLabelText('Disable fields'));expect(primary.getByRole('textbox',{name:'Name'})).toHaveProperty('disabled',true);fireEvent.click(screen.getByLabelText('Disable fields'));expect(primary.getByRole('textbox',{name:'Name'})).toHaveProperty('disabled',false);
 fireEvent.change(screen.getByRole('combobox',{name:'Appearance'}),{target:{value:'native'}});expect(primary.getByRole('textbox',{name:'Name'})).toHaveProperty('value','Ana');
 fireEvent.click(screen.getByText('Reload forms'));await waitFor(()=>expect(calls).toBe(2));await waitFor(()=>expect(screen.getAllByRole('form')).toHaveLength(2));
 fireEvent.change(screen.getByRole('combobox',{name:'Language'}),{target:{value:'pt-BR'}});expect(screen.getByRole('option',{name:'HTML nativo',exact:true})).toHaveProperty('value','native');expect(screen.getByText('Laboratório visual')).toBeTruthy();expect(screen.getByRole('form',{name:'Cadastro principal'}).querySelector('input[name=name]')).toHaveProperty('value','');
 expect(events.some(event=>event[0]==='genesis.ui.metadata')).toBe(true);expect(events.some(event=>event[0]==='genesis.ui.render')).toBe(true);
});
it('provides localized safe failures and an explicit retry path',async()=>{
 const codes:ClientErrorCode[]=['network','incompatible-version','invalid-contract','not-authorized','not-found','http-error','aborted','invalid-request'];
 for(const code of codes) {
  let failed=true;const load=async()=>{if(failed)throw new MetadataClientError(code);return metadata();};const view=render(<App load={load}/>);
  await waitFor(()=>expect(screen.getByRole('alert')).toBeTruthy());expect(screen.getByRole('alert').textContent).not.toContain('Metadata request failed');expect(screen.queryByRole('form')).toBeNull();
  failed=false;fireEvent.click(screen.getByText('Recarregar formulários'));await waitFor(()=>expect(screen.getAllByRole('form')).toHaveLength(2));view.unmount();
 }
});
it('keeps pending requests cancelable on unmount',async()=>{
 let signal!:AbortSignal;let resolve!:(metadata:MetadataDocument)=>void;
 const load=(input:AbortSignal)=>{signal=input;return new Promise<MetadataDocument>(done=>{resolve=done;});};const view=render(<App load={load}/>);view.unmount();expect(signal.aborted).toBe(true);await act(async()=>resolve(metadata()));
});

it('refreshes the instance stores for a new metadata document and keeps their declared reading order',async()=>{
 const {FormInstances}=await import('../src/app.js');const {createNativeRegistry}=await import('@genesis-local/native');const {createTranslator}=await import('@genesis-local/core');
 const translate=createTranslator('pt-BR',{'pt-BR':{'demo.primary':'Primary','demo.secondary':'Secondary'}});const instrumentation=createUiInstrumentation();
 const view=(document:MetadataDocument)=><FormInstances metadata={document} registry={createNativeRegistry()} translate={translate} readOnly={false} disabled={false} instrumentation={instrumentation}/>;
 const rendered=render(view(metadata()));expect(screen.getAllByRole('form').map(form=>form.querySelector('h2')?.textContent)).toEqual(['Primary','Secondary']);
 fireEvent.change(within(screen.getAllByRole('form')[0]!).getByRole('textbox',{name:'name'}),{target:{value:'Old'}});
 rendered.rerender(view({...metadata(),resource:'new',fields:[]}));expect(screen.queryByRole('textbox')).toBeNull();
});
it('renders both language catalogs, validation feedback and repeated retry transitions completely',async()=>{
 const expected={
  'pt-BR':{title:'Cadastro de clientes',subtitle:'Preencha e compare duas instâncias independentes do mesmo formulário.',details:'Dados do cliente',name:'Nome',credit:'Limite de crédito',status:'Situação',required:'Obrigatório',optional:'Opcional',choose:'Selecione uma opção',active:'Ativo',inactive:'Inativo',submit:'Validar formulário',notEmpty:'Informe um nome.',valid:'Formulário válido. Nenhum dado foi enviado.',locale:'Idioma',readOnly:'Somente leitura',disabled:'Desabilitar campos',secondary:'Cadastro independente',loading:'Carregando formulários…',connected:'Conectado ao servidor',custom:'Componente de moeda personalizado',footer:'Demonstração local: a validação não salva nem envia dados.',retry:'Recarregar formulários'},
  en:{title:'Customer registration',subtitle:'Complete and compare two independent instances of the same form.',details:'Customer details',name:'Name',credit:'Credit limit',status:'Status',required:'Required',optional:'Optional',choose:'Choose an option',active:'Active',inactive:'Inactive',submit:'Validate form',notEmpty:'Enter a name.',valid:'Valid form. No data was sent.',locale:'Language',readOnly:'Read only',disabled:'Disable fields',secondary:'Independent registration',loading:'Loading forms…',connected:'Connected to the server',custom:'Custom currency component',footer:'Local demonstration: validation does not save or send data.',retry:'Reload forms'}
 };
 for(const locale of ['pt-BR','en'] as const) {
  let complete!:(value:MetadataDocument)=>void;let calls=0;const load=()=>{calls++;return new Promise<MetadataDocument>(resolve=>{complete=resolve;});};const view=render(<App load={load}/>);
  if(locale==='en')fireEvent.change(screen.getByRole('combobox',{name:'Idioma'}),{target:{value:locale}});
  expect(screen.getByRole('option',{name:locale==='en'?'Native HTML':'HTML nativo',exact:true})).toHaveProperty('value','native');expect(screen.getByText(locale==='en'?'Visual lab':'Laboratório visual')).toBeTruthy();
  const text=expected[locale];expect(screen.getByRole('status').textContent).toBe(text.loading);expect(screen.queryByRole('alert')).toBeNull();
  await act(async()=>complete(metadata()));const first=within(screen.getAllByRole('form')[0]!);
  expect(screen.queryByRole('status')).toBeNull();expect(screen.queryByRole('alert')).toBeNull();
  for(const content of [text.title,text.subtitle,text.connected,text.custom,text.footer])expect(screen.getByText(content)).toBeTruthy();
  expect(screen.getAllByText(text.details)).toHaveLength(2);expect(screen.getAllByText(text.required)).toHaveLength(2);expect(screen.getAllByText(text.optional)).toHaveLength(4);
  expect(screen.getByRole('combobox',{name:text.locale})).toBeTruthy();expect(screen.getByLabelText(text.readOnly)).toBeTruthy();expect(screen.getByLabelText(text.disabled)).toBeTruthy();expect(screen.getByRole('form',{name:text.secondary})).toBeTruthy();
  for(const content of [text.choose,text.active,text.inactive])expect(first.getByRole('option',{name:content})).toBeTruthy();
  expect(first.getByRole('combobox',{name:text.status})).toBeTruthy();expect(first.getByRole('textbox',{name:text.credit})).toBeTruthy();
  fireEvent.click(first.getByRole('button',{name:text.submit}));expect(first.getByRole('alert').textContent).toBe(text.notEmpty);fireEvent.change(first.getByRole('textbox',{name:text.name}),{target:{value:'Ana'}});fireEvent.click(first.getByRole('button',{name:text.submit}));expect(first.getByRole('status').textContent).toBe(text.valid);
  for(let i=0;i<2;i++){fireEvent.click(screen.getByText(text.retry));expect(screen.getByRole('status').textContent).toBe(text.loading);await act(async()=>complete(metadata()));expect(screen.getAllByRole('form')).toHaveLength(2);}
  expect(calls).toBe(3);view.unmount();
 }
});
it('shows the expected error explanations in Portuguese and English',async()=>{
 const messages:{code:ClientErrorCode;pt:string;en:string}[]=[
  {code:'network',pt:'Não foi possível obter o formulário. Verifique a conexão e tente novamente.',en:'Unable to load the form. Check your connection and try again.'},
  {code:'incompatible-version',pt:'A versão deste formulário é incompatível com esta aplicação.',en:'This form version is incompatible with this application.'},
  {code:'invalid-contract',pt:'O servidor retornou um formulário inválido.',en:'The server returned an invalid form.'},
  {code:'not-authorized',pt:'Você não tem acesso a este formulário.',en:'You do not have access to this form.'},
  {code:'not-found',pt:'Este formulário não está disponível.',en:'This form is unavailable.'},
  {code:'http-error',pt:'O serviço de formulários está temporariamente indisponível.',en:'The form service is temporarily unavailable.'},
  {code:'aborted',pt:'O carregamento foi cancelado.',en:'Loading was cancelled.'},
  {code:'invalid-request',pt:'Não foi possível solicitar este formulário.',en:'Unable to request this form.'}
 ];
 for(const message of messages)for(const locale of ['pt-BR','en']) {
  const load=async()=>{throw new MetadataClientError(message.code);};const view=render(<App load={load}/>);
  if(locale==='en')fireEvent.change(screen.getByRole('combobox',{name:'Idioma'}),{target:{value:'en'}});
  await waitFor(()=>expect(screen.getByRole('alert').textContent).toBe(locale==='en'?message.en:message.pt));view.unmount();
 }
});

it('prefers explicit Portuguese UI catalog entries over an English fallback from a consuming application',async()=>{
 const {createTranslator}=await import('@genesis-local/core');const {dictionaries}=await import('../src/dictionaries.js');
 const translate=createTranslator('pt-BR',dictionaries);
 for(const [key,defaultValue,expected] of [['ui.required','Required','Obrigatório'],['ui.optional','Optional','Opcional'],['ui.choose','Choose','Selecione uma opção'],['ui.validate','Validate','Validar formulário'],['ui.valid','Valid','Formulário válido. Nenhum dado foi enviado.']]) expect(translate({key:key!,defaultValue:defaultValue!})).toBe(expected);
});
