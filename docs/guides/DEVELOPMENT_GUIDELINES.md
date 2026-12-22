# Diretrizes de desenvolvimento

Use SOLID (SRP, OCP, LSP, ISP, DIP), Clean Code, DRY, KISS, YAGNI, composição, imutabilidade, fail fast, API First e separação de responsabilidades. Não introduzir abstração que não resolva uma necessidade verificável. Escrever interfaces pequenas, estáveis e com contratos explícitos de falha. Preferir extensões por composição e dependência invertida.

Nomenclatura em inglês no código e diretórios; documentação/comments necessários em pt-BR culto. Evitar comentários redundantes. Preservar compatibilidade, documentar mudanças e manter exemplos compiláveis após as APIs existirem. Guardar fixtures de contrato no repositório.

## Processo

Planejar incrementos verticais, testar comportamento, implementar e refatorar. Revisão humana obrigatória para alterações relevantes de agentes. ADRs para decisões de impacto; não reescrever decisões antigas sem histórico. Gates descritos em [Testing Strategy](TESTING_STRATEGY.md).

SemVer e Conventional Commits são diretrizes de governança propostas no planejamento. Ferramentas de formatação, lint e análise estática (Spotless, SonarQube etc.) devem ser selecionadas com justificativa; não impor dependências desnecessárias. Definição do build e versões será feita na etapa técnica.
