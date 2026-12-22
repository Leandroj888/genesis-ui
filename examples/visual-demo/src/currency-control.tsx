import { NativeControl } from '@genesis-local/native';
import type { FieldControlProps } from '@genesis-local/react';
export function CurrencyControl(props: FieldControlProps) {
  return <div className="currency-control"><span aria-hidden="true">R$</span><NativeControl {...props} /></div>;
}
