 # ![alt text](image.png) Genesis UI

**From metadata to experience.**

Framework open source de interfaces orientadas a metadados para aplicações Java e frontend web.

**Autor e mantenedor:** Leandro Jorge Junges.  
**Licença:** Apache License 2.0.  
**Estado:** concepção aprovada; fundação, metadados seguros e transporte REST experimental disponíveis. A PoC Visual com HTML nativo e Ant Design está disponível experimentalmente.  
**Identidade:** nome conceitual aprovado, sujeito à avaliação de conflitos antes da publicação ([pesquisa de nome](docs/reports/NAME_AVAILABILITY.md)).

## Proposta

Gerar interfaces a partir de classes, records, entidades e DTOs, reduzindo configurações redundantes. Reflection e convenções constituem a base; anotações e configurators complementam ou sobrescrevem metadados. Adaptadores tornam a renderização independente da biblioteca visual.

## Experiência de uso pretendida

Exemplos conceituais, não APIs implementadas:

```java
@UiResource("customer")
public record CustomerDTO(
    @NotBlank String name,
    @Email String email,
    @UiField(component = "currency") BigDecimal creditLimit
) {}
```

```tsx
<DynamicForm resource="customer" />
```

A aplicação escolherá o registro de componentes e manterá o controle sobre suas APIs de negócio, permissões e validações. A estrutura será disponibilizada por um Spring Boot Starter via REST, em contrato independente de Java e das bibliotecas visuais.

## Documentação

- [Visão](docs/architecture/VISION.md) e [requisitos](docs/architecture/REQUIREMENTS.md).
- [Arquitetura](docs/architecture/ARCHITECTURE.md), [módulos](docs/architecture/modules/README.md) e [contratos](docs/architecture/contracts/README.md).
- [Decisões arquiteturais](docs/adr/README.md) e [pendências](docs/architecture/OPEN_DECISIONS.md).
- [Desenvolvimento](docs/guides/DEVELOPMENT_GUIDELINES.md), [testes](docs/guides/TESTING_STRATEGY.md) e [instruções para agentes](AGENTS.md).
- [Segurança](docs/guides/SECURITY_GUIDELINES.md), [acessibilidade](docs/guides/ACCESSIBILITY_GUIDELINES.md) e [observabilidade](docs/guides/OBSERVABILITY.md).
- [Governança](docs/guides/GOVERNANCE.md), [contribuição](CONTRIBUTING.md) e [roadmap](docs/architecture/ROADMAP.md).

Ainda não há pacotes publicados ou matriz pública de suporte. A [fundação verificável](docs/guides/FOUNDATION.md) documenta as versões experimentadas e os comandos locais `npm run setup`, `npm run quality` e `npm run prove:gates`. Consulte também o [contrato experimental](docs/guides/POC_CONTRACT.md). A [etapa 2 — Metadados Seguros](docs/guides/METADATA_ENGINE.md) implementa registro explícito, descoberta, extensões, exclusões, cache e isolamento contextual no núcleo Java. Os [resultados dos testes e gates](docs/reports/METADATA_RESULTS.md) registram a verificação local. A etapa 3 foi autorizada e acrescentou contrato e REST; consulte a documentação a seguir. Nenhuma publicação foi efetuada.

## Etapa 3 — Contrato e REST

Implementação experimental em [REST_CONTRACT.md](docs/guides/REST_CONTRACT.md); resultados em [REST_RESULTS.md](docs/reports/REST_RESULTS.md). A demonstração executável usa Spring Boot e segurança padrão com senha externa. O núcleo permanece independente. A etapa 4 foi autorizada; a implementação e seus resultados estão documentados a seguir.

## Etapa 4 — PoC Visual

A etapa 3 foi aprovada e a PoC Visual foi autorizada. Arquitetura, execução local e exemplos em [VISUAL_POC.md](docs/guides/VISUAL_POC.md); resultados e acessibilidade em [VISUAL_RESULTS.md](docs/reports/VISUAL_RESULTS.md). Dois adaptadores consomem o Starter real, com estado isolado, tradução e validação local equivalente a @NotEmpty. Etapa 5 e publicação dependem de autorização futura.

## Etapa 4.1 — Organização do monorepo

Java e Maven ficam em `java/`; npm Workspaces, TypeScript e adaptadores em `typescript/`. Contratos e exemplos permanecem compartilhados na raiz. Instalação: `npm run setup`. Os comandos `npm run quality`, `npm run prove:gates` e `npm run demo` continuam disponíveis na raiz. Consulte o [guia vigente](docs/guides/MONOREPO.md), o [ADR-031](docs/adr/ADR-031.md), a [revisão de tradução](docs/reports/I18N_REVIEW_RESULTS.md) e os [resultados da reestruturação](docs/reports/MONOREPO_RESTRUCTURE_RESULTS.md). Etapa 5 e publicação continuam dependendo de autorização.
