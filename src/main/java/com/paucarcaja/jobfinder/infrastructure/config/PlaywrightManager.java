package com.paucarcaja.jobfinder.infrastructure.config;

import com.microsoft.playwright.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.Semaphore;

@Component
@RequiredArgsConstructor
public class PlaywrightManager {

    private final Browser browser;

    /**
     * Máximo de contextos ejecutándose al mismo tiempo.
     */
    private final Semaphore semaphore = new Semaphore(2);

    public BrowserContext createContext() {

        try {
            semaphore.acquire();

            return browser.newContext(
                    new Browser.NewContextOptions()
                            .setUserAgent(
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                            "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                            "Chrome/122.0.0.0 Safari/537.36"
                            )
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while acquiring Playwright context.", e);
        }
    }

    public void closeContext(BrowserContext context) {

        try {

            if (context != null) {
                context.close();
            }

        } finally {
            semaphore.release();
        }
    }
}