import { useState } from 'react';
import type { ComponentType } from 'react';
import Checkbox from 'antd/es/checkbox/index.js';
import Input from 'antd/es/input/index.js';
import Select from 'antd/es/select/index.js';
import { ComponentRegistry } from '@genesis-local/core';
import { labelListbox } from './accessible-listbox.js';
import type { FieldControlProps } from '@genesis-local/react';
function SelectionControl({id,label,descriptionId,value,readOnly,disabled,invalid,required,placeholder,options,onChange}:FieldControlProps) {
  const [open,setOpen]=useState(false);
  return <Select id={id} aria-describedby={descriptionId} aria-invalid={invalid} aria-required={required}
    {...(open ? {} : {'aria-owns':undefined,'aria-controls':undefined,'aria-activedescendant':undefined})}
    dropdownRender={menu=><div ref={node=>labelListbox(node,label)}>{menu}</div>}
    virtual={false} open={open} onDropdownVisibleChange={setOpen}
    disabled={disabled || readOnly} value={typeof value==='string'?value:null} placeholder={placeholder}
    options={[{value:'',label:placeholder},...options]} onChange={(selected:string)=>onChange(selected===''?null:selected)} />;
}
export function AntdControl(props:FieldControlProps) {
  const {id,descriptionId,field,value,required,readOnly,disabled,invalid,onChange}=props;
  const common={id,'aria-describedby':descriptionId,'aria-invalid':invalid,'aria-required':required,'aria-readonly':readOnly};
  if(field.type==='enum') return <SelectionControl {...props}/>;
  if(field.type==='boolean') return <Checkbox {...common} name={field.name} disabled={disabled || readOnly} checked={value===true} onChange={event=>onChange(event.target.checked)} />;
  const type=field.type==='date'?'date':field.type==='time'?'time':'text';
  return <Input {...common} name={field.name} type={type} inputMode={field.type==='decimal'?'decimal':field.type==='integer'?'numeric':'text'}
    disabled={disabled} readOnly={readOnly} value={typeof value==='string'?value:''} onChange={event=>onChange(event.target.value)} />;
}
export function createAntdRegistry():ComponentRegistry<ComponentType<FieldControlProps>> {
  return new ComponentRegistry<ComponentType<FieldControlProps>>(['text','integer','decimal','date','time','datetime','boolean','select','currency'].map(name=>[name,AntdControl]));
}
