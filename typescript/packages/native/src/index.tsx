import type { ComponentType } from 'react';
import { ComponentRegistry } from '@genesis-local/core';
import type { FieldControlProps } from '@genesis-local/react';
export function NativeControl({id,descriptionId,field,value,required,readOnly,disabled,invalid,placeholder,options,onChange}:FieldControlProps) {
  const common={id,name:field.name,'aria-describedby':descriptionId,'aria-invalid':invalid,'aria-required':required,'aria-readonly':readOnly};
  const textValue=typeof value==='string'?value:'';
  if(field.type==='enum') return <select {...common} disabled={disabled || readOnly} value={textValue} onChange={event=>onChange(event.target.value===''?null:event.target.value)}>
    <option value="">{placeholder}</option>{options.map(option=><option key={option.value} value={option.value}>{option.label}</option>)}
  </select>;
  if(field.type==='boolean') return <input {...common} type="checkbox" disabled={disabled || readOnly} checked={value===true} onChange={event=>onChange(event.target.checked)} />;
  const type=field.type==='date'?'date':field.type==='time'?'time':'text';
  return <input {...common} type={type} inputMode={field.type==='decimal'?'decimal':field.type==='integer'?'numeric':'text'}
    disabled={disabled} readOnly={readOnly} value={textValue} onChange={event=>onChange(event.target.value)} />;
}
export function createNativeRegistry():ComponentRegistry<ComponentType<FieldControlProps>> {
  return new ComponentRegistry<ComponentType<FieldControlProps>>(['text','integer','decimal','date','time','datetime','boolean','select','currency'].map(name=>[name,NativeControl]));
}
