# Fundação verificável — etapas 0 e 1

Data: 18/12/2026. Escopo autorizado: especificação e fundação; etapa 2 não iniciada. Relacionados: ADR-017/018/019 e NFR-01/02/03/08/09. As decisões conceituais anteriores permanecem vinculantes. Propostas técnicas experimentadas não se tornam APIs públicas aprovadas.

## Estrutura e comportamento

- `java/core`: verificação mínima de compatibilidade de versão, somente Java, sem dependência de produção.
- `typescript/packages/core`: comportamento correspondente em TypeScript, sem dependência de produção.
- `contracts/poc-1`: schema estrutural experimental e fixtures; as duas linguagens compartilham os casos de compatibilidade.
- `examples/toolchain-check`: consumidor privado de peers, com testes de compilação e SSR de React/Ant Design e HTML nativo. Não é um adaptador de metadados implementado.
- `typescript/packages/contract/test/contracts.test.ts`: validação estrutural, versões, ausência/null, propriedades não suportadas e fronteira de tamanho.
- `tools/quality`: provas negativas em cópias temporárias e verificação estrita dos relatórios de mutação.
- `.github/workflows/quality.yml`: pipeline preparado, sem publicação e sem execução remota nesta tarefa.

O comportamento mínimo aceita exclusivamente `poc-1`, rejeitando ausência/null e valores não suportados. Não há reflection, registro de classes, cache, endpoints, estado de formulário ou regras de negócio implementados. O objetivo é verificar os mecanismos antes desses incrementos.

## Matriz selecionada após execução temporária

| Componente | Versão efetivamente usada |
|---|---|
| Java | baseline 21; ambiente Temurin 21+35-LTS |
| Maven / Wrapper | 3.9.16 / 3.3.4, distribuição oficial only-script |
| Compiler / Surefire / Enforcer | 3.14.1 / 3.5.3 / 3.5.0 |
| Clean / Resources / Jar | 3.5.0 / 3.4.0 / 3.5.0 |
| Install / Deploy | 3.1.4 / 3.1.4; etapas de distribuição desabilitadas |
| JUnit Jupiter / ArchUnit | 5.10.3 / 1.4.1 |
| JaCoCo / PIT / integração JUnit | 0.8.14 / 1.19.1 / 1.2.3 |
| Spotless / Google Java Format | 2.44.3 / 1.25.2 |
| Node / npm | 24.19.0 / 11.17.0 |
| TypeScript | 5.9.3 |
| React / React DOM | 18.3.1 / 18.3.1 |
| Tipos React / React DOM / Node | 18.3.33 / 18.3.7 / 24.10.1 |
| Ant Design | 4.24.16, somente experimento de compatibilidade |
| Vitest / cobertura Istanbul | 5.1.2 / 5.1.2 |
| StrykerJS / runner Vitest | 10.2.0 / 10.2.0 |
| ESLint / typescript-eslint | 10.17.0 / 8.76.0 |
| Dependency Cruiser / AJV | 18.9.1 / 8.20.0 |
| Dialeto do schema | JSON Schema 2020-12, candidato experimental |

Vite 8.4.4 é dependência transitiva do Vitest, não escolha de empacotador do produto. Python 3 é necessário somente para o harness de testes dos gates. Nenhuma versão de Spring Boot, Jackson, JPA, biblioteca de estado ou engine de expressões foi fixada no projeto.

As versões visuais conservadoras foram escolhidas pela compatibilidade observada. Isso não estabelece suporte duradouro nem elimina a necessidade de reavaliar versões antes dos adaptadores da PoC. O ambiente Java observado é antigo; não houve instalação global ou atualização do JDK do usuário. A CI solicita a linha Java 21 atual, cuja execução remota ainda precisa ser observada.

## Evidências e alternativas rejeitadas

Os manifests foram primeiro criados em `/tmp/genesis-foundation`, com instalação, compilação e execução reais, antes da consolidação no projeto.

- TypeScript 7.1.2: instalação recusada por peer do typescript-eslint 8.76.0 (`>=4.8.4 <6.1.0`). Não foram usados force ou legacy-peer-deps.
- TypeScript 6.0.3 + React 19.3.1 + Ant Design 6.7.4: compilação estrita falhou em `@rc-component/image` com TS2430. Imports específicos de Input também alcançaram tipos incompatíveis; não foram apresentados como solução.
- Ant Design 6.0.0 e 6.1.4: erros adicionais em picker, select e declarações de tooltip, conforme cada árvore avaliada.
- Ant Design 5.27.6 e 5.29.3: erros de declarações envolvendo JSX, picker e table com as combinações React/TypeScript avaliadas. Não se afirma incompatibilidade de toda combinação possível.
- A combinação conservadora TypeScript 5.9.3 / React 18.3.1 / Ant Design 4.24.16 ainda exigiu atualização transitiva de rc-tree para compilar estritamente.
- Alterações sucessivas de dependências em workspaces produziram árvore inconsistente e duas cópias de React em um experimento. Instalações limpas e peers explícitos eliminaram essa situação. O gate `npm ls --all` rejeita árvores inconsistentes; a instalação final é reproduzida por `npm ci`.

### Overrides transitivos

| Override exato | Motivo e evidência |
|---|---|
| `rc-tree=5.13.1` | Corrige a falha TS2344 encontrada em 5.7.12; compilação estrita, árvore npm e SSR mínimo aprovados. Não comprova interação do componente Tree. |
| Stryker → `minimatch=11.0.18` | Remove advisories GHSA-g3hv-75wg-m249 e GHSA-c859-jr93-m5j4 apontados pelo npm. Mudança de major isolada à toolchain e validada com seleção de fontes, mutação e provas negativas. |
| Stryker → typed-rest-client → `qs=6.17.2` | Remove advisories apontados pelo npm em versões anteriores. Auditoria e execução da toolchain aprovadas; não é cliente HTTP do núcleo. |

Não houve edição de código em node_modules nem supressão de checagens. Os overrides exigem reavaliação nas atualizações; não são garantias de compatibilidade para funcionalidades ainda não testadas. As licenças de terceiros devem continuar sendo verificadas nos metadados dos artefatos efetivamente resolvidos; a licença Apache 2.0 do projeto não foi atribuída às dependências. Os scripts oficiais do Wrapper conservam seus avisos originais de licença.

Referências de evidência: registros npm das versões selecionadas, metadados Maven dos artefatos resolvidos, [Maven Wrapper](https://maven.apache.org/tools/wrapper/), [StrykerJS](https://stryker-mutator.io/docs/stryker-js/getting-started/), [Vitest](https://vitest.dev/guide/). A execução local e os relatórios são a evidência da matriz, não uma afirmação de que essas são as versões mais recentes.

## Execução reproduzível

Na raiz, com Java 21, Node 24.19.0, npm 11.17.0 e Python 3:

```sh
npm run setup
npm run quality
npm run prove:gates
```

`quality` executa, nesta ordem:

```sh
sh java/mvnw -f java/pom.xml -B -ntp clean verify
npm run lint
npm run architecture
npm run build
npm test
npm run mutation
npm run audit
npm run dependencies
npm run verify:reports
```

`npm run build` compila o core com `tsc -b` e verifica o exemplo TSX com `tsc -p examples/toolchain-check/tsconfig.json`. Não usa skipLibCheck. `npm run contracts` executa isoladamente os testes de contrato. A auditoria bloqueia severidades moderada ou superior; falha de rede não é aprovação.

A primeira execução do Wrapper e as instalações precisam de rede. PIT requer comunicação local entre processos; restrições do sandbox causaram `Operation not permitted`, e a execução foi repetida fora dessa restrição. Esse erro não foi contado como mutante morto ou prova negativa bem-sucedida.

## Gates e resultados esperados

- Java: cobertura por classe de linhas, branches e métodos = 100%; testes e arquitetura pelo Surefire; PIT com cobertura, força de teste e mutação mínimas de 100%.
- TypeScript: cobertura por arquivo de linhas, statements e funções = 100%. A função mínima não possui branches instrumentados (0/0); a ferramenta reporta 100%, sem evidenciar teste de ramos inexistentes.
- Stryker: todos os mutantes eliminados; teste posterior rejeita também timeouts, erros e estados diferentes de Killed, mesmo se a ferramenta os retirar do denominador.
- Relatórios ausentes ou sem mutantes não são aceitos. Nenhuma equivalência ou exceção foi necessária.
- Arquitetura: dependências do core Java limitadas aos pacotes Java necessários e ao próprio núcleo; core frontend não pode importar externos, inclusive HTTP nativo, nem formar ciclos.
- Compilação, estilo, lint, integridade de dependências e contrato falham com saída não zero.

Os harnesses de prova são testes, não código de produto excluído da cobertura. Todos os arquivos de produção existentes estão no escopo da instrumentação. Novos módulos de produção deverão herdar e executar os mesmos gates, sem permitir que agregação esconda deficiência local.

Relatórios gerados: `java/core/target/site/jacoco/`, `java/core/target/pit-reports/`, `typescript/coverage/`, `reports/mutation/`, `reports/gate-probes/` e `typescript/dependency-tree.json`. O resumo da execução está em [FOUNDATION_RESULTS.md](../reports/FOUNDATION_RESULTS.md).

## Limitações e pendências preservadas

O experimento SSR valida tipos e marcação básica. Não valida CSS no navegador, teclado, contraste, foco, leitores de tela ou a biblioteca inteira; nenhuma conformidade WCAG é declarada. Essa avaliação começa com os adaptadores reais. Também não há operação de metadados para instrumentar, nem benchmarks do pipeline ou validação de cache concorrente neste incremento.

Não foi executada análise CVE completa das dependências Maven com base externa: Enforcer verifica convergência e fronteiras, não substitui scanner de vulnerabilidades. A seleção de integração para essa análise continua pendente em OD-18/19. Auditoria npm não cobre vulnerabilidades do JDK ou do Node.

A CI foi preparada a partir das interfaces documentadas de checkout/setup-java/setup-node; não foi executada no GitHub. Windows, outros sistemas e outras versões do JDK não foram validados. Hashes imutáveis das Actions e checksum adicional da distribuição Wrapper ainda são endurecimentos a avaliar; não há credenciais de publicação.

`.git` está vazio neste ambiente, com modo 555, sem HEAD/config/objetos. `git rev-parse` e `git status` não reconhecem um repositório. Não é possível inferir se existe histórico fora desta projeção do ambiente. Não houve git init, reset, limpeza, alteração de permissões, criação de remoto, commit ou push.
