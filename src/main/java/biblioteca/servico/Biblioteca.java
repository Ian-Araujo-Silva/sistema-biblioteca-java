package biblioteca.servico;

import biblioteca.modelo.Emprestimo;
import biblioteca.modelo.Livro;
import biblioteca.modelo.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Regras da biblioteca: acervo, cadastro de usuários, empréstimos e relatórios. */
public class Biblioteca {
    private final Map<String, Livro> acervo = new LinkedHashMap<>();
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public void cadastrarLivro(Livro livro) {
        if (acervo.putIfAbsent(livro.getIsbn(), livro) != null)
            throw new BibliotecaException("Já existe livro com ISBN " + livro.getIsbn());
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (usuarios.putIfAbsent(usuario.matricula(), usuario) != null)
            throw new BibliotecaException("Matrícula já cadastrada: " + usuario.matricula());
    }

    public Emprestimo emprestar(String isbn, String matricula, LocalDate data) {
        Livro livro = buscarLivro(isbn);
        Usuario usuario = buscarUsuario(matricula);

        List<Emprestimo> ativos = emprestimosAtivos(usuario);
        if (ativos.stream().anyMatch(e -> e.atrasado(data)))
            throw new BibliotecaException(usuario.nome() + " tem livro em atraso e não pode pegar outro");
        if (ativos.size() >= usuario.tipo().limiteEmprestimos())
            throw new BibliotecaException(usuario.nome() + " atingiu o limite de " + usuario.tipo().limiteEmprestimos() + " livros");
        if (ativos.stream().anyMatch(e -> e.getLivro().equals(livro)))
            throw new BibliotecaException(usuario.nome() + " já está com um exemplar de \"" + livro.getTitulo() + "\"");
        if (!livro.disponivel())
            throw new BibliotecaException("Nenhum exemplar de \"" + livro.getTitulo() + "\" disponível");

        Emprestimo emprestimo = new Emprestimo(livro, usuario, data);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    /** Registra a devolução e retorna a multa devida. */
    public BigDecimal devolver(String isbn, String matricula, LocalDate data) {
        Emprestimo emprestimo = emprestimos.stream()
                .filter(Emprestimo::ativo)
                .filter(e -> e.getLivro().getIsbn().equals(isbn) && e.getUsuario().matricula().equals(matricula))
                .findFirst()
                .orElseThrow(() -> new BibliotecaException("Não há empréstimo ativo desse livro para essa matrícula"));
        return emprestimo.devolver(data);
    }

    public List<Livro> pesquisar(String termo) {
        String t = termo.toLowerCase();
        return acervo.values().stream()
                .filter(l -> l.getTitulo().toLowerCase().contains(t) || l.getAutor().toLowerCase().contains(t))
                .sorted(Comparator.comparing(Livro::getTitulo))
                .toList();
    }

    public List<Emprestimo> atrasados(LocalDate hoje) {
        return emprestimos.stream()
                .filter(e -> e.atrasado(hoje))
                .sorted(Comparator.comparing(Emprestimo::getDataPrevista))
                .toList();
    }

    /** Os livros mais emprestados, do mais para o menos popular. */
    public List<Map.Entry<Livro, Long>> maisEmprestados(int quantidade) {
        return emprestimos.stream()
                .collect(Collectors.groupingBy(Emprestimo::getLivro, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Livro, Long>comparingByValue().reversed()
                        .thenComparing(e -> e.getKey().getTitulo()))
                .limit(quantidade)
                .toList();
    }

    public List<Emprestimo> emprestimosAtivos(Usuario usuario) {
        return emprestimos.stream()
                .filter(Emprestimo::ativo)
                .filter(e -> e.getUsuario().equals(usuario))
                .toList();
    }

    public Livro buscarLivro(String isbn) {
        return Optional.ofNullable(acervo.get(isbn))
                .orElseThrow(() -> new BibliotecaException("Livro não encontrado: " + isbn));
    }

    public Usuario buscarUsuario(String matricula) {
        return Optional.ofNullable(usuarios.get(matricula))
                .orElseThrow(() -> new BibliotecaException("Usuário não encontrado: " + matricula));
    }

    public Map<String, Livro> getAcervo() {
        return Collections.unmodifiableMap(acervo);
    }
}
