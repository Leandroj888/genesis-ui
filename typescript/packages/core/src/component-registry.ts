export class ComponentRegistry<T> {
  private readonly entries: ReadonlyMap<string, T>;
  constructor(entries: readonly (readonly [string, T])[] = []) {
    const values = new Map<string, T>();
    for (const [name, value] of entries) {
      if (!/^[a-z][a-z0-9-]*$/.test(name) || values.has(name)) throw new Error('Registro de componente inválido.');
      values.set(name, value);
    }
    this.entries = values;
  }
  has(name: string): boolean { return this.entries.has(name); }
  resolve(name: string): T {
    if (!this.entries.has(name)) throw new Error('Componente não registrado.');
    return this.entries.get(name)!;
  }
  register(name: string, component: T): ComponentRegistry<T> {
    return new ComponentRegistry([...this.entries, [name, component]]);
  }
  replace(name: string, component: T): ComponentRegistry<T> {
    if (!this.entries.has(name)) throw new Error('Componente não registrado.');
    return new ComponentRegistry([...this.entries].map(entry => entry[0] === name ? [name, component] : entry));
  }
}
