package br.com.estudo.estoque;

import java.util.Locale;
import java.util.Objects;

/** Representa um produto identificado por um código único no estoque. */
public final class Produto {
    private final String codigo;
    private final String nome;
    private final int quantidade;

    public Produto(String codigo, String nome, int quantidade) {
        this.codigo = validarCodigo(codigo);
        this.nome = validarNome(nome);
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    public static String validarCodigo(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("O código é obrigatório.");
        }
        String limpo = codigo.trim().toUpperCase(Locale.ROOT);
        if (!limpo.matches("[A-Z0-9._-]{1,30}")) {
            throw new IllegalArgumentException("Use de 1 a 30 caracteres no código: letras, números, ponto, hífen ou sublinhado.");
        }
        return limpo;
    }

    public static String validarNome(String nome) {
        if (nome == null) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        String limpo = nome.trim();
        if (limpo.isEmpty() || limpo.length() > 100) {
            throw new IllegalArgumentException("O nome deve ter entre 1 e 100 caracteres.");
        }
        return limpo;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getQuantidade() { return quantidade; }

    Produto comQuantidade(int novaQuantidade) {
        return new Produto(codigo, nome, novaQuantidade);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Produto produto)) return false;
        return quantidade == produto.quantidade
                && codigo.equals(produto.codigo)
                && nome.equals(produto.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, nome, quantidade);
    }

    @Override
    public String toString() {
        return codigo + " | " + nome + " | " + quantidade + " unidade(s)";
    }
}
