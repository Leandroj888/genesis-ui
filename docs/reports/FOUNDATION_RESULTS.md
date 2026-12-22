# Resultados da fundação — etapas 0 e 1

> Registro histórico: os caminhos físicos e comandos abaixo correspondem à etapa original. A organização vigente e o mapeamento estão no [relatório da etapa 4.1](MONOREPO_RESTRUCTURE_RESULTS.md).

Execução local em 18/12/2026, Linux x86_64; Java Temurin 21+35-LTS, Maven Wrapper 3.9.16, Node 24.19.0, npm 11.17.0 e Python 3.14.10. Não houve execução remota, publicação ou avanço para a etapa 2. A árvore inicial já continha a alteração visual do README e image.png; ela foi preservada.

## Comandos e resultados na raiz

| Comando | Resultado |
|---|---|
| `npm ci --ignore-scripts --cache=/tmp/genesis-npm-cache` | Saída 0; instalação pelo lockfile, 425 pacotes adicionados e auditoria sem vulnerabilidades reportadas. |
| `npm run quality` | Saída 0; Maven clean verify, lint, arquitetura, compilação, testes/cobertura, mutação, auditoria, integridade npm e verificação dos relatórios. |
| `npm run prove:gates` | Saída 0; 16 violações controladas detectadas em cópias temporárias. |
| `npm run mutation` | Saída 0 após migrar `files` depreciado para `ignorePatterns`, mantendo o mesmo conjunto de arquivos no sandbox de mutação. |
| `npm run verify:reports` | Saída 0; duas verificações aprovadas após a última mutação. |

Os subcomandos exatos de `quality` estão em FOUNDATION.md e package.json. Também foram executados inventário com rg/find/ls/stat, leituras com cat, identificação de runtimes, consultas `npm view`, instalações e testes das alternativas em `/tmp/genesis-foundation`, geração oficial do Wrapper com `mvn -B -ntp spotless:apply verify org.apache.maven.plugins:maven-wrapper-plugin:3.3.4:wrapper -Dmaven=3.9.16 -Dtype=only-script` e inspeção de tarballs oficiais com `npm pack`/`tar`. Não se publicaram os pacotes empacotados para inspeção.

Após as verificações, os dois POMs receberam somente formatação XML para revisão humana. Uma comparação canônica com strip_text confirmou preservação integral da estrutura; não houve alteração de dependências, plugins ou comportamento.

As consultas de Git (`git status --short` e `git rev-parse`) terminaram com saída 128, sem repositório reconhecido. A inspeção somente de leitura encontrou `.git` vazio e modo 555. Não houve alteração nesse diretório.

## Evidência de qualidade

| Mecanismo | Resultado efetivamente observado |
|---|---|
| Build Maven | BUILD SUCCESS no agregador e no módulo core. |
| Testes Java | 9 aprovados, zero falhas/erros/ignorados; inclui 5 casos CSV compartilhados e arquitetura. |
| JaCoCo | 4/4 linhas, 2/2 branches e 2/2 métodos, incluindo construtor: 100%. |
| PIT | 4/4 mutantes KILLED; zero sobreviventes, não cobertos, timeouts e erros. |
| TypeScript | Compilação do core e do exemplo TSX estrita, inclusive declarações de dependências. |
| Vitest | 31 testes aprovados: 10 do core, 19 de contrato/compatibilidade e 2 de integração SSR. |
| Istanbul | 1/1 linha, 1/1 statement, 1/1 função; sem itens ignorados. Branches 0/0, reportados como 100% pela ferramenta, sem ramos existentes. |
| StrykerJS | 5/5 mutantes Killed; zero sobreviventes, não cobertos, timeouts ou erros. |
| Relatórios de mutação | 2 testes aprovados, exigindo relatórios não vazios e todos os estados KILLED/Killed. |
| Estilo/análise | Spotless, javac com -Xlint:all/-Werror e ESLint aprovados. |
| Arquitetura | ArchUnit e Dependency Cruiser aprovados; nenhum acoplamento externo no core. |
| Dependências | Enforcer e npm ls --all aprovados; npm audit reportou zero vulnerabilidades. |

Não se utilizaram exceções de cobertura, exclusões de produção ou classificação de equivalência. Esses números correspondem somente ao código de produção mínimo existente; não representam implementação dos FRs completos ou conformidade do framework futuro.

## Provas negativas

Cada cenário usa cópia temporária, comando real, código de saída não zero e diagnóstico específico. O harness termina com saída 0 somente se todos os bloqueios forem demonstrados. As saídas 1 abaixo são os resultados esperados dos comandos deliberadamente violados.

| Cenário | Saída do comando violado | Bloqueio confirmado |
| `java-tests` | 1 | Sim |
| `java-coverage` | 1 | Sim |
| `java-mutation` | 1 | Sim |
| `java-architecture` | 1 | Sim |
| `java-style` | 1 | Sim |
| `java-dependencies` | 1 | Sim |
| `typescript-tests` | 1 | Sim |
| `typescript-coverage` | 1 | Sim |
| `typescript-mutation` | 1 | Sim |
| `typescript-architecture` | 1 | Sim |
| `typescript-lint` | 1 | Sim |
| `typescript-build` | 1 | Sim |
| `typescript-dependencies` | 1 | Sim |
| `frontend-mutation-errors` | 1 | Sim |
| `backend-mutation-errors` | 1 | Sim |
| `contract` | 1 | Sim |

As provas de cobertura adicionam uma função/método não exercitado. As de mutação executam todos os caminhos, mas removem as asserções em cópias dos testes: Java manteve 100% de linhas e eliminou somente 1/4 mutantes (força de teste 25%); TypeScript manteve a execução, mas deixou os 5 mutantes sobreviverem (score 0%). Ambos foram bloqueados. A introdução de timeout em cópias dos relatórios também foi rejeitada, sem modificar os relatórios válidos originais.

As provas de arquitetura introduzem dependências HTTP nativas; a de dependências Java promove bibliotecas de teste para compile; a frontend declara uma dependência deliberadamente ausente. As provas de lint, compilação e contrato introduzem, respectivamente, eval, erro de tipo e versão incompatível na fixture. Não se utilizou nenhum segredo, endpoint real ou payload pessoal.

## Artefatos locais

- `reports/foundation-quality.log`: execução integral positiva na raiz; contém aviso da opção antiga do Stryker, migrada e verificada depois.
- `reports/foundation-gates.log` e `reports/gate-probes/`: execução negativa, JSON consolidado e logs de cada cenário.
- `reports/foundation-mutation.log`: repetição positiva da mutação com a configuração atual.
- `backend/genesis-core/target/site/jacoco/` e `backend/genesis-core/target/pit-reports/`: XML/HTML do backend.
- `coverage/` e `reports/mutation/`: cobertura e mutação frontend.
- `dependency-tree.json`: árvore npm efetivamente validada.

Os relatórios são gerados e estão ignorados pelo Git; os resultados resumidos neste documento são revisáveis sem depender da permanência dos diretórios temporários.

## Limitações que permanecem

O Maven Enforcer não substitui análise CVE: scanner completo Java ainda pendente. A CI foi preparada, mas não executada no GitHub. A matriz está validada neste Linux/JDK 21; não há promessa de suporte para Windows, outros patches do JDK ou bibliotecas visuais completas. As Actions usam tags de versões principais, sem hashes imutáveis ainda. O Wrapper foi obtido oficialmente por HTTPS, sem checksum adicional configurado.

Acessibilidade manual/WCAG, observabilidade do pipeline, benchmarks, cache e isolamento contextual de metadados permanecem nas etapas correspondentes, pois o produto ainda não gera nem renderiza metadados. O SSR testa integração mínima e não certifica acessibilidade. Versões de Spring Boot/Jackson, expressão, identidade pública e distribuição seguem pendentes conforme OPEN_DECISIONS.md. Os detalhes das incompatibilidades e dos overrides estão em FOUNDATION.md.
