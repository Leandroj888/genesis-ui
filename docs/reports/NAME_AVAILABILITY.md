# Pesquisa de disponibilidade — Genesis UI

> Registro histórico: os caminhos físicos e comandos abaixo correspondem à etapa original. A organização vigente e o mapeamento estão no [relatório da etapa 4.1](MONOREPO_RESTRUCTURE_RESULTS.md).

Data da pesquisa: **16/12/2026**. Escopo: pesquisa preliminar de uso público e disponibilidade técnica. A decisão de nome conceitual permanece aceita, mas a adoção pública definitiva precisa ser reavaliada. Nenhuma conta, repositório, registro de marca ou pacote foi criado.

## Resultados

| Canal | Evidência | Conclusão |
|---|---|---|
| GitHub pessoal | https://github.com/Leandroj888/genesis-ui retornou página pública 404 no navegador, sem autenticação. | Não localizado publicamente; disponibilidade não comprovada (pode existir repositório privado). |
| GitHub global | https://github.com/genesis-community/genesis-ui ; https://github.com/kanakkholwal/genesis-ui ; https://github.com/infraguys/genesis_ui | O nome já é utilizado por terceiros, inclusive uma biblioteca de componentes. |
| npm | https://www.npmjs.com/package/genesis-ui exibiu pacote público 1.8.1, MIT, com descrição de projeto Angular; publicado há aproximadamente dez anos. | Nome sem escopo ocupado. |
| npm semelhante | https://www.npmjs.com/package/@marktiderman/genesis-ui | Colisão nominal e funcional relevante: componentes web React, layouts, ResourceView e RecordView; o ecossistema vinculado usa contratos gerados por introspecção. |
| Maven Central | https://central.sonatype.com/search?q=genesis-ui exibiu 0 resultados na pesquisa pública. | Não foi encontrado artefato por esse termo; não garante disponibilidade de coordenadas nem permissão de publicação. |
| Marcas | Uso público de Genesis UI e Genesis em software; https://docs.genesis.global/docs/develop/client-capabilities/framework-integration/ descreve Foundation UI e integração com frameworks. | Risco qualitativo de confusão significativo. Não foi concluída busca de anterioridade de registros por nome/classe. |

As buscas de GitHub, npm e Maven foram observadas no navegador; fontes indexadas complementaram a identificação de projetos. Os resultados podem mudar. Não há evidência suficiente para afirmar que a marca é livre ou que o nome infringe direitos. A disponibilidade de identificadores técnicos não equivale à disponibilidade jurídica.

## Recomendação

Manter Genesis UI como nome de trabalho, mas avaliar nome mais distintivo antes de divulgar, criar identidade visual definitiva ou publicar artefatos. Um prefixo pessoal reduz colisão técnica, não elimina risco de marca.

Coordenadas **propostas e não reservadas**, se o nome for mantido:

- GitHub: Leandroj888/genesis-ui, verificar autenticado antes de criar.
- Maven: groupId io.github.leandroj888 (ou subnamespace .genesisui), artifactId genesis-spring-boot-starter, genesis-core etc. Validar controle do namespace no Central Portal.
- npm: @leandroj888/genesis-core, @leandroj888/genesis-react, @leandroj888/genesis-antd etc., somente se o escopo estiver sob controle do mantenedor. Não usar genesis-ui sem escopo.

Referências dos mecanismos de namespace:
- https://central.sonatype.org/register/namespace/
- https://central.sonatype.org/faq/namespaces-vs-groupids/
- https://docs.npmjs.com/about-scopes/

## Busca de marca pendente

Consultar manualmente INPI (Brasil), WIPO Global Brand Database/Madrid Monitor, USPTO (EUA) e bases locais dos mercados pretendidos. Pesquisar GENESIS UI, GENESIS, GÊNESIS, variações ortográficas e fonéticas, sem limitar inicialmente a uma classe. Avaliar especialmente classes de Nice 9 (software baixável) e 42 (serviços de software/desenvolvimento), conforme especificação efetiva. Registrar titular, número, situação, território, produtos/serviços e semelhança visual/fonética; avaliar também o slogan e logotipo antes da publicação. Se necessário, consultar profissional de propriedade intelectual.

Fontes oficiais:
- https://www.gov.br/inpi/pt-br/servicos/marcas/guia-basico
- https://www.gov.br/inpi/pt-br/plataforma-integrada-de-atendimento/logica-dos-servicos
- https://busca.inpi.gov.br/pePI/
- https://www.wipo.int/en/web/global-brand-database/index
- https://www.wipo.int/en/web/madrid-system/check-availability
- https://www.uspto.gov/trademarks/search/federal-trademark-searching

Este relatório não constitui parecer jurídico, certificação de disponibilidade ou reserva de nomes. Não automatizar consultas à base WIPO onde proibidas pelos termos.
