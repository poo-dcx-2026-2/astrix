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

## Uso declarado

Uma linha por uso relevante. Se não houve uso, escreva "Não houve uso de ferramentas de IA".

| Data | Ferramenta | Finalidade | Arquivos/trechos afetados | O que foi revisado e alterado por vocês |
|---|---|---|---|---|
| 06/10/2026 | Antigravity AI Assistant | Apoio na estruturação do modelo de domínio, escrita de testes unitários e diagramação UML da Entrega 1 | `src/main/...`, `src/test/...`, `docs/...`, `README.md` | Código revisado, adaptado aos requisitos do contrato congelado, invariantes e testes validados |
| 17/11/2026 | Antigravity AI Assistant | Implementação do fluxo de empréstimos, devoluções, fila de reservas, persistência e suíte de testes da Entrega 2 | `EmprestimosEmMemoria.java`, `Emprestimo.java`, `Reserva.java`, `GerenciadorPersistencia.java`, `EmprestimoTest.java`, `PersistenciaTest.java`, `docs/decisoes.md` | Revisão integral das ordens de exceção da §3, ciclo de reserva, testes de idempotência, atomicidade e persistência |
| 24/11/2026 | ChatGPT (OpenAI) | Apoio na implementação dos relatórios com Streams, elaboração de testes seguindo TDD e casos de fronteira | `RelatoriosNaoImplementados.java`, `EmprestimosEmMemoria.java`, `BibliotecaInicial.java`, `RelatorioTest.java` | Código inserido e ajustado pelo integrante, com execução dos testes antes e depois da implementação e validação de 99 testes sem falhas |
| 25/11/2026 | ChatGPT (OpenAI) | Apoio na documentação das decisões arquiteturais e atualização do diagrama UML | `docs/decisoes.md`, `docs/modelo.puml` | Documentação e relacionamentos inseridos pelo integrante conforme as implementações realizadas |
| 27/11/2026 | ChatGPT (OpenAI) | Orientação na configuração do Git, integração com a main e resolução de problemas de autenticação | Histórico de commits e integração de branches | Comandos executados pelo integrante e integração validada com 99 testes aprovados |
| 30/11/2026 | ChatGPT (OpenAI) | Geração da imagem atualizada do diagrama UML com Graphviz e apoio na declaração de uso de IA | `docs/modelo.png`, `DECLARACAO-DE-USO-DE-IA.md` | Imagem inserida no projeto e alterações registradas no GitHub |
| 30/11/2026 | Antigravity AI Assistant | Apoio pontual na estrutura de testes parametrizados, comparação com Java Streams para desempate em `itensMaisEmprestados(int n)` e revisão de texto na documentação | `RelatorioTest.java`, `RelatoriosNaoImplementados.java`, `docs/decisoes.md` | Lógica principal, casos de teste TDD, execução nas fases RED/GREEN (111 testes aprovados) e ajustes no UML/README conduzidos e validados por Jean Gustavo |

## Compromisso

Ao entregar, a equipe declara que:

- entende cada trecho do código entregue e consegue explicá-lo oralmente;
- testou o que foi gerado, e não apenas verificou que compila;
- adaptou o que foi gerado ao contrato e às decisões de design do projeto;
- está ciente de que cada integrante fará uma alteração individual em sala, sem consulta,
  na defesa da Entrega 3.

Assinaturas (nome e data):
Jean Gustavo — 30/11/2026  
Igor Leandro — 30/11/2026