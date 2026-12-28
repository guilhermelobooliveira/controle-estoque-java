package br.com.estudo.estoque;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Persistência local versionada; grava por arquivo temporário e troca atômica quando suportada. */
public final class ArquivoEstoque {
    private static final String CABECALHO = "#controle-estoque-v1";
    private final Path arquivo;

    public ArquivoEstoque(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath().normalize();
    }

    public Path getCaminho() { return arquivo; }

    public List<Produto> carregar() throws IOException {
        if (!Files.exists(arquivo, LinkOption.NOFOLLOW_LINKS)) {
            return List.of();
        }
        if (Files.isSymbolicLink(arquivo) || !Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("O arquivo de dados não é um arquivo regular seguro.");
        }
        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        if (linhas.isEmpty() || !CABECALHO.equals(linhas.get(0))) {
            throw new IOException("Arquivo de estoque inválido ou com versão não suportada; os dados não foram alterados.");
        }
        List<Produto> produtos = new ArrayList<>();
        Set<String> codigos = new HashSet<>();
        for (int i = 1; i < linhas.size(); i++) {
            String[] campos = linhas.get(i).split("\\t", -1);
            if (campos.length != 3) {
                throw erroLinha(i + 1);
            }
            try {
                String codigo = decodificar(campos[0]);
                String nome = decodificar(campos[1]);
                int quantidade = Integer.parseInt(campos[2]);
                Produto produto = new Produto(codigo, nome, quantidade);
                if (!codigos.add(produto.getCodigo())) {
                    throw erroLinha(i + 1);
                }
                produtos.add(produto);
            } catch (IllegalArgumentException e) {
                throw new IOException("Dados inválidos na linha " + (i + 1) + "; o arquivo foi preservado.", e);
            }
        }
        return List.copyOf(produtos);
    }

    public void salvar(List<Produto> produtos) throws IOException {
        Path pasta = arquivo.getParent();
        if (pasta == null) {
            throw new IOException("Não foi possível determinar a pasta do arquivo.");
        }
        Files.createDirectories(pasta);
        if (Files.isSymbolicLink(arquivo)) {
            throw new IOException("Por segurança, não será gravado sobre um link simbólico.");
        }
        StringBuilder conteudo = new StringBuilder(CABECALHO).append('\n');
        Set<String> codigos = new HashSet<>();
        for (Produto produto : produtos) {
            if (!codigos.add(produto.getCodigo())) {
                throw new IOException("Lista contém códigos de produto duplicados.");
            }
            conteudo.append(codificar(produto.getCodigo())).append('\t')
                    .append(codificar(produto.getNome())).append('\t')
                    .append(produto.getQuantidade()).append('\n');
        }
        Path temporario = Files.createTempFile(pasta, ".estoque-", ".tmp");
        try {
            Files.writeString(temporario, conteudo, StandardCharsets.UTF_8);
            try {
                Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    private static String codificar(String valor) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(valor.getBytes(StandardCharsets.UTF_8));
    }

    private static String decodificar(String valor) {
        return new String(Base64.getUrlDecoder().decode(valor), StandardCharsets.UTF_8);
    }

    private static IOException erroLinha(int numero) {
        return new IOException("Formato inválido na linha " + numero + "; o arquivo foi preservado.");
    }
}
