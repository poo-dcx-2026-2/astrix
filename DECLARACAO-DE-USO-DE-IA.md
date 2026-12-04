# Declaração de uso de ferramentas de IA

Preencha e mantenha atualizado até a entrega final. A ausência da declaração, ou uma
declaração que não corresponde ao histórico do repositório, é tratada como problema de
autoria.

Usar IA não reduz a nota. Não conseguir explicar, testar e adaptar o que foi entregue,
sim.

## Equipe

| Nome | Matrícula |
|---|---|
| Jean Gustavo | 20210152676 |
| Igor Leandro | 20240009705 |
| Fábio Adriano Queirolo Taves | 20250104440 |

## Uso declarado

Uma linha por uso relevante. Se não houve uso, escreva "Não houve uso de ferramentas de IA".

| Data | Ferramenta | Finalidade | Arquivos/trechos afetados | O que foi revisado e alterado por vocês |
|---|---|---|---|---|
| 06/10/2026 | Antigravity AI Assistant | Apoio na estruturação do modelo de domínio, escrita de testes unitários e diagramação UML da Entrega 1 | `src/main/...`, `src/test/...`, `docs/...`, `README.md` | Código revisado, adaptado aos requisitos do contrato congelado, invariantes e testes validados |
| 17/11/2026 | Antigravity AI Assistant | Implementação do fluxo de empréstimos, devoluções, fila de reservas, persistência e suíte de testes da Entrega 2 | `EmprestimosEmMemoria.java`, `Emprestimo.java`, `Reserva.java`, `GerenciadorPersistencia.java`, `EmprestimoTest.java`, `PersistenciaTest.java`, `docs/decisoes.md` | Revisão integral das ordens de exceção da §3, ciclo de reserva, testes de idempotência, atomicidade e persistência |
| 15/11/2026 | DeepSeek | Orientação na instalação e configuração do ambiente de desenvolvimento para iniciar a Entrega 2 (Fábio) | Nenhum arquivo do repositório | Não se aplica: nenhuma saída da ferramenta foi incorporada ao repositório |
| 15/11/2026 a 17/11/2026 | Claude (Anthropic) | Orientação sobre Git e pull requests, diagnóstico do erro de permissão no push, preparação da inclusão de Fábio na tabela da equipe e nesta declaração, apoio na revisão do código da Entrega 2, e escrita do teste e da correção de `carregar()` para arquivo com dados inválidos, na branch `fix/carregar-atomico` (Fábio). Documentos do projeto foram enviados à ferramenta como contexto | `README.md`, `DECLARACAO-DE-USO-DE-IA.md`, `PersistenciaTest.java`, `BibliotecaInicial.java` | Fábio conferiu nome, matrícula e o texto destas linhas; rodou os testes, leu o teste e a correção de `carregar()` e consegue explicá-los; os comentários da revisão foram lidos e reescritos por ele antes de publicados no PR |
| 24/11/2026 | ChatGPT (OpenAI) | Apoio na implementação dos relatórios com Streams, elaboração de testes seguindo TDD e casos de fronteira | `RelatoriosNaoImplementados.java`, `EmprestimosEmMemoria.java`, `BibliotecaInicial.java`, `RelatorioTest.java` | Código inserido e ajustado pelo integrante, com execução dos testes antes e depois da implementação e validação de 99 testes sem falhas |
| 25/11/2026 | ChatGPT (OpenAI) | Apoio na documentação das decisões arquiteturais e atualização do diagrama UML | `docs/decisoes.md`, `docs/modelo.puml` | Documentação e relacionamentos inseridos pelo integrante conforme as implementações realizadas |
| 27/11/2026 | ChatGPT (OpenAI) | Orientação na configuração do Git, integração com a main e resolução de problemas de autenticação | Histórico de commits e integração de branches | Comandos executados pelo integrante e integração validada com 99 testes aprovados |
| 30/11/2026 | ChatGPT (OpenAI) | Geração da imagem atualizada do diagrama UML com Graphviz e apoio na declaração de uso de IA | `docs/modelo.png`, `DECLARACAO-DE-USO-DE-IA.md` | Imagem inserida no projeto e alterações registradas no GitHub |
| 30/11/2026 | Antigravity AI Assistant | Apoio pontual na estrutura de testes parametrizados, comparação com Java Streams para desempate em `itensMaisEmprestados(int n)` e revisão de texto na documentação | `RelatorioTest.java`, `RelatoriosNaoImplementados.java`, `docs/decisoes.md` | Lógica principal, casos de teste TDD, execução nas fases RED/GREEN (111 testes aprovados) e ajustes no UML/README conduzidos e validados por Jean Gustavo |
| 03/12/2026 | Claude (Anthropic) | Orientação para atualizar as branches dos PRs #2 e #3 com a `main` e resolução dos conflitos de merge no README e nesta declaração (Fábio) | `README.md`, `DECLARACAO-DE-USO-DE-IA.md` | Fábio conferiu o texto resultante antes do commit; as alterações sobre ele no README foram submetidas à revisão dos colegas no PR #2 |
| 03/12/2026 | Claude (Anthropic) | Escrita dos testes e da implementação de `usuariosComAtraso`, da regra `Emprestimo.estaAtrasadoEm`, da Decisão 13 e do UML; nomes nos testes parametrizados; `DemoRelatorios` e seções de limitações e cheiros do README; textos dos PRs #6 e #7 e desta linha de contribuição; execução, no IntelliJ, da mutação 1 descrita no PR #8 (remoção de `.distinct()`); a mutação 2 (remoção de `.sorted()`) foi feita por Fábio, à mão e sem IA (Fábio) | `RelatorioTest.java`, `RelatoriosNaoImplementados.java`, `Emprestimo.java`, `EmprestimosEmMemoria.java`, `DemoRelatorios.java`, `docs/decisoes.md`, `docs/modelo.puml`, `README.md`, `DECLARACAO-DE-USO-DE-IA.md` | Fábio revisou as mudanças no IntelliJ antes de cada commit, rodou `mvn verify` (121 testes aprovados) e o `DemoRelatorios`, e consegue explicar a regra de atraso e o pipeline de Streams de `usuariosComAtraso` |
| 04/12/2026 | ChatGPT (OpenAI) | Apoio na revisão final da Entrega 3, atualização da documentação arquitetural, orientação para exportação do diagrama UML com PlantUML e organização dos commits (Igor Leandro) | `docs/decisoes.md`, `docs/modelo.png`, `DECLARACAO-DE-USO-DE-IA.md` | Igor realizou as alterações documentais, exportou o diagrama pelo IntelliJ, conferiu as modificações pelo Git e validou o projeto com 122 testes aprovados. Nenhuma implementação Java foi alterada. |
## Compromisso

Ao entregar, a equipe declara que:

- entende cada trecho do código entregue e consegue explicá-lo oralmente;
- testou o que foi gerado, e não apenas verificou que compila;
- adaptou o que foi gerado ao contrato e às decisões de design do projeto.

Assinaturas (nome e data):
Jean Gustavo — 30/11/2026  
Igor Leandro — 04/12/2026  
Fábio Adriano Queirolo Taves — 03/12/2026
