package biblioteca.servico;

import biblioteca.modelo.Livro;
import biblioteca.modelo.Usuario;
import biblioteca.modelo.Usuario.TipoUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BibliotecaTest {
    private static final LocalDate HOJE = LocalDate.of(2026, 3, 2);
    private Biblioteca b;

    @BeforeEach
    void setUp() {
        b = new Biblioteca();
        b.cadastrarLivro(new Livro("1", "Algoritmos", "Cormen", 2009, 2));
        b.cadastrarLivro(new Livro("2", "Código Limpo", "Martin", 2008, 1));
        b.cadastrarLivro(new Livro("3", "Redes", "Tanenbaum", 2011, 5));
        b.cadastrarLivro(new Livro("4", "Compiladores", "Aho", 2006, 5));
        b.cadastrarUsuario(new Usuario("A1", "Ana", TipoUsuario.ALUNO));
        b.cadastrarUsuario(new Usuario("A2", "Bruno", TipoUsuario.ALUNO));
        b.cadastrarUsuario(new Usuario("P1", "Carla", TipoUsuario.PROFESSOR));
    }

    @Test
    void emprestimoDiminuiExemplaresEDevolucaoRepoe() {
        b.emprestar("1", "A1", HOJE);
        assertEquals(1, b.buscarLivro("1").getExemplaresDisponiveis());
        b.devolver("1", "A1", HOJE.plusDays(3));
        assertEquals(2, b.buscarLivro("1").getExemplaresDisponiveis());
    }

    @Test
    void naoEmprestaSemExemplar() {
        b.emprestar("2", "A1", HOJE);
        assertThrows(BibliotecaException.class, () -> b.emprestar("2", "A2", HOJE));
    }

    @Test
    void alunoTemLimiteDeTresLivros() {
        b.emprestar("1", "A1", HOJE);
        b.emprestar("2", "A1", HOJE);
        b.emprestar("3", "A1", HOJE);
        var erro = assertThrows(BibliotecaException.class, () -> b.emprestar("4", "A1", HOJE));
        assertTrue(erro.getMessage().contains("limite"));
    }

    @Test
    void professorPodePegarMaisLivros() {
        b.emprestar("1", "P1", HOJE);
        b.emprestar("2", "P1", HOJE);
        b.emprestar("3", "P1", HOJE);
        assertDoesNotThrow(() -> b.emprestar("4", "P1", HOJE));
    }

    @Test
    void naoPegaDoisExemplaresDoMesmoLivro() {
        b.emprestar("1", "A1", HOJE);
        assertThrows(BibliotecaException.class, () -> b.emprestar("1", "A1", HOJE));
    }

    @Test
    void devolucaoNoPrazoNaoTemMulta() {
        b.emprestar("1", "A1", HOJE);
        assertEquals(BigDecimal.ZERO, b.devolver("1", "A1", HOJE.plusDays(7)));
    }

    @Test
    void multaDeUmEMeioPorDiaDeAtraso() {
        b.emprestar("1", "A1", HOJE);
        assertEquals(new BigDecimal("4.50"), b.devolver("1", "A1", HOJE.plusDays(10)));
    }

    @Test
    void usuarioAtrasadoNaoPegaOutroLivro() {
        b.emprestar("1", "A1", HOJE);
        LocalDate depois = HOJE.plusDays(8);
        assertEquals(1, b.atrasados(depois).size());
        assertThrows(BibliotecaException.class, () -> b.emprestar("3", "A1", depois));
    }

    @Test
    void pesquisaPorTituloOuAutorIgnorandoMaiusculas() {
        assertEquals(1, b.pesquisar("cormen").size());
        assertEquals("Código Limpo", b.pesquisar("LIMPO").getFirst().getTitulo());
    }

    @Test
    void rankingDosMaisEmprestados() {
        b.emprestar("3", "A1", HOJE);
        b.emprestar("3", "A2", HOJE);
        b.emprestar("1", "P1", HOJE);
        var ranking = b.maisEmprestados(2);
        assertEquals("Redes", ranking.get(0).getKey().getTitulo());
        assertEquals(2L, ranking.get(0).getValue());
    }

    @Test
    void naoAceitaCadastroDuplicado() {
        assertThrows(BibliotecaException.class, () -> b.cadastrarLivro(new Livro("1", "Outro", "X", 2000, 1)));
        assertThrows(BibliotecaException.class, () -> b.cadastrarUsuario(new Usuario("A1", "Outra", TipoUsuario.ALUNO)));
    }

    @Test
    void devolverSemEmprestimoDaErro() {
        assertThrows(BibliotecaException.class, () -> b.devolver("1", "A1", HOJE));
    }
}
