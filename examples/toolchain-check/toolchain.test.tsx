import { Input } from 'antd';
import { renderToStaticMarkup } from 'react-dom/server';
import { expect, it } from 'vitest';

it('renders an Ant Design control with its accessible label', () => {
  const markup = renderToStaticMarkup(<label>Name<Input name="name" /></label>);
  expect(markup).toContain('Name');
  expect(markup).toContain('name="name"');
  expect(markup).toContain('<input');
});

it('renders a native control with the same basic semantics', () => {
  const markup = renderToStaticMarkup(<label>Name<input name="name" /></label>);
  expect(markup).toBe('<label>Name<input name="name"/></label>');
});
