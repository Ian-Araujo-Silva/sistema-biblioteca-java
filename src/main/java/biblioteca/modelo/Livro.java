package biblioteca.modelo;

import java.util.Objects;

/** Um título do acervo. Cada livro pode ter vários exemplares. */
public class Livro {
    private final String isbn;
    private final String titulo;
    private final String autor;
    private final int ano;
    private int exemplaresDisponiveis;
    private final int totalExemplares;

    public Livro(String isbn, String titulo, String autor, int ano, int exemplares) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN obrigatório");
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("Título obrigatório");
        if (exemplares < 1) throw new IllegalArgumentException("É preciso ter ao menos 1 exemplar");
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.totalExemplares = exemplares;
        this.exemplaresDisponiveis = exemplares;
    }

    public boolean disponivel() {
        return exemplaresDisponiveis > 0;
    }

    void retirarExemplar() {
        if (!disponivel()) throw new IllegalStateException("Sem exemplares disponíveis");
        exemplaresDisponiveis--;
    }

    void devolverExemplar() {
        if (exemplaresDisponiveis == totalExemplares) throw new IllegalStateException("Todos os exemplares já estão no acervo");
        exemplaresDisponiveis++;
    }

    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public int getAno() { return ano; }
    public int getExemplaresDisponiveis() { return exemplaresDisponiveis; }
    public int getTotalExemplares() { return totalExemplares; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Livro outro && isbn.equals(outro.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "%s (%d) - %s [%d/%d disponíveis]".formatted(titulo, ano, autor, exemplaresDisponiveis, totalExemplares);
    }
}
