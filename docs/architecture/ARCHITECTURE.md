# Arquitetura conceitual

## Contexto e limites

O backend descreve a interface e aplica restrições de exposição. O frontend interpreta o contrato e mantém o estado de interação. APIs de negócio permanecem na aplicação; o framework não cria CRUD automaticamente.

```mermaid
flowchart TD
  J[Classes Java / DTOs / entidades] --> M[Metadata Engine]
  C[Contributors e Configurators] --> M
  M --> S[Metadata estático imutável / cache]
  S --> A[Contexto e autorização]
  A --> R[REST Metadata API]
  R --> F[Core frontend]
  F --> E[State / Rules / Expression / Event / Data / Validation]
  E --> V[View / Layout / Component Registry]
  V --> U[Adaptadores visuais]
  E --> B[APIs de negócio autorizadas]
```

## Pipeline de metadados

1. Registro explícito de tipos e identificadores (colisões detectadas).
2. Descoberta de propriedades por reflexão; contributors opcionais enriquecem estrutura, validação, JPA e contrato de serialização.
3. Convenções de componentes, labels e layout; anotações complementam inferência.
4. Configurators ajustam o resultado; configurações globais e específicas devem ter precedência determinística. Proposta: convenções, configurações globais, anotações, configurator do recurso, contextual.
5. Validação de consistência, incluindo caminhos, referências, ciclos e tipos. Cache apenas do modelo estático imutável.
6. Contextualização isolada e autorização no servidor, validação final e serialização. Restrições de segurança têm prioridade absoluta.
7. O frontend valida versão e estrutura, resolve seus registries, traduções e overrides visuais, sem ampliar autorização.

A ordem exata de resolução, política de conflito, profundidade e cache contextual ainda deve ser especificada. Não carregar instâncias JPA ou proxies LAZY para descobrir metadados.

## Organização física vigente e extensões propostas

```text
java/{core,contract,json,jakarta-validation,spring-boot-autoconfigure,spring-boot-starter}/
typescript/packages/{core,contract,react,native,antd}/
contracts/
examples/
tests/e2e/
tools/
docs/{architecture,adr,guides,reports,screenshots}/
```

A proposta original também considerava módulos de anotações, validação, JPA e Jackson e um adaptador Bootstrap. Esses módulos adicionais permanecem conceituais, sem diretórios implementados ou autorização implícita. O [ADR-031](../adr/ADR-031.md) registra somente a organização física, preservando nomes públicos e princípios.

Core Java não depende de JPA/Spring; integração via módulos opcionais. Core frontend não depende de React ou bibliotecas de componentes; adaptadores dependem do core, não vice-versa. O contrato compartilhado não contém classes Java nem nomes concretos de componentes React. Instrumentação concreta e divisão física de módulos serão validadas na PoC.

## Execução reativa

Estado por instância de view; valores originais e atuais separados de estados derivados. Um grafo indexa dependências de regras, fórmulas, validações e fontes de dados. Alterações são processadas em lote; apenas consumidores afetados são notificados. Detectar ciclos e impedir loops de ações. Respostas remotas antigas não devem sobrescrever estado atual. Estratégias precisas de conflito e concorrência estão pendentes.

## Extensibilidade

Contributors descobrem/enriquecem; configurators personalizam; contextual configurators adaptam; registries resolvem implementações de componentes, views, funções, ações, fontes de dados e validadores. APIs de extensão devem possuir contratos pequenos, testes e versionamento. Consultar [módulos](modules/README.md).

## Distribuição e runtime

Starter Spring Boot e pacotes frontend. Runtime inicial com cache é uma proposta para a PoC, não decisão definitiva. Um futuro gerador estático pode consumir o mesmo contrato. A escolha deve considerar segurança, latência, tamanho, build/AOT e compatibilidade.

## Observações

A arquitetura descreve responsabilidades, não obriga um pacote físico para cada engine. A divisão deve evoluir apenas se justificada por coesão, isolamento e testes.

## Incremento experimental de contrato e REST

A etapa 3 mantém o core sem dependências de produção e acrescenta módulos independentes de contrato/JSON, autoconfiguração Spring, Starter e aplicação demonstrativa. O cliente HTTP no core frontend recebe transporte/decoder por injeção; AJV fica no adaptador genesis-contract. Fronteiras, registro, isolamento e limitações em [REST_CONTRACT.md](../guides/REST_CONTRACT.md), ADRs 023–026. APIs permanecem experimentais.

## Incremento experimental da PoC Visual

ComponentRegistry, estado e tradução ficam no core sem React. genesis-react integra useSyncExternalStore, DynamicForm e carregamento cancelável; genesis-native e genesis-antd resolvem os mesmos componentes/contrato. A aplicação consumidora mantém dois stores e troca registry/idioma sem trocar backend. O módulo opcional genesis-jakarta-validation consulta Validator padrão e reutiliza TypeInference, sem adicionar Jakarta ao core. Contrato ativo poc-3, históricos preservados. Detalhes em VISUAL_POC.md e ADRs 027–030.

## Registro estrutural da etapa 4.1

O mantenedor aprovou a etapa 4 e autorizou a reorganização do monorepo. [ADR-031](../adr/ADR-031.md) organiza Java e TypeScript com builds autônomos e contratos compartilhados, preservando APIs, versões experimentais, segurança e gates. Comandos vigentes em [MONOREPO.md](../guides/MONOREPO.md); resultados e pendências em [MONOREPO_RESTRUCTURE_RESULTS.md](../reports/MONOREPO_RESTRUCTURE_RESULTS.md). A revisão de tradução é um incremento anterior à movimentação. Nenhuma decisão tecnológica pendente foi promovida a definitiva; etapa 5 e publicação permanecem não autorizadas.
