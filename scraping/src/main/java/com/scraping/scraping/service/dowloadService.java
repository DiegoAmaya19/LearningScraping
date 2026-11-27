package com.scraping.scraping.service;

import java.io.IOException;
import java.net.URI;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

@Service
public class dowloadService {

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_CHARS = 12_000;

    public String extractCleanText(String rawUrl) throws IOException {
        validateHttpUrl(rawUrl);

        Document doc = Jsoup.connect(rawUrl)
                .userAgent(USER_AGENT)
                .timeout(TIMEOUT_MS)
                .followRedirects(true)
                .get();

        // Quita etiquetas que aportan ruido o no son contenido principal
        doc.select("script, style, noscript, iframe, svg, nav, footer, aside").remove();

        // Prioriza <main> o <article> si existen; si no, toma <body>
        String rawText = doc.selectFirst("main, article") != null
                ? doc.selectFirst("main, article").text()
                : doc.body().text();

        String normalized = rawText.replaceAll("\\s+", " ").trim();

        if (normalized.length() > MAX_CHARS) {
            return normalized.substring(0, MAX_CHARS);
        }
        return normalized;
    }

    private void validateHttpUrl(String rawUrl) {
        URI uri = URI.create(rawUrl);
        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("Solo se permiten URLs http o https");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("La URL no contiene un host válido");
        }
    }

}
