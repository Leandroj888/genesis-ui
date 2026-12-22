# Governança e distribuição

**Aprovado:** open source Apache License 2.0, GitHub, Leandro Jorge Junges como autor e mantenedor principal. Modelo inicial individual, aberto a contribuições. Mantenedor aprova ADRs, escopo, exceções de qualidade e publicação.

| Canal aprovado como estratégia | Finalidade |
|---|---|
| GitHub | Código, Issues, Discussions, Pull Requests |
| GitHub Actions | CI/CD e gates |
| Dependabot | Atualizações e segurança |
| CODEOWNERS | Responsabilidade definida |
| Maven Central | Artefatos Java |
| npm Registry | Pacotes frontend |
| GitHub Releases | Releases e notas |
| GitHub Pages | Documentação e demos quando viável |

Nenhum canal foi criado nesta entrega. Namespace Maven/npm e identidade pública dependem de verificação. Estratégia de release: SemVer, changelog e Conventional Commits; detalhar suporte, depreciação e versões após a PoC. Proteger branches, separar credenciais de publicação e revisar dependências/compatibilidade de licenças. Configuração de CI deve evitar publicar automaticamente em forks e PRs não confiáveis. SBOM, assinatura e proveniência são propostas de supply chain a avaliar.

## Decisão e contribuição

Mudanças propostas em issue/discussão, avaliação com contexto e alternativas em ADR quando necessário, PR pequeno com testes/gates e revisão do mantenedor. Sem promessa de SLA. Não usar materiais de terceiros sem licença compatível. A licença de software não concede direitos sobre marcas de terceiros.
