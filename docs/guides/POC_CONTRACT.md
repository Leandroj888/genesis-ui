# Contrato mínimo experimental

Escopo: etapa 0 e comportamento mínimo da etapa 1. Relacionado ao ADR-018, ainda proposto para a API definitiva. A fixture histórica de docs/contracts não foi substituída.

## Estrutura

JSON Schema 2020-12 em `contracts/poc-1/metadata.schema.json`. O produtor e o consumidor devem reconhecer exatamente `poc-1`; null, ausência e outras versões são inválidos. Nenhum endpoint está implementado. Os caminhos em docs/contracts continuam candidatos.

Envelope: `schemaVersion`, `resource`, `view`, `viewType` e `fields` obrigatórios; `title` opcional. Nesta revisão, somente `viewType=form`. Identificadores são explícitos, sem decidir a convenção do nome de classe. O tipo não leva detalhes Java ou nomes de componentes concretos.

Campo: `name`, `type`, `component` e `label` obrigatórios. Tipos experimentais: string, boolean e decimal. `required` e `nullable` opcionais e booleanos; ausência significa false neste experimento. Tradução: chave e fallback não vazios. Metadados opcionais ausentes são aceitos; null não substitui ausência. Propriedades desconhecidas são rejeitadas para impedir aceitação silenciosa de formatos não suportados.

O limite experimental de 100 campos contém o teste de fronteira, sem estabelecer limite do produto. JSON Schema não garante unicidade por nome, existência no registro, ausência de referências proibidas ou autorização. Esses controles terão validação semântica própria.

## Valores e evolução

O envelope descreve estrutura e não transporta valores de negócio. Proposta para a etapa seguinte: decimais canônicos como strings decimais, sem conversão por Number; enum com valor string estável e label traduzido. Datas, fuso, objetos aninhados, arrays, layout, regras, opções e erros ainda exigem expansão do schema e revisão das pendências. Não simular suporte ausente.

Ausência em payload parcial significa não enviar aquela propriedade; não equivale a limpar. Null é um valor distinto, permitido somente conforme o contrato de dados da aplicação. A semântica definitiva de CLEAR permanece em OD-08/13. EXCLUDE continua preservando estado e removendo do payload conforme ADR-004; exclusão de segurança remove os próprios metadados e referências.

## Fronteiras e segurança para a PoC futura

Registrar tipos explicitamente, rejeitar colisões e nunca resolver nomes arbitrários de classes vindos do cliente. Cache somente da estrutura estática imutável; autorização e contexto isolados por requisição. Não compartilhar resposta contextual entre usuários/tenants/locales. Proposta conservadora inicial: resposta contextual sem cache HTTP compartilhado.

Autorização de recurso/view/ação deve ocorrer no servidor, com negação na ausência de decisão permissiva. Nenhum override visual pode recuperar campo excluído. Regras locais não substituem validação e autorização da API de negócio. Não criar autenticação proprietária nem linguagem de expressão nesta fundação.

A política de descoberta, profundidade, herança, Jackson e precedência continua em OD-04/05. Não implementar reflection, cache, endpoints ou renderização orientada a metadados antes da autorização para a etapa 2.

## Acessibilidade e observabilidade

Os adaptadores futuros devem preservar nome acessível, descrição, estado, foco e mensagens traduzidas. O smoke test SSR somente verifica a integração e marcação básica; não certifica WCAG, teclado, contraste ou leitor de tela.

O contrato não transporta configuração de exportação nem valores para telemetria. As futuras operações de geração, cache e renderização devem permitir instrumentação desligável, baixa cardinalidade e ausência de dados pessoais, conforme ADR-014. Nenhuma operação de geração existe nesta etapa.

## Evolução na etapa 3

Este arquivo preserva o experimento histórico poc-1. O contrato executável atual foi expandido separadamente em `contracts/poc-2/`, com gerador, serialização, REST e decoder frontend, conforme [REST_CONTRACT.md](REST_CONTRACT.md). O consumidor novo rejeita poc-1; o helper antigo continua testando o contrato histórico, sem migração implícita.
