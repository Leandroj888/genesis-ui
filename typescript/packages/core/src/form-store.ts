import type { MetadataDocument } from './metadata-client.js';
import { ownValue } from './own-value.js';
export type ControlValue = string | boolean | null;
export type FormValues = Readonly<Record<string, ControlValue>>;
export interface FormSnapshot {
  readonly values: FormValues;
  readonly errors: Readonly<Record<string, 'validation.notEmpty'>>;
  readonly dirty: boolean;
  readonly validated: boolean;
}
function immutable<T>(value: T): T {
  if (value !== null && typeof value === 'object') {
    Object.values(value).forEach(immutable);
    Object.freeze(value);
  }
  return value;
}
export function createFormStore(document: MetadataDocument, initialValues: FormValues = {}) {
  const metadata = immutable(structuredClone(document));
  const initial = immutable({ ...initialValues });
  const listeners = new Set<() => void>();
  let snapshot: FormSnapshot = immutable({ values: initial, errors: {}, dirty: false, validated: false });
  function assignment(name: string, value: ControlValue): void {
    const field = metadata.fields.find(candidate => candidate.name === name);
    if (field === undefined) throw new Error('Propriedade não registrada.');
    if (value !== null && typeof value !== (field.type === 'boolean' ? 'boolean' : 'string')) throw new Error('Tipo de valor inválido.');
    if (field.type === 'enum' && value !== null && !field.options?.some(option => option.value === value)) throw new Error('Opção canônica inválida.');
  }
  for (const [name, value] of Object.entries(initial)) assignment(name, value);
  function publish(next: FormSnapshot): void {
    snapshot = immutable(next);
    listeners.forEach(listener => listener());
  }
  return {
    metadata,
    getSnapshot: (): FormSnapshot => snapshot,
    subscribe(listener: () => void): () => void { listeners.add(listener); return () => { listeners.delete(listener); }; },
    set(name: string, value: ControlValue): void {
      assignment(name, value);
      if (ownValue(snapshot.values, name) === value) return;
      const values = { ...snapshot.values, [name]: value };
      const errors = { ...snapshot.errors }; delete errors[name];
      const dirty = metadata.fields.some(field => ownValue(values, field.name) !== ownValue(initial, field.name));
      publish({ values, errors, dirty, validated: false });
    },
    validate(): boolean {
      const errors: Record<string, 'validation.notEmpty'> = {};
      for (const field of metadata.fields) {
        const value = ownValue(snapshot.values, field.name);
        if (field.validation?.kind === 'not-empty' && (value === undefined || value === null || value === '')) errors[field.name] = 'validation.notEmpty';
      }
      publish({ ...snapshot, errors, validated: true });
      return Object.keys(errors).length === 0;
    },
    reset(): void { publish({ values: initial, errors: {}, dirty: false, validated: false }); },
  };
}
export type FormStore = ReturnType<typeof createFormStore>;
