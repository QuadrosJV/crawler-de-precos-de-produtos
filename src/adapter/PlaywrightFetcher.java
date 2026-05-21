package adapter;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class PlaywrightFetcher {

    private static final int TIMEOUT_MS = 15000; // 15 seconds page navigation timeout
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    /**
     * Downloads raw HTML of a product page using a headless browser (Playwright Chromium).
     * Bypasses client-side rendering limitations and direct HttpClient blockages.
     *
     * @param url Target page URL
     * @return Rendered HTML as String, or empty string on failure
     */
    public String fetch(String url) {
        System.out.println("[PLAYWRIGHT-CRAWLER] Iniciando navegador secundário headless (Playwright) para: " + url);

        // Try-with-resources to ensure Playwright, Browser and BrowserContext are automatically closed on completion or error
        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
             BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                     .setUserAgent(USER_AGENT)
                     .setViewportSize(1280, 720))) {

            System.out.println("[PLAYWRIGHT-CRAWLER] Navegador instanciado. Abrindo aba e carregando página...");
            
            try (Page page = context.newPage()) {
                // Set page timeout
                page.setDefaultNavigationTimeout(TIMEOUT_MS);
                
                // Navigate and wait until network operations are relatively idle (DOM Content Loaded)
                page.navigate(url);
                
                // Retrieve fully rendered HTML
                String renderedHtml = page.content();
                
                if (renderedHtml != null && !renderedHtml.trim().isEmpty()) {
                    System.out.println("[PLAYWRIGHT-CRAWLER] HTML renderizado e capturado com sucesso (" + renderedHtml.length() + " caracteres).");
                    return renderedHtml;
                } else {
                    System.out.println("[PLAYWRIGHT-CRAWLER-AVISO] Captura retornou HTML vazio.");
                }
            }

        } catch (Exception e) {
            System.out.println("[PLAYWRIGHT-CRAWLER-ERRO] Falha crítica ao navegar via Playwright: " + e.getMessage());
        }

        return "";
    }
}
