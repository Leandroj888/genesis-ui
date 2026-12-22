export type UiOperation = 'genesis.ui.metadata' | 'genesis.ui.render';
export type UiObserver = (operation: UiOperation, durationMilliseconds: number, successful: boolean) => void;
export function createUiInstrumentation(observer: UiObserver = () => {}, now: () => number = () => performance.now()) {
  return {
    start(operation: UiOperation): (successful: boolean) => void {
      const started = now();
      let finished = false;
      return successful => {
        if (finished) return;
        finished = true;
        try { observer(operation, Math.max(0, now() - started), successful); }
        catch { /* Falhas da instrumentação não alteram o comportamento funcional. */ }
      };
    },
  };
}
export type UiInstrumentation = ReturnType<typeof createUiInstrumentation>;
