# Observabilidade e desempenho

**Decisão aceita:** OpenTelemetry como padrão de interoperabilidade; instrumentação opcional, sem fornecedor implicado. A aplicação escolhe SDK, coletor, exportador (OTLP), sampling, retenção, dashboards e alertas. Correlacionar backend e frontend por W3C Trace Context; logs estruturados sem informações sensíveis. Não exportar automaticamente para terceiros.

## Operações observáveis (nomes de instrumentos candidatos)

| Operação | Medidas |
|---|---|
| Reflection / contributors / configurators | Duração e falhas por estágio |
| Geração do schema e serialização | Duração, tamanho e erros |
| Cache | Hits, misses, taxa e invalidações |
| HTTP / data sources / ações | Latência, erros, cancelamentos |
| Renderização / interatividade | Tempo de busca, montagem, atualização e prontidão |
| Rules / expressão / validação | Duração e falhas, reavaliações |
| I18n | Falhas de resolução por categoria, sem chaves sensíveis |

Instrumentar métricas, spans e logs sem duplicação. Métricas devem usar atributos de baixa cardinalidade e unidades documentadas; não coletar valores de campos, usuários, tokens, IDs dinâmicos ou respostas completas. Desabilitado deve funcionar normalmente; erros de observabilidade não podem interromper fluxo funcional. Configuração do exportador pertence à aplicação.

## Performance

Medir cold/warm, com/sem cache, DTO simples, nested DTO, grandes schemas, alterações dependentes e múltiplas views. Registrar ambiente, dataset, warmup, p50/p95/p99, throughput e memória, dimensionar impacto da instrumentação. Usar regressão comparável; limites após benchmark da PoC, não inventar metas absolutas. JMH, k6, Playwright e Lighthouse são candidatos.

## Pendências

Avaliar API OpenTelemetry direta ou integração por Micrometer Observation, evitando dupla instrumentação. Selecionar nomenclatura/semantic conventions, configuração, estratégia de sampling e correlação. Testar modo sem coletor, erro de exportação, atributos protegidos e custo.

## Ponte experimental da etapa 3

OpenTelemetryMetadataObserver fica no adaptador Spring, usando apenas API 1.68.0 em produção, sem SDK/exporter obrigatório. Expande descoberta/cache/contextualização com schema/serialize/rest. Spans correlacionados e histograma em segundos usam somente operation/successful; falhas recebem status ERROR sem exceção. A integração usa OpenTelemetry fornecido pela aplicação ou noop; MetadataObserver.none desliga a ponte. Testes SDK em memória são exclusivos dos testes. O teste do core foi atualizado de 1.57.0 para 1.68.0 após dois achados OSV, sem acoplar produção à API.

## Porta frontend da etapa 4

createUiInstrumentation transmite somente operação fixa, milissegundos e sucesso, com relógio injetável e falhas do observer isoladas. useMetadata mede obtenção; DynamicForm mede render até commit. Sem SDK/coletor/exportação JS obrigatórios. A aplicação pode adaptar essa porta à API OpenTelemetry; não se declara propagação W3C frontend completa. Detalhes e limites em VISUAL_POC.md.
