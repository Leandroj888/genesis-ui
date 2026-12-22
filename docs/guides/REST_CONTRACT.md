# Contrato e REST — experimento da etapa 3

Estado: implementação autorizada exclusivamente para a PoC. ADRs 023–026 propostos como solução definitiva; os princípios conceituais continuam vinculantes. A etapa 2 foi aprovada pelo mantenedor. Essa restrição registra o escopo original da etapa 3; a etapa 4 e a reorganização 4.1 foram posteriormente autorizadas. Etapa 5 e publicação permanecem pendentes.

## Decisões delimitadas antes da implementação

OD-03: Spring Boot 4.2.0 com Java 21, Jackson 3.1.8, NetworkNT 3.0.9, OpenTelemetry API 1.68.0 e JUnit 6.1.3 nos adaptadores. O core mantém JUnit 5.10.3 e nenhuma dependência de produção. A matriz temporária executou compilação, ApplicationContextRunner, serialização, JSON Schema e PIT antes da alteração dos manifests. Não representa compatibilidade com outras versões de Spring Boot. Jackson 2 foi considerado; a documentação do Boot 4 o deprecia, enquanto NetworkNT 3 oferece Jackson 3. JSON manual foi descartado para evitar implementar serialização e validação próprias.

OD-06/12/14: contrato poc-2 separado do histórico poc-1, JSON Schema 2020-12, fixtures compartilhadas e validação nas duas linguagens. OD-15: SecurityContextHolder, política default deny, contexto derivado do servidor e ausência de cache contextual. OD-17: ponte OpenTelemetry API opcional, sem SDK obrigatório. OD-18/19: gates por módulo e auditoria Java fechada em caso de falha. Nenhuma dessas escolhas altera princípios aceitos; sua adoção definitiva continua pendente.

## Arquitetura física

```text
java/
  core/                       registro, reflection, imutabilidade e observador
  contract/                   SchemaGenerator sem Spring/Jackson
  json/                       MetadataJsonCodec e validação do contrato
  spring-boot-autoconfigure/   registro, extensões, autorização, REST e ponte OTel
  spring-boot-starter/         composição sem classes de produção
typescript/packages/
  core/                       cliente HTTP injetável, sem React ou AJV
  contract/                   validador AJV para o contrato experimental
contracts/poc-2/                      schemas, OpenAPI e fixtures compartilhadas
examples/rest-demo/                   aplicação Boot executável
```

Fluxo: registro explícito → pipeline estático imutável do core → contexto autorizado por requisição → SchemaGenerator → validação e serialização JSON → cliente HTTP → validação TypeScript. O frontend injeta fetch e o decoder. A validação de navegador serve à interoperabilidade; a autorização continua no servidor.

## Registro e extensões Spring

Ao depender do Starter, a importação de autoconfiguração é automática em aplicações Servlet. Não há varredura de recursos no classpath. Declaração pela aplicação:

```yaml
genesis:
  ui:
    resources:
      - id: customer
        type: com.example.Customer
        excluded: [password]
```

`id` é opcional; o nome simples da classe é preservado conforme FR-02, inclusive maiúsculas. Uma anotação @UiResource não expõe a classe por si só. Sem registro explícito ela não é acessível. Alternativa programática real da demonstração:

```java
@Bean
ResourceRegistration customerRegistration() {
  return registry -> registry.register("customer", Customer.class, Set.of("password"));
}
```

Beans MetadataContributor e MetadataConfigurator são descobertos por orderedStream, respeitando a ordenação Spring. Primeiro contributor que responde vence; configurators estáticos são aplicados em sequência. Beans do marcador ContextualMetadataConfigurator são separados da fase estática e executados a cada chamada. As restrições do core impedem reintroduzir propriedades removidas e alterar atributos canônicos. Extensões devem ser thread-safe, determinísticas na fase estática e nunca capturar dados de usuário em estado compartilhado. Contratos inválidos, IDs duplicados ou tipos CUSTOM sem representação canônica abortam a inicialização. Beans especializados podem substituir os defaults por ConditionalOnMissingBean.

## Autorização e privacidade

O Starter depende apenas do modelo de segurança, sem instalar login, emitir credenciais ou gerar senha. A aplicação integra sua cadeia de autenticação existente e oferece um MetadataAccessPolicy. Sem política explícita nenhum recurso é autorizado. Sem Authentication autenticada e não anônima o serviço retorna 401. Recurso desconhecido, negado ou view não suportada retorna o mesmo 404. A listagem filtra recursos por política.

MetadataContextSource recebe somente Authentication confiável do servidor; seu default é mapa vazio. Identificadores de usuário, perfil, tenant ou permissões enviados por query/header não são consumidos por Genesis. A aplicação deve resolver identidades e tenants no servidor e nunca apenas copiar alegações arbitrárias da requisição. A autenticação/autorizações anteriores ao controller pertencem à cadeia Spring existente; o adaptador não substitui seus handlers.

Só o snapshot estático é cacheado. Nenhum metadado contextualizado é armazenado pelo adaptador; a aplicação consumidora também não deve introduzir cache compartilhado sobre essas respostas. Todos os resultados do controller/advice incluem Cache-Control `no-store, private`, Vary Authorization/Cookie e `nosniff`, sem ETag. A serialização opera exclusivamente no resultado filtrado; não inclui classes Java, valores de instâncias, campos removidos, referências a eles, stack traces ou mensagens de exceção. Política e extensões com falha resultam em erro genérico. Logs do servidor pertencem à aplicação; não colocá-los em respostas.

## API e evolução

[OpenAPI 3.1 experimental](../../contracts/poc-2/openapi.json) referencia os schemas 2020-12. Documentação estática, sem Swagger runtime. A aplicação consumidora deve acrescentar seu esquema real de autenticação ao publicar documentação. HTTP v1 e schemaVersion poc-2 são eixos independentes. Somente esta versão é aceita pelo novo consumidor; poc-1 permanece como fixture histórica e helper de compatibilidade anterior, sem alias silencioso. Mudanças incompatíveis exigem novo identificador de contrato, fixtures e aprovação. Não se promete tolerância a campos desconhecidos: são rejeitados nesta PoC.

| Operação | Resultado |
|---|---|
| GET /api/ui/v1/resources | Catálogo dos registros autorizados |
| GET /api/ui/v1/resources/{resource} | Estrutura da view form do recurso |
| GET /api/ui/v1/resources/{resource}/views/form | Mesma estrutura form explícita |

O caminho v1 é fixo neste experimento. Não há ViewRegistry, múltiplas views, CRUD ou dados de negócio. O endpoint de recurso usa a estrutura form mínima para evitar um segundo envelope sem necessidade na PoC.

Identificadores de recursos e propriedades são case-sensitive, ASCII `[A-Za-z][A-Za-z0-9]*`, sem caminhos/expressões. Componentes são identificadores semânticos `[a-z][a-z0-9-]*`, não classes ou nomes de bibliotecas visuais. A ordem de campos vem do modelo imutável do core. Nomes de propriedades e valores de opções devem ser únicos. Limite experimental: 100 campos e 100 opções por campo; excedentes falham na validação de startup, sem truncamento.

| Tipo canônico | valueEncoding | Semântica planejada para valores |
|---|---|---|
| string | string | Texto JSON |
| boolean | boolean | Booleano JSON |
| integer | integer-string | Inteiro em string decimal; não converter para Number |
| decimal | decimal-string | Decimal em string, preservando precisão/escala |
| date | iso-date | Data ISO sem fuso inventado |
| time | iso-time | Horário ISO, preservando offset quando existente |
| datetime | iso-datetime | Data/hora ISO, sem presumir UTC para data local |
| enum | enum-string | Valor canônico estável; label separado |

A API transporta somente metadados: nenhuma conversão de dados ou cálculo foi implementada. A política de aritmética, limites de escala e fusos em APIs de negócio continua pendente. CUSTOM sem codec canônico é rejeitado. `required` indica presença e `nullable` aceita null; ausência e null são diferentes. Ainda não inferimos constraints Jakarta: required é false, inclusive em primitivas; nullable vem do core. Os membros obrigatórios do próprio envelope não admitem null. Não confundir isso com payload de alteração de dados.

Títulos, labels e opções possuem `{key, defaultValue}`. Chaves incluem recurso/propriedade; enums incluem também o valor canônico. Não há dicionários, locale negociado ou providers de tradução nesta etapa. Nenhuma chave é gerada para campo excluído. Labels preparam acessibilidade e tradução; WCAG visual requer os adaptadores de etapa posterior e não está certificado.

Erros emitidos pelo serviço seguem o subconjunto RFC 9457, content-type application/problem+json, type about:blank, título padrão do status e código estável. Nenhuma causa interna é incluída. Exemplo:

```json
{"type":"about:blank","title":"Not Found","status":404,"code":"metadata.not-found"}
```

Contratos inválidos são recusados no backend (startup ou erro 500 contextual), e no frontend como invalid-contract. Versão incompatível gera incompatible-version no decoder. Cliente distingue rede, cancelamento, autorização, inexistência e demais falhas HTTP; não reproduz corpo de erro ou segredos em suas exceções. Não segue redirects, usa same-origin, GET e no-store. Schemas do decoder são fornecidos pela aplicação a partir dos arquivos confiáveis do repositório, nunca recebidos arbitrariamente do endpoint.

## Execução e exemplos

```sh
npm run setup
npm run quality
npm run prove:gates
# A senha é fornecida pelo ambiente; não há senha embutida ou gerada.
GENESIS_DEMO_PASSWORD='<senha-local>' java -jar examples/rest-demo/target/genesis-rest-demo-0.0.0-SNAPSHOT.jar
curl --user demo http://localhost:8080/api/ui/v1/resources
curl --user demo http://localhost:8080/api/ui/v1/resources/customer
curl --user demo http://localhost:8080/api/ui/v1/resources/customer/views/form
```

O curl solicita a senha interativamente; não a grave no histórico. Basic é utilizado somente pela demonstração através do Spring Security padrão, sem autenticação própria. Uma implantação deve usar TLS, gestão de identidades e política da aplicação; a demonstração local não é um serviço de identidade.

A listagem autenticada retorna `{"schemaVersion":"poc-2","resources":["customer"]}` (a ordem dos membros JSON não é relevante). A estrutura completa é a [fixture customer](../../contracts/poc-2/fixtures/customer.json), comparada com o gerador Java e validada pelo TypeScript. Ela contém creditLimit/currency, name/text e status/select; password não aparece. O teste DemoTest faz requisições HTTP reais nos três caminhos, além de chamadas sem credenciais e para recurso inexistente.

Uso frontend, independente de React:

```typescript
const decoder = createMetadataDecoder(metadataSchema, catalogSchema);
const client = createMetadataClient((url, init) => fetch(url, init), decoder);
const metadata = await client.view('customer', 'form', abortController.signal);
```

## Observabilidade

Operações de descoberta/cache/contextualização permanecem instrumentadas; geração, serialização e REST acrescentam observações. A ponte emite histograma genesis.metadata.duration em segundos e spans com operation/successful, sem IDs, usuários, permissões, valores ou mensagens de erro. Correlação usa o contexto OTel corrente da aplicação. O host pode fornecer OpenTelemetry; sem ele a API noop opera sem SDK/coletor/exporter. MetadataObserver.none permite desligamento explícito. O teste com SDK em memória verifica correlação, duração, unidades, atributos e status; SDK é somente dependência de teste.

## Limitações e pendências

OD-03: validar versões anteriores de Spring Boot e AOT fora deste incremento. OD-06/12/14: estabilizar contrato, internacionalização completa, genéricos, objetos aninhados, constraints e tipos especiais em etapas futuras. OD-15: políticas reais de cada aplicação e segurança de infraestrutura não são resolvidas pela demonstração. OD-18/19: CI remota e auditoria completa de dependências de plugins/ferramentas de build continuam pendentes; inventário atual cobre bibliotecas Java de execução e teste. OD-20: reavaliar React/Ant Design preservando incompatibilidades registradas. Git permanece sem repositório utilizável; nenhuma operação destrutiva, commit ou publicação foi feita.
