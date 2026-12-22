import { fileURLToPath } from 'node:url';
import { defineConfig } from 'vitest/config';

export default defineConfig({
  root: fileURLToPath(new URL('../', import.meta.url)),
  resolve: { alias: { '@genesis-local/core': fileURLToPath(new URL('./packages/core/src/index.ts', import.meta.url)), '@genesis-local/contract': fileURLToPath(new URL('./packages/contract/src/metadata-decoder.ts', import.meta.url)), '@genesis-local/react': fileURLToPath(new URL('./packages/react/src/index.ts', import.meta.url)), '@genesis-local/native': fileURLToPath(new URL('./packages/native/src/index.tsx', import.meta.url)), '@genesis-local/antd': fileURLToPath(new URL('./packages/antd/src/index.tsx', import.meta.url)) } },
  test: {
    include: ['typescript/packages/**/*.test.{ts,tsx}', 'tools/**/*.test.ts', 'examples/**/*.test.tsx'],
    setupFiles: ['typescript/tests/setup-dom.ts'],
    coverage: {
      provider: 'istanbul',
      reportsDirectory: 'typescript/coverage',
      include: ['typescript/packages/*/src/**/*.ts', 'typescript/packages/*/src/**/*.tsx', 'examples/visual-demo/src/**/*.{ts,tsx}'],
      reporter: ['text', 'json-summary', 'html', 'lcov'],
      thresholds: { perFile: true, lines: 100, branches: 100, functions: 100, statements: 100 },
    },
  },
});
