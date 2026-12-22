# Decisões técnicas pendentes

Estes itens requerem especificação, pesquisa ou prova de conceito. Não constituem rejeição de decisões conceituais já aceitas.

| ID | Questão | Avaliação necessária |
|---|---|---|
| OD-01 | Identidade pública e namespaces | Resolver risco de marca, verificar GitHub autenticado e controle Maven/npm. |
| OD-02 | Runtime, build time ou híbrido | Comparar início, cache, atualização contextual, AOT, possibilidade de geração estática. |
| OD-03 | Versões e build | Java/Spring Boot/Maven/Node/TypeScript; compatibilidade e módulos opcionais; monorepo e gerenciador frontend. |
| OD-04 | Modelo de metadados | Propriedades record/JavaBean, JPA access, herança, serialização Jackson, nomes, colisões, ordenação e profundidade. |
| OD-05 | Resolução e configurators | Precedência final, @Order, tipagem do builder, referências type-safe, configuração inválida e cache. |
| OD-06 | Contrato API | JSON Schema, OpenAPI, versionamento, URLs, tipos, null/ausente, decimal, timezone, Problem Details, política de erros. |
| OD-07 | Expression Engine | Math.js, CEL, JSON Logic, FEEL, JSONata e alternativas; segurança, tipos, AST/dependências, funções, equivalência Java/frontend, precisão. |
| OD-08 | Regras | Grafo/ciclos, composição e conflitos, semântica de hidden/readonly/disabled, defaults e CLEAR/PATCH. |
| OD-09 | Eventos | Handlers, mapeamento remoto, concorrência, cancelamento, erro parcial, retries, atomicidade e idempotência. |
| OD-10 | Layout e views | Grid e breakpoints, registro de estruturas, tipos e composição entre recursos, override. |
| OD-11 | Data sources | Cache, paginação/search, mapeamento, invalidação de seleção e política HTTP. |
| OD-12 | Internacionalização | Chaves, fallback, escopos, colisões de enums, distribuição, locale/cache, providers, ICU. |
| OD-13 | Estado | Biblioteca interna ou implementação, API de store, batching, igualdade, limpeza e semântica de payload parcial. |
| OD-14 | Validação | Matriz de equivalência Jakarta/JS, regex, grupos, datas, validadores, tratamento de erros. |
| OD-15 | Segurança | Contrato de autorização, integração Spring Security, filtros, política de campos sensíveis, cache e destinos permitidos. |
| OD-16 | Acessibilidade | Contrato de adaptadores e matriz WCAG/testes por componente/view. |
| OD-17 | Observabilidade | OpenTelemetry direta/Micrometer, nomes, atributos, propagação e benchmarks. |
| OD-18 | Toolchain de qualidade | JaCoCo/PIT e alternativas, Vitest/Stryker, testes de arquitetura, cobertura por módulo, CI e mutação equivalente. |
| OD-19 | Releases | Coordenadas válidas, signing, SBOM, proveniência, branches, matriz de suporte e publicação. |

Para cada decisão: evidências, alternativas, experimento pequeno, critérios de sucesso e aprovação do mantenedor. Registrar ADR novo ou atualizar status de proposta sem apagar histórico.

## Registro histórico das etapas 0 e 1 — antes da autorização seguinte

O [ADR-017](../adr/ADR-017.md) registra a baseline explicitamente autorizada. OD-02 adota runtime com cache estático imutável somente para a PoC; a estratégia definitiva continua aberta. OD-03 possui uma matriz experimental executada em [FOUNDATION.md](../guides/FOUNDATION.md), sem definir versão de Spring Boot ou matriz pública de suporte.

OD-06 possui um subconjunto experimental em [POC_CONTRACT.md](../guides/POC_CONTRACT.md) e no ADR-018, sem congelamento da API pública. OD-18 possui builds, testes e gates operacionais descritos no ADR-019; a análise CVE completa de dependências Java e a execução remota da CI ainda precisam ser avaliadas. As demais pendências e o histórico acima permanecem preservados. A etapa 2 não está autorizada.

## Autorização da etapa 2

O mantenedor aprovou a conclusão das etapas 0/1 e suas versões como baseline experimental, sem decisão definitiva de compatibilidade. Autoriza exclusivamente Metadados Seguros, sem REST ou etapa 3. Os ADRs 020–022 especificam os experimentos de OD-04/05/15/17 antes de implementação; suas APIs permanecem propostas, preservando os princípios aceitos.

**OD-20 — Reavaliar React e Ant Design antes dos adaptadores:** preservar a baseline e os detalhes de incompatibilidades/overrides em FOUNDATION.md; comparar versões atuais novamente com tipagem estrita, auditoria e testes reais. A aprovação experimental não é promessa de suporte duradouro. Não atualizar essas versões na etapa 2.

## Autorização da etapa 3 e estado atual

O mantenedor aprovou a etapa 2 e autorizou exclusivamente Contrato e REST. As limitações de autorização acima são históricas. ADRs 023–026 delimitam as escolhas experimentais antes da implementação; ver [REST_CONTRACT.md](../guides/REST_CONTRACT.md). OD-03 adota Boot 4.2.0 somente para esta matriz; OD-06/12/14 possuem contrato poc-2 sem congelamento público; OD-15 usa SecurityContext e default deny; OD-17 possui ponte OTel API; OD-18/19 incluem bibliotecas Java em SBOM e consulta OSV. A primeira auditoria encontrou duas vulnerabilidades na dependência de teste OTel 1.57.0 e motivou atualização para 1.68.0, sem exceções. Auditoria integral de plugins, versões alternativas, CI remota e todas as demais pendências não expressamente resolvidas permanecem abertas. OD-20 não foi alterada. A etapa 4 e publicação não estão autorizadas.

## Autorização e experimento da etapa 4

O mantenedor aprovou Contrato e REST e autorizou exclusivamente PoC Visual. ADRs 027–030 delimitam as escolhas experimentais. OD-20 foi reavaliada: React 19.3.1/Ant Design 6.7.4 reproduziram erro de tipos; mantida a baseline 18.3.1/4.24.16 com rc-tree 5.13.1 e correção experimental rc-select 14.16.8, comprovada por tipagem e navegador. A escolha definitiva continua aberta. OD-06 acrescenta poc-3 sem reescrever poc-2. OD-12 usa provider/dicionário/fallback; OD-13 possui store externo por instância; OD-14 suporta somente NotEmpty em String/Default; OD-16 possui axe/Chromium e registro de inspeção visual, com leitores de tela humanos pendentes. OD-17 mede obtenção/commit por porta sem fornecedor. O advisory Tomcat atualizado em 21/12/2026 motivou correção experimental 11.0.29 após matriz HTTP real. Consultar VISUAL_POC.md e [VISUAL_RESULTS.md](../reports/VISUAL_RESULTS.md). As versões/API não são definitivas. A etapa 5 e publicação não estão autorizadas.

## Registro estrutural da etapa 4.1

O mantenedor aprovou a etapa 4 e autorizou a reorganização do monorepo. [ADR-031](../adr/ADR-031.md) organiza Java e TypeScript com builds autônomos e contratos compartilhados, preservando APIs, versões experimentais, segurança e gates. Comandos vigentes em [MONOREPO.md](../guides/MONOREPO.md); resultados e pendências em [MONOREPO_RESTRUCTURE_RESULTS.md](../reports/MONOREPO_RESTRUCTURE_RESULTS.md). A revisão de tradução é um incremento anterior à movimentação. Nenhuma decisão tecnológica pendente foi promovida a definitiva; etapa 5 e publicação permanecem não autorizadas.
