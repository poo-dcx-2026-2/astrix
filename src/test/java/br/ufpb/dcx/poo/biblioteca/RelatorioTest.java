
package br.ufpb.dcx.poo.biblioteca;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.EmprestimoService;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;

class RelatorioTest {

    private Biblioteca biblioteca;

    private static final LocalDate HOJE =
            LocalDate.of(2026, 11, 24);

    @BeforeEach
    void setup() throws Exception {
        biblioteca = Fabrica.novaBiblioteca();

        biblioteca.acervo().cadastrarItem(
                "L1", "Java Efetivo", "Bloch", "Livro", 2019);

        biblioteca.acervo().cadastrarItem(
                "L2", "Codigo Limpo", "Martin", "livro", 2009);

        biblioteca.acervo().cadastrarItem(
                "R1", "Revista de Tecnologia", "Autor", "Revista", 2020);

        biblioteca.acervo().adicionarExemplar("L1", "T-001");
        biblioteca.acervo().adicionarExemplar("L2", "T-002");
        biblioteca.acervo().adicionarExemplar("R1", "T-003");

        biblioteca.usuarios().cadastrarUsuario("U1", "Alice");
        biblioteca.usuarios().cadastrarUsuario("U2", "Bob");
    }

    // ==========================================
    // 1. EMPRESTIMOS POR CATEGORIA
    // ==========================================

    @Test
    @DisplayName("Sem emprestimos, retorna mapa vazio")
    void emprestimosPorCategoriaVazio() {
        assertEquals(
                Map.of(),
                biblioteca.relatorios().emprestimosPorCategoria()
        );
    }

    @Test
    @DisplayName("Contabiliza emprestimos por categoria")
    void contabilizarEmprestimosPorCategoria() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().emprestar("T-003", "U2", HOJE);

        assertEquals(
                Map.of("livro", 1L, "revista", 1L),
                biblioteca.relatorios().emprestimosPorCategoria()
        );
    }

    @Test
    @DisplayName("Agrupa categorias ignorando maiusculas")
    void agruparCategoriasIgnorandoMaiusculas() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().emprestar("T-002", "U2", HOJE);

        assertEquals(
                Map.of("livro", 2L),
                biblioteca.relatorios().emprestimosPorCategoria()
        );
    }

    @Test
    @DisplayName("Contabiliza emprestimos ativos e devolvidos")
    void contabilizarEmprestimosDevolvidos() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);

        biblioteca.emprestimos().devolver(
                "T-001", HOJE.plusDays(1));

        biblioteca.emprestimos().emprestar(
                "T-001", "U2", HOJE.plusDays(2));

        assertEquals(
                Map.of("livro", 2L),
                biblioteca.relatorios().emprestimosPorCategoria()
        );
    }

    // ==========================================
    // 2. TAXA DE OCUPACAO DO ACERVO
    // ==========================================

    @Test
    @DisplayName("Acervo vazio possui taxa de ocupacao zero")
    void taxaDeOcupacaoAcervoVazio() {
        Biblioteca vazia = Fabrica.novaBiblioteca();

        assertEquals(
                0.0,
                vazia.relatorios().taxaDeOcupacaoDoAcervo(),
                0.0001
        );
    }

    @Test
    @DisplayName("Todos os exemplares disponiveis: taxa zero")
    void taxaSemEmprestimos() {
        assertEquals(
                0.0,
                biblioteca.relatorios().taxaDeOcupacaoDoAcervo(),
                0.0001
        );
    }

    @Test
    @DisplayName("Calcula proporcao de exemplares emprestados")
    void calcularTaxaDeOcupacao() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);

        assertEquals(
                1.0 / 3.0,
                biblioteca.relatorios().taxaDeOcupacaoDoAcervo(),
                0.0001
        );
    }

    @Test
    @DisplayName("Exemplares baixados nao entram no calculo")
    void taxaDesconsideraExemplaresBaixados() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.acervo().baixarExemplar("T-003");

        assertEquals(
                0.5,
                biblioteca.relatorios().taxaDeOcupacaoDoAcervo(),
                0.0001
        );
    }
    @Test
    @DisplayName("Todos os exemplares baixados: taxa zero")
    void taxaComTodosExemplaresBaixados() throws Exception {

        biblioteca.acervo().baixarExemplar("T-001");
        biblioteca.acervo().baixarExemplar("T-002");
        biblioteca.acervo().baixarExemplar("T-003");

        assertEquals(
                0.0,
                biblioteca.relatorios().taxaDeOcupacaoDoAcervo(),
                0.0001
        );
    }

    @Test
    @DisplayName("Preserva historico de emprestimos de exemplares baixados")
    void contabilizarHistoricoDeExemplarBaixado() throws Exception {

        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);

        biblioteca.emprestimos().devolver(
                "T-001", HOJE.plusDays(1));

        biblioteca.acervo().baixarExemplar("T-001");

        assertEquals(
                Map.of("livro", 1L),
                biblioteca.relatorios().emprestimosPorCategoria()
        );
    }

    // ==========================================
    // 3. ITENS MAIS EMPRESTADOS
    // ==========================================

    @Test
    @DisplayName("Acervo sem emprestimos retorna ranking vazio")
    void itensMaisEmprestadosAcervoSemEmprestimos() {
        assertEquals(
                List.of(),
                biblioteca.relatorios().itensMaisEmprestados(5)
        );

        Biblioteca vazia = Fabrica.novaBiblioteca();
        assertEquals(
                List.of(),
                vazia.relatorios().itensMaisEmprestados(3)
        );
    }

    @Test
    @DisplayName("Ordena itens mais emprestados em ordem decrescente pelo historico")
    void itensMaisEmprestadosOrdenacaoRanking() throws Exception {
        // Adiciona segundo exemplar para L2 para validar soma de multiplos exemplares do mesmo item
        biblioteca.acervo().adicionarExemplar("L2", "T-004");

        // L2: 3 emprestimos (2 devolvidos + 1 ativo entre exemplares distintos)
        biblioteca.emprestimos().emprestar("T-002", "U1", HOJE);
        biblioteca.emprestimos().devolver("T-002", HOJE.plusDays(1));
        biblioteca.emprestimos().emprestar("T-002", "U2", HOJE.plusDays(2));
        biblioteca.emprestimos().devolver("T-002", HOJE.plusDays(3));
        biblioteca.emprestimos().emprestar("T-004", "U1", HOJE.plusDays(3));

        // R1: 2 emprestimos
        biblioteca.emprestimos().emprestar("T-003", "U1", HOJE);
        biblioteca.emprestimos().devolver("T-003", HOJE.plusDays(1));
        biblioteca.emprestimos().emprestar("T-003", "U2", HOJE.plusDays(2));

        // L1: 1 emprestimo
        biblioteca.emprestimos().emprestar("T-001", "U2", HOJE);

        List<String> ranking = biblioteca.relatorios()
                .itensMaisEmprestados(3)
                .stream()
                .map(ItemView::codigo)
                .toList();

        assertEquals(List.of("L2", "R1", "L1"), ranking);
    }

    @Test
    @DisplayName("Em caso de empate, ordena por titulo ignorando maiusculas e minusculas")
    void itensMaisEmprestadosDesempatePorTitulo() throws Exception {
        Biblioteca bib = Fabrica.novaBiblioteca();
        bib.acervo().cadastrarItem("I1", "algoritmos", "Cormen", "Livro", 2012);
        bib.acervo().cadastrarItem("I2", "Banco de Dados", "Navathe", "Livro", 2011);
        bib.acervo().cadastrarItem("I3", "codigo Limpo", "Martin", "Livro", 2009);
        bib.acervo().cadastrarItem("I4", "Zebra Systems", "Autor", "Livro", 2020);

        bib.acervo().adicionarExemplar("I1", "E1");
        bib.acervo().adicionarExemplar("I2", "E2");
        bib.acervo().adicionarExemplar("I3", "E3");
        bib.acervo().adicionarExemplar("I4", "E4");

        bib.usuarios().cadastrarUsuario("U1", "Alice");

        // I4 tem 2 emprestimos (deve ficar em primeiro mesmo com titulo iniciando em Z)
        bib.emprestimos().emprestar("E4", "U1", HOJE);
        bib.emprestimos().devolver("E4", HOJE.plusDays(1));
        bib.emprestimos().emprestar("E4", "U1", HOJE.plusDays(2));

        // I1, I2 e I3 empatados com 1 emprestimo cada:
        // em ordem case-insensitive -> "algoritmos" (I1), "Banco de Dados" (I2), "codigo Limpo" (I3)
        bib.emprestimos().emprestar("E3", "U1", HOJE);
        bib.emprestimos().emprestar("E2", "U1", HOJE);
        bib.emprestimos().devolver("E3", HOJE.plusDays(1));
        bib.emprestimos().devolver("E2", HOJE.plusDays(1));
        bib.emprestimos().emprestar("E1", "U1", HOJE.plusDays(2));

        List<String> ranking = bib.relatorios()
                .itensMaisEmprestados(4)
                .stream()
                .map(ItemView::codigo)
                .toList();

        assertEquals(List.of("I4", "I1", "I2", "I3"), ranking);
    }

    @Test
    @DisplayName("Contabiliza historico mesmo apos baixa do exemplar emprestado")
    void itensMaisEmprestadosPreservaHistoricoExemplarBaixado() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().devolver("T-001", HOJE.plusDays(1));
        biblioteca.acervo().baixarExemplar("T-001");

        List<ItemView> ranking = biblioteca.relatorios().itensMaisEmprestados(5);
        assertEquals(1, ranking.size());
        assertEquals("L1", ranking.get(0).codigo());
    }

    @ParameterizedTest(name = "n = {0}: devolve {1} item(ns)")
    @CsvSource({
            "1, 1",
            "2, 2",
            "3, 2",
            "10, 2"
    })
    @DisplayName("Respeita limite n sem ultrapassar itens com emprestimos")
    void itensMaisEmprestadosRespeitaLimite(int n, int tamanhoEsperado) throws Exception {
        // L2 com 2 emprestimos, L1 com 1 emprestimo, R1 com 0 emprestimos
        biblioteca.emprestimos().emprestar("T-002", "U1", HOJE);
        biblioteca.emprestimos().devolver("T-002", HOJE.plusDays(1));
        biblioteca.emprestimos().emprestar("T-002", "U2", HOJE.plusDays(2));
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);

        List<ItemView> ranking = biblioteca.relatorios().itensMaisEmprestados(n);

        assertEquals(tamanhoEsperado, ranking.size());
        assertEquals("L2", ranking.get(0).codigo());
        if (tamanhoEsperado >= 2) {
            assertEquals("L1", ranking.get(1).codigo());
        }
    }

    @ParameterizedTest(name = "n = {0} e invalido")
    @ValueSource(ints = {0, -1, -5, -100})
    @DisplayName("Lanca DadosInvalidosException para n menor ou igual a zero")
    void itensMaisEmprestadosComNInvalido(int n) {
        assertThrows(
                DadosInvalidosException.class,
                () -> biblioteca.relatorios().itensMaisEmprestados(n)
        );
    }

    // ==========================================
    // 4. USUARIOS COM ATRASO
    // ==========================================

    private static final LocalDate PREVISTA =
            HOJE.plusDays(EmprestimoService.PRAZO_EM_DIAS);

    private List<String> matriculasComAtraso(LocalDate data) {
        return biblioteca.relatorios().usuariosComAtraso(data)
                .stream()
                .map(UsuarioView::matricula)
                .toList();
    }

    @Test
    @DisplayName("Sem emprestimos, nenhum usuario com atraso")
    void usuariosComAtrasoSemEmprestimos() {
        assertEquals(List.of(), matriculasComAtraso(PREVISTA.plusDays(30)));
    }

    // Fronteira: a data prevista. Atraso so a partir do dia seguinte,
    // como em listarAtrasados.
    @ParameterizedTest(name = "consulta {0} dia(s) apos a data prevista: atrasado = {1}")
    @CsvSource({
            "-1, false",
            "0, false",
            "1, true"
    })
    @DisplayName("Fronteira da data prevista de devolucao")
    void usuariosComAtrasoFronteiraDaDataPrevista(int diasAposPrevista, boolean atrasado)
            throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);

        List<String> esperado = atrasado ? List.of("U1") : List.of();

        assertEquals(esperado, matriculasComAtraso(PREVISTA.plusDays(diasAposPrevista)));
    }

    @Test
    @DisplayName("Emprestimo devolvido com atraso nao conta mais como atraso")
    void usuariosComAtrasoIgnoraDevolvidos() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().devolver("T-001", PREVISTA.plusDays(5));

        assertEquals(List.of(), matriculasComAtraso(PREVISTA.plusDays(10)));
    }

    @Test
    @DisplayName("Usuario com varios emprestimos atrasados aparece uma vez so")
    void usuariosComAtrasoSemRepeticao() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().emprestar("T-002", "U1", HOJE);

        assertEquals(List.of("U1"), matriculasComAtraso(PREVISTA.plusDays(1)));
    }

    @Test
    @DisplayName("Usuarios em ordem de matricula, nao de nome nem de emprestimo")
    void usuariosComAtrasoOrdenadosPorMatricula() throws Exception {
        // U0 (Zeca) vem depois de U2 (Bob) por nome e por ordem de emprestimo
        biblioteca.usuarios().cadastrarUsuario("U0", "Zeca");
        biblioteca.emprestimos().emprestar("T-001", "U2", HOJE);
        biblioteca.emprestimos().emprestar("T-002", "U0", HOJE);

        assertEquals(List.of("U0", "U2"), matriculasComAtraso(PREVISTA.plusDays(1)));
    }

    @Test
    @DisplayName("Usuario em dia nao aparece junto com usuario atrasado")
    void usuariosComAtrasoSoQuemEstaAtrasado() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().emprestar("T-002", "U2", HOJE.plusDays(5));

        // U1 vence em PREVISTA; U2 so vence 5 dias depois
        assertEquals(List.of("U1"), matriculasComAtraso(PREVISTA.plusDays(1)));
    }

    @Test
    @DisplayName("Visao do usuario reflete o estado no momento da consulta")
    void usuariosComAtrasoDevolveVisaoAtual() throws Exception {
        biblioteca.emprestimos().emprestar("T-001", "U1", HOJE);
        biblioteca.emprestimos().emprestar("T-002", "U1", HOJE);

        List<UsuarioView> atrasados =
                biblioteca.relatorios().usuariosComAtraso(PREVISTA.plusDays(1));

        assertEquals(List.of(biblioteca.usuarios().buscarUsuario("U1")), atrasados);
        assertEquals(2, atrasados.get(0).emprestimosAtivos());
    }

    @Test
    @DisplayName("Data nula lanca DadosInvalidosException")
    void usuariosComAtrasoDataNula() {
        assertThrows(
                DadosInvalidosException.class,
                () -> biblioteca.relatorios().usuariosComAtraso(null)
        );
    }
}
