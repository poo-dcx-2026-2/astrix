package br.ufpb.dcx.poo.biblioteca;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import br.ufpb.dcx.poo.biblioteca.contrato.Biblioteca;
import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.BibliotecaException;

/**
 * Demonstração dos quatro relatórios da Entrega 3.
 *
 * <p>Monta uma biblioteca nova pela {@link Fabrica}, faz alguns empréstimos com
 * datas fixas e imprime os relatórios. Usa só o pacote contrato e não grava
 * nada em disco.</p>
 */
public final class DemoRelatorios {

    private DemoRelatorios() {
    }

    public static void main(String[] args) throws BibliotecaException {
        Biblioteca biblioteca = Fabrica.novaBiblioteca();
        LocalDate inicio = LocalDate.of(2026, 11, 2);

        biblioteca.acervo().cadastrarItem("L1", "Java Efetivo", "Joshua Bloch", "Livro", 2018);
        biblioteca.acervo().cadastrarItem("L2", "Codigo Limpo", "Robert C. Martin", "livro", 2009);
        biblioteca.acervo().cadastrarItem("R1", "Revista de Computacao", "SBC", "Revista", 2025);
        biblioteca.acervo().adicionarExemplar("L1", "T-001");
        biblioteca.acervo().adicionarExemplar("L1", "T-002");
        biblioteca.acervo().adicionarExemplar("L2", "T-003");
        biblioteca.acervo().adicionarExemplar("R1", "T-004");

        biblioteca.usuarios().cadastrarUsuario("U1", "Ana");
        biblioteca.usuarios().cadastrarUsuario("U2", "Bruno");
        biblioteca.usuarios().cadastrarUsuario("U3", "Carla");

        // L1 e emprestado duas vezes; a primeira ja foi devolvida
        biblioteca.emprestimos().emprestar("T-001", "U1", inicio);
        biblioteca.emprestimos().devolver("T-001", inicio.plusDays(3));
        biblioteca.emprestimos().emprestar("T-001", "U2", inicio.plusDays(4));
        biblioteca.emprestimos().emprestar("T-003", "U1", inicio.plusDays(5));
        biblioteca.emprestimos().emprestar("T-004", "U3", inicio.plusDays(20));

        // U2 e U1 passaram do prazo de 14 dias; U3 ainda esta em dia
        LocalDate consulta = inicio.plusDays(25);
        RelatorioService relatorios = biblioteca.relatorios();

        Map<String, Long> porCategoria = relatorios.emprestimosPorCategoria();
        double ocupacao = relatorios.taxaDeOcupacaoDoAcervo();
        List<ItemView> maisEmprestados = relatorios.itensMaisEmprestados(3);
        List<UsuarioView> comAtraso = relatorios.usuariosComAtraso(consulta);

        System.out.println("Emprestimos por categoria: " + porCategoria);
        System.out.printf("Taxa de ocupacao do acervo: %.0f%%%n", ocupacao * 100);
        System.out.println("Itens mais emprestados:");
        maisEmprestados.forEach(item ->
                System.out.println("  " + item.codigo() + " - " + item.titulo()));
        System.out.println("Usuarios com atraso em " + consulta + ":");
        comAtraso.forEach(usuario ->
                System.out.println("  " + usuario.matricula() + " - " + usuario.nome()));
    }
}
