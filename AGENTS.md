# Instruções para agentes de desenvolvimento

## Fonte de verdade

Leia primeiro README.md, docs/architecture/VISION.md, docs/architecture/REQUIREMENTS.md, docs/architecture/ARCHITECTURE.md, docs/adr/README.md e docs/architecture/OPEN_DECISIONS.md. Consulte as diretrizes específicas da área antes de editar código. ADRs aceitos representam decisões conceituais vinculantes. Propostas não são autorizações para fixar APIs, dependências ou versões.

## Regras obrigatórias

- Preserve SOLID, Clean Code, KISS, DRY, YAGNI, composição, imutabilidade, separação de responsabilidades e inversão de dependências. Evite abstrações especulativas.
- Nomes de arquivos, diretórios, classes, métodos, variáveis e pacotes em inglês; documentação e comentários necessários em português brasileiro formal. Priorize código autoexplicativo.
- Use Reflection First e Convention over Configuration; não replique informações já disponíveis no Java, Jakarta ou Jackson. Permita configuração externa sem anotações próprias.
- Núcleos independentes de frameworks visuais, persistência, clientes HTTP, gerenciadores de estado e fornecedores de telemetria. Adote adaptadores e extensões.
- Preserve o contrato versionado e a autonomia do frontend para regras puramente locais. Nunca delegue segurança ou validações autoritativas ao navegador.
- Não exponha classes não registradas, propriedades excluídas, credenciais ou dados sensíveis. Não use execução arbitrária de expressões.
- Instrumente operações relevantes de forma opcional, interoperável com OpenTelemetry; assegure acessibilidade WCAG 2.2 AA como objetivo desde a primeira versão.
- Toda funcionalidade deve ter testes verificáveis. Exija 100% de linhas, branches, métodos/funções conforme métricas aplicáveis, e 100% de mutantes não equivalentes eliminados. Não desative verificações, não maquie relatórios, não exclua código sem aprovação explícita.
- Teste casos positivos, negativos, limites e concorrência quando aplicável; execute o build e os gates disponíveis. Informe exatamente comandos, resultados, limitações e falhas.
- Não fixe versões, coordenadas públicas, licenças de terceiros ou linguagem de expressões sem evidência e decisão apropriada. Não adicione dependências desnecessárias.
- Não publique, crie releases, altere permissões nem envie segredos sem instrução explícita do mantenedor.

## Fluxo por tarefa

1. Identifique requisito e ADR relacionados; delimite escopo e critérios de aceite.
2. Inspecione o repositório e reutilize soluções existentes. Quando a decisão estiver pendente, proponha alternativas ou PoC isolada; registre a situação.
3. Implemente incremento pequeno, preferencialmente com TDD; escreva testes significativos e documentação.
4. Execute gates, revise segurança, acessibilidade, performance e contratos. Não declare conclusão se qualquer requisito não tiver sido verificado.
5. Relate alterações, testes e decisões que precisem de revisão. Atualize requisitos/ADR apenas quando autorizados; uma decisão substituída deve conservar histórico.
