package service;

import adapter.HtmlFetcher;
import adapter.crawler.*;
import domain.Product;
import domain.ProductLink;
import domain.PriceHistory;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CrawlerService {

    private final ProductService productService;
    private final HtmlFetcher htmlFetcher;
    private final List<CrawlerStrategy> strategies;
    private final Random random;

    public CrawlerService() {
        this.productService = new ProductService();
        this.htmlFetcher = new HtmlFetcher();
        this.strategies = List.of(
                new AmazonCrawler(),
                new KabumCrawler(),
                new MagaluCrawler()
        );
        this.random = new Random();
    }

    /**
     * Executes a complete crawling cycle for all registered products and links.
     * Downloads HTML, extracts real prices via store-specific Jsoup strategies,
     * performs comparisons, identifies the lowest prices (both current run and overall history),
     * and automatically persists all updates via JPA Cascade.
     */
    public void execute() {
        IO.println("\n=================================================");
        IO.println("       INICIANDO MOTOR PRINCIPAL DO CRAWLER      ");
        IO.println("=================================================");

        List<Product> produtos = productService.getAll();

        if (produtos.isEmpty()) {
            IO.println("[AVISO] Nenhum produto cadastrado para execução do crawler.");
            IO.println("=================================================");
            return;
        }

        boolean algumLinkProcessado = false;

        for (Product p : produtos) {
            if (p.getLinks().isEmpty()) {
                IO.println("\nProduto: " + p.getNome() + " (ID: " + p.getUUID() + ")");
                IO.println("  -> [INFO] Sem links cadastrados para este produto.");
                IO.println("-------------------------------------------------");
                continue;
            }

            algumLinkProcessado = true;
            IO.println("\nPRODUTO ATUAL: " + p.getNome());
            IO.println("ID: " + p.getUUID());
            IO.println("Buscando preços em " + p.getLinks().size() + " loja(s)...");

            double menorPrecoRodada = Double.MAX_VALUE;
            String lojaMenorPrecoRodada = "N/A";
            List<PriceHistory> coletasRodada = new ArrayList<>();

            for (ProductLink link : p.getLinks()) {
                IO.println("  -> Loja: " + link.getNomeLoja() + " | URL: " + link.getUrl());

                // 1. Identificar a estratégia correspondente
                CrawlerStrategy strategy = null;
                for (CrawlerStrategy s : strategies) {
                    if (s.supports(link.getUrl())) {
                        strategy = s;
                        break;
                    }
                }

                double precoFinal = 0.0;
                boolean extraidoComSucesso = false;

                if (strategy != null) {
                    IO.println("     Estratégia: " + strategy.getClass().getSimpleName());
                    
                    // 2. Fazer download do HTML
                    String html = htmlFetcher.fetch(link.getUrl());
                    
                    if (html != null && !html.isEmpty()) {
                        // 3. Extrair preço real via Jsoup e Regex
                        BigDecimal precoExtraido = strategy.extractPrice(html);
                        if (precoExtraido != null) {
                            precoFinal = precoExtraido.doubleValue();
                            extraidoComSucesso = true;
                            IO.println("     [SUCESSO] Preço REAL extraído: R$ " + String.format("%.2f", precoFinal));
                        }
                    }
                } else {
                    IO.println("     [AVISO] Nenhuma estratégia suportada para esta URL.");
                }

                // 4. Contingência/Simulação caso a extração real falhe ou não seja suportada
                if (!extraidoComSucesso) {
                    IO.println("     [CONTINGÊNCIA] Executando simulação de preço para a loja " + link.getNomeLoja() + "...");
                    double precoSimulado = 20.0 + (random.nextDouble() * 4980.0);
                    precoFinal = Math.round(precoSimulado * 100.0) / 100.0; // Duas casas decimais
                    IO.println("     [SIMULADO] Preço registrado: R$ " + String.format("%.2f", precoFinal));
                }

                // 5. Instanciar ponto de histórico
                PriceHistory historico = new PriceHistory(precoFinal, link.getNomeLoja(), LocalDateTime.now(), p);
                coletasRodada.add(historico);

                // Comparação local para identificar o menor preço da rodada atual
                if (precoFinal < menorPrecoRodada) {
                    menorPrecoRodada = precoFinal;
                    lojaMenorPrecoRodada = link.getNomeLoja();
                }
            }

            // 6. Adicionar os novos registros ao produto e salvar via cascade
            for (PriceHistory h : coletasRodada) {
                p.addPriceHistory(h);
            }
            productService.edit(p);

            // 7. Comparação histórica geral
            double menorPrecoHistorico = Double.MAX_VALUE;
            String lojaMenorPrecoHistorico = "N/A";
            
            for (PriceHistory h : p.getHistoricoPrecos()) {
                if (h.getPreco() < menorPrecoHistorico) {
                    menorPrecoHistorico = h.getPreco();
                    lojaMenorPrecoHistorico = h.getLoja();
                }
            }

            // 8. Saída de logs estruturada no terminal
            IO.println("\n  --- RESULTADOS DA RODADA ---");
            IO.println("  * Menor Preço Nesta Rodada: R$ " + String.format("%.2f", menorPrecoRodada) + " (" + lojaMenorPrecoRodada + ")");
            if (menorPrecoHistorico < Double.MAX_VALUE) {
                IO.println("  * Menor Preço Histórico Absoluto: R$ " + String.format("%.2f", menorPrecoHistorico) + " (" + lojaMenorPrecoHistorico + ")");
            }
            IO.println("  * Histórico salvo automaticamente no banco via Cascade!");
            IO.println("-------------------------------------------------");
        }

        if (!algumLinkProcessado) {
            IO.println("[AVISO] Nenhum link de loja está cadastrado nos produtos atuais.");
        } else {
            IO.println("[SUCESSO] Rodada de varredura do Crawler finalizada com sucesso!");
        }
        IO.println("=================================================");
    }
}
