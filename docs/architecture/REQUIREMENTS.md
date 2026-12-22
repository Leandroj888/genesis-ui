# Requisitos

Status **A**: aprovado conceitualmente; **P**: proposta técnica a validar. Prioridade de implementação não altera o compromisso arquitetural. Os IDs são referências editoriais desta consolidação.

| ID | Status | Requisito e critério verificável |
|---|---|---|
| FR-01 | A | Registrar explicitamente classes/records/DTOs/entidades por anotação ou configuração externa; recursos não registrados não são acessíveis. |
| FR-02 | A | Identificador opcional em @UiResource; na ausência usar nome da classe por convenção. Detectar colisões; normalização lowerCamelCase ainda P. |
| FR-03 | A | Extrair tipos, genéricos, objetos aninhados e metadados existentes via contributors. Suportar JPA, incluindo embeddables, IDs compostos e relacionamentos, sem exigir JPA no core. |
| FR-04 | A | Permitir configurators globais, por recurso e contextuais; ajustar resultado após reflection e manter isolamento entre requisições. |
| FR-05 | A | Inferir componentes semânticos padrão; permitir seleção por anotação, configuração e registro/substituição pelo frontend. |
| FR-06 | A | Starter Spring Boot disponibiliza estrutura por REST JSON independente da API de negócio; contrato e API versionados. |
| FR-07 | A | Regras declarativas por anotação/configurator; execução local sem HTTP, com grafo e reavaliação apenas dos afetados. |
| FR-08 | A | Campos ocultos: PRESERVE, CLEAR, EXCLUDE (default proposto e aceito no fluxo); distinguir ausência de valor e null. |
| FR-09 | A | Expressões, funções padrão, fórmulas declaradas em Java e funções registradas no frontend; dependências automáticas; precisão adequada, sem código arbitrário. |
| FR-10 | A | Eventos com ações locais, remotas, handlers backend e customizadas; composição sequencial, paralela e condicional, hooks, cancelamento e debounce. |
| FR-11 | A | Layout automático, por anotação e configurator, com override visual no frontend; componentes estruturais substituíveis. |
| FR-12 | A | Data sources automáticas (enum inclusive), declarativas e customizadas; fontes dependentes, mapeamento, paginação, pesquisa, cache e cancelamento. |
| FR-13 | A | I18n híbrido, chaves inferidas, dicionários globais e por recurso, providers, fallback e diagnóstico de ausência. Valores canônicos independentes de idioma. |
| FR-14 | A | Múltiplas views por recurso e tipo, metadados comuns com overrides e composição de diferentes recursos; ViewRegistry. MVP FORM, TABLE, DETAIL, FILTER. |
| FR-15 | A | Estado isolado por instância, reativo e independente da UI; valores atuais/originais, dirty/touched/valid/pending, origem, reset, aviso e payload parcial. |
| FR-16 | A | Inferir Jakarta Validation quando traduzível; expressões, validadores locais/globais, estratégias de disparo, i18n e erros de API adaptáveis. |
| FR-17 | A | Excluir metadados sensíveis, autorização contextual, integração com segurança existente e proteção que frontend não pode reverter. |
| FR-18 | A | Observabilidade opcional via padrões OpenTelemetry sem impor destino ou fornecedor. |
| FR-19 | A | Metadados e contratos de componentes acessíveis, inclusive em alterações dinâmicas, layouts e mensagens traduzidas. |
| FR-20 | P | Geração em build time ou híbrida com mesmo contrato; decisão após comparação com runtime e cache. |

## Requisitos não funcionais

| ID | Requisito | Evidência |
|---|---|---|
| NFR-01 | SOLID, Clean Code, independência tecnológica | Testes de arquitetura e revisão de fronteiras. |
| NFR-02 | 100% de cobertura de linhas, branches e métodos/funções aplicáveis | Relatórios por módulo e gates bloqueantes; exceções somente aprovadas. |
| NFR-03 | 100% de mutantes não equivalentes eliminados | Relatório de mutação, análise documentada e aprovada de equivalências. |
| NFR-04 | Segurança por padrão | Testes de autorização, isolamento, expressão e exposição. |
| NFR-05 | WCAG 2.2 AA como objetivo obrigatório | Testes automatizados e avaliação manual; não alegar certificação. |
| NFR-06 | Performance mensurável, cache seguro, reatividade localizada | Benchmarks cold/warm e regressão; orçamento numérico ainda pendente. |
| NFR-07 | OpenTelemetry, privacidade e independência de fornecedor | Instrumentação desligável e testes sem coletor, de correlação e ausência de dados sensíveis. |
| NFR-08 | Contratos versionados e compatibilidade | Fixtures cross-language, teste de incompatibilidade e política de evolução. |
| NFR-09 | Developer Experience e governança open source | Exemplos de instalação, extensão, contribuição e release reproduzível. |

## Fora do MVP

Undo/redo, histórico local, autosave e rascunhos; views TREE, KANBAN, DASHBOARD e outras especializadas; gerador em compilação. A discussão inicial não fixou a distribuição de todos os demais recursos entre entregas intermediárias; consultar roadmap.

## Rastreabilidade incremental — etapa 3

FR-06 implementado no subconjunto das três operações GET com form; FR-01/02/04/17 integrados a registros e extensões Spring explícitos; FR-03/05 com tipos canônicos e componentes existentes, sem JPA/objetos aninhados; FR-12/13 com enum canônico e labels preparadas, sem data source remoto ou tradução completa; FR-18 com ponte OpenTelemetry opcional. FR-08 distingue presença/null no contrato, sem fluxo de dados. FR-14 limitado à view form, sem ViewRegistry. NFR-01/02/03/04/07/08/09 verificados pelos gates e testes descritos em [REST_RESULTS.md](../reports/REST_RESULTS.md). NFR-05 permanece objetivo dos futuros adaptadores visuais; NFR-06 mantém observações cold/warm, sem orçamento de performance público. Esta rastreabilidade não altera requisitos aprovados nem declara engines futuros implementados.

## Rastreabilidade incremental — etapa 4

FR-05: registry genérico com padrões, registro e substituição; FR-11: fluxo vertical automático e demonstração responsiva; FR-13: labels/opções/mensagens pt-BR/en e provider customizável, sem alterar enums; FR-15: snapshots por instância, valores/erros/dirty/reset/validated, sem engine completo; FR-16: NotEmpty em String/Default com corpus Jakarta/TypeScript; FR-18: obtenção/renderização opcionais sem dados pessoais; FR-19: associação, teclado/foco, erros e axe nos adaptadores, com avaliação humana pendente explicitamente. FR-06/17 preservados pelo Starter real, autorização e exclusões. NFR-01/02/03/04/07/08/09 possuem evidências em [VISUAL_RESULTS.md](../reports/VISUAL_RESULTS.md). NFR-05 continua objetivo, sem certificação, e NFR-06 não fixa orçamento público. Demais engines e views continuam fora deste incremento.

## Registro estrutural da etapa 4.1

O mantenedor aprovou a etapa 4 e autorizou a reorganização do monorepo. [ADR-031](../adr/ADR-031.md) organiza Java e TypeScript com builds autônomos e contratos compartilhados, preservando APIs, versões experimentais, segurança e gates. Comandos vigentes em [MONOREPO.md](../guides/MONOREPO.md); resultados e pendências em [MONOREPO_RESTRUCTURE_RESULTS.md](../reports/MONOREPO_RESTRUCTURE_RESULTS.md). A revisão de tradução é um incremento anterior à movimentação. Nenhuma decisão tecnológica pendente foi promovida a definitiva; etapa 5 e publicação permanecem não autorizadas.
