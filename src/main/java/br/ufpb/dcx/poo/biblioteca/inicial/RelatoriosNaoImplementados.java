
package br.ufpb.dcx.poo.biblioteca.inicial;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import br.ufpb.dcx.poo.biblioteca.contrato.ItemView;
import br.ufpb.dcx.poo.biblioteca.contrato.RelatorioService;
import br.ufpb.dcx.poo.biblioteca.contrato.StatusExemplar;
import br.ufpb.dcx.poo.biblioteca.contrato.UsuarioView;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.DadosInvalidosException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.PersistenciaException;
import br.ufpb.dcx.poo.biblioteca.contrato.excecoes.RecursoNaoEncontradoException;

public class RelatoriosNaoImplementados implements RelatorioService {

    private final AcervoEmMemoria acervo;
    private final UsuariosEmMemoria usuarios;
    private final EmprestimosEmMemoria emprestimos;

    public RelatoriosNaoImplementados(
            AcervoEmMemoria acervo,
            UsuariosEmMemoria usuarios,
            EmprestimosEmMemoria emprestimos) {

        this.acervo = acervo;
        this.usuarios = usuarios;
        this.emprestimos = emprestimos;
    }

    @Override
    public List<ItemView> itensMaisEmprestados(int n) {
        if (n <= 0) {
            throw new DadosInvalidosException(
                    "A quantidade de itens deve ser maior que zero.");
        }

        Comparator<Map.Entry<Item, Long>> ordenacaoRanking =
                Map.Entry.<Item, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(
                                entry -> entry.getKey().getTitulo(),
                                String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(
                                entry -> entry.getKey().getCodigo(),
                                String.CASE_INSENSITIVE_ORDER);

        return emprestimos.listarTodosEmprestimos()
                .stream()
                .map(this::obterItemDoEmprestimo)
                .collect(Collectors.groupingBy(
                        item -> item,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(ordenacaoRanking)
                .limit(n)
                .map(entry -> acervo.paraView(entry.getKey()))
                .toList();
    }

    @Override
    public Map<String, Long> emprestimosPorCategoria() {

        return emprestimos.listarTodosEmprestimos()
                .stream()
                .map(this::obterItemDoEmprestimo)
                .map(Item::getCategoria)
                .map(categoria -> categoria.toLowerCase(Locale.ROOT))
                .collect(Collectors.groupingBy(
                        categoria -> categoria,
                        Collectors.counting()
                ));
    }

    private Item obterItemDoEmprestimo(Emprestimo emprestimo) {
        try {
            return acervo.obterExemplar(emprestimo.getTombo()).getItem();
        } catch (RecursoNaoEncontradoException ex) {
            throw new IllegalStateException(
                    "Exemplar do emprestimo nao encontrado", ex);
        }
    }

    @Override
    public List<UsuarioView> usuariosComAtraso(LocalDate data) {
        if (data == null) {
            throw new DadosInvalidosException(
                    "Data de referência não pode ser nula.");
        }

        return emprestimos.listarTodosEmprestimos()
                .stream()
                .filter(emprestimo -> emprestimo.estaAtrasadoEm(data))
                .map(Emprestimo::getMatricula)
                .distinct()
                .sorted()
                .map(this::obterUsuarioView)
                .toList();
    }

    private UsuarioView obterUsuarioView(String matricula) {
        try {
            return usuarios.buscarUsuario(matricula);
        } catch (RecursoNaoEncontradoException ex) {
            throw new IllegalStateException(
                    "Usuario do emprestimo nao encontrado", ex);
        }
    }

    @Override
    public double taxaDeOcupacaoDoAcervo() {

        var exemplaresValidos = acervo.itens()
                .stream()
                .flatMap(item -> item.getExemplares().stream())
                .filter(exemplar ->
                        exemplar.getStatus() != StatusExemplar.INDISPONIVEL)
                .toList();

        if (exemplaresValidos.isEmpty()) {
            return 0.0;
        }

        long emprestados = exemplaresValidos.stream()
                .filter(exemplar ->
                        exemplar.getStatus() == StatusExemplar.EMPRESTADO)
                .count();

        return (double) emprestados / exemplaresValidos.size();
    }

    @Override
    public int importarItensEmLote(Path arquivo)
            throws PersistenciaException {

        throw new UnsupportedOperationException(
                "Entrega 3: implementar importarItensEmLote");
    }
}
