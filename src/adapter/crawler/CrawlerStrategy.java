package adapter.crawler;

import java.math.BigDecimal;

public interface CrawlerStrategy {
    
    /**
     * Verifies if this strategy supports extracting prices from the given URL.
     * 
     * @param url The page URL
     * @return true if this strategy matches the store target, false otherwise
     */
    boolean supports(String url);

    /**
     * Extracts a product's price from its raw HTML page using Jsoup and CSS selectors.
     * 
     * @param html The downloaded raw HTML page
     * @return The extracted price as a BigDecimal, or null if the price couldn't be extracted
     */
    BigDecimal extractPrice(String html);
}
