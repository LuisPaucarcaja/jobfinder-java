package com.paucarcaja.jobfinder.infrastructure.config;

import com.microsoft.playwright.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

//@Configuration
public class PlaywrightConfig {

    //@Bean(destroyMethod = "close")
    public Playwright playwright() {
        return Playwright.create();
    }

    //@Bean(destroyMethod = "close")
    public Browser browser(Playwright playwright) {

        Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(true)
                        .setArgs(List.of(
                                "--enable-logging",
                                "--v=1"
                        ))

        );

        browser.onDisconnected(browser1 ->
                System.err.println("========== BROWSER DISCONNECTED ==========")
        );

        return browser;
    }
}