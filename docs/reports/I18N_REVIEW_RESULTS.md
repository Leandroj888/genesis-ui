# Revisão da internacionalização da demonstração

Incremento anterior e separado da migração estrutural da etapa 4.1. Requisito: tradução da opção do adaptador na captura mobile em inglês, atendendo ao subconjunto de FR-13 e preservando FR-15/19 e ADR-027.

## Correção

A opção de valor canônico native agora usa demo.native: HTML nativo em português e Native HTML em inglês. O título Laboratório visual também passou pelo mesmo dicionário, com Visual lab em inglês. Valores canônicos, nome Ant Design e autônimos Português/English foram preservados. Não houve mudança de backend, API, schema, dependência ou versão.

Os testes DOM verificam a mudança nos dois idiomas e o retorno ao português. O E2E verifica Native HTML e a ausência de HTML nativo após selecionar inglês, inclusive no fluxo que produz a captura mobile. Metadados, enum e estado continuam preservados ao trocar idioma/adaptador.

## Verificação anterior à migração

O teste direcionado falhou inicialmente em duas asserções de tradução e passou após a correção. npm test aprovou 75 testes e cobertura aplicável por arquivo de 100%. A execução completa npm run quality foi repetida antes de mover diretórios; log em reports/pre-restructure-quality.log, com saída 0.

Java: 109 testes, 148/148 mutantes KILLED; frontend: 75 testes, mais duas verificações de relatórios, 741/741 mutantes Killed e E2E 4/4. A diferença em relação aos 735 mutantes da etapa 4 decorre exclusivamente das duas entradas de dicionário adicionadas: seis mutantes adicionais, todos eliminados. Cobertura: 252 statements, 186 branches, 89 funções e 180 linhas, todos 100%. Onze auditorias axe sem violações detectadas, preservando os seis resultados inconclusivos de contraste Ant Design.

A captura [HTML nativo mobile em inglês](../screenshots/native-mobile.png) é regenerada pelo E2E real, assim como a captura [Ant Design mobile](../screenshots/antd-mobile.png). Não se declara conformidade WCAG integral. As verificações humanas e limitações da baseline permanecem abertas.
