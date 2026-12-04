package biblioteca.servico;

/** Erro de regra de negócio da biblioteca (ex.: limite de empréstimos atingido). */
public class BibliotecaException extends RuntimeException {
    public BibliotecaException(String mensagem) {
        super(mensagem);
    }
}
