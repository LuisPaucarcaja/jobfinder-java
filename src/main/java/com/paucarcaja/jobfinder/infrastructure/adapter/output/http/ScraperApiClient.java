package com.paucarcaja.jobfinder.infrastructure.adapter.output.http;

import com.paucarcaja.jobfinder.infrastructure.config.ScraperApiProperties;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class ScraperApiClient {

    private final ScraperApiProperties properties;

    public ScraperApiClient(ScraperApiProperties properties) {
        this.properties = properties;
    }

    public String fetchHtml(String targetUrl) {
        try {
            String scraperUrl = String.format(
                    "%s?api_key=%s&render=true&url=%s",
                    properties.getBaseUrl(),
                    properties.getApiKey(),
                    URLEncoder.encode(targetUrl, StandardCharsets.UTF_8)
            );

            return Jsoup.connect(scraperUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(30_000) // 👈 30 segundos
                    .ignoreContentType(true)
                    .execute()
                    .body();

        } catch (IOException e) {
            throw new RuntimeException("Error fetching HTML via Scraper API", e);
        }
    }
}