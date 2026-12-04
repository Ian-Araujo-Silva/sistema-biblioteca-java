package biblioteca.modelo;

/** Leitor cadastrado. O tipo define quantos livros pode pegar e por quantos dias. */
public record Usuario(String matricula, String nome, TipoUsuario tipo) {

    public enum TipoUsuario {
        ALUNO(3, 7),
        PROFESSOR(10, 30);

        private final int limiteEmprestimos;
        private final int diasDePrazo;

        TipoUsuario(int limiteEmprestimos, int diasDePrazo) {
            this.limiteEmprestimos = limiteEmprestimos;
            this.diasDePrazo = diasDePrazo;
        }

        public int limiteEmprestimos() { return limiteEmprestimos; }
        public int diasDePrazo() { return diasDePrazo; }
    }

    public Usuario {
        if (matricula == null || matricula.isBlank()) throw new IllegalArgumentException("Matrícula obrigatória");
        if (tipo == null) throw new IllegalArgumentException("Tipo obrigatório");
    }
}
