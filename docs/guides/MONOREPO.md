# Desenvolvimento no monorepo

A etapa 4.1 reorganiza somente os caminhos físicos. [ADR-031](../adr/ADR-031.md) e [resultados](../reports/MONOREPO_RESTRUCTURE_RESULTS.md) registram a decisão, os gates e as limitações. Versões continuam na baseline experimental aprovada, sem mudança de API ou contrato.

## Preparação e execução integrada

Pré-requisitos preservados: Java 21, Node 24.19.0, npm 11.17.0, Python 3 e Chromium do Playwright. A primeira instalação precisa de rede. Na raiz:

```sh
npm run setup
npm --prefix typescript exec -- playwright install chromium
npm run quality
npm run prove:gates
```

`setup` executa npm ci com scripts de instalação desativados no diretório canônico typescript e prepara o vínculo gerado node_modules da raiz. O vínculo permite que examples e tests/e2e resolvam os mesmos pacotes, inclusive React, sem uma segunda instalação. A preparação é idempotente e recusa substituir diretórios ou vínculos inesperados. Se já houver uma instalação antiga na raiz, preserve-a/mova-a antes da preparação; a ferramenta não a remove automaticamente. Não executar npm install na raiz para criar outra árvore.

O package.json raiz contém somente orquestração. O único manifest com dependências de ferramentas e o único package-lock.json estão em typescript. Os manifests dos pacotes e exemplos preservam nomes, versões e peers. Não usar force, legacy-peer-deps ou skipLibCheck.

`quality` executa testes da preparação local, Maven clean verify, auditoria Java, verificação TypeScript, verificação estrita de relatórios PIT/Stryker e E2E. `prove:gates` injeta violações em cópias temporárias e exige falha específica de cada gate; não modifica as fontes originais. Os relatórios compartilhados são gerados em reports na raiz.

## Java independente

```sh
cd java
sh ./mvnw -B -ntp clean verify
```

Não exige Node/npm. Maven compila os seis módulos e rest-demo, testa arquitetura, segurança e HTTP real, verifica estilo/dependências, cobertura e mutação. Os artefatos continuam nos diretórios target nativos. A auditoria externa Java faz parte da orquestração compartilhada (`npm run audit:java` na raiz), usando o inventário java/target/bom.json; não é requisito de compilação das bibliotecas. Falha de rede bloqueia a auditoria.

## TypeScript independente

```sh
cd typescript
npm ci --ignore-scripts
npm run prepare:paths
npm run verify
```

Não exige Java/Maven. `verify` executa lint, arquitetura, build das bibliotecas e dos exemplos TypeScript/Vite, testes/cobertura, mutação, auditoria e integridade da árvore npm. Os comandos de build/teste preparam o vínculo automaticamente. Os testes que auditam relatórios Java e o E2E completo pertencem à verificação integrada e exigem seus respectivos artefatos.

As configurações físicas ficam em typescript. Vitest trabalha a partir da raiz canônica para consumir fixtures compartilhadas; Stryker também usa essa raiz para incluir os fontes de visual-demo fora do workspace. Playwright usa tests/e2e e backend real com frontend compilado. Nenhum schema foi duplicado.

## Demonstração

Depois de `npm run quality`, na raiz:

```sh
export GENESIS_DEMO_PASSWORD='defina-uma-senha-local'
npm run demo
```

Abrir http://127.0.0.1:8080 e autenticar com usuário demo e a senha definida no servidor. A senha não é incorporada ao bundle. É possível alternar adaptador e idioma, editar duas instâncias isoladas e demonstrar validação local. O gate E2E usa porta 8091, senha efêmera e não reutiliza servidor existente.

## Navegação e artefatos

- java: módulos Maven e Wrapper.
- typescript/packages: bibliotecas independentes e adaptadores.
- contracts: fontes canônicas poc-1, poc-2 e poc-3, sem alteração.
- examples: aplicações consumidoras; tests/e2e: integração no navegador.
- tools/security e tools/quality: auditoria e gates compartilhados.
- docs/architecture, docs/adr, docs/guides, docs/reports e docs/screenshots: documentação permanente.

.gitignore e .vscode/settings.json ocultam somente artefatos gerados. docs/reports permanece visível. Não foi criado workspace VS Code com raízes sobrepostas, pois repetiria entradas da raiz; a pasta única permite navegar todas as fontes e evidências.

Relatórios atuais: java/*/target/site/jacoco, java/*/target/pit-reports, examples/rest-demo/target, typescript/coverage, reports/mutation, reports/security, reports/gate-probes e reports/playwright. typescript/dependency-tree.json é inventário gerado. Não confundir esses relatórios regeneráveis com os registros históricos permanentes em docs/reports.

Linux é a plataforma verificada. Windows, junctions e outros sistemas continuam pendentes. A reorganização não elimina as pendências de React/Ant Design, contraste inconclusivo, leitores de tela e compatibilidade experimental. Não há publicação nem etapa 5.
