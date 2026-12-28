package br.com.estudo.estoque;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Regras de negócio do controle de estoque. */
public final class Estoque {
    private final Map<String, Produto> produtos = new LinkedHashMap<>();

    public void registrar(String codigo, String nome, int quantidadeInicial) {
        Produto produto = new Produto(codigo, nome, quantidadeInicial);
        if (produtos.containsKey(produto.getCodigo())) {
            throw new IllegalStateException("Já existe um produto com esse código.");
        }
        produtos.put(produto.getCodigo(), produto);
    }

    public List<Produto> listar() {
        return List.copyOf(produtos.values());
    }

    public Optional<Produto> buscar(String codigo) {
        return Optional.ofNullable(produtos.get(Produto.validarCodigo(codigo)));
    }

    public void entrada(String codigo, int quantidade) {
        alterarQuantidade(codigo, quantidade, true);
    }

    public void saida(String codigo, int quantidade) {
        alterarQuantidade(codigo, quantidade, false);
    }

    public long totalDeUnidades() {
        long total = 0;
        for (Produto produto : produtos.values()) {
            total = Math.addExact(total, (long) produto.getQuantidade());
        }
        return total;
    }

    private void alterarQuantidade(String codigo, int quantidade, boolean entrada) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade da movimentação deve ser maior que zero.");
        }
        String codigoNormalizado = Produto.validarCodigo(codigo);
        Produto atual = produtos.get(codigoNormalizado);
        if (atual == null) {
            throw new IllegalStateException("Produto não encontrado.");
        }
        final int novaQuantidade;
        if (entrada) {
            try {
                novaQuantidade = Math.addExact(atual.getQuantidade(), quantidade);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException("A quantidade ultrapassa o limite permitido.", e);
            }
        } else {
            if (quantidade > atual.getQuantidade()) {
                throw new IllegalStateException("Estoque insuficiente: a saída foi recusada.");
            }
            novaQuantidade = atual.getQuantidade() - quantidade;
        }
        produtos.put(codigoNormalizado, atual.comQuantidade(novaQuantidade));
    }
}
