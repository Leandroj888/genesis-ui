import { test, expect } from '@playwright/test';
import AxeBuilder from '@axe-core/playwright';
import { writeFile } from 'node:fs/promises';
for(const adapter of ['native','antd'] as const) {
 test(adapter+' consumes real authorized metadata, supports keyboard, validation, translation and isolated state',async({page})=>{
  const errors:string[]=[];page.on('pageerror',error=>errors.push(error.message));
  const auditState=async(state:string)=>{const result=await new AxeBuilder({page}).withTags(['wcag2a','wcag2aa','wcag21a','wcag21aa','wcag22aa']).analyze();await writeFile('reports/axe-'+adapter+'-'+state+'.json',JSON.stringify(result,null,2));expect(result.violations).toEqual([]);};
  const response=page.waitForResponse(response=>response.url().endsWith('/api/ui/v1/resources/customer/views/form')&&response.status()===200);
  await page.goto('/');const actual=await (await response).json();expect(actual.schemaVersion).toBe('poc-3');expect(actual.fields.map((field:{name:string})=>field.name)).toEqual(['creditLimit','name','status']);expect(actual.fields[1].validation).toEqual({kind:'not-empty'});
  await expect(page.getByRole('form')).toHaveCount(2);await page.getByRole('combobox',{name:'Aparência',exact:true}).selectOption(adapter);
  const first=page.getByRole('form').nth(0);const second=page.getByRole('form').nth(1);
  await expect(first).toHaveAccessibleName('Cadastro principal');await expect(second).toHaveAccessibleName('Cadastro independente');await auditState('initial');
  const name=first.getByRole('textbox',{name:'Nome',exact:true});await expect(name).toHaveAttribute('aria-required','true');await name.focus();await page.keyboard.press('Tab');await expect(first.getByRole('combobox',{name:'Situação'})).toBeFocused();
  await first.getByRole('button',{name:'Validar formulário'}).click();await expect(first.getByRole('alert')).toHaveText('Informe um nome.');await expect(name).toBeFocused();await expect(name).toHaveAttribute('aria-invalid','true');await auditState('invalid');
  await name.fill('Ana Silva');await first.getByRole('textbox',{name:'Limite de crédito'}).fill('9007199254740993.12345');await expect(second.getByRole('textbox',{name:'Nome',exact:true})).toHaveValue('');
  if(adapter==='native') await first.getByRole('combobox',{name:'Situação'}).selectOption('ACTIVE');
  else {await first.getByRole('combobox',{name:'Situação'}).focus();await page.keyboard.press('ArrowDown');await page.keyboard.press('ArrowDown');await auditState('open');await page.keyboard.press('Enter');await expect(first.locator('.ant-select-selection-item')).toHaveText('Ativo');}
  await first.getByRole('button',{name:'Validar formulário'}).click();await expect(first.getByRole('status')).toContainText('Formulário válido');
  const contrast=await name.evaluate(element=>{
    const style=getComputedStyle(element);
    const luminance=(color:string)=>{const channels=color.match(/[\d.]+/g)!.slice(0,3).map(value=>Number(value)/255).map(value=>value<=0.04045?value/12.92:((value+0.055)/1.055)**2.4);return 0.2126*channels[0]!+0.7152*channels[1]!+0.0722*channels[2]!;};
    const ratio=(one:string,two:string)=>{const a=luminance(one),b=luminance(two);return (Math.max(a,b)+0.05)/(Math.min(a,b)+0.05);};
    return {foreground:style.color,background:style.backgroundColor,border:style.borderTopColor,textRatio:ratio(style.color,style.backgroundColor),borderRatio:ratio(style.borderTopColor,style.backgroundColor)};
  });
  await writeFile('reports/contrast-'+adapter+'.json',JSON.stringify(contrast,null,2));expect(contrast.textRatio).toBeGreaterThanOrEqual(4.5);expect(contrast.borderRatio).toBeGreaterThanOrEqual(3);
  await expect(page.getByRole('listbox')).toBeHidden();
  const audit=await new AxeBuilder({page}).withTags(['wcag2a','wcag2aa','wcag21a','wcag21aa','wcag22aa']).analyze();await writeFile('reports/axe-'+adapter+'.json',JSON.stringify(audit,null,2));expect(audit.violations).toEqual([]);
  await page.screenshot({path:'docs/screenshots/'+adapter+'.png',fullPage:true});
  await page.getByRole('combobox',{name:'Idioma'}).selectOption('en');await expect(page.locator('html')).toHaveAttribute('lang','en');await expect(page.getByRole('option',{name:'Native HTML',exact:true})).toHaveAttribute('value','native');await expect(page.getByRole('option',{name:'HTML nativo',exact:true})).toHaveCount(0);await expect(first.getByRole('textbox',{name:'Name',exact:true})).toHaveValue('Ana Silva');
  await page.getByRole('combobox',{name:'Appearance',exact:true}).selectOption(adapter==='native'?'antd':'native');await expect(first.getByRole('textbox',{name:'Credit limit'})).toHaveValue('9007199254740993.12345');
  if(adapter==='antd') await expect(first.getByRole('combobox',{name:'Status'})).toHaveValue('ACTIVE');else await expect(first.locator('.ant-select-selection-item')).toHaveText('Active');
  await page.getByRole('combobox',{name:'Appearance',exact:true}).selectOption(adapter);
  await page.getByLabel('Read only',{exact:true}).check();await expect(first.getByRole('textbox',{name:'Name',exact:true})).toHaveAttribute('readonly','');await page.getByLabel('Read only',{exact:true}).uncheck();
  await page.getByLabel('Disable fields',{exact:true}).check();await expect(first.getByRole('textbox',{name:'Name',exact:true})).toBeDisabled();await auditState('disabled-en');await page.getByLabel('Disable fields',{exact:true}).uncheck();
  await page.getByRole('combobox',{name:'Appearance',exact:true}).selectOption(adapter);await page.setViewportSize({width:390,height:844});await expect(first).toBeVisible();expect(await page.evaluate(()=>document.documentElement.scrollWidth<=window.innerWidth)).toBe(true);await auditState('mobile');await page.screenshot({path:'docs/screenshots/'+adapter+'-mobile.png',fullPage:true});
  expect(errors).toEqual([]);
 });
}
test('handles genuine failed requests and incompatible responses without exposing details',async({page})=>{
 await page.route('**/api/ui/v1/resources/customer/views/form',route=>route.abort('failed'));await page.goto('/');await expect(page.getByRole('alert')).toContainText('Verifique a conexão');await expect(page.getByRole('form')).toHaveCount(0);await page.unroute('**/api/ui/v1/resources/customer/views/form');
 await page.getByRole('button',{name:'Recarregar formulários'}).click();await expect(page.getByRole('form')).toHaveCount(2);
 await page.route('**/api/ui/v1/resources/customer/views/form',async route=>{const actual=await route.fetch();const document=await actual.json();document.schemaVersion='incompatible';await route.fulfill({response:actual,json:document});});
 await page.getByRole('button',{name:'Recarregar formulários'}).click();await expect(page.getByRole('alert')).toHaveText('A versão deste formulário é incompatível com esta aplicação.');await expect(page.getByRole('form')).toHaveCount(0);
});
test('renders hostile metadata translations as text without running schema code',async({page})=>{
 const hostile='<img src=x onerror="window.compromised=true">';
 await page.route('**/api/ui/v1/resources/customer/views/form',async route=>{const actual=await route.fetch();const document=await actual.json();document.fields[1].label={key:'untrusted',defaultValue:hostile};await route.fulfill({response:actual,json:document});});
 await page.goto('/');await expect(page.getByRole('textbox',{name:hostile,exact:true})).toHaveCount(2);await expect(page.locator('img')).toHaveCount(0);expect(await page.evaluate(()=>Object.hasOwn(window,'compromised'))).toBe(false);
});
