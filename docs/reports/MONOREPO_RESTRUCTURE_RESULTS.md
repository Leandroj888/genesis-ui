# Resultados — etapa 4.1: reestruturação do monorepo

Execução local iniciada em 21/12/2026, após a revisão isolada de internacionalização. Escopo autorizado: somente reorganização estrutural e governança; nenhuma funcionalidade da etapa 5, publicação, commit ou push.

## Escopo e baseline

A opção HTML nativo agora é Native HTML em inglês; o título Laboratório visual também recebeu tradução. Esse incremento funcional foi concluído **antes** da movimentação e está descrito em [I18N_REVIEW_RESULTS.md](I18N_REVIEW_RESULTS.md). A baseline imediata da migração já contém a correção: 741 mutantes frontend, contra os 735 da etapa 4. Os seis adicionais decorrem das duas entradas de dicionário. A migração não alterou fontes de produção, contratos, APIs, versões ou dependências.

Inventário, leitura das instruções/documentação, análise de caminhos, prova isolada de npm Workspaces e plano foram realizados antes da migração. A baseline foi obtida por nova execução de npm run quality, com saída 0, registrada em reports/pre-restructure-quality.log e reports/pre-restructure-summary.json. Os contratos foram inventariados por SHA-256 antes de qualquer movimentação. A matriz Java/TypeScript aprovada permanece experimental.

## Estrutura anterior e final

```text
Antes                              Depois
backend/genesis-*                  java/*
pom.xml, mvnw*, .mvn/               java/pom.xml, mvnw*, .mvn/
frontend/genesis-*                 typescript/packages/*
package.json + lock + configs       typescript/package.json + lock + configs
                                   package.json mínimo na raiz
tests/*.test.ts                     módulos/contrato/tools (por responsabilidade)
tests/gates/                        tools/quality/
tests/e2e/                          tests/e2e/
contracts/poc-{1,2,3}/               contracts/poc-{1,2,3}/
examples/{rest-demo,visual-demo}/    examples/{rest-demo,visual-demo}/
examples/toolchain-check/           examples/toolchain-check/
docs/*.md, modules/, contracts/     docs/{architecture,guides,reports}/
docs/{adr,screenshots}/             docs/{adr,screenshots}/
```

A [árvore final sem gerados](MONOREPO_TREE.txt) inclui documentação permanente e omite instalações, compilados, caches e relatórios automatizados. Nenhum diretório vazio foi criado. Os diretórios de contexto restrito preexistentes não foram alterados.

## Mapeamento e ajustes

| Origem | Destino/ajuste |
|---|---|
| backend/genesis-core, contract, json, jakarta-validation, spring-boot-autoconfigure, spring-boot-starter | java/core, contract, json, jakarta-validation, spring-boot-autoconfigure, spring-boot-starter |
| pom.xml, mvnw, mvnw.cmd e .mvn da raiz | java; parent relativo dos filhos e rest-demo atualizado |
| frontend/genesis-core, contract, react, native, antd | typescript/packages/core, contract, react, native, antd |
| Manifest, lock, tsconfig*, ESLint, Vitest, Stryker, Dependency Cruiser, Playwright, .npmrc | typescript; nomes públicos e configurações estritas preservados |
| tests/form-core.test.ts | typescript/packages/core/test/form-core.test.ts |
| tests/contracts.test.ts, metadata-decoder.test.ts | typescript/packages/contract/test/ |
| tests/setup-dom.ts | typescript/tests/setup-dom.ts |
| tests/java-audit.test.ts | tools/security/test/java-audit.test.ts |
| tests/gates/* | tools/quality/* |
| docs/{VISION,REQUIREMENTS,ARCHITECTURE,OPEN_DECISIONS,ROADMAP}, modules/, contracts/ | docs/architecture/ |
| Guias de desenvolvimento, segurança, testes, acessibilidade, observabilidade e uso | docs/guides/ |
| *_RESULTS.md e NAME_AVAILABILITY.md | docs/reports/; registros históricos preservados |
| Configuração CI, README, AGENTS, CONTRIBUTING e SECURITY | Links, instalação e comandos atualizados |

Maven agrega seis bibliotecas e ../examples/rest-demo. Recursos compartilhados apontam para ../contracts a partir da raiz Maven. O scanner Java usa java/target/bom.json. Não se duplicaram schemas ou fixtures. Os 26 arquivos de contratos históricos permanecem byte a byte iguais, inclusive OpenAPI. O grafo instalado preservou os mesmos 456 pares nome/versão npm.

Os workspaces npm externos preservam os exemplos na raiz. A prova isolada falhou com ERR_MODULE_NOT_FOUND sem uma ponte de resolução e passou com o vínculo gerado node_modules → typescript/node_modules. O preparo é idempotente e recusa substituir instalações inesperadas; dois testes adicionais de ferramenta comprovam esses comportamentos. Não há dependências duplicadas no manifest raiz nem segundo lockfile. O vínculo não é código versionado. Não se adicionaram pacotes ou versões.

Vitest usa a raiz canônica também como cwd dos comandos para manter os acessos compartilhados às fixtures. A primeira execução após a movimentação falhou por ENOENT: definir apenas root no Vitest não altera o cwd de readFileSync. Corrigidos os comandos, sem copiar contratos ou mudar testes para aceitar caminhos ausentes. Esse resultado negativo está em reports/typescript-restructure-quality.log; o teste direcionado aprovado em reports/typescript-tests-path-fix.log e a verificação independente final em reports/typescript-restructure-quality-final.log.

O probe de mutação inicialmente falhou com EISDIR ao copiar o vínculo typescript/node_modules como arquivo. Excluir explicitamente esse artefato gerado da cópia corrigiu a infraestrutura; a repetição detectou o sobrevivente pelo marcador esperado, sem aceitar EISDIR como prova de bloqueio. Logs preservados em reports/restructure-gates-initial.log, reports/restructure-typescript-mutation-path-error.log e reports/restructure-mutation-probe-retry.log.

Stryker continua mutando todas as fontes anteriores, incluindo visual-demo e mutantes estáticos. Somente os caminhos de seleção/cópia/configuração mudaram. A quantidade menor de arquivos de suporte copiados no sandbox não reduz as 19 fontes ou os 741 mutantes. Playwright mantém Chromium, backend real, autenticação e frontend compilado na mesma origem. Os testes unitários foram relocados sem substituição por mocks de integração.

## ADR e documentação

[ADR-031](../adr/ADR-031.md) registra monorepo, autonomia, contratos compartilhados, resolução npm, orquestração, alternativas e limitações. ADRs anteriores mantêm o histórico conceitual; referências físicas antigas em ADRs/relatórios são históricas, com orientação ao novo mapeamento. [Guia atual](../guides/MONOREPO.md) concentra os comandos vigentes. Visão, requisitos, arquitetura, roadmap e decisões abertas recebem apenas o registro estrutural pertinente.

.gitignore agora ancora reports gerados na raiz e em typescript: docs/reports não é ignorado. .vscode/settings.json oculta somente gerados e conserva a documentação permanente visível. Avaliada e dispensada a criação de .code-workspace com raízes sobrepostas, pois duplicaria a navegação da pasta raiz. Preservados os relatórios históricos necessários para auditoria. O target agregado e o inventário npm anteriores, além de diretórios vazios residuais do caminho antigo, foram arquivados em reports/pre-restructure-*; não se removeu conteúdo do usuário.

## Comandos executados

Na organização anterior, além do teste de regressão inicialmente vermelho:

```sh
npx vitest run examples/visual-demo/test/app.test.tsx
npm test
npm run quality
```

Após a migração Java, diretamente em java:

```sh
sh ./mvnw -B -ntp clean verify
```

Na raiz e em typescript:

```sh
npm run setup
# Diretamente em typescript; não invoca Java ou Maven:
npm run verify
# Na raiz, integração completa:
npm run quality
npm run prove:gates
npm run demo
```

Os comandos com logs foram executados com redirecionamento de saída para reports; nenhuma falha foi tratada como aprovação. A instalação npm ci --ignore-scripts foi reproduzida a partir do lock migrado. Java independente não exige Node/npm; TypeScript independente não exige Java/Maven. A verificação integrada exige ambos. Maven/PIT, auditorias de rede e navegador local exigiram execução fora das restrições do sandbox; gates não foram desativados para contorná-las.

Instruções completas de instalação, Chromium e senha externa estão no [guia](../guides/MONOREPO.md). O comando root demo é validado com senha efêmera, GET protegido e HTML compilado; a senha não é incluída nas evidências.

## Resultados antes e depois

As execuções finais independentes e integradas terminaram com saída **0**. npm run quality foi executado integralmente pela raiz, incluindo os dois testes adicionais da preparação local. npm run prove:gates repetiu os 25 probes com saída 0; as violações intencionais retornaram falha e o marcador específico, sem falhas de infraestrutura contadas como sucesso.

| Verificação | Antes da movimentação | Depois da movimentação |
|---|---:|---:|
| Testes Java | 109 | 109 |
| Testes frontend | 75 | 75 |
| Verificações estritas de relatórios | 2 | 2 |
| Testes da preparação de caminhos | Não existiam | 2 |
| E2E real | 4/4 | 4/4 |
| JaCoCo linhas / branches / métodos | 466/466 · 148/148 · 126/126 | Idênticos, 100% por classe |
| Istanbul statements / branches / funções / linhas | 252/252 · 186/186 · 89/89 · 180/180 | Idênticos, 100% por arquivo |
| PIT | 148/148 KILLED | 148/148 KILLED |
| Stryker | 741/741 Killed | 741/741 Killed |
| Mutantes estáticos Stryker | 133, incluídos | 133, incluídos |
| Auditorias axe | 11 sem violações; 6 inconclusivas | Idêntico |
| Auditoria Java OSV | 88 dependências públicas; 0 ocorrências | 88 dependências públicas; 0 ocorrências |
| Auditoria npm | 0 vulnerabilidades | 0 vulnerabilidades |
| Arquitetura TypeScript | 29 módulos / 54 dependências; sem violações | Idêntico |
| Probes negativos | 25/25 no registro histórico da etapa 4 | 25/25 em nova execução |

A baseline imediatamente anterior à movimentação repetiu quality; os probes foram repetidos integralmente após a reorganização. A comparação automatizada confirmou igualdade das métricas aplicáveis Java/TypeScript e dos resultados axe. Nenhum sobrevivente, timeout, erro ou ausência de cobertura foi aceito. A diferença de seis mutantes em relação aos 735 históricos foi introduzida e validada no incremento de tradução anterior à migração.

| Módulo Java | Testes | PIT KILLED |
|---|---:|---:|
| core | 83 | 67/67 |
| contract | 4 | 9/9 |
| jakarta-validation | 3 | 7/7 |
| json | 7 | 10/10 |
| spring-boot-autoconfigure | 10 | 43/43 |
| spring-boot-starter | 1 | N/A, composição sem classes de produção |
| rest-demo | 1 | 12/12 |

Distribuição Stryker preservada: core 278, contract 54, React 113, HTML nativo 68, Ant Design 85, visual-demo 143. O último tinha 137 antes da revisão de tradução. Compiladores estritos, Spotless, Enforcer, ArchUnit, ESLint, Dependency Cruiser, builds, contratos e inspeção estrita dos relatórios passaram.

Evidências geradas locais (não publicadas):

- [Baseline integrada](../../reports/pre-restructure-quality.log) e [resumo](../../reports/pre-restructure-summary.json).
- [Build Java independente](../../reports/java-restructure-quality.log).
- [Instalação limpa](../../reports/typescript-setup.log) e [gates TypeScript independentes](../../reports/typescript-restructure-quality-final.log).
- [Quality final pela raiz](../../reports/restructure-quality-final.log) e [resumo final](../../reports/restructure-summary.json).
- [Probes finais](../../reports/restructure-gates-final.log) e [25 resultados](../../reports/gate-probes/results.json).
- [Integridade de contratos/fontes/versões](../../reports/restructure-integrity.json), [links/caminhos](../../reports/restructure-layout-validation.json) e [smoke da demonstração](../../reports/restructure-demo-result.json).
- [Playwright JSON](../../reports/e2e-results.json), relatórios axe em reports/axe-*.json e [captura mobile em inglês](../screenshots/native-mobile.png).

Os negativos comprovados abrangem testes/cobertura/mutação/arquitetura/estilo/dependências Java e TypeScript; exclusões, nomes de contributors, configurators e cópias defensivas; relatórios adulterados com erros/timeouts; autorização e default deny; associação de labels, isolamento de formulários, equivalência Jakarta e contrato inválido. As fontes originais permaneceram intactas.


## Segurança, acessibilidade e pendências

As políticas server-side, default deny, exclusões de propriedades, isolamento contextual e isolamento entre formulários permanecem. Foram comparados por SHA-256 74 arquivos de fontes e recursos (incluindo 24 arquivos Java de teste), após a correção de tradução, sem diferenças na reorganização. Todos os 50 arquivos de produto inventariados estão incluídos. Não foram introduzidas exclusões de cobertura, equivalências dispensadas, mutantes ignorados ou flags de compilação relaxadas.

Preservar as seis ocorrências inconclusivas de contraste Ant Design (color-contrast/bgOverlap); onze auditorias sem violações detectadas não comprovam conformidade WCAG integral. Leitores de tela humanos, zoom/plataformas alternativas e a matriz visual definitiva continuam pendentes. Warnings anteriores de inputIcon/showArrow no DOM Ant Design, chunk Vite acima de 500 kB, ausência de provedor SLF4J e sugestões de ignorar mutantes estáticos permanecem visíveis; não houve supressão ou mudança de limites.

React 18.3.1/Ant Design 4.24.16 e overrides permanecem experimentais. OD-20 conserva os erros TS2430 encontrados com React 19.3.1/Ant Design 6.7.4 e incompatibilidades anteriores; nenhuma atualização de dependência foi feita nesta etapa. Auditorias são consultas datadas, sem garantia futura; plugins/JDK/Node e CI remota continuam fora da cobertura integral do scanner de bibliotecas. A migração foi verificada em Linux; Windows/junctions, outros sistemas e versões continuam pendentes.

.git permanece vazio, modo 555, sem HEAD/config/objetos e não reconhecido por git status. Não foram executados git init, reset, limpeza, alteração de permissões ou criação de remoto. O ambiente não permite verificar renames por Git; as movimentações preservam arquivos e nomes públicos, com mapa e hashes como evidência local. Nenhuma publicação, commit, push ou funcionalidade da etapa 5 foi realizada.
