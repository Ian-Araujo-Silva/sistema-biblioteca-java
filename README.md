# 📚 Sistema de Biblioteca (Java)
[![Testes](https://github.com/Ian-Araujo-Silva/sistema-biblioteca-java/actions/workflows/testes.yml/badge.svg)](https://github.com/Ian-Araujo-Silva/sistema-biblioteca-java/actions/workflows/testes.yml)

Sistema de gerenciamento de biblioteca em Java 21, com acervo, cadastro de leitores, empréstimos, multas e relatórios.

## Regras implementadas

| Regra | Aluno | Professor |
|---|---|---|
| Livros ao mesmo tempo | 3 | 10 |
| Prazo de devolução | 7 dias | 30 dias |

- Multa de **R$ 1,50 por dia** de atraso (calculada com `BigDecimal`)
- Quem tem livro atrasado não pode pegar outro
- Não é possível pegar dois exemplares do mesmo título
- Cada título pode ter vários exemplares

Também há pesquisa por título ou autor, lista de atrasados e ranking dos mais emprestados.

## Estrutura

```
src/main/java/biblioteca/
├── Main.java                  demonstração
├── modelo/
│   ├── Livro.java
│   ├── Usuario.java           record + enum TipoUsuario
│   └── Emprestimo.java        prazo e cálculo de multa
└── servico/
    ├── Biblioteca.java        regras de negócio e relatórios (Streams)
    └── BibliotecaException.java
src/test/java/...              testes com JUnit 5
```

## Como rodar

Requer Java 21+ e Maven.

```bash
mvn test                       # roda os testes
mvn -q compile exec:java       # roda a demonstração
```

## O que o código pratica

Orientação a objetos (encapsulamento, `record`, `enum` com atributos), exceções próprias, Collections, Streams (`groupingBy`, `sorted`, `Comparator`), `LocalDate` e testes unitários.
