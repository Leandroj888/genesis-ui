export function labelListbox(container: HTMLElement | null, label: string): void {
  container?.querySelector('[role="listbox"]')?.setAttribute('aria-label',label);
}
