# Roadmap

Sem datas ou estimativas definitivas. O plano abaixo organiza incrementos propostos, respeitando funcionalidades de MVP já aprovadas. Cada etapa deve cumprir as metas de qualidade aplicáveis.

| Etapa | Entregas | Critério de saída |
|---|---|---|
| 0 — Formalização | Visão, requisitos, ADRs, diretrizes, pesquisa de nome | Mantenedor revisa documentação e pendências. |
| 1 — Avaliação técnica | Toolchain, contrato v1 inicial, namespace, expressão, cache e segurança | ADRs necessários aceitos, alternativas testadas e plano reproduzível. |
| 2 — PoC vertical | DTO record/JavaBean, registro, metadata REST, schema, UI default e segundo adaptador visual mínimo | Geração de form sem anotação de campo; custom component; interoperabilidade e teste de troca de adaptador. |
| 3 — Núcleo backend | Contributors, configurators, validação, JPA/Jackson opcionais, cache e autorização | Metadata consistente, nested/embedded, exclusões e isolamento comprovados. |
| 4 — Núcleo frontend | State, registries, i18n, regras e Expressões, layouts, validação | Reatividade local sem rede, funções custom/declarativas, precisão, idioma e override. |
| 5 — Interação e MVP | Eventos, fontes de dados, FORM/TABLE/DETAIL/FILTER, composição e controle de alterações | Fluxos E2E, erros autorizados, cancelamento, payload parcial e acessibilidade verificada. |
| 6 — Estabilização | Benchmarks, documentação de consumo, CI, compatibilidade, segurança e pacote | 100% cobertura aplicável, mutantes não equivalentes eliminados, gates verdes, nome e namespace verificados pelo mantenedor. |
| 7 — Publicação futura | GitHub Releases, Maven Central, npm, GitHub Pages | Somente mediante autorização explícita, artefatos versionados e verificáveis. |

## Evoluções

Undo/Redo, histórico, salvamento automático, rascunhos; novos tipos de view, adaptadores de outros frameworks e bibliotecas, geração build time/híbrida conforme avaliação. Não implementar funcionalidades futuras antes de necessidade e critérios claros.

## Primeiro incremento recomendado

Registrar um CustomerDTO/record, inferir tipos e uma validação, produzir JSON e renderizar um formulário básico em um adaptador, sem criar CRUD. Demonstrar o caminho de extensão com componente customizado e uma tradução de enum. O objetivo é validar fronteiras e DX, não concluir todos os engines de uma vez. A seleção de React e Ant Design para a primeira PoC é proposta em razão do contexto técnico, e Bootstrap é candidato a segundo adaptador.

## Sequência operacional autorizada

O plano incremental aprovado para execução distingue a fundação (etapas 0/1), Metadados Seguros (etapa 2) e transporte REST (etapa 3). A numeração histórica da tabela conceitual acima não constitui autorização adicional. Após aprovar 0/1, o mantenedor autorizou somente Metadados Seguros; consultar METADATA_ENGINE.md e seus ADRs. Não avançar para REST, adaptadores visuais completos ou publicação sem nova autorização.

## Estado autorizado após a etapa 2

O mantenedor aprovou Metadados Seguros e autorizou exclusivamente a etapa 3 — Contrato e REST, delimitada em [REST_CONTRACT.md](../guides/REST_CONTRACT.md). A restrição anterior a endpoints permanece como histórico. Etapa 4, renderizadores e publicação continuam sem autorização. Resultados locais em [REST_RESULTS.md](../reports/REST_RESULTS.md).

## Estado autorizado após a etapa 3

O mantenedor aprovou Contrato e REST e autorizou exclusivamente a etapa 4 — PoC Visual, delimitada em VISUAL_POC.md. A sequência conceitual da tabela anterior permanece histórica. A etapa 5 e publicação continuam sem autorização.

## Registro estrutural da etapa 4.1

O mantenedor aprovou a etapa 4 e autorizou a reorganização do monorepo. [ADR-031](../adr/ADR-031.md) organiza Java e TypeScript com builds autônomos e contratos compartilhados, preservando APIs, versões experimentais, segurança e gates. Comandos vigentes em [MONOREPO.md](../guides/MONOREPO.md); resultados e pendências em [MONOREPO_RESTRUCTURE_RESULTS.md](../reports/MONOREPO_RESTRUCTURE_RESULTS.md). A revisão de tradução é um incremento anterior à movimentação. Nenhuma decisão tecnológica pendente foi promovida a definitiva; etapa 5 e publicação permanecem não autorizadas.
