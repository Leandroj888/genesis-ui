# Registro de decisões arquiteturais

Status **Aceito (conceitual)**: confirmado nas discussões com o mantenedor; não significa que implementação ou assinaturas foram concluídas. IDs e agrupamentos são editoriais. As decisões técnicas em aberto constam em [OPEN_DECISIONS](../architecture/OPEN_DECISIONS.md).

| ADR | Decisão | Status |
|---|---|---|
| [001](ADR-001.md) | Metadata modular e extensibilidade | Aceito (conceitual) |
| [002](ADR-002.md) | Contrato REST desacoplado | Aceito (conceitual) |
| [003](ADR-003.md) | Componentes e layouts substituíveis | Aceito (conceitual) |
| [004](ADR-004.md) | Regras locais e dependências | Aceito (conceitual) |
| [005](ADR-005.md) | Expressões e funções extensíveis | Aceito (conceitual) |
| [006](ADR-006.md) | Eventos e ações | Aceito (conceitual) |
| [007](ADR-007.md) | Fontes de dados extensíveis | Aceito (conceitual) |
| [008](ADR-008.md) | Internacionalização híbrida | Aceito (conceitual) |
| [009](ADR-009.md) | Views múltiplas e compostas | Aceito (conceitual) |
| [010](ADR-010.md) | Estado isolado e reatividade | Aceito (conceitual) |
| [011](ADR-011.md) | Validação local e autoritativa | Aceito (conceitual) |
| [012](ADR-012.md) | Segurança por padrão | Aceito (conceitual) |
| [013](ADR-013.md) | Acessibilidade desde a primeira versão | Aceito (conceitual) |
| [014](ADR-014.md) | Observabilidade interoperável | Aceito (conceitual) |
| [015](ADR-015.md) | Qualidade e testabilidade integral | Aceito (conceitual) |
| [016](ADR-016.md) | Open source e distribuição | Aceito (conceitual) |
| [017](ADR-017.md) | Baseline e limites da fundação | Aceito para a PoC por orientação do mantenedor |
| [018](ADR-018.md) | Contrato experimental mínimo | Proposto; experimento autorizado |
| [019](ADR-019.md) | Toolchain e gates demonstráveis | Baseline experimental aprovada; padrão definitivo em aberto |
| [020](ADR-020.md) | Descoberta segura e modelo inicial | Proposto como API definitiva; experimento da etapa 2 |
| [021](ADR-021.md) | Cache e isolamento contextual | Proposto como API definitiva; experimento da etapa 2 |
| [022](ADR-022.md) | Instrumentação opcional do núcleo | Proposto como API definitiva; experimento da etapa 2 |

## Modelo para novas decisões

Use [ADR-TEMPLATE.md](ADR-TEMPLATE.md). Mantenha status Proposto, Aceito, Rejeitado ou Substituído; preserve histórico e relacione requisitos.

## Experimentos da etapa 3

| ADR | Proposta experimental autorizada |
|---|---|
| [023](ADR-023.md) | Matriz Spring Boot e fronteiras dos módulos |
| [024](ADR-024.md) | Contrato poc-2, API v1, OpenAPI e RFC 9457 |
| [025](ADR-025.md) | Integração segura com contexto e autorização Spring |
| [026](ADR-026.md) | Gates multimódulo e auditoria Java |

A autorização da implementação não aprova essas APIs como padrão definitivo.

## Experimentos da etapa 4

| ADR | Proposta experimental |
|---|---|
| [027](ADR-027.md) | Componentes, estado e integração React |
| [028](ADR-028.md) | Jakarta NotEmpty e contrato poc-3 |
| [029](ADR-029.md) | Matriz visual, navegador e acessibilidade |
| [030](ADR-030.md) | Correção do runtime Tomcat após gate de segurança |

A etapa 3 foi aprovada pelo mantenedor. As novas escolhas permanecem experimentais e não autorizam etapa 5 ou publicação.

## Organização estrutural da etapa 4.1

[ADR-031](ADR-031.md): organização autorizada do monorepo por ecossistema, builds autônomos, contratos canônicos e orquestração mínima. As versões continuam experimentais. Caminhos físicos anteriores nos registros históricos devem ser interpretados conforme o [mapeamento da migração](../reports/MONOREPO_RESTRUCTURE_RESULTS.md).
