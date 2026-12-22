# Segurança

**Decisão aceita:** Security by Design, Secure by Default e integração a mecanismos existentes, sem autenticação proprietária.

| Risco | Controle obrigatório |
|---|---|
| Exposição via reflection | Registro explícito de recursos; ignorar propriedades excluídas, inclusive em regras, opções, layouts, traduções e paths derivados. Nunca aceitar nomes arbitrários de classes enviados pelo cliente. |
| Autorização insuficiente | Autorizar recurso, view e ação em cada requisição no servidor. Diferenciar hidden, readOnly e excluded; somente o último remove metadados. |
| Dados sensíveis nas APIs de negócio | Aplicação deve autorizar leitura/escrita e validar payloads independentemente do schema visual; evitar mass assignment. |
| Cache entre usuários | Modelo estático imutável; contexto autorizado isolado, sem vazamento por locale, tenant ou permissões. Definir política de cache HTTP. |
| Expressões | Lista restrita de funções, sem eval ou acesso arbitrário a ambiente; limites de tamanho, profundidade e custo; detectar ciclos e referências. |
| Eventos e fontes remotas | Handlers explicitamente registrados e autorizados; validar entradas, destinos e métodos; preservar política da aplicação de CORS, CSRF e credenciais. |
| XSS e conteúdo customizado | Renderização segura; tratar traduções, respostas e metadados como dados não confiáveis. Não interpretar HTML arbitrário. |
| Telemetria | Não registrar valores de campos, tokens, PII, payloads, expressões sensíveis ou identificadores pessoais. |
| Estado | Isolamento e limpeza no descarte; persistência local sensível não é default. |
| Dependências e releases | Revisão de licenças, vulnerabilidades, credenciais e proveniência; zero vulnerabilidades críticas conhecidas como meta de qualidade. |

Spring Security é integração opcional candidata; a API de autorização deve ser extensível. Referências de avaliação: OWASP Top 10, API Security Top 10, ASVS e CSP. As políticas exatas de acesso padrão, exclusão de referências e autenticação em chamadas remotas devem ser formalizadas antes da PoC pública.

## Testes

Casos negativos para recurso não registrado/não autorizado, escalada de privilégio, referência a campo excluído, cache cross-context, payload inválido, expressões maliciosas, chamadas não autorizadas, resposta obsoleta e logs sem dados pessoais. Valide segurança no backend mesmo quando o frontend oculta/desabilita campos.

## Divulgação

Consulte [SECURITY.md](../../SECURITY.md). Não inclua exploit ou segredo real em issues públicas.
