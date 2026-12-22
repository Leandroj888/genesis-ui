# Resultados — Metadados Seguros (etapa 2)

> Registro histórico: os caminhos físicos e comandos abaixo correspondem à etapa original. A organização vigente e o mapeamento estão no [relatório da etapa 4.1](MONOREPO_RESTRUCTURE_RESULTS.md).

Execução local em 18/12/2026: Linux x86_64, Temurin Java 21+35-LTS, Maven Wrapper 3.9.16, Node 24.19.0, npm 11.17.0 e Python 3.14.10. Nenhum endpoint REST, publicação, alteração no GitHub ou avanço para a etapa 3.

## Funcionalidades e requisitos

| Requisito | Evidência e limite |
|---|---|
| FR-01 | Registro explícito por Class, com ou sem anotação; recurso não registrado é rejeitado. |
| FR-02 | @UiResource com valor opcional, fallback getSimpleName e override externo; colisões atômicas. Subconjunto ASCII documentado; sem fixar lowerCamelCase. |
| FR-03, parcial | Records e JavaBeans, herança de getters, primitivas/wrappers, enums e tipos básicos; sem getter/BeanInfo/constantes enum executados. Generics, objetos aninhados e JPA permanecem fora deste incremento. |
| FR-04, parcial | Contributors/configurators explícitos, ordem determinística, cópias defensivas, projeções contextuais e concorrentes isoladas. Builder/referências type-safe definitivos pendentes. |
| FR-05, parcial | Inferência semântica e override programático, sem biblioteca visual no núcleo. Registro/renderização frontend permanecem posteriores. |
| FR-17, parcial | Exclusões obrigatórias externas, rejeição de ampliação/renomeação indevida, modelos imutáveis e cache sem contexto. Autorização HTTP e validação de negócio não são substituídas. |
| FR-18, parcial | Porta opcional, duração/resultado por operação, privacidade e isolamento de RuntimeException do observer; ponte compilada/executada com API OpenTelemetry sem SDK. Sem exporter ou tracing distribuído. |
| NFR-01/02/03 | Arquitetura, compilação estrita, cobertura e mutação integrais do código implementado. |
| NFR-04/06/07, parciais | Casos negativos, concorrência, instrumentação e medição de cache; não há orçamento absoluto ou auditoria de toda aplicação. |
| NFR-08/09, parciais | Schema anterior preservado, fixtures existentes aprovadas, contratos de extensão e exemplos executáveis documentados. Modelo interno não é produtor do envelope JSON. |

## Estrutura

Continua um único módulo de produção Java, `backend/genesis-core`, com pacote `local.genesis.core.metadata`. Entradas públicas: ResourceRegistry, UiResource, ResourceMetadata, PropertyMetadata, ValueType, MetadataContributor, MetadataConfigurator e MetadataObserver. PropertyIntrospector, TypeInference, MetadataPipeline e MetadataInstrumentation são internos. A classe ContractCompatibility da fundação foi preservada.

Não foi adicionada dependência de produção. OpenTelemetry API 1.57.0 foi introduzida apenas em test, após compilação/execução em projeto temporário; justifica o teste de interoperabilidade do observer. `jdeps --print-module-deps backend/genesis-core/target/genesis-core-0.0.0-SNAPSHOT.jar` retornou `java.base,java.desktop` (saída 0). java.desktop é necessário para o Introspector padrão, sem uso de AWT/Swing. O teste de arquitetura permite precisamente os pacotes JDK necessários; continua rejeitando HTTP e frameworks, como comprova o cenário java-architecture.

As versões frontend aprovadas não foram modificadas. OD-20 registra a reavaliação de React/Ant Design, preservando todas as incompatibilidades e overrides em FOUNDATION.md.

## Comandos executados e resultados

| Comando | Resultado |
|---|---|
| `./mvnw -B -ntp spotless:apply test` | Saída 0; primeiro incremento, 74 testes aprovados. |
| `./mvnw -B -ntp verify` | Saída 1; JaCoCo bloqueou um ramo redundante no guard de método estático. Não houve supressão ou exclusão de cobertura. |
| `./mvnw -B -ntp spotless:apply` | Saída 0, após os incrementos de código/testes. |
| `mvn -B -ntp compile dependency:build-classpath -Dmdep.outputFile=classpath.txt` em `/tmp/genesis-otel-api-check` | Saída 0, com Java 21 e API OpenTelemetry 1.57.0. O projeto temporário emitiu aviso de encoding; não é o build do repositório, cujo encoding é explícito. |
| `java -cp <classpath resolvido> ApiCheck`, disparado por subprocess Python | Saída 0; API executada sem SDK/coletor antes de fixar a dependência test no POM. |
| `npm run quality` — ciclo intermediário | Saída 0: 76 testes Java e todos os gates backend/frontend. |
| `npm run quality` — ciclo final | Saída 0: Maven clean verify, 80 testes Java, frontend, cobertura, mutação, arquitetura, lint, dependências e relatórios. |
| `npm run prove:gates` | Saída 0: 20 violações controladas detectadas e bloqueadas. |
| `jdeps --print-module-deps backend/genesis-core/target/genesis-core-0.0.0-SNAPSHOT.jar` | Saída 0; somente módulos JDK. |
| `git status --short` | Saída 128; diretório .git vazio e não reconhecido como repositório. Preservado sem git init/reset/alteração de permissões. |

Também foram executados inventário/leitura por rg/cat/find, identificação dos runtimes, validação XML/JSON dos relatórios e inspeção somente de leitura das fontes. A busca por Class.forName, setAccessible, invoke e getEnumConstants não encontrou usos no código de produção. Não houve consulta automática de dados de negócio, criação de instâncias ou leitura de valores.

O bloqueio inicial de cobertura identificou que o Introspector do JDK já omite métodos estáticos. A avaliação intermediária utilizou essa filtragem padrão. Na versão final, a defesa explícita também foi preservada no predicado interno isInstanceReader, com teste unitário para leitor ausente, estático e de instância; a descoberta integrada continua testando a fronteira do JDK. Assim, todos os ramos estão exercitados sem excluir código ou reduzir verificações. Nenhum gate teve threshold reduzido, fonte excluída ou mutante classificado manualmente como equivalente.

## Métricas finais

| Verificação | Resultado |
|---|---|
| JUnit | 80 testes aprovados; zero falhas, erros ou ignorados. |
| JaCoCo | 217/217 linhas, 74/74 branches, 47/47 métodos; 11/11 classes instrumentadas, sem itens perdidos. |
| PIT | 64/64 KILLED; zero sobreviventes, não cobertos, timeouts, não viáveis ou erros. |
| Vitest | 31 testes frontend/contrato aprovados. |
| Istanbul | 100% das linhas/statements/funções aplicáveis; branches 0/0 da função mínima, conforme relatório nativo. |
| StrykerJS | 5/5 Killed, sem erro ou timeout. |
| Verificação estrita de relatórios | 2 testes aprovados; exige relatórios não vazios e todos os estados KILLED/Killed. |
| Arquitetura | ArchUnit e Dependency Cruiser aprovados; teste de falha continua bloqueando dependência HTTP. |
| Estilo e análise | Spotless, javac -Xlint:all/-Werror e ESLint aprovados. |
| Dependências | Enforcer e npm ls --all aprovados; npm audit reportou zero vulnerabilidades. Isso não é análise CVE completa das dependências Java. |

PIT reporta 218/218 linhas para suas classes mutadas; JaCoCo reporta 217/217 pelo seu modelo nativo. São métricas de ferramentas distintas, ambas integrais; não foram ajustadas para forçar números iguais. Os métodos gerados de records/enums seguem o tratamento nativo das ferramentas aprovadas, sem exclusão manual.

## Casos positivos, negativos e concorrentes

Há exemplos reais e executáveis em MetadataUsageTest: registro por anotação, exclusão de password, componente currency por contributor, override contextual currency-brl sem alterar o cache e registro externo de LegacyDTO sem anotação. PropertyIntrospectorTest exercita JavaBeans herdados, booleanos, setters sem leitura, getters estáticos, record com accessor que lança e BeanInfo customizado cuja construção lançaria erro. Também testa diretamente a classificação de leitores ausentes, estáticos e de instância. TypeInferenceTest cobre os tipos suportados, desconhecidos e enum sem inicialização.

ResourceRegistryTest usa latches/futuros, sem sleep: 16 consultas concorrentes publicam uma única construção, 16 contextos mantêm componentes distintos e 16 registros concorrentes produzem um aceite e 15 rejeições. Também verifica aliases/registries independentes, retry após falha, listas/conjuntos/mapas copiados, inputs inválidos, nulls de extensões, restauração proibida e alteração indevida de ID/tipo/nullabilidade/opções.

MetadataInstrumentationTest usa relógio determinístico para duração/resultado e preserva a exceção original quando o observer falha. OpenTelemetryCompatibilityTest comprova a ponte com API noop e atributos sem contexto/tenant, sem configurar SDK ou coletor.

## Provas negativas dos gates

Cada comando deliberadamente violado deve falhar pelo diagnóstico esperado, dentro de cópia temporária. A saída 0 do harness indica sucesso da prova, não aprovação de código defeituoso. Os fontes e relatórios válidos originais foram preservados.

| Cenário | Saída do comando violado | Bloqueio confirmado |
| `java-tests` | 1 | Sim |
| `java-coverage` | 1 | Sim |
| `java-mutation` | 1 | Sim |
| `java-architecture` | 1 | Sim |
| `java-style` | 1 | Sim |
| `java-dependencies` | 1 | Sim |
| `metadata-exclusions` | 1 | Sim |
| `metadata-contributor-names` | 1 | Sim |
| `metadata-configurator-security` | 1 | Sim |
| `metadata-defensive-copy` | 1 | Sim |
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

Os quatro novos cenários retiram a exclusão antes dos contributors, aceitam renomeação indevida, contornam validação de configurator e substituem cópia defensiva por wrapper de lista mutável. As asserções detectam essas regressões. O cenário java-mutation continua bloqueando testes enfraquecidos mesmo com todas as linhas executadas; o critério não foi relaxado porque o módulo cresceu. Os cenários de relatório continuam rejeitando timeouts simulados.

## Medição exploratória de cache

Uma execução instrumentada pelo JaCoCo, com record de um campo, sem warmup controlado de JVM:

| Medida | ns |
|---|---:|
| Primeira consulta no registry | 511572 |
| Warm p50 (100 consultas) | 3519 |
| Warm p95 | 11586 |
| Warm p99 | 40185 |

Uma construção e a mesma instância estática em todas as consultas foram verificadas. Esses dados são exploratórios desta execução, não orçamento de performance nem benchmark de startup; não há afirmação de ganho universal ou comparação estatística com build time.

## Documentação e pendências

ADRs 020–022 foram escritos antes da implementação e continuam propostos como APIs definitivas. ADR-019 registra a aprovação da baseline experimental; ADR-017 conserva histórico e autorização posterior. README, índice de ADRs, catálogo de módulos, roadmap e OPEN_DECISIONS foram atualizados. METADATA_ENGINE.md contém o contrato detalhado e exemplos.

Permanecem fora da etapa: REST, autorização HTTP, Jackson/JPA/Jakarta Validation, generics/objetos aninhados, labels/layouts/i18n completos, frontend de metadados, exporters e tracing distribuído. Callbacks são código confiável da aplicação e devem ser puros/thread-safe; não se isolam efeitos externos intencionais nem erros fatais de JVM. Nomes estão restritos ao subconjunto ASCII experimental e a sensibilidade de campos depende da classificação explícita do consumidor.

A análise CVE Java completa, CI remota, matriz multiplataforma, versões visuais definitivas e identidade pública continuam pendentes. Nenhuma conformidade WCAG visual é declarada por esta etapa de backend. A etapa 3 e publicação permanecem sem autorização.

Artefatos locais: `reports/metadata-quality.log`, `reports/metadata-gates.log`, `reports/gate-probes/results.json`, XML/HTML JaCoCo/PIT em target e relatórios frontend em coverage/reports. A captura de console pela ferramenta pode abreviar trechos; XML/JSON/HTML oficiais são a fonte das contagens. Relatórios gerados permanecem ignorados pelo Git; este resumo registra a execução para revisão.
