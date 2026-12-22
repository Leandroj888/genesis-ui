# Acessibilidade

**Decisão aceita:** Accessibility by Design na primeira versão; WCAG 2.2 nível AA como objetivo de conformidade, sem alegar certificação antecipada.

- Labels e IDs estáveis associados a controles; nome acessível e descrição traduzível.
- Semântica HTML nativa quando possível; ARIA quando necessária e correta.
- Operação por teclado, foco visível e gerenciamento previsível após abertura, erros e alterações de layout.
- Identificação de obrigatoriedade e mensagens associadas aos campos; erros não expressos só por cor.
- Mudanças dinâmicas relevantes anunciadas com moderação a tecnologias assistivas; evitar anúncio a cada tecla.
- Contraste, zoom/reflow, alvos de interação, redução de movimento e layout responsivo.
- Componentes padrão e adaptadores devem aplicar metadados semânticos; componentes customizados precisam cumprir o mesmo contrato.

## Verificação

Testar por nome acessível, navegação por teclado, foco, mensagens, leitura de estados e comportamento após ocultar/reexibir campos. Validar cada adaptador suportado. Ferramentas candidatas: axe-core, Testing Library, Playwright, Storybook. Complementar automação com revisão manual e tecnologias assistivas; resultados automáticos não garantem conformidade integral.

Referência: https://www.w3.org/TR/WCAG22/ . A matriz de critérios aplicáveis a cada tipo de view e componente será formalizada com os contratos.

## Verificação da PoC Visual

DynamicForm associa label, ID e descrição/erro, anuncia erros sem depender de cor e move foco somente após envio local. Native e Ant Design têm E2E em Chromium com axe 4.14.1, estados inicial/inválido/válido, popup aberto, desabilitado e viewport mobile. Achados reais de ARIA e contraste bloquearam o gate e foram corrigidos sem dispensar regras. Resultados, capturas e separação entre automação, inspeção visual do agente e avaliações humanas pendentes constam em [VISUAL_RESULTS.md](../reports/VISUAL_RESULTS.md). A automação não certifica WCAG nem substitui leitores de tela humanos.
