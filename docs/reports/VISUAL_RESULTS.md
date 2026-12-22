# Resultados locais — etapa 4: PoC Visual

> Registro histórico: os caminhos físicos e comandos abaixo correspondem à etapa original. A organização vigente e o mapeamento estão no [relatório da etapa 4.1](MONOREPO_RESTRUCTURE_RESULTS.md).

Execução em 21/12/2026. Escopo autorizado: somente etapa 4, após aprovação de Contrato e REST. A implementação continua experimental; nenhuma publicação ou avanço para etapa 5 foi realizado. Arquitetura, módulos, exemplos e execução em [VISUAL_POC.md](../guides/VISUAL_POC.md).

## Entrega e decisões

ComponentRegistry genérico, controles padrão/customizados/substituíveis; DynamicForm e integração React; HTML nativo e Ant Design; layout vertical responsivo; store isolado por instância; tradução de labels/enums/mensagens com provider/dicionário/fallback; componente CurrencyControl da aplicação consumidora; NotEmpty em String/Default com equivalência Jakarta/TypeScript; loading/erro/required/readonly/disabled; observações opcionais de obtenção e commit.

O cliente recebe metadados reais do Starter. A troca visual e de idioma mantém valores e enums canônicos, sem alteração de backend/schema. Duas instâncias são independentes. Não há endpoint de dados, CRUD, engine completo ou view além de FORM. Exclusões e autorização continuam no servidor; nenhuma credencial é incluída no bundle.

ADRs criados: [027](../adr/ADR-027.md), [028](../adr/ADR-028.md), [029](../adr/ADR-029.md), [030](../adr/ADR-030.md). São propostas definitivas e experimentos autorizados, não decisões tecnológicas permanentes. README, requisitos, arquitetura, catálogo de módulos/contratos, roadmap, observabilidade, acessibilidade, testes e OPEN_DECISIONS foram atualizados preservando histórico.

## Matriz efetivamente executada

| Item | Versão/resultado |
|---|---|
| Ambiente | Linux x86_64, kernel 7.3.8-200.fc44; Java Temurin 21+35; Maven 3.9.16/Wrapper 3.3.4; Node 24.19.0; npm 11.17.0 |
| React / React DOM e tipos | 18.3.1; tipos 18.3.33/18.3.7 |
| Ant Design | 4.24.16, experimental |
| Overrides visuais | rc-tree 5.13.1 anterior; rc-select 14.16.8 corretivo |
| TypeScript / Vite | 5.9.3 / 8.4.5 |
| Testing Library React/DOM/user-event; jsdom | 16.3.3 / 10.4.2 / 14.6.15; 31.3.0 |
| Playwright / axe | 1.66.1 / 4.14.1 |
| Navegador real | Chromium 161.0.8219.4, revisão Playwright 1260 |
| Jakarta API / Hibernate Validator | 3.1.1 / 9.1.6.Final |
| Spring Boot / Tomcat | 4.2.0 / 11.0.29 após correção de segurança |
| Contrato ativo | poc-3, JSON Schema 2020-12; poc-1/poc-2 preservados |

React 19.3.1 e Ant Design 6.7.4 foram reavaliados em matriz isolada, com tipos React atuais: TS2430 em @rc-component/image continuou ocorrendo. A atualização dos tipos resolveu FragmentInstance, mas não esse erro. Não usar skipLibCheck, force, legacy-peer-deps ou patch de dependências. A matriz anterior foi mantida somente após compilar os controles usados e testar DOM/navegador. Os imports ESM específicos evitam declarações não utilizadas do barrel; todos os flags estritos, inclusive exactOptionalPropertyTypes, permanecem. OD-20 continua aberta.

Licenças observadas nos package.json efetivamente resolvidos: React/React DOM, Ant Design, rc-select, Testing Library, jsdom e Vite: MIT; Playwright: Apache-2.0; integração axe: MPL-2.0. A licença Apache-2.0 do projeto não foi atribuída a essas dependências. Não houve publicação ou parecer de compatibilidade jurídica de distribuição.

## Builds, testes e métricas

`npm run quality` terminou com saída **0**, percorrendo Maven clean verify, auditoria Java, lint, arquitetura, builds TypeScript/Vite, testes/cobertura, Stryker, auditoria/integridade npm, verificação estrita de relatórios e Playwright. Após o ajuste final de bordas/contraste CSS e a ampliação das medições E2E, `npm run build` e `npm run e2e` foram repetidos com saída 0; os fontes Java/TypeScript de produto permaneceram iguais aos da mutação aprovada.

| Módulo Java | Testes | Linhas | Branches | Métodos | PIT KILLED |
|---|---:|---:|---:|---:|---:|
| genesis-core | 83 | 226/226 | 82/82 | 51/51 | 67/67 |
| genesis-contract | 4 | 42/42 | 13/13 | 10/10 | 9/9 |
| genesis-jakarta-validation | 3 | 15/15 | 10/10 | 3/3 | 7/7 |
| genesis-json | 7 | 48/48 | 15/15 | 10/10 | 10/10 |
| genesis-spring-boot-autoconfigure | 10 | 111/111 | 26/26 | 37/37 | 43/43 |
| genesis-spring-boot-starter | 1 | N/A | N/A | N/A | N/A |
| rest-demo | 1 | 24/24 | 2/2 | 15/15 | 12/12 |
| Total aplicável | 109 | 466/466 | 148/148 | 126/126 | 148/148 |

Starter continua composição sem classes de produção; seu teste e o consumidor real verificam o artefato. JaCoCo permanece 100% por classe, não apenas no agregado. Não foram introduzidas exclusões customizadas; o tratamento nativo de código gerado pelo compilador permanece o mesmo das etapas anteriores.

Frontend: **75 testes aprovados**, mais **2 verificações de relatórios**. Cobertura por arquivo executável, incluindo todo visual-demo e seu bootstrap: **252/252 statements, 186/186 branches, 89/89 funções, 180/180 linhas**, todos 100%. A ferramenta registra 17 arquivos executáveis integralmente cobertos; reexports/tipos não acrescentam métricas inexistentes.

Stryker: **735/735 Killed**, incluindo **129 mutantes estáticos**, sem timeout, sobrevivente, ausência de cobertura ou erro. Distribuição: core 278; contrato 54; React 113; HTML nativo 68; Ant Design 85; aplicação demonstrativa 137. Nenhuma equivalência foi dispensada. As execuções intermediárias bloquearam mutantes reais e um erro de runner; foram corrigidos testes de foco/contratos/estado e callbacks redundantes, sem aceitar o erro como eliminação ou desativar mutantes estáticos.

Arquitetura: 29 módulos/54 dependências analisados pelo Dependency Cruiser, sem violações. Há regras explícitas de independência do core, React versus adaptadores, ausência de dependência entre adaptadores e proibição de dependência dos módulos em exemplos. ArchUnit, Enforcer, javac -Xlint:all/-Werror, Spotless e ESLint passaram.

## Evidências E2E e acessibilidade

**4/4 E2E aprovados** no Chromium real, com Boot/Tomcat corrigido servindo frontend/API na mesma origem:

1. HTML nativo: GET autorizado real, schema/constraint/exclusões, duas instâncias, teclado/foco, validação, tradução, troca de adaptador, readonly/disabled e mobile.
2. Ant Design: o mesmo fluxo, incluindo seleção de enum por teclado e popup acessível.
3. Falha de comunicação e versão incompatível: requisição abortada no navegador e resposta real alterada controladamente; mensagens sanitizadas, formulário não renderizado e retry funcional.
4. Conteúdo hostil em label: renderização textual, nenhum img criado e nenhuma execução de onerror.

O caminho feliz não usa mocks nem SSR. Os negativos simulados são identificados, não apresentados como interoperabilidade real. Unitários DOM e um teste complementar do snapshot SSR não substituem os E2E.

Foram executadas **11 auditorias axe** com tags WCAG 2/2.1/2.2 A/AA, sem regras desabilitadas: inicial, inválido, válido, desabilitado em inglês e mobile em cada adaptador, mais popup aberto no Ant Design. Resultado: **zero violações detectadas** nas 11 execuções. O teste confirmou ausência de rolagem horizontal em 390 px, preservação de decimal longo e enum ACTIVE ao trocar idioma/adaptador, foco no primeiro inválido e nenhum pageerror.

Há uma distinção importante: **seis relatórios do Ant Design contêm a regra color-contrast como inconclusiva**, por sobreposição geométrica no Select/placeholder; os cinco relatórios HTML nativo não possuem regras inconclusivas. Esses itens não são chamados de aprovados. Foram preservados em `reports/axe-*.json` e exigem revisão humana de contraste/oclusão. As medições complementares do campo Nome verificaram contraste de texto **14,55:1** e de borda **3,77:1** contra seu fundo nos dois adaptadores (`reports/contrast-*.json`); isso não elimina a pendência específica dos placeholders sobrepostos.

Achados reais que bloquearam o gate e foram corrigidos: aria-label redundante do cabeçalho, atributos ARIA no wrapper sem papel correspondente, referências do controle fechado a nós inexistentes, opções sem role, listbox sem nome e contraste insuficiente em estado desabilitado. A solução combinou configuração pública do Select, helper semântico pelo dropdownRender, atualização transitiva testada e CSS. Não houve patch em node_modules, remoção de regra axe ou descarte de nó da auditoria.

### Inspeções realizadas e avaliações pendentes

| Tipo | Estado |
|---|---|
| Navegação por teclado, foco após erro, associação de labels/descrições, estados e reflow mobile | Automatizado no navegador real; aprovado |
| Inspeção visual pelo agente das capturas desktop/mobile | Realizada: hierarquia, alinhamento, legibilidade aparente, campos/instâncias e ausência de recorte horizontal |
| Revisão humana com NVDA/JAWS/VoiceOver, anúncio de popup/erros e ordem de leitura | Pendente; não realizada nem substituída por screenshots |
| Contraste/oclusão dos itens inconclusivos do Select, zoom real 200%/400%, alto contraste e preferências de movimento | Pendente de avaliação humana específica |
| Firefox/WebKit, mobile real e outros sistemas | Pendente |

Não se declara certificação ou conformidade WCAG integral. O Playwright avisou que este sistema não é oficialmente suportado e usou o build fallback Ubuntu 24.04; a execução real descrita passou, sem generalizar suporte à plataforma.

Capturas geradas pelo navegador, sem edição:

- [HTML nativo desktop](../screenshots/native.png) e [Ant Design desktop](../screenshots/antd.png).
- [HTML nativo mobile](../screenshots/native-mobile.png) e [Ant Design mobile](../screenshots/antd-mobile.png).

Os desktops mostram português e os mobiles inglês, ambos com uma instância preenchida e outra independente. O popup, as mensagens e os estados são exercitados pelos testes mesmo quando não estão abertos na captura final.

## Gates negativos e dependências

`npm run prove:gates`: **25/25 violações detectadas**, saída final 0. Preservados os 22 cenários anteriores; acrescentados associação de label removida, store compartilhado entre instâncias e required Jakarta removido. As provas exigem saída de erro e marcador específico. Uma repetição recebeu sinal 143, foi registrada como interrompida e refeita integralmente; não foi contada como sucesso. A execução final usa relatórios válidos, exigindo somente KILLED/Killed em cada módulo, inclusive Jakarta.

OSV bloqueou Tomcat 11.0.27 por GHSA-hjgg-fgrg-v37h/CVE-2026-118028, advisory atualizado em 21/12/2026. Tomcat 11.0.29 foi testado com HTTP real em matriz isolada antes dos manifests. O BOM consultado não existe; a correção gerencia core/el/websocket explicitamente, com convergência aprovada. Nenhum achado foi suprimido. Evidência anterior: `reports/security/visual-java-audit-before.json`; fonte e decisão no ADR-030.

Consulta final Java: **88 coordenadas públicas**, **zero achados**, timestamp UTC **2026-12-21T22:00:34.415Z** em `reports/security/java-audit.json`. SBOM: 95 componentes, incluindo 7 módulos locais não enviados ao banco público. `npm audit --audit-level=moderate`: **zero vulnerabilidades**; `npm ls --all --json`: saída 0. Não é auditoria de todo JDK/OS nem de todas as dependências internas de plugins de build; a consulta é datada e deve ser repetida continuamente.

## Comandos e artefatos

Comandos relevantes executados:

```sh
# Matrizes isoladas, antes dos manifests correspondentes:
npm install --ignore-scripts --cache=/tmp/genesis-visual-cache --prefix /tmp/genesis-visual-matrix
/tmp/genesis-visual-matrix/node_modules/.bin/tsc -p /tmp/genesis-visual-matrix/tsconfig.json
mvn -B -ntp -f /tmp/genesis-validation-matrix/pom.xml test
mvn -B -ntp -f /tmp/genesis-rest-matrix/pom.xml test
# Projeto:
npm install --ignore-scripts
npx playwright install chromium
mvn -B -ntp spotless:apply test
mvn -B -ntp spotless:apply verify
npm run build
npm test
npm run lint
npm run architecture
npm run mutation
npm run audit:java
npm run audit
npm run dependencies
npm run quality
npm run prove:gates
npm run e2e
```

`npm run demo` e os passos de senha/navegador estão em VISUAL_POC.md; o servidor persistente é iniciado pelo usuário, enquanto o teste inicia/encerra sua instância automaticamente. Downloads e sockets locais bloqueados pelo sandbox foram executados com autorização da ferramenta, preservando os testes. Não houve instalação global de JDK ou alteração do sistema para simular compatibilidade.

Artefatos locais: XML/HTML JaCoCo/PIT em cada target; `coverage/`; `reports/mutation/`; `reports/playwright/`; `reports/e2e-results.json`; `reports/axe-*.json`; `reports/contrast-*.json`; `reports/gate-probes/results.json` e logs; `reports/security/`; `reports/visual-summary.json`. Relatórios gerados continuam ignorados pelo Git; as capturas/documentação permanecem no workspace para revisão.

Avisos preservados: Vite informa chunk JS de aproximadamente **524,84 kB** (gzip **170,03 kB**) e CSS completo Ant Design de aproximadamente **548,20 kB** (gzip **68,33 kB**). Não se aumentou limite para ocultar o aviso; divisão/carregamento e orçamento de performance continuam pendentes. CycloneDX emite avisos de keywords do próprio validador e PIT sugere plugin comercial opcional; os gates reais passaram sem dependência comercial.

`.git` permanece somente leitura e não reconhecido como repositório; git status retornou 128. Não houve init/reset/limpeza, alteração de permissões, commit, push ou publicação. Permanecem as pendências listadas em VISUAL_POC.md e OPEN_DECISIONS.md, especialmente compatibilidade definitiva, leitores de tela humanos, itens de contraste inconclusivos, CI remota, outras plataformas e auditoria integral de ferramentas. A etapa 5 aguarda autorização.
