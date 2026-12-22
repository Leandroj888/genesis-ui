# Metadados seguros — etapa 2

Escopo autorizado pelo mantenedor: registro, descoberta, extensões, exclusões, metadados imutáveis, cache estático e isolamento contextual. Não inclui REST, integração Spring/JPA/Jackson, serialização de contrato HTTP ou etapa 3. As APIs abaixo são experimentais. A baseline das etapas 0/1 foi aprovada como experimental; OD-20 preserva a reavaliação futura de React/Ant Design, sem apagar as incompatibilidades em FOUNDATION.md.

## Decisões identificadas antes da implementação

| Pendência | Especificação experimental | Permanece em aberto |
|---|---|---|
| OD-04 | ADR-020: record components e JavaBeans padrão; ordem pelo nome; tipos escalares; sem executar getters | Generics, objetos aninhados, serialização, JPA access e profundidade |
| OD-05 | ADR-020/021: primeiro contributor que resolve; configurators em ordem explícita; validação a cada estágio | Builder público definitivo, referências type-safe e integração @Order |
| OD-15 | ADR-020/021: registro explícito, exclusões externas obrigatórias, redução monotônica e contexto fora do cache | Autorização da API, integração Spring Security e política HTTP |
| OD-17 | ADR-022: porta opcional e ponte testada com API OpenTelemetry sem SDK | Adaptador distribuído, exportação, Micrometer, propagação W3C e nomes definitivos |
| OD-03/20 | Preservar versões aprovadas da fundação | Reavaliar versões visuais antes dos adaptadores |

Nenhuma escolha altera os princípios aprovados ou autoriza o contrato público definitivo. As propostas dos ADRs 020–022 são a especificação dos experimentos implementados.

## Módulo e responsabilidades

Mantido `java/core`, sem dependência de produção. Pacote `local.genesis.core.metadata`:

| Classe/interface | Responsabilidade |
|---|---|
| UiResource | Identificador opcional; não faz descoberta de classpath |
| ResourceRegistry | Registro explícito, identidade, cache por instância e entrada contextual |
| ResourceMetadata / PropertyMetadata / ValueType | Modelo imutável, sem Class/Method/objetos de negócio na saída |
| MetadataContributor | Resolução/enriquecimento de uma propriedade descoberta |
| MetadataConfigurator | Transformação imutável e validada da estrutura |
| MetadataObserver | Porta opcional de instrumentação |
| PropertyIntrospector | Descoberta padrão; implementação interna |
| TypeInference | Mapeamento semântico de tipos; implementação interna |
| MetadataPipeline | Composição e validação das extensões; implementação interna |
| MetadataInstrumentation | Medição e isolamento de falhas recuperáveis do observer; implementação interna |

A anotação e as interfaces permanecem no core para evitar artefatos físicos sem necessidade nesta PoC. Não são fronteiras públicas de publicação. Os identificadores de pacote/artefato continuam locais.

## Identidade e descoberta

`register(Class<?>)` usa valor não vazio de @UiResource; na ausência, getSimpleName sem normalizar. `register(String, Class<?>)` permite sobrescrever esse identificador. Repetição de ID é erro, mesmo para a mesma classe. IDs são sensíveis a maiúsculas e devem corresponder a `[A-Za-z][A-Za-z0-9]*` neste experimento. Não há normalização lowerCamelCase aprovada definitivamente. Classes anônimas sem nome simples e nomes fora desse subconjunto são rejeitados; o usuário pode fornecer ID externo válido.

Registro é sempre explícito, inclusive para classes anotadas. Tipos raiz interface, primitivo, array ou enum são rejeitados; enums são suportados como propriedades. Uma classe registrada que não possa ser introspectada ou contenha propriedade não resolvida falha ao construir metadados; não se publica resultado parcial.

Records usam componentes declarados; JavaBeans usam getters reconhecidos pelo Introspector, inclusive herdados e booleanos isX. Object e propriedades somente de escrita não entram. O Introspector do JDK omite getters estáticos; adicionalmente, o predicado interno isInstanceReader rejeita métodos estáticos e leitores ausentes. O teste de descoberta verifica a fronteira do JDK e o teste unitário do predicado verifica diretamente os três casos de classificação, sem excluir ramos da instrumentação. IGNORE_ALL_BEANINFO impede execução de BeanInfo customizado. Não se constroem DTOs, não se invocam accessors, não se abrem campos privados, não se percorrem instâncias/proxies. JavaBeans requer o módulo padrão `java.desktop`; não há uso de AWT/Swing ou framework visual.

A descoberta inicial ordena propriedades e nomes de constantes enum alfabeticamente; a lista retornada por um configurator pode definir outra ordem sem ampliar a estrutura. Enum utiliza campos isEnumConstant, sem getEnumConstants, values ou toString; o teste comprova que a inicialização estática do enum não ocorre. O modelo contém somente ID, propriedades e descritores semânticos, nunca o nome qualificado da classe Java.

## Tipos e componentes iniciais

| Java | ValueType | Componente |
|---|---|---|
| String, char/Character, UUID | TEXT | text |
| boolean/Boolean | BOOLEAN | boolean |
| byte/Byte, short/Short, int/Integer, long/Long, BigInteger | INTEGER | integer |
| float/Float, double/Double, BigDecimal | DECIMAL | decimal |
| LocalDate | DATE | date |
| LocalTime, OffsetTime | TIME | time |
| Instant, LocalDateTime, OffsetDateTime, ZonedDateTime, Date | DATE_TIME | datetime |
| enum | ENUM | select; opções com nomes canônicos |
| Tipo resolvido explicitamente por contributor | inclusive CUSTOM | ID semântico registrado pelo consumidor |

Primitivas são não nullable; referências são nullable por inferência, sem alegar equivalência com Jakarta Validation. Um contributor pode enriquecer essa informação; configurators posteriores preservam a forma canônica resolvida. Não há leitura/formatação de valores ou conversão numérica; BigDecimal não é convertido para double. Number abstrato, arrays, coleções e objetos não resolvidos falham explicitamente. Eles podem ser excluídos ou receber resolução explícita por extensão. Propriedades com nomes fora do subconjunto experimental falham; não se renomeiam silenciosamente.

Os tipos internos ainda não estão mapeados ao envelope JSON experimental poc-1. O schema anterior foi preservado; não há produtor REST/JSON nem promessa de interoperabilidade integral nessa etapa.

## Exclusões e contratos das extensões

Exclusões por recurso são configuradas como Set externo, copiado no registro. Nomes inexistentes são erro para evitar silêncio em erros de digitação. A exclusão ocorre antes de contributor/configurator, inclusive quando o tipo excluído seria não suportado. A aplicação deve classificar seus campos sensíveis; o framework não adivinha credenciais por uma lista de nomes.

Um contributor recebe somente classe registrada, nome e tipo refletido. Pode retornar Optional.empty para permitir fallback ou PropertyMetadata para resolver/enriquecer; primeiro resultado prevalece. Não pode renomear a propriedade. Não é um mecanismo de execução de código remoto: extensões são código confiável da aplicação.

Configurators recebem ResourceMetadata e Map String/String imutáveis. A ordem é: descoberta, exclusões, contributors/inferência, configurators estáticos, cache; depois, configurators contextuais por chamada. Cada retorno é validado antes de continuar. Pode remover/reordenar propriedades e substituir componentes; não pode acrescentar campos, trocar ID/tipo/nullabilidade/opções nem restaurar propriedades removidas anteriormente. Resultados nulos, nomes inválidos, duplicados e estruturas ampliadas causam falha. Nenhum configurator consegue reverter exclusões obrigatórias.

Remoção é monotônica também entre configurators da mesma fase. A validação no começo da próxima fase usa o resultado estático, impedindo restauração de remoções estáticas. Essas restrições são conservadoras para o experimento; a API definitiva e regras mais amplas de enriquecimento exigem nova avaliação.

## Cache e concorrência

Registros e cache são ConcurrentHashMaps privados da instância. putIfAbsent resolve colisões atomicamente. computeIfAbsent gera o modelo estático apenas uma vez por ID em construções bem-sucedidas concorrentes. Falhas não são armazenadas; a próxima chamada pode tentar novamente. Aliases da mesma classe possuem entradas separadas.

Modelos copiam listas de propriedades/opções; campos são String, enum e boolean. Listas de extensões, exclusões e contexto também recebem cópias defensivas. Resultados contextuais nunca entram no cache. Sem alterações, pode-se reutilizar a mesma instância estática imutável; com alterações, retorna-se um novo modelo validado.

Callbacks devem ser puros/thread-safe, não recursivos e não alterar entradas enquanto elas estão sendo entregues para cópia. O framework não isola efeitos externos produzidos pelo próprio código de extensão. Não há ThreadLocal, cache contextual global, armazenamento de tenant ou valores de negócio. Criar outro registry é o mecanismo inicial para mudar política ou configuração estática; não foi implementado hot reload, unregister ou invalidação concorrente.

O módulo é interno ao backend. Registro explícito e exclusão não substituem autorização por recurso/view/ação na futura API nem validação do payload de negócio. A camada de transporte futura deverá contextualizar e autorizar antes de serializar.

## Exemplos reais

Correspondem a `MetadataUsageTest`, compilado e executado pelos gates.

```java
@UiResource("customer")
record CustomerDTO(String name, int age, BigDecimal creditLimit,
                   Status status, String password) {}

enum Status { ACTIVE, INACTIVE }

MetadataContributor currency = (owner, name, type) -> {
    if (name.equals("creditLimit")) {
        return Optional.of(new PropertyMetadata(
            name, ValueType.DECIMAL, "currency", true, List.of()));
    }
    return Optional.empty();
};

var registry = new ResourceRegistry(
    List.of(currency), List.of(), MetadataObserver.none());
registry.register(CustomerDTO.class, Set.of("password"));
ResourceMetadata shared = registry.metadata("customer");
```

A lista resultante contém age, creditLimit, name e status; password não chega às extensões. Para registrar sem anotações:

```java
record LegacyDTO(boolean active, Long count, LocalDate birthDate) {}
var registry = new ResourceRegistry();
registry.register("legacy", LegacyDTO.class);
ResourceMetadata metadata = registry.metadata("legacy");
```

Override contextual sem modificar o cache:

```java
MetadataConfigurator localizedCurrency = (metadata, context) ->
    new ResourceMetadata(metadata.id(), metadata.properties().stream()
        .map(property -> property.name().equals("creditLimit")
            ? property.withComponent(context.get("currencyComponent"))
            : property)
        .toList());

var contextual = registry.contextualMetadata("customer",
    Map.of("currencyComponent", "currency-brl"), List.of(localizedCurrency));
```

O componente contextual muda para currency-brl; nova consulta estática mantém currency. O teste também demonstra duas instâncias e múltiplos contextos concorrentes sem compartilhamento de estado mutável.

## Observabilidade e interoperabilidade

A porta recebe operação estática, duração em nanossegundos e sucesso. Operações: genesis.metadata.register, lookup, build, discover, contribute, configure e contextualize. Não se passam recurso, propriedade, classe, contexto, exceções ou valores. A diferença entre contagens de lookup e build permite observar reaproveitamento. Falhas de validação/configuração produzem resultado de falha; RuntimeException do observador é isolada, mantendo o resultado ou a exceção original. Erros fatais de JVM não são tratados como falhas recuperáveis de exportação.

OpenTelemetry API 1.57.0 foi validada em `/tmp/genesis-otel-api-check` (compilação Java 21 e execução sem SDK/coletor) antes de entrar somente no escopo test do POM. O teste `OpenTelemetryCompatibilityTest` adapta o observer para histograma com unidade s e eventos em Span.current, usando OpenTelemetry.noop. Isso comprova interoperabilidade da assinatura/API sem impor dependência de produção ou configurar um fornecedor. Não comprova exportação, métricas coletadas ou tracing distribuído.

A escolha é motivada pelo teste de FR-18/NFR-07; não foi adicionada biblioteca de produção. [Metadados oficiais do artefato](https://central.sonatype.com/artifact/io.opentelemetry/opentelemetry-api/1.57.0) registram a versão e a licença Apache 2.0 do próprio artefato, sem atribuir a licença do projeto a terceiros.

## Verificação e limites

Executar `npm run quality` e `npm run prove:gates`. Os gates anteriores permanecem; os novos testes negativos acrescentam tentativas de remover exclusões, aceitar renomeação por contributor, contornar validação de configurator e trocar cópia defensiva por wrapper de coleção mutável.

A medição exploratória `MetadataCacheMeasurementTest` usa um record de um campo, um registry frio e 100 consultas warm. Valida uma construção e identidade do cache; imprime cold/p50/p95/p99 em ns. É executada com JaCoCo, sem warmup de JVM controlado, portanto não é benchmark JMH nem medição de startup; não há orçamento absoluto de latência aprovado. Valores e ambiente da execução estão em [METADATA_RESULTS.md](../reports/METADATA_RESULTS.md).

FR-01/02 são exercitados no subconjunto de identificação documentado; FR-03/04/05/17/18 e NFRs correspondentes são atendidos parcialmente no escopo desta etapa. Não declarar implementação de JPA, objetos aninhados, autorização HTTP ou exporters. Acessibilidade visual/WCAG e campos de label/layout permanecem para seus contratos e adaptadores; a etapa não renderiza interfaces. A análise CVE completa das dependências Java continua pendente, assim como execução remota da CI e disponibilidade pública de nomes. A etapa 3 permanece sem autorização.
