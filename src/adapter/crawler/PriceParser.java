package adapter.crawler;

import java.math.BigDecimal;

public class PriceParser {

    /**
     * Parses a raw price string (e.g. "R$ 3.499,90", "R$3499.90", "3.499,90") 
     * into a clean, precise BigDecimal value.
     * 
     * @param priceText Raw text extracted from Jsoup selectors
     * @return BigDecimal representation of the price, or null if parsing fails
     */
    public static BigDecimal parse(String priceText) {
        if (priceText == null || priceText.trim().isEmpty()) {
            return null;
        }

        // Clean string: keep only numbers, commas, and dots
        String cleanText = priceText.replaceAll("[^0-9,\\.]", "").trim();
        if (cleanText.isEmpty()) {
            return null;
        }

        try {
            // Case 1: contains both dot and comma (e.g. 3.499,90 or 3,499.90)
            if (cleanText.contains(".") && cleanText.contains(",")) {
                if (cleanText.lastIndexOf(".") > cleanText.lastIndexOf(",")) {
                    // Dot is the decimal separator, comma is thousand separator (e.g. 3,499.90)
                    cleanText = cleanText.replace(",", "");
                } else {
                    // Comma is the decimal separator, dot is thousand separator (e.g. 3.499,90)
                    cleanText = cleanText.replace(".", "").replace(",", ".");
                }
            } 
            // Case 2: contains only comma (e.g. 3499,90 or 3,499)
            else if (cleanText.contains(",")) {
                int commaIndex = cleanText.lastIndexOf(",");
                int charsAfter = cleanText.length() - commaIndex - 1;
                if (charsAfter == 2) {
                    // Decimal separator
                    cleanText = cleanText.replace(",", ".");
                } else {
                    // Thousand separator
                    cleanText = cleanText.replace(",", "");
                }
            } 
            // Case 3: contains only dot (e.g. 3499.90 or 3.499)
            else if (cleanText.contains(".")) {
                int dotIndex = cleanText.lastIndexOf(".");
                int charsAfter = cleanText.length() - dotIndex - 1;
                if (charsAfter != 2) {
                    // Thousand separator
                    cleanText = cleanText.replace(".", "");
                }
            }

            BigDecimal result = new BigDecimal(cleanText);
            return result;

        } catch (Exception e) {
            System.out.println("[PARSER-ERRO] Falha ao parsear string monetária '" + priceText + "': " + e.getMessage());
            return null;
        }
    }
}
