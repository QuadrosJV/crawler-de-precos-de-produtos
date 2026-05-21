package adapter;

import domain.Product;
import domain.ProductLink;
import domain.PriceHistory;
import service.ProductService;
import service.ProductLinkService;
import service.PriceHistoryService;
import service.CrawlerService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleInterface {

    private final ProductService productService;
    private final ProductLinkService productLinkService;
    private final PriceHistoryService priceHistoryService;
    private final CrawlerService crawlerService;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter;

    public ConsoleInterface() {
        this.productService = new ProductService();
        this.productLinkService = new ProductLinkService();
        this.priceHistoryService = new PriceHistoryService();
        this.crawlerService = new CrawlerService();
        this.scanner = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    }

    public void start() {
        boolean rodando = true;
        IO.println("=================================================");
        IO.println("      SISTEMA GERENCIADOR DE PREÇOS CRAWLER      ");
        IO.println("=================================================");

        while (rodando) {
            exibirMenu();
            String opcao = lerLinha("Escolha uma opção: ").trim();
            IO.println("-------------------------------------------------");
            
            switch (opcao) {
                case "1" -> cadastrarProduto();
                case "2" -> adicionarLinkAoProduto();
                case "3" -> listarProdutos();
                case "4" -> listarLinks();
                case "5" -> executarCrawler();
                case "6" -> verHistoricoPrecos();
                case "0" -> {
                    IO.println("[INFO] Encerrando o sistema...");
                    rodando = false;
                }
                default -> IO.println("[ERRO] Opção inválida! Tente novamente.");
            }
            IO.println("=================================================");
        }
    }

    private void exibirMenu() {
        IO.println("\nMENU PRINCIPAL:");
        IO.println("1 - Cadastrar produto");
        IO.println("2 - Adicionar link ao produto");
        IO.println("3 - Listar produtos");
        IO.println("4 - Listar links");
        IO.println("5 - Executar crawler (Simulação)");
        IO.println("6 - Ver histórico de preços");
        IO.println("0 - Sair");
    }

    private void cadastrarProduto() {
        IO.println(">>> CADASTRO DE PRODUTO");
        String nome = lerLinha("Nome do produto: ").trim();

        if (nome.isEmpty()) {
            IO.println("[ERRO] O nome do produto não pode ser vazio!");
            return;
        }

        Product produto = new Product(nome);
        productService.create(produto);
        IO.println("[SUCESSO] Produto '" + nome + "' cadastrado com sucesso!");
    }

    private void adicionarLinkAoProduto() {
        IO.println(">>> ADICIONAR LINK AO PRODUTO");
        List<Product> produtos = productService.getAll();

        if (produtos.isEmpty()) {
            IO.println("[AVISO] Nenhum produto cadastrado! Cadastre um produto primeiro.");
            return;
        }

        IO.println("Selecione um produto:");
        for (int i = 0; i < produtos.size(); i++) {
            IO.println((i + 1) + " - " + produtos.get(i).getNome());
        }

        int index = lerInteiro("Escolha o número do produto: ", 1, produtos.size());
        if (index == -1) {
            IO.println("[ERRO] Seleção inválida!");
            return;
        }

        Product produtoSelecionado = produtos.get(index - 1);
        String nomeLoja = lerLinha("Nome da loja (ex: Amazon, Kabum): ").trim();
        if (nomeLoja.isEmpty()) {
            IO.println("[ERRO] O nome da loja não pode ser vazio!");
            return;
        }

        String url = lerLinha("URL do produto: ").trim();
        if (url.isEmpty()) {
            IO.println("[ERRO] A URL não pode ser vazia!");
            return;
        }

        if (!url.toLowerCase().startsWith("http://") && !url.toLowerCase().startsWith("https://")) {
            IO.println("[ERRO] A URL deve começar com http:// ou https://!");
            return;
        }

        ProductLink link = new ProductLink(nomeLoja, url);
        produtoSelecionado.addLink(link);
        productService.edit(produtoSelecionado);

        IO.println("[SUCESSO] Link da loja '" + nomeLoja + "' associado ao produto '" + produtoSelecionado.getNome() + "' com sucesso!");
    }

    private void listarProdutos() {
        IO.println(">>> PRODUTOS CADASTRADOS");
        List<Product> produtos = productService.getAll();

        if (produtos.isEmpty()) {
            IO.println("[INFO] Nenhum produto cadastrado.");
            return;
        }

        for (Product p : produtos) {
            IO.println("Produto: " + p.getNome());
            IO.println("  ID: " + p.getUUID());
            IO.println("  Links Cadastrados: " + p.getLinks().size());

            if (p.getHistoricoPrecos().isEmpty()) {
                IO.println("  Último Preço Coletado: N/A");
            } else {
                PriceHistory ultimo = p.getHistoricoPrecos().stream()
                        .max((h1, h2) -> h1.getDataColeta().compareTo(h2.getDataColeta()))
                        .orElse(null);
                if (ultimo != null) {
                    IO.println("  Último Preço Coletado: R$ " + String.format("%.2f", ultimo.getPreco()) +
                            " (" + ultimo.getLoja() + " em " + ultimo.getDataColeta().format(dateFormatter) + ")");
                }
            }
            IO.println("-------------------------------------------------");
        }
    }

    private void listarLinks() {
        IO.println(">>> LINKS DE LOJAS CADASTRADOS");
        List<Product> produtos = productService.getAll();

        if (produtos.isEmpty()) {
            IO.println("[INFO] Nenhum produto cadastrado.");
            return;
        }

        boolean temLinks = false;
        for (Product p : produtos) {
            if (!p.getLinks().isEmpty()) {
                temLinks = true;
                IO.println("Produto: " + p.getNome());
                for (ProductLink link : p.getLinks()) {
                    IO.println("  - Loja: " + link.getNomeLoja());
                    IO.println("    URL:  " + link.getUrl());
                }
                IO.println("-------------------------------------------------");
            }
        }

        if (!temLinks) {
            IO.println("[INFO] Nenhum link cadastrado em nenhum produto.");
        }
    }

    private void executarCrawler() {
        crawlerService.execute();
    }

    private void verHistoricoPrecos() {
        IO.println(">>> HISTÓRICO DE PREÇOS");
        List<Product> produtos = productService.getAll();

        if (produtos.isEmpty()) {
            IO.println("[AVISO] Nenhum produto cadastrado! Cadastre um produto primeiro.");
            return;
        }

        IO.println("Selecione um produto para visualizar o histórico:");
        for (int i = 0; i < produtos.size(); i++) {
            IO.println((i + 1) + " - " + produtos.get(i).getNome());
        }

        int index = lerInteiro("Escolha o número do produto: ", 1, produtos.size());
        if (index == -1) {
            IO.println("[ERRO] Seleção inválida!");
            return;
        }

        Product produtoSelecionado = produtos.get(index - 1);
        List<PriceHistory> historico = new ArrayList<>(produtoSelecionado.getHistoricoPrecos());

        if (historico.isEmpty()) {
            IO.println("[INFO] Nenhum preço registrado no histórico para o produto '" + produtoSelecionado.getNome() + "' ainda.");
            return;
        }

        // Ordena histórico do mais antigo ao mais recente
        historico.sort((h1, h2) -> h1.getDataColeta().compareTo(h2.getDataColeta()));

        IO.println("Histórico de Preços de '" + produtoSelecionado.getNome() + "':");
        for (PriceHistory h : historico) {
            IO.println("  - R$ " + String.format("%.2f", h.getPreco()) +
                    " | Loja: " + h.getLoja() +
                    " | Coletado em: " + h.getDataColeta().format(dateFormatter));
        }
    }

    // Auxiliares para leitura robusta de dados do teclado
    private String lerLinha(String mensagem) {
        IO.print(mensagem);
        return scanner.nextLine();
    }

    private int lerInteiro(String mensagem, int min, int max) {
        String input = lerLinha(mensagem).trim();
        try {
            int valor = Integer.parseInt(input);
            if (valor >= min && valor <= max) {
                return valor;
            }
        } catch (NumberFormatException ignored) {
        }
        return -1;
    }
}
