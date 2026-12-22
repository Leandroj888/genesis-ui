import { useEffect, useId, useLayoutEffect, useRef, useSyncExternalStore } from 'react';
import type { ComponentType, FormEvent } from 'react';
import { ComponentRegistry, createUiInstrumentation, ownValue } from '@genesis-local/core';
import type { ControlValue, FormSnapshot, FormStore, FormValues, MetadataField, Translator, UiInstrumentation } from '@genesis-local/core';
export interface FieldControlProps {
  readonly id: string;
  readonly label: string;
  readonly descriptionId: string;
  readonly field: MetadataField;
  readonly value: ControlValue | undefined;
  readonly required: boolean;
  readonly readOnly: boolean;
  readonly disabled: boolean;
  readonly invalid: boolean;
  readonly placeholder: string;
  readonly options: readonly { readonly value: string; readonly label: string }[];
  readonly onChange: (value: ControlValue) => void;
}
export type VisualRegistry = ComponentRegistry<ComponentType<FieldControlProps>>;
const unobserved = createUiInstrumentation();
interface FieldProps {
  field: MetadataField; store: FormStore; snapshot: FormSnapshot; registry: VisualRegistry;
  translate: Translator; readOnly: boolean; disabled: boolean;
}
function Field({field, store, snapshot, registry, translate, readOnly, disabled}: FieldProps) {
  const id = useId(); const descriptionId = useId();
  const Control = registry.resolve(field.component);
  const label=translate(field.label);
  const error = ownValue(snapshot.errors, field.name);
  const description = error === undefined
    ? translate(field.required ? {key:'ui.required',defaultValue:'Obrigatório'} : {key:'ui.optional',defaultValue:'Opcional'})
    : translate({key:error,defaultValue:'Informe um valor.'});
  return <div className="genesis-field">
    <label htmlFor={id}>{label}{field.required && <span aria-hidden="true"> *</span>}</label>
    <Control id={id} label={label} descriptionId={descriptionId} field={field} value={ownValue(snapshot.values,field.name)}
      required={field.required} readOnly={readOnly} disabled={disabled} invalid={error !== undefined}
      placeholder={translate({key:'ui.choose',defaultValue:'Selecione uma opção'})}
      options={field.options === undefined ? [] : field.options.map(option => ({value:option.value,label:translate(option.label)}))}
      onChange={value => { if (!readOnly && !disabled) store.set(field.name,value); }} />
    <p id={descriptionId} role={error === undefined ? undefined : 'alert'}>{description}</p>
  </div>;
}
export interface DynamicFormProps {
  readonly store: FormStore;
  readonly registry: VisualRegistry;
  readonly translate: Translator;
  readonly instanceLabel: string;
  readonly readOnly?: boolean;
  readonly disabled?: boolean;
  readonly instrumentation?: UiInstrumentation;
  readonly onValid?: (values: FormValues) => void;
}
export function DynamicForm({store,registry,translate,instanceLabel,readOnly=false,disabled=false,instrumentation=unobserved,onValid=()=>{}}:DynamicFormProps) {
  const snapshot=useSyncExternalStore(store.subscribe,store.getSnapshot,store.getSnapshot);
  const titleId=useId(); const form=useRef<HTMLFormElement>(null); const focusErrors=useRef(false);
  const finish=instrumentation.start('genesis.ui.render');
  useLayoutEffect(()=>{finish(true);});
  useEffect(()=>{
    if(focusErrors.current) {focusErrors.current=false;form.current?.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus();}
  },[snapshot.errors]);
  if(!store.metadata.fields.every(field=>registry.has(field.component))) return <p role="alert">{translate({key:'ui.unsupported',defaultValue:'Este formulário contém um componente indisponível.'})}</p>;
  function submit(event:FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if(readOnly || disabled) return;
    focusErrors.current=true;
    if(store.validate()) onValid(store.getSnapshot().values);
  }
  return <form ref={form} noValidate aria-labelledby={titleId} onSubmit={submit} className="genesis-form">
    <h2 id={titleId}>{instanceLabel}</h2><p>{translate(store.metadata.title)}</p>
    <div className="genesis-grid">{store.metadata.fields.map(field=><Field key={field.name} field={field} store={store} snapshot={snapshot} registry={registry} translate={translate} readOnly={readOnly} disabled={disabled}/>)}</div>
    {snapshot.validated && Object.keys(snapshot.errors).length===0 && <p role="status">{translate({key:'ui.valid',defaultValue:'Formulário válido. Nenhum dado foi enviado.'})}</p>}
    <button type="submit" disabled={disabled || readOnly}>{translate({key:'ui.validate',defaultValue:'Validar formulário'})}</button>
  </form>;
}
