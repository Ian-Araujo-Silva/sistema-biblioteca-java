package biblioteca;

import biblioteca.modelo.Livro;
import biblioteca.modelo.Usuario;
import biblioteca.modelo.Usuario.TipoUsuario;
import biblioteca.servico.Biblioteca;
import biblioteca.servico.BibliotecaException;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Demonstração de um dia de uso da biblioteca. */
public class Main {
    public static void main(String[] args) {
        Biblioteca b = new Biblioteca();
        b.cadastrarLivro(new Livro("978-0", "Algoritmos", "Cormen", 2009, 2));
        b.cadastrarLivro(new Livro("978-1", "Código Limpo", "Robert C. Martin", 2008, 1));
        b.cadastrarLivro(new Livro("978-2", "Estruturas de Dados em C", "Tenenbaum", 1995, 1));
        b.cadastrarLivro(new Livro("978-3", "Java: Como Programar", "Deitel", 2016, 3));

        b.cadastrarUsuario(new Usuario("A001", "Ana", TipoUsuario.ALUNO));
        b.cadastrarUsuario(new Usuario("A002", "Bruno", TipoUsuario.ALUNO));
        b.cadastrarUsuario(new Usuario("P001", "Prof. Carla", TipoUsuario.PROFESSOR));

        LocalDate dia1 = LocalDate.of(2026, 3, 2);
        b.emprestar("978-0", "A001", dia1);
        b.emprestar("978-1", "A001", dia1);
        b.emprestar("978-0", "P001", dia1);
        b.emprestar("978-3", "A002", dia1.plusDays(10));

        System.out.println("== Tentando pegar um livro sem exemplares ==");
        tentar(() -> b.emprestar("978-1", "A002", dia1));

        LocalDate dia15 = dia1.plusDays(13);
        System.out.println("\n== Atrasados em " + dia15 + " ==");
        b.atrasados(dia15).forEach(e -> System.out.printf("%s está com \"%s\" desde %s (multa até agora: R$ %s)%n",
                e.getUsuario().nome(), e.getLivro().getTitulo(), e.getDataEmprestimo(), e.multa(dia15)));

        System.out.println("\n== Ana tenta pegar outro livro estando atrasada ==");
        tentar(() -> b.emprestar("978-2", "A001", dia15));

        BigDecimal multa = b.devolver("978-0", "A001", dia15);
        b.devolver("978-1", "A001", dia15);
        System.out.println("\nAna devolveu os livros e pagou R$ " + multa + " de multa pelo primeiro.");
        b.emprestar("978-0", "A002", dia15);

        System.out.println("\n== Pesquisa por \"java\" ==");
        b.pesquisar("java").forEach(System.out::println);

        System.out.println("\n== Mais emprestados ==");
        b.maisEmprestados(3).forEach(e -> System.out.println(e.getValue() + "x " + e.getKey().getTitulo()));
    }

    private static void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (BibliotecaException e) {
            System.out.println("Recusado: " + e.getMessage());
        }
    }
}
