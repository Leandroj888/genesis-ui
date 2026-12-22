# Resultados locais — etapa 3: Contrato e REST

> Registro histórico: os caminhos físicos e comandos abaixo correspondem à etapa original. A organização vigente e o mapeamento estão no [relatório da etapa 4.1](MONOREPO_RESTRUCTURE_RESULTS.md).

Execução em 21/12/2026, Linux, Java Temurin 21+35, Maven Wrapper/Maven 3.9.16, Node.js 24.19.0 e npm 11.17.0. O mantenedor autorizou apenas a etapa 3. APIs e versões desta etapa continuam experimentais; não há publicação ou promessa de suporte entre versões Boot.

## Entrega

- SchemaGenerator independente de Spring/Jackson: envelope canônico imutável, componentes semânticos, enums e labels preparados para tradução; nenhuma leitura de dados de instâncias.
- MetadataJsonCodec separado: Jackson 3 e validação de schemas fixos 2020-12, incluindo unicidade semântica de nomes/opções e erros genéricos.
- Autoconfiguração Servlet e Starter: registro declarativo de classes/exclusões e programático por beans; contributors/configurators ordenados; prewarm estático e falha de startup em configuração incompatível.
- Três GETs v1: catálogo autorizado, estrutura do recurso e view form. Contexto obtido exclusivamente da autenticação do servidor; default deny, 401 sem identidade confiável e 404 indistinguível para recurso negado/desconhecido ou view inexistente.
- Exclusões preservadas no pipeline e em labels/metadados derivados; nenhum cache contextual ou resposta compartilhada. Headers no-store/private, Vary e nosniff; RFC 9457 sanitizado nos erros do adaptador.
- Cliente HTTP injetável no core frontend, sem React/AJV, com cancelamento, restrição de caminhos e classificação de falhas; decoder AJV em módulo próprio.
- Demonstração Boot com autenticação padrão Spring Security, senha externa e nenhuma implementação de autenticação proprietária. JAR reempacotado com JarLauncher/Start-Class verificados; testes iniciam servidor HTTP real pela aplicação.
- Ponte OpenTelemetry API sem SDK obrigatório: spans correlacionados e métricas sem informações pessoais. Testes em memória e execução noop.
- Inventário CycloneDX e consulta OSV com paginação; falha de consulta ou inventário e qualquer achado bloqueiam o gate. Auditoria npm preservada.

Estrutura, classes principais, exemplos de registro, cliente e responsabilidades: [REST_CONTRACT.md](../guides/REST_CONTRACT.md). Contrato formal e endpoints: [OpenAPI](../../contracts/poc-2/openapi.json), [schema](../../contracts/poc-2/metadata.schema.json). ADRs [023](../adr/ADR-023.md), [024](../adr/ADR-024.md), [025](../adr/ADR-025.md) e [026](../adr/ADR-026.md) criados antes da implementação, como propostas definitivas e experimentos autorizados. Índice, requisitos, arquitetura, observabilidade, testes, roadmap, catálogo de módulos, documentação de contratos e pendências foram atualizados preservando histórico.

## Versões selecionadas e compatibilidade executada

| Componente | Versão | Evidência |
|---|---|---|
| Spring Boot e plugin de empacotamento | 4.2.0 | Matriz preliminar e aplicação real no reactor |
| Spring Framework / Security | 7.1.0 / 7.2.0 | BOM Boot, testes de contexto e HTTP |
| Jackson core/databind | 3.1.8 | Serialização, fixtures e contrato real |
| NetworkNT JSON Schema Validator | 3.0.9 | Java 21/Jackson 3, draft 2020-12 nas duas fases |
| OpenTelemetry API/SDK de teste | 1.68.0 | Noop, correlação, histograma e auditoria |
| JUnit nos adaptadores / core e contrato | 6.1.3 / 5.10.3 | Surefire e PIT reais |
| CycloneDX Maven plugin | 2.9.3 | SBOM 1.6 com 88 componentes, incluindo execução/testes |
| AJV | 8.20.0 | Draft 2020-12 em modo estrito; dependência já existente reutilizada |
| TypeScript / Vitest / Stryker | 5.9.3 / 5.1.2 / 10.2.0 | Build, testes e mutação |
| JaCoCo / PIT / integração JUnit | 0.8.14 / 1.19.1 / 1.2.3 | Gates de 100% por classe e estados KILLED |

Java 21, Maven Wrapper 3.3.4/Maven 3.9.16 e Node 24/npm permanecem baseline. React 18.3.1/Ant Design 4.24.16 não foram alterados. OD-20 e os detalhes de incompatibilidades/overrides em FOUNDATION.md permanecem para reavaliação antes dos renderizadores. O BOM Boot aplica-se a JSON/Spring/Starter/demo, sem dependência do core ou contrato em Boot. A dependência de teste OTel do core foi atualizada após o achado abaixo; nenhuma dependência de produção foi acrescentada ao core.

## Testes, cobertura e mutação

Valores da última execução limpa de `npm run quality`, com saída 0:

| Módulo Java | Testes | Linhas | Branches | Métodos | Mutantes eliminados |
|---|---:|---:|---:|---:|---:|
| genesis-core | 82 | 220/220 | 74/74 | 49/49 | 65/65 |
| genesis-contract | 3 | 41/41 | 11/11 | 10/10 | 8/8 |
| genesis-json | 7 | 48/48 | 15/15 | 10/10 | 10/10 |
| genesis-spring-boot-autoconfigure | 10 | 111/111 | 26/26 | 37/37 | 43/43 |
| genesis-spring-boot-starter | 1 | N/A | N/A | N/A | N/A |
| rest-demo | 1 | 23/23 | 2/2 | 14/14 | 11/11 |
| Total aplicável | 104 | 443/443 | 128/128 | 120/120 | 137/137 |

Starter é exclusivamente composição sem classes de produção; o teste verifica dependências/importação e ausência de configuração de autenticação no seu classpath. A demonstração consome sua autoconfiguração efetivamente. Não se excluiu código de produção para obter métricas. Os limites JaCoCo são aplicados a cada classe, não apenas aos totais desta tabela. Filtros padrão das ferramentas para código gerado pelo compilador permanecem, sem exclusões customizadas ou equivalências dispensadas.

Frontend: **42 testes**, mais **2 testes** de integridade dos relatórios. Cobertura por arquivo de produção executável: **62/62 statements, 40/40 branches, 13/13 funções e 48/48 linhas**, todos em 100%. Stryker: **150/150 Killed**, sem sobreviventes, sem cobertura ausente, sem timeouts ou erros. Distribuição: decoder 54, cliente HTTP 91 e compatibilidade histórica 5. Java também não possui estados diferentes de KILLED nos relatórios finais.

Casos verificados: tipos canônicos e CUSTOM inválido, imutabilidade, fixtures positivas/negativas, ausência/null, versões incompatíveis, campos desconhecidos e duplicados, enum duplicado, máximo de 100 campos/opções e excedente de 101, startup inválido, registro declarativo/programático, extensão por beans, backoff, aplicação não Servlet, autenticação ausente/incompleta/anônima, política negada, tentativa de forjar contexto, erro sanitizado, HTTP real, media type incorreto, JSON inválido, IDs divergentes, cancelamento e rede. Sessenta tarefas concorrentes compartilham serviço/codec/registro com contextos distintos, verificando resposta e snapshot original. A telemetria verifica correlação, segundos, status e ausência de dados sensíveis, além de funcionar sem SDK/coletor.

Relatórios gerados localmente: `backend/*/target/site/jacoco/`, `backend/*/target/pit-reports/`, equivalentes em `examples/rest-demo/target/`, `coverage/`, `reports/mutation/`, `reports/stage3-summary.json`. A verificação adicional exige o relatório de mutação de cada módulo de código e recusa qualquer estado diferente de KILLED; não aceita timeout como eliminação.

## Gates e evidências negativas

`npm run prove:gates` terminou com saída 0: **22/22 violações detectadas e bloqueadas**, em cópias temporárias. Cada comando adulterado retornou erro e o marcador específico esperado, evitando confundir falha de ambiente com bloqueio correto.

| Grupo | Violações comprovadas |
|---|---|
| Java | Asserção incorreta; linha sem teste; teste enfraquecido; dependência arquitetural proibida; estilo; dependência de produção indevida |
| Metadados | Exclusão removida; contributor renomeando campo; segurança de configurator removida; cópia defensiva quebrada |
| TypeScript | Asserção incorreta; função sem cobertura; teste enfraquecido; import HTTP no core; eval; erro de tipo; dependência ausente |
| Relatórios | Timeout forjado no relatório frontend e no backend |
| REST | Default deny alterado para permitir; autorização de recurso invertida |
| Contrato | Versão da fixture histórica adulterada |

Comandos e saídas detalhadas estão em `reports/gate-probes/results.json` e respectivos `.log`. Nenhum gate foi desativado ou teve threshold reduzido. Os probes Java direcionam o módulo core para testar seus gates isoladamente, sem depender da auditoria online do agregador; os probes REST usam autoconfiguração com seus módulos necessários. O gate integral real continua percorrendo todo o reactor e a auditoria.

## Auditoria de dependências

A primeira consulta OSV retornou erro de gate (saída 1): OTel API 1.57.0 usado apenas nos testes antigos apresentava GHSA-ccrj-gw8r-854m e GHSA-rcgg-9c38-7xpx. O ADR-026 preserva as fontes e versões corrigidas. Atualizado para 1.68.0, sem suppressions ou allowlist de vulnerabilidades. O relatório anterior foi conservado em `reports/security/java-audit-before.json`.

Última consulta real: `reports/security/java-audit.json`, data UTC registrada no arquivo, **82 coordenadas públicas Maven verificadas, zero achados**. Os 6 componentes locais do SBOM não são consultados em banco público. Apenas PURLs/versões públicos são enviados, sem fontes, credenciais ou configuração da aplicação. O harness também testa resposta incompleta/inválida, indisponibilidade, paginação repetida e lote com mais de 80 componentes; todos falham fechados quando necessário. `npm audit --audit-level=moderate`: **0 vulnerabilidades**. `npm ls --all --json`: saída 0.

Esse resultado é uma consulta datada ao banco OSV e npm, não garantia de ausência universal de vulnerabilidades. Dependências transitivas internas de todos os plugins de build, CI remota e outros sistemas operacionais não estão integralmente auditados por esse inventário; permanecem pendências explícitas. O CycloneDX emite avisos de keywords `meta:enum` e `deprecated` no próprio validador de SBOM. O PIT informa ausência de plugin comercial opcional para Spring; o PIT padrão executou os testes e gates sem necessitá-lo. Não adicionar dependência comercial desnecessária.

## Requisições e respostas reais verificadas

DemoTest inicia a aplicação em porta efêmera, usando HttpClient JDK e autenticação Basic da cadeia padrão Spring. Sem credenciais, mesmo com `X-Roles` e query forjados: 401. Nos três caminhos autenticados: 200, headers de isolamento e nenhum campo password/classe Java. As duas respostas de estrutura são comparadas integralmente, como árvores JSON, à fixture compartilhada customer.json. O teste do adaptador verifica contexto reader/admin concorrente e campos derivados/excluídos.

```http
GET /api/ui/v1/resources
Authorization: Basic <credencial fornecida pela aplicação>
Accept: application/json

HTTP/1.1 200
Content-Type: application/json
Cache-Control: no-store, private
Vary: Authorization, Cookie
X-Content-Type-Options: nosniff

{"schemaVersion":"poc-2","resources":["customer"]}
```

`GET /api/ui/v1/resources/customer` e `/customer/views/form` retornam a [resposta completa compartilhada](../../contracts/poc-2/fixtures/customer.json): campos creditLimit (decimal/currency), name (string/text) e status (enum/select), com labels e opções ACTIVE/INACTIVE. Não há password ou referência/label derivada dela. A ordem dos membros de objetos JSON não constitui contrato.

```http
GET /api/ui/v1/resources/private
Authorization: Basic <credencial fornecida pela aplicação>

HTTP/1.1 404
Content-Type: application/problem+json
Cache-Control: no-store, private

{"type":"about:blank","title":"Not Found","status":404,"code":"metadata.not-found"}
```

Os erros anteriores ao controller, como rejeição pela cadeia de autenticação da demonstração, são controlados pela aplicação; não se afirma que todos usam o advice Genesis. Instruções executáveis de inicialização/curl e uso de registros/cliente constam em REST_CONTRACT.md.

## Comandos de preparação, diagnóstico e verificação

Comandos de verificação relevantes executados, além de leituras `rg`/`cat` e edições locais:

```sh
# Na matriz isolada /tmp/genesis-rest-matrix, antes dos manifests:
mvn -B -ntp clean test org.pitest:pitest-maven:mutationCoverage org.cyclonedx:cyclonedx-maven-plugin:2.9.3:makeAggregateBom -DincludeTestScope=true -DoutputFormat=json
# No projeto:
npm install --ignore-scripts
./mvnw -B -ntp -pl backend/genesis-core,backend/genesis-contract,backend/genesis-json -am spotless:apply test
./mvnw -B -ntp -pl backend/genesis-spring-boot-autoconfigure -am spotless:apply test
./mvnw -B -ntp spotless:apply test
./mvnw -B -ntp spotless:apply
./mvnw -B -ntp verify
./mvnw -B -ntp clean verify
./mvnw -B -ntp org.cyclonedx:cyclonedx-maven-plugin:2.9.3:makeAggregateBom
npm run build
npm run architecture
npm run lint
npm test
npm run mutation
npm run audit:java
npm run audit
npm run dependencies
npm run verify:reports
npm run quality
npm run prove:gates
git status --short
ls -ld .git
unzip -p examples/rest-demo/target/genesis-rest-demo-0.0.0-SNAPSHOT.jar META-INF/MANIFEST.MF
```

Durante o desenvolvimento houve falhas reais corrigidas: caminho de fixture não propagado pelo Surefire; expectativa incorreta de lowerCamelCase em testes; required condicional de opções incompatível com AJV estrito; resolução de workspace no analisador arquitetural; testes inicialmente colocados em src e movidos para test sem excluir produção; mutantes sobreviventes; método sintético de enum sem exercício; inventário inicialmente pulado por deploy desabilitado. Corrigir testes/configuração e simplificar condicionais redundantes resolveu os casos sem ignorar mutantes/código. O inventário usa explicitamente skipNotDeployed=false e skipAttach=true; deploy/install continuam desabilitados.

O sandbox bloqueou escrita no cache Maven e sockets de PIT/Stryker/Tomcat. As execuções necessárias foram repetidas com autorização da ferramenta, sem reduzir os testes. O gate final e os 22 probes terminaram com sucesso. O diretório .git permanece sem metadados utilizáveis e somente leitura; `git status --short` retornou 128 informando não ser um repositório. Não foi inicializado, removido, alterado ou publicado.

## Pendências e limites da conclusão

A conclusão é restrita ao experimento executado na matriz acima. Permanecem: outras versões Boot/AOT, contrato definitivo, tradução completa, objetos aninhados/genéricos/constraints, política numérica e temporal para valores de negócio, políticas de autorização de cada aplicação, avaliação visual WCAG, orçamento público de performance, auditoria integral de plugins e CI remota. OD-20 permanece aberta. Não foram implementados CRUD, engines ou renderizadores. Nenhuma alteração foi publicada e a etapa 4 aguarda autorização.
