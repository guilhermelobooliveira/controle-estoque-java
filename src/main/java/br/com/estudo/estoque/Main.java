package br.com.estudo.estoque;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Interface de linha de comando em português. */
public final class Main {
    private final Scanner entrada = new Scanner(System.in);
    private final ArquivoEstoque arquivo;
    private Estoque estoque;

    private Main(Path caminho) throws IOException {
        arquivo = new ArquivoEstoque(caminho);
        estoque = new Estoque();
        for (Produto produto : arquivo.carregar()) {
            estoque.registrar(produto.getCodigo(), produto.getNome(), produto.getQuantidade());
        }
    }

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Uso: java br.com.estudo.estoque.Main [caminho-do-arquivo]");
            System.exit(2);
        }
        Path caminho = args.length == 1 ? Path.of(args[0]) : Path.of("dados", "estoque.tsv");
        try {
            new Main(caminho).executar();
        } catch (IOException e) {
            System.err.println("Não foi possível carregar/salvar o estoque: " + e.getMessage());
            System.exit(1);
        }
    }

    private void executar() {
        System.out.println("Controle de Estoque — dados em: " + arquivo.getCaminho());
        while (true) {
            System.out.println();
            System.out.println("1. Registrar produto  2. Listar produtos  3. Entrada  4. Saída");
            System.out.println("5. Buscar produto     6. Resumo            0. Sair");
            String opcao = ler("Escolha: ");
            if (opcao == null || opcao.equals("0")) {
                System.out.println("Até mais.");
                return;
            }
            try {
                switch (opcao) {
                    case "1" -> registrar();
                    case "2" -> listar();
                    case "3" -> movimentar(true);
                    case "4" -> movimentar(false);
                    case "5" -> buscar();
                    case "6" -> resumo();
                    default -> System.out.println("Opção inválida. Escolha uma opção do menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Operação não realizada: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Não foi possível salvar; a alteração foi desfeita: " + e.getMessage());
            }
        }
    }

    private void registrar() throws IOException {
        String codigo = exigirEntrada("Código (letras/números, . _ -): ");
        String nome = exigirEntrada("Nome: ");
        int quantidade = lerInteiro("Quantidade inicial (zero ou mais): ");
        executarESalvar(() -> estoque.registrar(codigo, nome, quantidade));
        System.out.println("Produto registrado.");
    }

    private void listar() {
        List<Produto> produtos = estoque.listar();
        if (produtos.isEmpty()) {
            System.out.println("Ainda não há produtos cadastrados.");
            return;
        }
        System.out.println();
        System.out.println("CÓDIGO | PRODUTO | QUANTIDADE");
        produtos.forEach(System.out::println);
    }

    private void movimentar(boolean entrada) throws IOException {
        String codigo = exigirEntrada("Código do produto: ");
        int quantidade = lerInteiro("Quantidade para " + (entrada ? "entrada" : "saída") + ": ");
        executarESalvar(() -> {
            if (entrada) estoque.entrada(codigo, quantidade);
            else estoque.saida(codigo, quantidade);
        });
        System.out.println((entrada ? "Entrada" : "Saída") + " registrada.");
    }

    private void buscar() {
        String codigo = exigirEntrada("Código do produto: ");
        Optional<Produto> produto = estoque.buscar(codigo);
        System.out.println(produto.map(Object::toString).orElse("Produto não encontrado."));
    }

    private void resumo() {
        System.out.println("Produtos cadastrados: " + estoque.listar().size());
        System.out.println("Unidades em estoque: " + estoque.totalDeUnidades());
    }

    private void executarESalvar(Runnable alteracao) throws IOException {
        List<Produto> anterior = estoque.listar();
        try {
            alteracao.run();
            arquivo.salvar(estoque.listar());
        } catch (IOException | RuntimeException e) {
            estoque = new Estoque();
            for (Produto produto : anterior) {
                estoque.registrar(produto.getCodigo(), produto.getNome(), produto.getQuantidade());
            }
            throw e;
        }
    }

    private int lerInteiro(String prompt) {
        String valor = exigirEntrada(prompt);
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um número inteiro válido.");
        }
    }

    private String exigirEntrada(String prompt) {
        String valor = ler(prompt);
        if (valor == null) throw new IllegalArgumentException("Entrada encerrada.");
        return valor;
    }

    private String ler(String prompt) {
        System.out.print(prompt);
        if (!entrada.hasNextLine()) return null;
        return entrada.nextLine().trim();
    }
}
