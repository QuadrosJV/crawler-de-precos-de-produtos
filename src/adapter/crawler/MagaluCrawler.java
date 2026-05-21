package adapter.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.math.BigDecimal;

public class MagaluCrawler implements CrawlerStrategy {

    @Override
    public boolean supports(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        return lower.contains("magazineluiza.com") || lower.contains("magazineluiza.com.br") || lower.contains("magalu.com") || lower.contains("magalu.com.br");
    }

    @Override
    public BigDecimal extractPrice(String html) {
        if (html == null || html.trim().isEmpty()) {
            return null;
        }

        try {
            Document doc = Jsoup.parse(html);
            
            // Seletor 1: Elemento com data-testid="price-value" do React/Next.js
            Element priceTestId = doc.selectFirst("[data-testid=\"price-value\"]");
            if (priceTestId != null) {
                String text = priceTestId.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[MAGALU-PARSER] Preço extraído ([data-testid=\"price-value\"]): " + text);
                    return parsed;
                }
            }

            // Seletor 2: Template de preço padrão
            Element priceTemplate = doc.selectFirst(".price-template");
            if (priceTemplate != null) {
                String text = priceTemplate.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[MAGALU-PARSER] Preço extraído (.price-template): " + text);
                    return parsed;
                }
            }

            // Seletor 3: Classe padrão de preço
            Element price = doc.selectFirst(".price");
            if (price != null) {
                String text = price.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[MAGALU-PARSER] Preço extraído (.price): " + text);
                    return parsed;
                }
            }
            
            System.out.println("[MAGALU-PARSER-AVISO] Nenhum seletor CSS obteve sucesso ao extrair o preço no HTML do Magalu.");

        } catch (Exception e) {
            System.out.println("[MAGALU-PARSER-ERRO] Falha geral de extração Jsoup para Magalu: " + e.getMessage());
        }

        return null;
    }
}
