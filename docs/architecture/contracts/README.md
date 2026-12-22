# Contratos — especificação inicial

Os exemplos abaixo são **propostas** e não contratos publicados. REST JSON independente da biblioteca visual e separado das APIs de negócio é decisão aceita.

As etapas 0 e 1 acrescentaram um [contrato experimental mínimo](../../guides/POC_CONTRACT.md), com JSON Schema 2020-12 em `contracts/poc-1/`. Ele não substitui a fixture ilustrativa abaixo nem aprova o contrato público. A compatibilidade de versões é exercitada nas duas linguagens; o produtor de metadados ainda não existe.

## Endpoints candidatos

| Método | Caminho | Semântica |
|---|---|---|
| GET | /api/ui/v1/resources | Recursos autorizados |
| GET | /api/ui/v1/resources/{resource} | Metadados comuns |
| GET | /api/ui/v1/resources/{resource}/views/{view} | Estrutura da view identificada |
| POST | /api/ui/v1/resources/{resource}/actions/{action} | Handler registrado e autorizado |

Base configurável. Accept-Language para resolução contextual; idioma e autorização não podem contaminar caches de outros usuários. Endpoint de listagem não revela recursos sem permissão. Erros de contrato e configurações inválidas devem ser diagnosticáveis.

## Exemplo de contrato

[Exemplo de schema de customer](customer-form.example.json) — fixture ilustrativa, não JSON Schema normativo. A definição JSON Schema formal, OpenAPI, semântica de versão e suporte a propriedades desconhecidas estão pendentes.

Modelar separadamente tipo canônico, nome/caminho de serialização, componente semântico, restrições, tradução, layout, regras e fontes de dados. Definir semântica de campo ausente/null, precisão decimal, fuso horário, arrays e chaves compostas. Não inferir tipo Java concreto no consumidor.

## Fórmulas e regras

Expressões devem ser validadas, limitadas e transportáveis. Exemplo conceitual: computed("quantity * unitPrice") declara dependências de quantity e unitPrice. A representação final (texto limitado, AST ou linguagem existente) será selecionada por PoC. Formalizar operadores, tipos, funções, ordem, ciclos e erros.

## Erros

RFC 9457 é candidato. Extensão de campo sugerida:
```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 422,
  "errors": [{"field": "cpf", "code": "customer.cpf.duplicate"}]
}
```
A aplicação define política HTTP e validação real; adaptadores aceitam outros formatos.

## Compatibilidade

Documentar consumidor/produtor e versões de contrato independentemente da versão do pacote. Manter fixtures compartilhadas, testes contra schemas inválidos, versões não suportadas, campos opcionais e ausência/null. Não expor código executável, URLs arbitrárias nem detalhes internos. Mudanças incompatíveis exigem decisão explícita e plano de migração.

## Estado implementado na etapa 3

Os candidatos anteriores permanecem históricos. O subconjunto executável atual é [REST_CONTRACT.md](../../guides/REST_CONTRACT.md), com [schemas e OpenAPI poc-2](../../../contracts/poc-2/openapi.json). Somente os três GETs e form estão implementados; actions, negociação de locale, caminho base configurável e engines continuam propostas. O produtor de metadados existe desde a etapa 2 e agora possui serialização validada independente do core. poc-1 foi preservado.

## Evolução experimental da etapa 4

Contrato ativo [poc-3](../../../contracts/poc-3/metadata.schema.json), com [OpenAPI](../../../contracts/poc-3/openapi.json), corpus NotEmpty e validação declarativa fixa. Os três caminhos v1 permanecem. poc-1/poc-2 foram preservados; versões incompatíveis são recusadas. Os dois adaptadores usam o mesmo documento, sem variação do backend/schema na troca visual. Limites e precisão em [VISUAL_POC.md](../../guides/VISUAL_POC.md).
