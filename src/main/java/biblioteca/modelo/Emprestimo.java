package biblioteca.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Registro de um exemplar emprestado a um usuário. */
public class Emprestimo {
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("1.50");

    private final Livro livro;
    private final Usuario usuario;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevista;
    private LocalDate dataDevolucao;

    public Emprestimo(Livro livro, Usuario usuario, LocalDate dataEmprestimo) {
        this.livro = livro;
        this.usuario = usuario;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataEmprestimo.plusDays(usuario.tipo().diasDePrazo());
        livro.retirarExemplar();
    }

    /** Devolve o livro e retorna a multa a pagar (zero se no prazo). */
    public BigDecimal devolver(LocalDate data) {
        if (!ativo()) throw new IllegalStateException("Empréstimo já devolvido");
        if (data.isBefore(dataEmprestimo)) throw new IllegalArgumentException("Devolução antes do empréstimo");
        dataDevolucao = data;
        livro.devolverExemplar();
        return multa(data);
    }

    public BigDecimal multa(LocalDate referencia) {
        long atraso = ChronoUnit.DAYS.between(dataPrevista, referencia);
        return atraso > 0 ? MULTA_POR_DIA.multiply(BigDecimal.valueOf(atraso)) : BigDecimal.ZERO;
    }

    public boolean ativo() { return dataDevolucao == null; }

    public boolean atrasado(LocalDate hoje) {
        return ativo() && hoje.isAfter(dataPrevista);
    }

    public Livro getLivro() { return livro; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
}
