package adapter.crawler;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.math.BigDecimal;

public class AmazonCrawler implements CrawlerStrategy {

    @Override
    public boolean supports(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        return lower.contains("amazon.com") || lower.contains("amazon.com.br");
    }

    @Override
    public BigDecimal extractPrice(String html) {
        if (html == null || html.trim().isEmpty()) {
            return null;
        }

        try {
            Document doc = Jsoup.parse(html);
            
            // Seletor 1: Preço a-price contendo tag a-offscreen (oculta)
            Element priceOffscreen = doc.selectFirst(".a-price .a-offscreen");
            if (priceOffscreen != null) {
                String text = priceOffscreen.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[AMAZON-PARSER] Preço extraído (.a-price .a-offscreen): " + text);
                    return parsed;
                }
            }

            // Seletor 2: Preço inteiro + fração combinados
            Element priceWhole = doc.selectFirst(".a-price-whole");
            Element priceFraction = doc.selectFirst(".a-price-fraction");
            if (priceWhole != null) {
                String fractionText = priceFraction != null ? priceFraction.text() : "00";
                String text = priceWhole.text() + "," + fractionText;
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[AMAZON-PARSER] Preço extraído (.a-price-whole): " + text);
                    return parsed;
                }
            }

            // Seletor 3: Bloco de preço legando/clássico
            Element priceBlock = doc.selectFirst("#priceblock_ourprice");
            if (priceBlock != null) {
                String text = priceBlock.text();
                BigDecimal parsed = PriceParser.parse(text);
                if (parsed != null) {
                    System.out.println("[AMAZON-PARSER] Preço extraído (#priceblock_ourprice): " + text);
                    return parsed;
                }
            }
            
            System.out.println("[AMAZON-PARSER-AVISO] Nenhum seletor CSS obteve sucesso ao extrair o preço no HTML da Amazon.");

        } catch (Exception e) {
            System.out.println("[AMAZON-PARSER-ERRO] Falha geral de extração Jsoup para Amazon: " + e.getMessage());
        }

        return null;
    }
}
