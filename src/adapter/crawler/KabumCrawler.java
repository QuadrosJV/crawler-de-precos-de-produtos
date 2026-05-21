package adapter.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.math.BigDecimal;

public class KabumCrawler implements CrawlerStrategy {

    @Override
    public boolean supports(String url) {
        if (url == null) return false;
        return url.toLowerCase().contains("kabum.com") || url.toLowerCase().contains("kabum.com.br");
    }

    @Override
    public BigDecimal extractPrice(String html) {
        if (html == null || html.trim().isEmpty()) {
            return null;
        }

        try {
            Document doc = Jsoup.parse(html);
            
            // Seletor 1: Seletor clássico de preço final (finalPrice)
            Element finalPrice = doc.selectFirst(".finalPrice");
            if (finalPrice != null) {
                String text = finalPrice.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[KABUM-PARSER] Preço extraído (.finalPrice): " + text);
                    return parsed;
                }
            }

            // Seletor 2: Título de preço principal (h1.priceHeading)
            Element priceHeading = doc.selectFirst("h1.priceHeading");
            if (priceHeading != null) {
                String text = priceHeading.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[KABUM-PARSER] Preço extraído (h1.priceHeading): " + text);
                    return parsed;
                }
            }

            // Seletor 3: Preço normal (normalPrice)
            Element normalPrice = doc.selectFirst(".normalPrice");
            if (normalPrice != null) {
                String text = normalPrice.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[KABUM-PARSER] Preço extraído (.normalPrice): " + text);
                    return parsed;
                }
            }
            
            System.out.println("[KABUM-PARSER-AVISO] Nenhum seletor CSS obteve sucesso ao extrair o preço no HTML da Kabum.");

        } catch (Exception e) {
            System.out.println("[KABUM-PARSER-ERRO] Falha geral de extração Jsoup para Kabum: " + e.getMessage());
        }

        return null;
    }
}
