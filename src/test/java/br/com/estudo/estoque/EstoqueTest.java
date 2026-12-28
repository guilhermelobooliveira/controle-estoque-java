package br.com.estudo.estoque;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Testes automatizados simples, executáveis sem JUnit ou dependências externas. */
public final class EstoqueTest {
    private static int testes;

    public static void main(String[] args) throws Exception {
        executar("registro, normalização e duplicidade", EstoqueTest::testeRegistro);
        executar("entrada, saída e prevenção de estoque negativo", EstoqueTest::testeMovimentacoes);
        executar("validações e overflow", EstoqueTest::testeValidacoes);
        executar("persistência e restauração", EstoqueTest::testePersistencia);
        executar("arquivo inválido preservado", EstoqueTest::testeArquivoInvalido);
        System.out.println("\nResultado: " + testes + " verificações passaram.");
    }

    private static void testeRegistro() {
        Estoque estoque = new Estoque();
        estoque.registrar(" sku-1 ", "  Café  ", 4);
        igual("SKU-1", estoque.buscar("sku-1").orElseThrow().getCodigo());
        igual("Café", estoque.buscar("SKU-1").orElseThrow().getNome());
        igual(4, estoque.listar().size() == 1 ? estoque.listar().get(0).getQuantidade() : -1);
        espera(IllegalStateException.class, () -> estoque.registrar("SKU-1", "Outro", 0));
    }

    private static void testeMovimentacoes() {
        Estoque estoque = new Estoque();
        estoque.registrar("A1", "Item", 3);
        estoque.entrada("A1", 5);
        igual(8, estoque.buscar("A1").orElseThrow().getQuantidade());
        estoque.saida("A1", 8);
        igual(0, estoque.buscar("A1").orElseThrow().getQuantidade());
        espera(IllegalStateException.class, () -> estoque.saida("A1", 1));
        igual(0, estoque.buscar("A1").orElseThrow().getQuantidade());
        igual(0L, estoque.totalDeUnidades());
    }

    private static void testeValidacoes() {
        Estoque estoque = new Estoque();
        espera(IllegalArgumentException.class, () -> estoque.registrar("?", "Item", 1));
        espera(IllegalArgumentException.class, () -> estoque.registrar("A", " ", 1));
        espera(IllegalArgumentException.class, () -> estoque.registrar("A", "Item", -1));
        estoque.registrar("A", "Item", Integer.MAX_VALUE);
        espera(IllegalArgumentException.class, () -> estoque.entrada("A", 1));
        espera(IllegalArgumentException.class, () -> estoque.entrada("A", 0));
        espera(IllegalArgumentException.class, () -> estoque.saida("A", -1));
    }

    private static void testePersistencia() throws Exception {
        Path pasta = Files.createTempDirectory(Path.of("build"), "teste-estoque-");
        try {
            Path caminho = pasta.resolve("estoque.tsv");
            Estoque original = new Estoque();
            original.registrar("A-1", "Café\t especial — edição", 12);
            ArquivoEstoque arquivo = new ArquivoEstoque(caminho);
            arquivo.salvar(original.listar());
            List<Produto> carregados = arquivo.carregar();
            igual(original.listar(), carregados);
            arquivo.salvar(List.of());
            igual(0, arquivo.carregar().size());
        } finally {
            apagar(pasta);
        }
    }

    private static void testeArquivoInvalido() throws Exception {
        Path pasta = Files.createTempDirectory(Path.of("build"), "teste-estoque-ruim-");
        try {
            Path caminho = pasta.resolve("estoque.tsv");
            String conteudo = "dados desconhecidos\nNAO_APAGAR";
            Files.writeString(caminho, conteudo, StandardCharsets.UTF_8);
            espera(IOException.class, () -> new ArquivoEstoque(caminho).carregar());
            igual(conteudo, Files.readString(caminho, StandardCharsets.UTF_8));
        } finally {
            apagar(pasta);
        }
    }

    private static void apagar(Path pasta) throws IOException {
        if (!Files.exists(pasta)) return;
        try (var caminhos = Files.walk(pasta)) {
            for (Path caminho : caminhos.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(caminho);
            }
        }
    }

    private static void executar(String nome, Teste teste) throws Exception {
        teste.executar();
        testes++;
        System.out.println("[OK] " + nome);
    }

    private static void igual(Object esperado, Object atual) {
        if (!java.util.Objects.equals(esperado, atual)) {
            throw new AssertionError("Esperado <" + esperado + ">, obtido <" + atual + ">");
        }
    }

    private static void espera(Class<? extends Throwable> tipo, Acao acao) {
        try {
            acao.executar();
        } catch (Throwable erro) {
            if (tipo.isInstance(erro)) return;
            throw new AssertionError("Exceção inesperada: " + erro, erro);
        }
        throw new AssertionError("Era esperada a exceção " + tipo.getSimpleName());
    }

    @FunctionalInterface private interface Teste { void executar() throws Exception; }
    @FunctionalInterface private interface Acao { void executar() throws Exception; }
}
