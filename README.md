# Sistema de Gestão de Acervo e Biblioteca

Projeto desenvolvido para a disciplina de **Programação Orientada a Objetos** — DCX/CCAE/UFPB.  
**Entrega 2: Design e Persistência | Entrega 3: Relatórios e Streams**.

---

## 1. Visão Geral do Domínio

O sistema gerencia o acervo bibliográfico, os usuários, os empréstimos, devoluções e a fila de reservas de uma biblioteca universitária, com persistência completa em arquivo.

As entidades centrais do domínio são:
* **Item**: Representa a obra intelectual cadastrada no acervo (código único, título, autoria, categoria e ano de publicação).
* **Exemplar**: Representa a unidade física correspondente a um Item, identificada por tombo único global e estado (`DISPONIVEL`, `EMPRESTADO`, `RESERVADO`, `INDISPONIVEL`).
* **Usuario**: Representa o membro da comunidade acadêmica (matrícula, nome, situação ativa e contagem de empréstimos ativos).
* **Emprestimo**: Registro de empréstimo com identificador único, tombo, matrícula, data de empréstimo, data prevista (prazo de 14 dias), data de devolução e status (`ATIVO`, `DEVOLVIDO`, `ATRASADO`).
* **Reserva**: Registro da fila de espera por ordem de chegada para itens que não possuem exemplares disponíveis, com posição na fila e controle de separação de exemplar após devolução.

---

## 2. Mapa do Projeto

A estrutura de diretórios do projeto está organizada da seguinte forma:

```text
astrix-main/
├── .github/workflows/
│   └── build.yml               # Pipeline de integração contínua (GitHub Actions com Maven e JDK 21)
├── dados/
│   ├── itens-exemplo.csv       # Arquivo de dados de exemplo para o acervo (PRESERVADO, nunca sobrescrito)
│   └── biblioteca.dat          # Arquivo binário de persistência gerado em tempo de execução (ignorado no git)
├── docs/
│   ├── decisoes.md             # Registro completo das decisões de design, GRASP, arquitetura e Streams (Entregas 2 e 3)
│   ├── modelo.puml             # Diagrama de classes UML do domínio e arquitetura em formato PlantUML
│   ├── modelo.png              # Imagem gerada do diagrama UML do sistema
│   ├── devolutiva-entrega-1.md # Feedback e correções da Entrega 1
│   └── devolutiva-entrega-2.md # Feedback e ajustes da Entrega 2
├── src/
│   ├── main/java/br/ufpb/dcx/poo/biblioteca/
│   │   ├── Fabrica.java        # Ponto de entrada oficial para instanciação independente da Biblioteca
│   │   ├── DemoRelatorios.java # Programa de demonstração dos quatro relatórios (Entrega 3)
│   │   ├── contrato/           # Pacote CONGELADO com interfaces, records de visualização e exceções
│   │   │   ├── Biblioteca.java
│   │   │   ├── AcervoService.java
│   │   │   ├── UsuarioService.java
│   │   │   ├── EmprestimoService.java
│   │   │   ├── RelatorioService.java
│   │   │   ├── *View.java
│   │   │   ├── Status*.java
│   │   │   └── excecoes/
│   │   ├── persistencia/       # Módulo isolado de persistência (domínio livre de E/S)
│   │   │   ├── GerenciadorPersistencia.java  # Leitura e escrita atômica com try-with-resources
│   │   │   └── DadosPersistencia.java        # DTO Snapshot serializável do estado completo
│   │   └── inicial/            # Implementação do modelo de domínio e serviços
│   │       ├── Item.java                 # Entidade Item com proteção de invariantes
│   │       ├── Exemplar.java             # Entidade Exemplar com transição de status
│   │       ├── Usuario.java              # Entidade Usuario
│   │       ├── Emprestimo.java           # Entidade Emprestimo (Information Expert de datas e prazos)
│   │       ├── Reserva.java              # Entidade Reserva com gestão de posições e separação
│   │       ├── AcervoEmMemoria.java      # Implementação do AcervoService
│   │       ├── UsuariosEmMemoria.java    # Implementação do UsuarioService
│   │       ├── EmprestimosEmMemoria.java # Implementação do EmprestimoService (empréstimos e reservas)
│   │       ├── RelatoriosNaoImplementados.java # Implementação de RelatorioService: os quatro relatórios da Entrega 3
│   │       └── BibliotecaInicial.java    # Ponto de entrada centralizador (Padrão Facade)
│   └── test/java/br/ufpb/dcx/poo/biblioteca/
│       ├── AcervoTest.java        # Suíte de testes do acervo (E1 + E2: categorias, baixa e correções)
│       ├── UsuarioTest.java       # Suíte de testes de usuários (E1 + E2: desativação e reativação)
│       ├── EmprestimoTest.java    # Suíte de testes de empréstimos, devoluções e ciclo de reservas
│       ├── PersistenciaTest.java  # Suíte de persistência (ida e volta, @TempDir, ausente e corrompido)
│       ├── RelatorioTest.java     # Suíte de testes dos relatórios com Streams, TDD e casos parametrizados
│       └── FabricaTest.java       # Suíte de testes de isolamento e integridade da Fábrica
├── pom.xml                     # Configuração do Maven (Java 21, JUnit 5 Surefire)
├── DECLARACAO-DE-USO-DE-IA.md  # Registro transparente do uso de ferramentas de IA
└── README.md                   # Documentação completa do projeto
```

---

## 3. Onde Ficam os Dados (Persistência)

* **Diretório padrão:** `dados/` na raiz de execução do projeto.
* **Propriedade de sistema:** Caso a propriedade JVM `biblioteca.dados` esteja definida (`System.getProperty("biblioteca.dados")`), o sistema utilizará o caminho especificado por ela. É através dessa propriedade que os testes automatizados apontam a persistência para pastas temporárias seguras via `@TempDir`.
* **Arquivo gravado:** `dados/biblioteca.dat` (serialização binária nativa).
* **Preservação de arquivos do repositório:** O arquivo `dados/itens-exemplo.csv` **não é alterado ou sobrescrito**. O arquivo `biblioteca.dat` e arquivos de dados temporários estão devidamente ignorados no `.gitignore`.
* **Robustez e Atomicidade:**
  * Diretório ou arquivo ausente: inicializa o acervo como vazio sem lançar exceção.
  * Arquivo corrompido (bytes inválidos ou integridade referencial rompida): lança `PersistenciaException` com a causa preservada e **não altera** o estado em memória.
  * Todo recurso de entrada e saída é manipulado com `try-with-resources`.

---

## 4. Decisões de Design e Arquitetura

O detalhamento das escolhas de modelagem e padrões GRASP/GoF encontra-se documentado em:
👉 **[docs/decisoes.md](docs/decisoes.md)**

Principais decisões abordadas:
1. **Composição vs. Herança**: Composição estrita entre `Item` e `Exemplar`.
2. **Interfaces e Polimorfismo**: Utilizadas apenas nas fronteiras de serviço onde há substituição real.
3. **Padrões GRASP (Aula 12)**:
   * *Information Expert* na entidade `Emprestimo` (cálculo de prazos e validação temporal).
   * *Controller* e *Information Expert* em `EmprestimosEmMemoria` e `Reserva` (fila FIFO, transições de status e reordenação).
4. **Padrão Facade (Aula 13)**: `BibliotecaInicial` como porta única de entrada que protege o domínio de acessos externos diretos.
5. **Reservas de Usuário Desativado**: Ao desativar um usuário, suas reservas ativas são canceladas e exemplares reservados são devolvidos ao acervo ou transferidos para o próximo da fila.
6. **Persistência Desacoplada**: Pacote `persistencia` isolado, garantindo que o domínio não execute operações de E/S.
7. **Relatórios com Java Streams (Entrega 3)**: Implementação declarativa e sem efeitos colaterais de `emprestimosPorCategoria()`, `taxaDeOcupacaoDoAcervo()`, `itensMaisEmprestados(int n)` e `usuariosComAtraso(LocalDate)` em `RelatoriosNaoImplementados`. O nome da classe vem do código-base e foi mantido para não alterar a `BibliotecaInicial`, o UML e as decisões já registradas; apesar do nome, os quatro relatórios estão implementados.

### Limitações conhecidas

* **`importarItensEmLote` não implementado:** continua lançando `UnsupportedOperationException`. O enunciado da Entrega 3 (§1) deixa a importação em lote fora do escopo, e o método não pode ser removido porque o contrato é congelado.
* **Sem interface gráfica:** o sistema é usado pela API (`Fabrica`), pelos testes e pelo `DemoRelatorios`. A tela Swing ficou fora do escopo.
* **Sem concorrência:** os serviços em memória não são *thread-safe*; o sistema supõe um único usuário por vez.
* **Persistência em formato binário:** `biblioteca.dat` usa serialização nativa do Java. O arquivo não pode ser lido nem editado à mão, e pode deixar de carregar se as classes de `DadosPersistencia` mudarem.
* **Regra de ano dependente do relógio:** o limite superior do ano de publicação (`Year.now() + 1`, extensão autoral da seção 6) depende da data do sistema, então um ano aceito hoje pode ser rejeitado em outro momento.
* **Exceções ignoradas em três pontos:** `devolver`, `cancelarReserva` e `cancelarReservasDoUsuario` têm `catch (RecursoNaoEncontradoException ignored)`. Os casos só ocorrem se o estado interno estiver inconsistente (usuário ou exemplar removido de um empréstimo ou reserva existente), o que as operações do contrato não permitem.
* **Acoplamento entre os serviços em memória:** acervo, usuários e empréstimos se referenciam por *setters* (`setEmprestimos`), montados pela `BibliotecaInicial`. Os *setters* de estado (`Exemplar.setStatus`, `Usuario.setAtivo`, `Usuario.setEmprestimosAtivos`, `Reserva.setPosicaoNaFila`) são públicos porque as transições ficam nos serviços.
* **Mapa mutável em `emprestimosPorCategoria`:** o mapa devolvido vem do `groupingBy` e pode ser alterado por quem chama, sem efeito no estado da biblioteca, ao contrário das listas imutáveis devolvidas pelas outras operações.

### Cheiros de código apontados nas devolutivas

| Devolutiva | Apontamento | Situação |
|---|---|---|
| Entrega 1 | `listarExemplares` sem ordenação por tombo | Corrigido: ordena por `ExemplarView::tombo`, com teste |
| Entrega 1 | Código ou matrícula em branco lançando `RecursoNaoEncontradoException` | Corrigido: lança `DadosInvalidosException`, com testes |
| Entrega 1 | *Setters* não usados nas entidades | Corrigido: removidos os que nenhuma operação usava. Ficaram só os de estado, usados pelos serviços (ver limitações) |
| Entrega 1 | Regras extras de ano sem justificativa | Corrigido: justificativa na seção 6 |
| Entrega 1 e 2 | Commits concentrados em um integrante, sem PR revisado | Corrigido na Entrega 3: branches curtas, PRs por integrante e revisão no GitHub (seção 8) |
| Entrega 3 (revisão da equipe) | Regra de atraso duplicada em `listarAtrasados` | Corrigido: regra única em `Emprestimo.estaAtrasadoEm` (Decisão 13) |
| Entrega 3 (revisão da equipe) | `carregar()` alterando a memória antes de validar o arquivo inteiro | Corrigido no PR #3 (`fix/carregar-atomico`), com teste |

---

## 5. Como Executar

O projeto utiliza **Java 21** e **Maven**.

### Executar a suíte completa de testes:
```bash
mvn test
```

### Compilar, verificar e empacotar:
```bash
mvn verify
```

### Rodar o `DemoRelatorios`:
O programa monta uma biblioteca nova pela `Fabrica`, faz alguns empréstimos com datas fixas e imprime os quatro relatórios. Não lê nem grava nada em `dados/`.

```bash
mvn compile
java -cp target/classes br.ufpb.dcx.poo.biblioteca.DemoRelatorios
```

No IntelliJ, basta abrir `DemoRelatorios.java` e clicar na seta verde ao lado do método `main`. Saída esperada:

```text
Emprestimos por categoria: {livro=3, revista=1}
Taxa de ocupacao do acervo: 75%
Itens mais emprestados:
  L1 - Java Efetivo
  L2 - Codigo Limpo
  R1 - Revista de Computacao
Usuarios com atraso em 2026-11-27:
  U1 - Ana
  U2 - Bruno
```

---

## 6. Extensão Autoral da Equipe

### Regra de Negócio: Validação Temporal de Publicação e Unicidade Estrita de Tombamento
* **Motivação e Justificativa das Restrições de Ano:** Em uma biblioteca acadêmica informatizada, o catálogo exige consistência cronológica para garantir a plausibilidade das obras catalogadas. O marco inicial adotado é o ano de **1450**, que assinala a invenção da imprensa de tipos móveis por Johannes Gutenberg e o nascimento da publicação bibliográfica em escala moderna. Manuscritos anteriores a essa data pertencem à categoria de acervos históricos/museológicos especiais, com tombamento diferenciado. No limite superior, admite-se até o ano corrente acrescido de um ano ($anoAtual + 1$), permitindo catalogação de pré-lançamentos editoriais com ISBN antecipado, ao mesmo tempo em que rejeita datas futuras fictícias decorrentes de erros de digitação.
* **Onde está no código:** Entidade `Item.java` (constante `ANO_MINIMO_PUBLICACAO = 1450` e validação no construtor), com testes em `AcervoTest.java` (`anoDePublicacaoInvalidoPassado()` e `anoDePublicacaoInvalidoFuturo()`).
* **Proteção de Invariantes:** As entidades de domínio protegem suas invariantes já em seus construtores, rejeitando valores nulos ou em branco com `DadosInvalidosException`. Setters desnecessários foram removidos para garantir imutabilidade dos dados cadastrais.

---

## 7. Diagrama UML

O diagrama atualizado correspondente à arquitetura e ao código das Entregas 2 e 3 encontra-se modelado em [`docs/modelo.puml`](docs/modelo.puml).

---

## 8. Equipe e Contribuições

| Nome | Matrícula | GitHub | Situação |
|---|---|---|---|
| Jean Gustavo | 20210152676 | @jeangsv | Ativo (Entregas 1, 2 e 3) |
| Igor Leandro | 20240009705 | @igorleandro22 | Ativo (Entregas 2 e 3) |
| Fábio Adriano Queirolo Taves | 20250104440 | @fabiotaves-alt | Ativo a partir da Entrega 2 |

### Registro de Contribuições por Entrega

* **Entrega 1:**
  * **Fábio Adriano:** Criação inicial do repositório base (`faa588a`), deixando a equipe antes das implementações.
  * **Jean Gustavo:** Implementação das entidades (`Item`, `Exemplar`, `Usuario`), serviços de acervo e usuários (`AcervoEmMemoria`, `UsuariosEmMemoria`), correção do defeito de comparação por referência, suítes de testes iniciais e documentação/UML.
* **Entrega 2:**
  * *Nota sobre os commits:* Na Entrega 2, os commits da entrega acabaram concentrados na conta Git de Igor Leandro (PR `#1`), conforme apontado em [`docs/devolutiva-entrega-2.md`](docs/devolutiva-entrega-2.md). Abaixo está o detalhamento das contribuições de cada integrante ativo:
  * **Igor Leandro:** Desenvolvimento, commits e integração de `EmprestimosEmMemoria`, `Emprestimo`, `Reserva`, módulo de persistência (`GerenciadorPersistencia`, `DadosPersistencia`), adaptação das regras da Entrega 2 e criação das suítes `EmprestimoTest` e `PersistenciaTest`.
  * **Fábio Adriano:** Inclusão na tabela da equipe e na declaração de uso de IA (PR `#2`); teste e correção da atomicidade de `carregar()` com arquivo de dados inválidos (PR `#3`, branch `fix/carregar-atomico`).
  * **Jean Gustavo:** Revisão e validação das correções da devolutiva da Entrega 1 (`listarExemplares` ordenado por tombo, `DadosInvalidosException` para consultas em branco, remoção de setters não utilizados nas entidades e justificativa da regra de ano no README), revisão das regras de negócio de empréstimo/reserva e da persistência atômica, além da análise e revisão do PR `#1` antes da integração na `main`.
* **Entrega 3:**
  * **Igor Leandro:** Implementação de `emprestimosPorCategoria()` e `taxaDeOcupacaoDoAcervo()` com Java Streams, testes TDD/fronteira, documentação das decisões 8–11 e atualização do UML (PR `#4`).
  * **Jean Gustavo:** Revisão formal com aprovação no GitHub e merge do PR `#4`, implementação de `itensMaisEmprestados(int n)` com Java Streams, criação de testes TDD (incluindo testes parametrizados), registro da Decisão 12 em `docs/decisoes.md`, atualização do diagrama UML e registro de contribuições (`entrega-3-ranking-emprestimos`).
  * **Fábio Adriano:** Implementação de `usuariosComAtraso(LocalDate)` com Java Streams e TDD (commit de testes antes do commit de implementação), extração da regra única de atraso em `Emprestimo.estaAtrasadoEm`, usada também por `listarAtrasados`, registro da Decisão 13 em `docs/decisoes.md` e atualização do UML (PR `#6`); nomes legíveis nos testes parametrizados de `itensMaisEmprestados` (PR `#6`); `DemoRelatorios`, limitações conhecidas e situação dos cheiros das devolutivas no README (PR `#7`); atualização dos PRs `#2` e `#3` com a `main`, incluindo a remoção do item da alteração individual na defesa da Entrega 3 da declaração de uso de IA.
