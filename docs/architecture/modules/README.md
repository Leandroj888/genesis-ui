# Catálogo de módulos

Status: responsabilidades conceituais aceitas. Nomenclatura e granularidade físicas propostas.

## Metadata Engine e extensões

Reflection de classes, records, DTOs, propriedades aninhadas e genéricos; enriquecimento opcional por Jakarta Validation, JPA e Jackson. O @UiResource pode omitir o nome e o registro externo evita anotação obrigatória. @Embedded e @Embeddable representam composição; @EmbeddedId identifica chave composta. Relacionamentos exigem tratamento próprio: não expandir recursivamente entidades sem limite, nem fazer consultas implícitas. @Column representa restrição de persistência, não necessariamente validação do formulário. A política de nomes JSON, campos herdados e accessors precisa ser definida.

- MetadataContributor: camada extensível de descoberta e enriquecimento.
- MetadataConfigurator: customização programática após descoberta; fluent builder, inclusive caminhos aninhados.
- ContextualMetadataConfigurator: configuração por contexto isolado.
- ComponentResolver: inferência de identificadores semânticos (text, email, decimal, date, select, boolean etc.). Anotações/configurators podem indicar componente customizado.
- ComponentRegistry: mapa de implementações dos identificadores, defaults substituíveis e componentes personalizados; não transmitir código executável no schema.

## Rules Engine

Regras declaradas via anotações ou configurators, avaliadas no frontend: visibleWhen, requiredWhen, disabledWhen, readOnlyWhen, validWhen. Grafos de dependência reduzem reavaliações; condições podem reutilizar expressões. EXCLUDE preserva o valor oculto no estado e remove do payload; CLEAR apaga o estado conforme semântica de serialização a definir; PRESERVE mantém e envia. Uma exclusão na interface não representa autorização; ausência em PATCH não equivale a apagar. Definir conflitos, regras condicionais, propagação, ciclos e estados nulos.

## Expression Engine

Linguagem e parser a selecionar; representação estrutural validada, dependências automáticas, funções nativas, fórmulas matemáticas/textuais/lógicas/coleções/datas/nulos. Funções declarativas definidas no Java são transportadas como expressões, não bytecode; implementações customizadas são registradas no frontend. Escopos globais e locais aceitos; BUILT_IN/GLOBAL/RESOURCE/VIEW e precedência ainda propostas. Funções puras, argumentos e retornos tipados, precisão decimal, limitação de custo, detecção de recursão e proibição de eval. Reutilização pelos demais engines. Math.js é candidato, não obrigatório.

## Event Engine

Eventos de campo, form, tabela, view e ações, extensíveis. Ações locais, APIs existentes, handlers autorizados no backend e ações frontend personalizadas. Sequências, paralelismo, condições, beforeExecution/onSuccess/onError/onFinally; debounce, loading, erros, cancelamento e observabilidade. Evitar requisições em cálculos locais. A política de falhas, atomicidade e concorrência é pendente; mudanças posteriores devem impedir respostas obsoletas e ciclos.

## Layout Engine

Automático, anotação e configurator, com override visual frontend. Layouts responsivos e estruturais (grid, seção, abas, accordion, card, wizard etc.) extensíveis. Ordem e span são exemplos; grid de 12 colunas é proposta. Diferenciar estrutura do formulário e esquema de dados. Overrides não revogam restrições de segurança.

## Data Engine

Fontes inferidas, declarativas e personalizadas: enum, constantes, REST, estado, valores calculados, custom providers. Enum usa chaves i18n com valor canônico. DataSourceRegistry, seleção dependente por grafo, busca, paginação, mapeamento de campos, lazy loading, cache, cancelamento, debounce, erros e telemetria. Independente de cliente HTTP. Definir invalidação de seleção e chaves de cache por contexto.

## Internationalization Engine

Traduções de títulos, labels, placeholders, tooltips, validações, enums, opções traduzíveis, botões e estrutura. Dicionários globais e por recurso; providers e overrides frontend. Chave e fallback resolvidos independentemente do valor canônico. Formatação regional de datas/moedas/números sem conversão de moeda. Mudança de idioma sem nova consulta quando dicionário local disponível. Diagnóstico de chave ausente sem dados sensíveis. Convenções, precedência e distribuição a especificar.

## View Engine

Um recurso pode possuir diferentes views ou várias do mesmo tipo, com overrides e compartilhamento de metadados. Views compostas por recursos explicitamente registrados. ViewRegistry permite substituir e criar tipos. MVP: FORM, TABLE, DETAIL, FILTER; outras views evolutivas (CARD, TREE, KANBAN, DASHBOARD, CUSTOM). Definir escopos, composição e identidade de instâncias.

## State Engine

Store independente de UI com módulos de estado: metadata, form, validation, data, interaction, execution, view e context. Implementação default e adaptadores externos; snapshots imutáveis e assinaturas finas. Valores original/atual, dirty, touched, valid, pending; origens USER, EXPRESSION, ACTION, DATA_SOURCE, INITIALIZATION, SYSTEM, CUSTOM. Reset individual/completo, aviso de alterações e payload parcial (MVP); undo/redo, histórico, autosave e rascunhos depois. Histórico local não é auditoria autoritativa. Lotes e descarte evitam estado inconsistente e vazamentos.

## Validation Engine

Extrair Jakarta Validation quando houver equivalência semântica local. Validadores customizados locais/globais e expressões compartilhadas. Eventos ON_INIT, ON_CHANGE, ON_BLUR, ON_SUBMIT e MANUAL são proposta de API; separar execução da apresentação do erro. Reavaliar dependências afetadas; internacionalizar mensagens e adaptar erros de API (Problem Details candidato). Java regex, datas, grupos, restrições customizadas e precisão exigem verificação; validação real no servidor.

## REST Metadata API e integrações

Starter disponibiliza endpoints de estrutura versionados; controller utiliza registro, autorização, cache, configurators contextuais e internacionalização. API de negócio não é gerada nem substituída. Ver [contratos](../contracts/README.md).

## Observabilidade, segurança e acessibilidade

São responsabilidades transversais, verificadas em todos os módulos; consulte as respectivas diretrizes.

## Implementação experimental da etapa 2

O módulo genesis-core contém registro, modelos imutáveis, descoberta padrão, contributors/configurators, exclusões e instrumentação opcional conforme [METADATA_ENGINE.md](../../guides/METADATA_ENGINE.md). As demais responsabilidades deste catálogo continuam conceituais; não se afirmam engines completos ou integrações de persistência/HTTP já implementadas.

## Implementação experimental da etapa 3

SchemaGenerator em genesis-contract; MetadataJsonCodec em genesis-json; autoconfiguração, ResourceRegistration, MetadataAccessPolicy, MetadataContextSource, ContextualMetadataConfigurator, serviço/controller/advice e ponte OTel em genesis-spring-boot-autoconfigure; Starter somente compõe dependências. Cliente HTTP em typescript/packages/core e decoder AJV em typescript/packages/contract. Ver [REST_CONTRACT.md](../../guides/REST_CONTRACT.md). Engines e renderizadores conceituais deste catálogo não fazem parte dessa entrega.

## Implementação experimental da etapa 4

Registries, store, tradução e observer no core frontend; DynamicForm/useMetadata em genesis-react; controles em genesis-native/genesis-antd, sem dependência entre adaptadores. genesis-contract continua isolando AJV. A aplicação visual-demo é consumidora executável, servida pelo rest-demo na mesma origem. genesis-jakarta-validation é opcional e depende do core/Jakarta API, com provider da aplicação. Consultar VISUAL_POC.md; nenhum engine completo ou view adicional foi implementado.
