package adapter;

import java.io.IOException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HtmlFetcher {

    private final HttpClient httpClient;
    private static final int TIMEOUT_SECONDS = 10;
    
    // Realistic browser headers to avoid detection
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final String ACCEPT_HEADER = "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8";
    private static final String ACCEPT_LANGUAGE_HEADER = "pt-BR,pt;q=0.9,en-US;q=0.8,en;q=0.7";

    public HtmlFetcher() {
        // Configure HttpClient to follow redirects automatically and set a connection timeout
        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                .build();
    }

    /**
     * Downloads raw HTML of a product page.
     * Ready for future Playwright fallback in case of blockages or complex JS rendering.
     * 
     * @param url Target page URL
     * @return Raw HTML as String, or empty string on failure
     */
    public String fetch(String url) {
        IO.println("[CRAWLER] Iniciando download via HTTP Client: " + url);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", ACCEPT_HEADER)
                    .header("Accept-Language", ACCEPT_LANGUAGE_HEADER)
                    .header("Cache-Control", "max-age=0")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();

            IO.println("[CRAWLER] Resposta HTTP recebida. Status Code: " + statusCode);

            if (statusCode >= 200 && statusCode < 300) {
                IO.println("[CRAWLER] Download concluído com sucesso (" + response.body().length() + " caracteres).");
                return response.body();
            } else {
                IO.println("[CRAWLER-AVISO] Status code inesperado: " + statusCode);
                // Hook ready for future Playwright integration
                return executePlaywrightFallback(url, "Código de status HTTP: " + statusCode);
            }

        } catch (IllegalArgumentException e) {
            IO.println("[CRAWLER-ERRO] URL malformada ou inválida: " + url + " - " + e.getMessage());
        } catch (IOException e) {
            IO.println("[CRAWLER-ERRO] Falha de I/O na conexão de rede: " + e.getMessage());
            return executePlaywrightFallback(url, "Exceção de rede (I/O): " + e.getMessage());
        } catch (InterruptedException e) {
            IO.println("[CRAWLER-ERRO] A operação de download foi interrompida: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            IO.println("[CRAWLER-ERRO] Erro inesperado ao baixar a página: " + e.getMessage());
            return executePlaywrightFallback(url, "Erro geral inesperado: " + e.getMessage());
        }

        return "";
    }

    /**
     * Fallback mechanism prepared to invoke Playwright in future development phases.
     * Triggered automatically when traditional HTTP requests are blocked or fail.
     */
    protected String executePlaywrightFallback(String url, String motivo) {
        IO.println("[CRAWLER-FALLBACK] HTTP Client foi bloqueado ou falhou. Motivo: " + motivo);
        IO.println("[CRAWLER-FALLBACK] Iniciando execução de contingência via Playwright...");
        
        try {
            PlaywrightFetcher playwrightFetcher = new PlaywrightFetcher();
            String html = playwrightFetcher.fetch(url);
            if (html != null && !html.isEmpty()) {
                IO.println("[CRAWLER-FALLBACK] [SUCESSO] HTML renderizado e obtido via Playwright!");
                return html;
            }
        } catch (Exception e) {
            IO.println("[CRAWLER-FALLBACK-ERRO] Falha crítica na contingência do Playwright: " + e.getMessage());
        }

        IO.println("[CRAWLER-FALLBACK-FALHA] Não foi possível capturar o HTML por nenhum dos mecanismos.");
        return "";
    }
}
