# Controle de Estoque Java (CLI)

Aplicação didática de linha de comando, em português, para cadastro e movimentação de produtos. Requer **JDK 17 ou superior** e não usa bibliotecas externas, serviços de rede ou banco de dados.

> Projeto pessoal de estudo atual, criado com assistência de inteligência artificial, inspirado nos conteúdos da graduação em Análise e Desenvolvimento de Sistemas de Guilherme Lobo de Oliveira na FMU. Não é trabalho entregue à FMU nem projeto oficial ou endossado pela instituição.

Não foram incluídos dados reais ou informações pessoais nos exemplos e testes.

## Funcionalidades

- Cadastrar produto com código único, nome e quantidade inicial (zero é permitido).
- Listar e buscar produtos pelo código.
- Registrar entrada e saída de unidades; não permite quantidade negativa.
- Exibir um resumo com número de produtos e total de unidades.
- Persistir localmente após cada alteração, reabrindo os dados na próxima execução.
- Validar campos, quantidades, códigos duplicados e dados persistidos corrompidos.

## Requisitos

- JDK 17 ou superior (`java` e `javac` disponíveis no `PATH`).
- Shell compatível com scripts POSIX para executar os arquivos em `scripts/`.

## Executar

Na raiz deste projeto:

```sh
java --version
sh scripts/executar.sh
```

O programa grava os dados por padrão em `dados/estoque.tsv`, relativo à pasta de onde o comando foi executado. Para escolher outro arquivo:

```sh
sh scripts/executar.sh ./dados/estoque-teste.tsv
```

O menu oferece: `1` cadastrar; `2` listar; `3` entrada; `4` saída; `5` busca; `6` resumo; `0` sair. Para cadastrar, informe código (1–30 caracteres: letras, números, ponto, hífen ou sublinhado), nome (1–100 caracteres) e quantidade inicial não negativa. Em entradas e saídas, informe quantidade inteira positiva.

### Exemplo de uso

A imagem abaixo mostra trechos de uma execução local real do programa em terminal (CLI), com dados inventados. Os menus repetidos foram omitidos para facilitar a leitura; não é uma interface gráfica.

![Exemplo de execução do Controle de Estoque Java em terminal, com dados de demonstração inventados](docs/exemplo-execucao.svg)

```text
Escolha: 1
Código (letras/números, . _ -): ITEM-01
Nome: Caderno
Quantidade inicial (zero ou mais): 10
Produto registrado.

Escolha: 3
Código do produto: ITEM-01
Quantidade para entrada: 5
Entrada registrada.

Escolha: 4
Código do produto: ITEM-01
Quantidade para saída: 3
Saída registrada.
```

O saldo final do exemplo é 12 unidades. Os dados são salvos automaticamente depois de cada inclusão ou movimentação.

## Testes automatizados

Os testes são Java puro, sem JUnit nem dependências externas:

```sh
sh scripts/testar.sh
```

Cobrem registro e duplicidade, validações, entradas/saídas, recusa de saldo insuficiente, overflow, gravação e recarga, campos com caracteres especiais e preservação de arquivo inválido.

## Persistência e segurança

O arquivo é texto UTF-8 versionado, armazenado localmente. Código e nome são codificados em Base64 URL para não quebrar os separadores do formato; isso é apenas codificação, **não criptografia**. O salvamento escreve um arquivo temporário na mesma pasta e tenta substituí-lo atomicamente. Se a troca atômica não estiver disponível, usa substituição normal. A aplicação recusa seguir link simbólico no caminho do arquivo de dados. Se detectar formato inválido ou versão desconhecida, interrompe a leitura sem sobrescrever o arquivo.

Faça cópias de segurança do arquivo `dados/estoque.tsv` se os dados forem importantes. O conteúdo local não é criptografado, e permissões e backups do sistema operacional continuam sob responsabilidade de quem executa o programa.

## Limitações

- Aplicação educativa para uso local e de uma pessoa; sem usuários, permissões, auditoria, interface gráfica ou acesso concorrente.
- Quantidades são inteiros (sem unidades fracionárias); não há preços, fornecedores, categorias, validade ou emissão fiscal.
- Busca pelo código é exata (sem busca textual parcial); não existe edição ou remoção de cadastro.
- O arquivo é simples; corrupção de disco, falha do sistema ou edição manual podem impedir a carga. Arquivo inválido não é reparado automaticamente para evitar perda silenciosa.
- A troca de arquivo é atômica apenas quando suportada pelo sistema de arquivos; não substitui uma solução transacional de produção.

## Estrutura

```text
src/main/java/br/com/estudo/estoque/  código da aplicação
src/test/java/br/com/estudo/estoque/  testes próprios
scripts/                              compilação, execução e testes
```

## Licença

Nenhuma licença de código aberto foi adicionada. Até que uma licença seja escolhida pelo autor, o código não deve ser presumido como licenciado para reutilização ou redistribuição.
