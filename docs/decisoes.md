# Registro de Decisões de Design e Arquitetura — Entregas 2 e 3

Este documento registra as decisões estruturais de modelagem orientada a objetos, padrões GRASP, design, persistência, relatórios com Java Streams e estratégias de testes adotadas nas Entregas 2 e 3 do Sistema de Biblioteca, conforme os requisitos dos respectivos enunciados.
---

### Decisão 1: Composição vs. Herança na Modelagem de Item e Exemplar (Aula 11)
* **Contexto:** Uma obra intelectual catalogada no acervo (livro, periódico, mídia) pode ter múltiplas cópias físicas tombadas para empréstimo e reserva na biblioteca.
* **Decisão:** Optou-se pela **composição** estrita entre `Item` e `Exemplar`, onde um `Item` contém e gerencia sua lista de `Exemplar`, e cada `Exemplar` possui uma referência ao `Item` ao qual pertence e seu respectivo `StatusExemplar`.
* **Alternativa rejeitada:** Herança entre classes (fazer `Exemplar extends Item` ou modelar subtipos rígidos de exemplares herdando de itens). Essa alternativa foi rejeitada porque um exemplar físico não é uma especialização do conceito de obra bibliográfica, mas sim uma instância materializada da mesma. Herança geraria duplicação desnecessária dos metadados da obra (título, autor, categoria, ano) em cada exemplar criado e impediria a alteração dinâmica de status.
* **Consequência:** Baixo acoplamento e reuso limpo: os metadados da obra ficam centralizados no `Item`, permitindo adicionar novos exemplares independentes e consultar a disponibilidade agregada (`getExemplaresDisponiveis()`) sem redundância de dados.

---

### Decisão 2: Interfaces e Polimorfismo Restritos a Substituição Real (Aula 11)
* **Contexto:** O contrato define interfaces para os serviços da biblioteca (`AcervoService`, `UsuarioService`, `EmprestimoService`, `RelatorioService`, `Biblioteca`).
* **Decisão:** Manter interfaces apenas nas fronteiras de contrato estipuladas onde há intenção explícita de polimorfismo ou inversão de controle (como a troca da implementação de memória por persistência ou mock em testes). As entidades centrais do modelo (`Item`, `Exemplar`, `Usuario`, `Emprestimo`, `Reserva`) foram mantidas como classes concretas de domínio ricas em comportamento.
* **Alternativa rejeitada:** Criar interfaces genéricas do tipo `IItem`, `IExemplar`, `IEmprestimo` ou hierarquias artificiais de "EntidadeBase" sem substituição comportamental real.
* **Consequência:** Código sem complexidade acidental, atendendo estritamente ao critério da disciplina de que interfaces só existem onde há variação real de comportamento.

---

### Decisão 3: Reorganização GRASP — Padrão Information Expert para Validações e Ciclo de Vida do Empréstimo (Aula 12)
* **Contexto:** Na versão inicial do sistema, campos primitivos ou estruturas esparsas nos serviços poderiam ser tentados para controlar status e prazos de devolução.
* **Decisão:** Pelo padrão **Information Expert (Especialista na Informação)**, a responsabilidade de calcular a data prevista de devolução (somando `PRAZO_EM_DIAS`), verificar se a devolução está em atraso (`dataPrevistaDeDevolucao.isBefore(dataReferencia)`) e validar coerência de datas foi atribuída à entidade de domínio `Emprestimo`.
* **Alternativa rejeitada:** Manter a entidade `Emprestimo` como modelo anêmico (apenas getters/setters) e realizar todos os cálculos de prazos, atrasos e transições de status soltos dentro de métodos de `EmprestimosEmMemoria`.
* **Consequência:** **Alta Coesão** no objeto de domínio e **Baixo Acoplamento** no serviço: as invariantes e regras temporais do empréstimo ficam encapsuladas na entidade especialista, facilitando testes unitários isolados e evitando espalhamento de regras de negócio.

---

### Decisão 4: Reorganização GRASP — Padrão Controller e Information Expert na Fila de Reservas (Aula 12)
* **Contexto:** A devolução de um exemplar precisa saber se existe usuário aguardando na fila de reserva daquele item, separando o exemplar físico para o reservante prioritário ou liberando-o ao acervo.
* **Decisão:** A classe `EmprestimosEmMemoria` atua como **Controller** das operações de empréstimo e reserva, enquanto a entidade `Reserva` atua como **Information Expert** do seu estado de atendimento e vínculo com exemplar separado (`tomboExemplarSeparado`). Ao devolver um exemplar (`devolver`), o serviço busca na fila do item a reserva mais antiga sem exemplar separado e vincula o exemplar a ela; ao cancelar uma reserva (`cancelarReserva`), o exemplar separado é automaticamente repassado para a próxima reserva da fila ou devolvido ao status `DISPONIVEL`.
* **Alternativa rejeitada:** Deixar que `AcervoEmMemoria` ou a classe `Exemplar` gerenciem filas de reservas de usuários e regras de prioridade.
* **Consequência:** As responsabilidades do acervo (itens e exemplares) ficam totalmente desacopladas da lógica de usuários e listas de espera. `AcervoEmMemoria` apenas mantém os exemplares físicos e seus status fundamentais, mantendo cada serviço focado em sua única responsabilidade.

---

### Decisão 5: Padrão Facade — Porta Única de Entrada do Sistema (Aula 13)
* **Contexto:** O sistema bibliotecário necessita de um ponto único e seguro de comunicação com o domínio, permitindo que os testes, programas de demonstração e eventuais interfaces gráficas utilizem seus serviços sem acessar diretamente as estruturas internas.
* **Decisão:** A classe `BibliotecaInicial` implementa a interface `Biblioteca` atuando estritamente como **Facade (Fachada)** do sistema. Ela agrega e orquestra os subsistemas `AcervoService`, `UsuarioService`, `EmprestimoService`, `RelatorioService` e a persistência em arquivo.
* **Alternativa rejeitada:** Permitir que consumidores externos ou futuras interfaces visuais acessem diretamente coleções em memória, mapas de entidades internas ou instâncias do gerenciador de persistência.
* **Consequência:** Ponto único de entrada desacoplado, garantindo encapsulamento absoluto do domínio: a interface gráfica ou testes falam apenas com a Facade, sem conhecer a estrutura interna dos dados.

---

### Decisão 6: Destino das Reservas de Usuário Desativado (Decisão de Equipe — §3 e §3.1)
* **Contexto:** O enunciado estipula que a consequência da desativação de um usuário sobre suas reservas pendentes é uma decisão a ser deliberada e registrada pela equipe.
* **Decisão:** Ao desativar um usuário através de `desativarUsuario(matricula)`, todas as suas reservas ativas são **canceladas automaticamente** através de `emprestimos.cancelarReservasDoUsuario(matricula)`. Caso qualquer uma dessas reservas já contasse com um exemplar reservado separado para retirada, o exemplar é repassado imediatamente para a próxima reserva sem exemplar da fila ou volta ao status `DISPONIVEL` se não houver fila.
* **Alternativa rejeitada:** Manter a reserva ativa na fila do item para um usuário desativado. Essa alternativa bloquearia exemplares físicos escassos para membros inativos que não teriam permissão de realizar empréstimos, prejudicando os demais usuários ativos da biblioteca.
* **Consequência:** Integridade do acervo garantida e máxima rotatividade das obras: exemplares não ficam retidos para usuários que não podem pegá-los emprestados, beneficiando diretamente os usuários ativos.

---

### Decisão 7: Separação de Persistência e Domínio com Atomicidade no Carregamento (Aula 14 — §2.3)
* **Contexto:** A biblioteca deve persistir seu estado completo em arquivo no diretório `dados/` ou no caminho configurado via propriedade de sistema `biblioteca.dados`, garantindo que nenhuma classe de domínio realize operações de E/S.
* **Decisão:** Criou-se a classe `GerenciadorPersistencia` no pacote `persistencia`, responsável por ler e escrever o snapshot de dados `DadosPersistencia`. O salvamento e carregamento utilizam exclusivamente `try-with-resources` e convertem qualquer `IOException` em `PersistenciaException` preservando a causa com `initCause()`. O carregamento é **atômico**: os dados do arquivo são primeiro lidos e validados estruturalmente; apenas se a integridade for 100% comprovada o estado em memória é substituído. Se o arquivo estiver corrompido, `carregar()` lança `PersistenciaException` sem alterar o estado em memória. Se o arquivo ou diretório estiver ausente, o sistema inicializa com estado vazio sem falhar.
* **Alternativa rejeitada:** Fazer as classes de domínio (`Item`, `Exemplar`, `Usuario`) gravarem a si mesmas diretamente em arquivo ou realizar salvamento parcial que deixasse resíduo de dados caso ocorresse falha no meio do processo.
* **Consequência:** Separação total de responsabilidades (domínio puro sem E/S), robustez e segurança transacional contra falhas e corrupção de arquivos em conformidade rigorosa com a rubrica.

---

## Registro de Decisões de Design e Arquitetura — Entrega 3

### Decisão 8: Utilização de Streams na Implementação dos Relatórios

* **Contexto:** O sistema precisa produzir relatórios a partir dos dados de empréstimos e exemplares cadastrados, sem modificar o estado da biblioteca.
* **Decisão:** Utilizar a API de Streams do Java nos métodos `emprestimosPorCategoria()` e `taxaDeOcupacaoDoAcervo()`, empregando operações como `map`, `flatMap`, `filter`, `count`, `groupingBy` e `counting`.
* **Alternativa rejeitada:** Utilizar estruturas de repetição tradicionais com contadores e mapas preenchidos manualmente.
* **Consequência:** Código mais declarativo, com responsabilidades bem definidas e consultas sem efeitos colaterais sobre os dados da biblioteca.

---

### Decisão 9: Injeção de Dependências e Encapsulamento dos Dados

* **Contexto:** Os relatórios precisam acessar informações dos serviços de acervo, empréstimos e usuários já existentes.
* **Decisão:** Utilizar injeção de dependências pelo construtor de `RelatoriosNaoImplementados`, recebendo as instâncias existentes de `AcervoEmMemoria`, `UsuariosEmMemoria` e `EmprestimosEmMemoria`. O método interno `listarTodosEmprestimos()` utiliza `List.copyOf()` para retornar uma lista estruturalmente não modificável.
* **Alternativa rejeitada:** Criar novas instâncias dos serviços, utilizar atributos estáticos compartilhados ou expor diretamente os mapas internos.
* **Consequência:** Os relatórios consultam o mesmo estado gerenciado pela biblioteca, preservando o encapsulamento das coleções e evitando duplicação de dados. As entidades retornadas são utilizadas exclusivamente para leitura.

---

### Decisão 10: Normalização das Categorias e Preservação do Histórico

* **Contexto:** Uma categoria pode ser cadastrada com diferentes combinações de letras maiúsculas e minúsculas. Além disso, empréstimos devolvidos devem permanecer no histórico.
* **Decisão:** Normalizar as categorias com `toLowerCase(Locale.ROOT)` e contabilizar todos os empréstimos registrados, incluindo ativos e devolvidos, mesmo quando o exemplar tenha sido posteriormente baixado. Caso um empréstimo esteja associado a um exemplar inexistente, lançar `IllegalStateException`, preservando a causa original.
* **Alternativa rejeitada:** Agrupar categorias considerando diferenças entre maiúsculas e minúsculas, contabilizar somente empréstimos ativos ou ignorar silenciosamente inconsistências nos dados.
* **Consequência:** Relatórios consistentes, independentes da configuração regional do ambiente e capazes de preservar o histórico de utilização do acervo.

---

### Decisão 11: Critérios para o Cálculo da Taxa de Ocupação

* **Contexto:** A taxa de ocupação deve representar a proporção de exemplares emprestados em relação aos exemplares válidos do acervo.
* **Decisão:** Excluir exemplares com status `INDISPONIVEL` do denominador e contabilizar somente exemplares com status `EMPRESTADO` no numerador. Exemplares reservados permanecem no denominador. Quando não existirem exemplares válidos, retornar `0.0`.
* **Alternativa rejeitada:** Considerar todos os exemplares cadastrados, incluindo os baixados, ou realizar a divisão sem verificar se o denominador é zero.
* **Consequência:** Cálculo coerente com o estado do acervo, evitando divisão por zero e resultados distorcidos.

---

### Estratégia de Testes e Validação

A implementação dos dois relatórios seguiu a abordagem de desenvolvimento orientado a testes (TDD).

Inicialmente, foram escritos oito testes utilizando a fábrica da biblioteca, com datas fixas e preparação independente dos cenários por meio de `@BeforeEach`.

Na fase RED, os oito novos testes apresentaram erros esperados devido à ausência de implementação, enquanto os 89 testes anteriores continuaram passando.

Na fase GREEN, após a implementação dos relatórios, os 97 testes foram aprovados.

Posteriormente, foram acrescentados dois casos de fronteira:

* Acervo com todos os exemplares baixados, verificando o retorno de uma taxa de ocupação igual a zero.
* Empréstimo devolvido cujo exemplar foi posteriormente baixado, verificando a preservação do histórico por categoria.

A execução final apresentou 99 testes aprovados, sem falhas, erros ou testes ignorados.

**Commits de referência (parte 1):**

* `82042f8` — Criação dos testes iniciais.
* `3844b0e` — Padronização do nome do arquivo de testes.
* `e5e9160` — Implementação dos relatórios com Streams.
* `ce08934` — Inclusão dos casos de fronteira.

---

### Decisão 12: Ranking de Itens Mais Emprestados (`itensMaisEmprestados`) com Streams e Desempate Determinístico

* **Contexto:** O contrato do serviço de relatórios exige o método `itensMaisEmprestados(int n)`, que deve retornar os `n` itens com maior quantidade de empréstimos no histórico, ordenados de forma decrescente pela quantidade e, em caso de empate, pelo título ignorando maiúsculas e minúsculas. Também é necessário validar valores inválidos de `n`.
* **Decisão:** Validar `n <= 0` logo no início do método lançando `DadosInvalidosException` (exceção não verificada prevista em `contrato.excecoes`). Contabilizar todo o histórico em `emprestimos.listarTodosEmprestimos()`, resolvendo o `Item` pelo tombo do exemplar por meio do auxiliar compartilhado `obterItemDoEmprestimo` (reutilizado também por `emprestimosPorCategoria()` para evitar duplicação). Agrupar com `Collectors.groupingBy(item -> item, Collectors.counting())`, ordenar de forma decrescente pela contagem com desempate via `String.CASE_INSENSITIVE_ORDER` sobre o título (e desempate secundário por código para total determinismo), limitar com `.limit(n)` e converter para `ItemView` reutilizando `acervo.paraView(...)` (promovido para visibilidade de pacote). Itens sem nenhum empréstimo não entram no ranking; assim, em um acervo sem empréstimos, o método retorna uma lista vazia.
* **Alternativa rejeitada:** Contabilizar apenas empréstimos ativos, manter laços imperativos com listas auxiliares ou incluir itens com zero empréstimos no resultado quando `n` for maior que o número de obras emprestadas.
* **Consequência:** Ranking consistente com o restante do módulo de relatórios, imutável na saída (`toList()`), determinístico em empates e sem duplicação da lógica de mapeamento para `ItemView`.

---

### Estratégia de Testes e Validação — `itensMaisEmprestados(int n)`

O desenvolvimento de `itensMaisEmprestados(int n)` seguiu rigorosamente o ciclo TDD:

1. **Fase RED (`a907457`):** Foram adicionados testes em `RelatorioTest` cobrindo acervo sem empréstimos, ordenação decrescente (inclusive somando múltiplos exemplares do mesmo item), desempate por título ignorando maiúsculas/minúsculas, preservação do histórico após baixa de exemplar, teste parametrizado com `@CsvSource` para diferentes valores de limite `n` e teste parametrizado com `@ValueSource` para valores inválidos (`n <= 0`). Todos os 12 casos novos falharam com `UnsupportedOperationException`, enquanto os 99 testes anteriores permaneceram aprovados.
2. **Fase GREEN (`eb13d2e`):** Após a implementação com Streams e reutilização de `paraView`, toda a suíte foi executada com `mvn verify`, totalizando **111 testes aprovados**, com 0 falhas, 0 erros e 0 testes ignorados.

**Commits de referência (parte 2 — `entrega-3-ranking-emprestimos`):**

* `a907457` — Testes TDD e parametrizados para `itensMaisEmprestados(int n)`.
* `eb13d2e` — Implementação de `itensMaisEmprestados(int n)` com Java Streams e extração de helper.

---

### Decisão 13: Usuários com Atraso (`usuariosComAtraso`) com Streams e Regra de Atraso Única em `Emprestimo`

* **Contexto:** O contrato exige `usuariosComAtraso(LocalDate data)`: os usuários com pelo menos um empréstimo não devolvido cuja data prevista é anterior a `data` (no próprio dia previsto ainda não há atraso, como em `listarAtrasados`), cada usuário uma vez só, em ordem de matrícula, e `DadosInvalidosException` para data nula. A mesma regra de atraso já existia escrita à mão dentro de `listarAtrasados` (`isAtivo() && dataPrevistaDeDevolucao.isBefore(data)`); a Decisão 3 dizia que essa regra pertencia a `Emprestimo`, mas a entidade não tinha um método para ela.
* **Decisão:** Criar `Emprestimo.estaAtrasadoEm(LocalDate data)` como regra única de atraso (Information Expert) e usá-la tanto em `listarAtrasados` quanto no relatório. O relatório é um pipeline de Streams, uma ideia por linha: filtrar os empréstimos atrasados, extrair a matrícula, remover repetidas com `distinct()`, ordenar com `sorted()` e converter para `UsuarioView` por `usuarios.buscarUsuario(...)`, por meio do auxiliar `obterUsuarioView` (mesmo padrão de `obterItemDoEmprestimo`). A visão vem do serviço de usuários, então reflete o estado no momento da consulta.
* **Alternativa rejeitada:** Repetir a condição de atraso dentro do relatório, ou montar a lista com um laço e um `Set` auxiliar para evitar repetidos. A primeira criaria duas cópias da regra que poderiam divergir na fronteira do dia previsto; a segunda espalharia efeitos colaterais por variáveis de fora do pipeline.
* **Consequência:** A fronteira do atraso fica definida num lugar só e vale igual para `listarAtrasados` e para o relatório. O relatório só lê o estado e devolve lista imutável (`toList()`).

### Estratégia de Testes e Validação — `usuariosComAtraso(LocalDate data)`

Desenvolvido em TDD, em dois commits na branch `entrega-3-usuarios-com-atraso`:

1. **Fase RED:** testes em `RelatorioTest` para: nenhum empréstimo; fronteira da data prevista com `@ParameterizedTest(name = ...)` e `@CsvSource` (véspera, dia previsto e dia seguinte); empréstimo devolvido com atraso que deixa de contar; usuário com dois atrasos aparecendo uma vez; ordem por matrícula, diferente da ordem por nome e da ordem dos empréstimos; usuário em dia junto com usuário atrasado; visão igual à de `buscarUsuario`; data nula. Os 10 casos novos falharam com `UnsupportedOperationException` e os anteriores continuaram passando.
2. **Fase GREEN:** implementação com Streams e extração de `estaAtrasadoEm`; suíte completa aprovada no `mvn verify` do pipeline.

**Casos-limite novos (§2.2):**

* **Dia previsto de devolução:** consulta exatamente na data prevista não é atraso; um dia depois, é. Cobre a fronteira `isBefore` (estrita) entre "em dia" e "atrasado".
* **Devolução com atraso:** um empréstimo devolvido depois do prazo não conta mais. Cobre a fronteira entre empréstimo ativo e devolvido.
