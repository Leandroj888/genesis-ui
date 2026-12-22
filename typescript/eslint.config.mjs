import tseslint from 'typescript-eslint';

export default tseslint.config(
  { ignores: ['**/dist/**', '**/target/**', '**/coverage/**', 'reports/**', 'typescript/reports/**', '**/.stryker-tmp/**', '**/node_modules/**'] },
  tseslint.configs.recommended,
  { files: ['**/*.ts', '**/*.tsx'], rules: { 'no-eval': 'error', 'no-new-func': 'error' } },
);
