# PoC Visual — etapa 4

Estado: a etapa 3 foi aprovada e o mantenedor autorizou exclusivamente a etapa 4. Esta implementação não autoriza etapa 5 ou publicação. APIs/versões são experimentais; ADRs 027–030 não constituem decisões definitivas. Histórico poc-1/poc-2 e falhas de compatibilidade anteriores foram preservados.

## Decisões delimitadas antes do incremento

OD-03/20: reavaliar React/Ant Design e suas declarações estritas; OD-05/10: registry genérico, contrato de controles e fluxo de uma coluna; OD-12: provider/dicionário/fallback; OD-13: store externo por instância; OD-14: uma restrição Jakarta com equivalência demonstrável; OD-16: acessibilidade nos dois adaptadores e registro separado de verificações humanas; OD-17: obtenção e commit de renderização instrumentados opcionalmente. Alternativas e evidências nos ADRs [027](../adr/ADR-027.md), [028](../adr/ADR-028.md), [029](../adr/ADR-029.md) e [030](../adr/ADR-030.md).

## Arquitetura implementada

```text
typescript/packages/
  core/src/
    component-registry.ts      registro genérico e substituição imutável
    form-store.ts              snapshots, valores, erros, dirty, validate/reset
    translation.ts             provider, dicionário por idioma e fallback
    ui-instrumentation.ts      porta opcional com relógio injetável
    metadata-client.ts         cliente HTTP, agora consumidor poc-3
    own-value.ts               leitura de membros próprios, sem herdar protótipos
  contract/src/        decoder AJV separado do núcleo
  react/src/
    dynamic-form.tsx           contrato do controle, labels, layout e foco
    use-metadata.ts            carregamento, cancelamento e descarte de respostas antigas
  native/src/          controles HTML padrão
  antd/src/            Input, Checkbox e Select reais do Ant Design
    accessible-listbox.ts      rotulagem semântica do popup pelo adaptador
java/
  core/                modelo neutro e inferência reutilizável; sem Jakarta
  jakarta-validation/  contributor opcional, usando Validator da aplicação
  contract/            descritor declarativo de validação no SchemaGenerator
examples/
  rest-demo/                  Starter real + provider Jakarta padrão
  visual-demo/                aplicação React executável, sem dados simulados no caminho feliz
contracts/poc-3/              schema, OpenAPI e corpus Java/TypeScript
```

Core frontend não importa React, Ant Design, AJV ou biblioteca de estado. O core Java permanece sem dependências de produção externas. TypeInference tornou-se reutilizável pelo módulo opcional, evitando duplicar convenções. O construtor anterior de PropertyMetadata foi preservado; o indicador neutro notEmpty não permite tipo diverso de TEXT ou nullable=true. Configurators preservam a restrição canônica.

A aplicação recebe metadados reais, cria dois stores e fornece os registries ao DynamicForm. A troca de registry e idioma preserva esses stores; um novo documento recria a instância correspondente. Cada campo recebe ID local React e associação explícita label/descrição. O layout automático é fluxo vertical de campos, com duas instâncias lado a lado em desktop e empilhadas no mobile. Não há DSL ou engine de layouts.

## Uso real das extensões

```tsx
const customProvider = (key: string, locale: string) =>
  key === 'customer.name.label' && locale === 'pt-BR' ? 'Nome completo' : undefined;
const base = createNativeRegistry();
const custom = base.replace('currency', CurrencyControl);
const state = createFormStore(metadata);
const translate = createTranslator('pt-BR', dictionaries, customProvider);

<DynamicForm
  store={state}
  registry={custom}
  translate={translate}
  instanceLabel="Cadastro principal"
/>
```

ComponentRegistry também aceita `register('custom-name', Control)` para novos componentes semânticos. Registro duplicado ou substituição de nome inexistente falha explicitamente; a estrutura anterior é preservada. Um componente desconhecido não é interpretado como tag/código: o formulário apresenta indisponibilidade.

CurrencyControl é código da aplicação consumidora, reutilizando NativeControl e decorando-o com R$. É registrado por replace em ambos os adaptadores. Nenhuma mudança no backend/schema é necessária para alternar biblioteca visual ou substituir a implementação desse componente. O valor monetário continua string exata, sem conversão para Number, arredondamento ou formatação numérica autoritativa.

O contrato de FieldControlProps transmite somente os atributos necessários: IDs, label, metadados do campo, valor, opções traduzidas, obrigatoriedade, readonly/disabled, invalid e callback. Um componente personalizado deve encaminhar atributos semânticos e garantir teclado/contraste. O renderer principal protege callbacks de escrita durante readonly/disabled; isso não substitui autorização do servidor.

## Estado e validação

createFormStore copia metadados e valores iniciais, congela snapshots e fornece getSnapshot/subscribe para useSyncExternalStore. set valida propriedade/tipo/opção canônica, distingue ausência/null e preserva valores de precisão arbitrária como strings. Mudanças limpam o erro apenas daquele campo; reset restaura o snapshot inicial. dirty reflete diferença em relação aos valores iniciais. validated identifica a última validação local e é reiniciado na edição.

A integração opcional Jakarta consulta descritores padrão do Validator, exclusivamente depois das exclusões. Somente @NotEmpty em String no grupo Default é inferido. @NotEmpty rejeita null/string vazia, mas aceita espaços, quebras e texto Unicode; isso é intencional e comprovado pelo corpus compartilhado. Não alegar @NotBlank, @Size, regex, grupos customizados ou constraints compostas portáveis. A API de negócio precisa executar Validator e suas demais regras, independentemente do navegador.

A demonstração não possui endpoint de dados ou CRUD. Validar formulário mostra erro associado/foca o primeiro inválido ou confirma a validade local; não envia valores. A equivalência autoritativa é exercitada com Hibernate Validator real em testes. Não se simulou uma API de gravação.

## Contrato e segurança

poc-3 amplia o envelope com `validation: {kind: 'not-empty'}` quando pertinente, required=true e nullable=false. O descriptor não contém classe Jakarta nem expressão. Os três caminhos HTTP v1 permanecem; os consumidores ativos reconhecem poc-3 explicitamente e rejeitam versões anteriores/desconhecidas. poc-1/poc-2 são históricos, sem alteração retroativa ou alias silencioso.

Campos, labels, traduções e opções são conteúdo não confiável, renderizado como texto React. Valores de enum ACTIVE/INACTIVE não mudam com Ativo/Inativo ou Active/Inactive. Não há interpretação de HTML, URLs de componentes, eval ou engine de expressões. Leitura de dicionários/estado não herda propriedades de Object.prototype. Excluídos, como password, continuam ausentes em toda saída do servidor; o frontend não registra recursos nem amplia permissão.

## Internacionalização

Precedência: provider explícito → entrada própria do dicionário do idioma → defaultValue do contrato. Valores vazios/brancos de provider/dicionário usam fallback. Provider e dicionários são da aplicação, sem carregamento remoto de código ou ICU. Trocar idioma altera labels, opções e mensagens, preservando estado canônico. A demonstração inclui pt-BR e en e atualiza lang do documento. O fallback padrão de mensagens do renderer é português brasileiro, personalizável pelas mesmas chaves.

## Observabilidade

createUiInstrumentation recebe callback e relógio opcionais. Operações fixas genesis.ui.metadata e genesis.ui.render transmitem somente milissegundos e sucesso, sem campos, IDs, usuários, traduções, exceções ou valores. A obtenção é medida do início à resolução/rejeição; renderização mede do render ao commit/layout effect. Respostas obsoletas são descartadas e requisições canceladas no cleanup. Falha do observer não muda o fluxo; sem infraestrutura o comportamento é normal.

A aplicação pode adaptar o callback a histograma/spans OpenTelemetry, convertendo ms para segundos. O núcleo não instala API/SDK/exportador JS nem transmite dados. Não se afirma propagação W3C ou tracing distribuído frontend completo; a ponte backend da etapa 3 continua funcionando.

## Execução local e autenticação

Com Java 21, Node 24 e npm compatíveis com a baseline:

```sh
npm run setup
npm --prefix typescript exec -- playwright install chromium
npm run quality
npm run prove:gates
read -rs -p 'Senha local da demonstração: ' GENESIS_DEMO_PASSWORD
export GENESIS_DEMO_PASSWORD
npm run demo
```

Abrir http://127.0.0.1:8080 e autenticar pelo prompt padrão do navegador com usuário demo e a senha fornecida. A senha não entra no bundle ou localStorage. O frontend compilado é servido pelo Boot em mesma origem, usando a cadeia Spring Security já existente, sem autenticação própria, proxy de identidade, CORS aberto ou CSRF desabilitado. A demonstração fica vinculada a 127.0.0.1. A pasta dist deve existir: `npm run build` gera-a; o JAR é produzido pelo Maven/quality.

Para verificações isoladas, após os builds, executar `npm test`, `npm run mutation` e `npm run e2e`. E2E inicia seu próprio servidor em 127.0.0.1:8091 com senha efêmera exclusiva de teste, sem reaproveitar um serviço existente. O caminho feliz usa o Starter real. Os casos negativos abortam a requisição no navegador ou alteram controladamente uma resposta real para comprovar tratamento de versão; não substituem a evidência de interoperabilidade.

Na tela, editar a primeira instância e observar a segunda inalterada; escolher HTML nativo/Ant Design e trocar idioma; acionar readonly/disabled; validar vazio e depois preencher nome; editar o componente R$ sem perder dígitos. Recarregar formulários obtém um novo documento e reinicia as instâncias. Indisponibilidade pode ser reproduzida bloqueando a rede no navegador; a resposta incompatível é exercitada pelo E2E e produz mensagem segura com nova tentativa disponível.

## Acessibilidade e limites

Labels/descrições/erros são associados a controles; required e readonly/disabled são semânticos; envio local foca o primeiro inválido. A seleção de enum do Ant Design usa estado aberto controlado, referências ARIA somente enquanto pertinentes e virtual=false para a lista curta. dropdownRender e o helper semântico rotulam o listbox usando seu role padrão, sem classes privadas ou patch em node_modules. A correção transitiva rc-select é experimental e tem testes próprios.

Automação de navegador não substitui revisão humana com tecnologias assistivas. Resultados axe, navegação/foco, estados e capturas constam em [VISUAL_RESULTS.md](../reports/VISUAL_RESULTS.md). O registro distingue inspeção visual pelo agente das avaliações humanas ainda pendentes; nenhuma certificação WCAG é declarada.

Permanecem: estabilização das versões/API, engines completos, validações adicionais, data sources remotos, grids/layouts declarativos, TABLE/DETAIL/FILTER, negócios/CRUD, tradução ICU, formatação e aritmética de valores, navegadores/sistemas adicionais, leitores de tela humanos, CI remota e orçamento de desempenho público. A etapa 5 e publicação dependem de autorização futura.
