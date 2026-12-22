# Estratégia de testes

**Obrigatório:** 100% das funcionalidades testáveis, 100% de linhas, branches e métodos/funções aplicáveis, 100% de testes aprovados e 100% dos mutantes não equivalentes eliminados, no backend e frontend. Não confundir cobertura com ausência de defeitos.

## Camadas

| Classe | Escopo e evidência |
|---|---|
| Unitário | Funções, resolvers, builders, operadores, caminhos e erros isolados. |
| Integração | Starter, contributors, registrar/extensões, cache e APIs. |
| Contrato | Fixtures Java/TypeScript compartilhadas, schema versionado e interoperabilidade, ausência/null e erros. |
| Arquitetura | Dependências permitidas, core independente e extensões substituíveis. |
| E2E | Fluxos de geração, edição, validação, tradução, ações, seleção e views. |
| Mutação | Validar que asserções detectam comportamentos defeituosos; classificar sobreviventes. |
| Segurança | Autorizações, expressão, cache, exposição e logging. |
| Acessibilidade | Semântica, teclado, foco, contraste, mensagens, avaliação manual. |
| Desempenho | Baselines reproduzíveis e regressões. |

## Matriz mínima de casos

- Metadata: records, classes, DTO aninhado, JPA opcional, embedded, relacionamento circular, exclusão e conflito de identificador.
- Configurators: precedência, isolamento concorrente, falha explícita e caminho inválido.
- Expressões/regras: ramo verdadeiro/falso, precisão decimal, nulos, ciclos, desconhecidos, custo excessivo, nenhuma rede para regra local.
- Eventos/dados: sequência, condições, timeout, cancelamento, paralelismo, versão obsoleta, mapeamento inválido, falha parcial.
- Estado/layout/views: duas instâncias independentes, dirty/reset/partial payload, origem e políticas de campos ocultos; responsividade e override sem ampliar permissões.
- I18n/validação: enum traduzido, fallback, tradução ausente, valor canônico, erro por campo, restrição Java não suportada e autorização server-side.
- Telemetria: sucesso/falha, desligada, sem SDK, cardinalidade e privacidade.

## Quality gates

Executar por módulo e no conjunto; não deixar cobertura agregada esconder módulos deficientes. Usar métricas disponíveis e documentar equivalência entre ferramentas. Arquitetura, lint, build, testes, cobertura, mutação, verificação de dependências e contratos devem bloquear conclusão em caso de falha. Exceções (ex.: código gerado comprovado ou mutantes equivalentes) exigem análise individual, justificativa rastreável, aprovação do mantenedor e escopo mínimo; não excluir código para obter números. Mutante sobrevivente, não coberto ou erro de execução não é automaticamente equivalente.

Ferramentas a avaliar: Java JUnit 5, Mockito, AssertJ, JaCoCo, PIT, ArchUnit, Testcontainers; TypeScript Vitest, Istanbul, Stryker, Testing Library, Playwright, Dependency Cruiser; axe-core, JMH, k6. TDD preferencial e pipeline desde o primeiro incremento são propostas de processo; publicação automatizada posterior.

## Definition of Done

Requisito e ADR respeitados; testes relevantes escritos; cobertura e mutação verificadas; todos os gates aprovados; segurança, acessibilidade e contratos revisados; documentação atualizada; comandos e resultados registrados. Quando uma verificação ainda não existe, relatar lacuna e não declarar conformidade.

## Gates da etapa 3

A mesma configuração JaCoCo/PIT é aplicada por classe a todos os módulos com código; Starter sem classes tem teste de composição. Relatórios de mutação de todos os módulos são obrigatórios e só admitem KILLED. Cliente/decoder TypeScript usam os mesmos limites por arquivo. Fixtures positivas, negativas e limítrofes compartilhadas verificam Java/TypeScript; HTTP real verifica o Starter com segurança padrão. Testes de concorrência verificam contextos distintos. CycloneDX inclui dependências Java de execução/teste; consulta OSV com paginação falha fechada, inclusive sem rede. npm audit permanece obrigatório. Probes temporários demonstram falhas reais sem modificar o projeto. Resultados em [REST_RESULTS.md](../reports/REST_RESULTS.md).

## Gates da PoC Visual

A cobertura por arquivo e mutação agora incluem todos os módulos frontend e fontes executáveis de visual-demo, inclusive bootstrap. Unitários DOM são complementados por Playwright/Chromium contra Boot real e axe. Relatórios de mutação incluem também genesis-jakarta-validation. CI prepara o navegador antes do gate. Probes adicionais retiram associação de label, compartilham stores e removem required inferido, exigindo falha específica. A prova negativa de mutação histórica direciona seu arquivo canário; o gate integral permanece sobre todos os fontes, inclusive mutantes estáticos. Resultados em [VISUAL_RESULTS.md](../reports/VISUAL_RESULTS.md).
