package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.bumeran;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitUntilState;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.infrastructure.adapter.output.mapper.JobSearchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class BumeranScraper {

    private final BumeranUrlBuilder urlBuilder;
    private final JobSearchMapper mapper;

    @SuppressWarnings("unchecked")
    public List<JobOffer> scrape(String countryCode, String keyword) {

        long start = System.currentTimeMillis();

        String url = urlBuilder.build(countryCode, keyword);

        log.debug("[BUMERAN] Target URL built: {}", url);

        try (Playwright playwright = Playwright.create()) {

            log.info("[BUMERAN] Launching Chromium");

            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(true)
                            .setArgs(List.of(
                                    "--no-sandbox",
                                    "--disable-dev-shm-usage"
                            ))
            );

            log.info("[BUMERAN] Chromium launched after {} ms",
                    System.currentTimeMillis() - start);

            BrowserContext context = browser.newContext(
                    new Browser.NewContextOptions()
                            .setUserAgent(
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                            "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                            "Chrome/122.0.0.0 Safari/537.36"
                            )
            );

            log.info("[BUMERAN] Context created after {} ms",
                    System.currentTimeMillis() - start);

            context.tracing().start(
                    new Tracing.StartOptions()
                            .setScreenshots(true)
                            .setSnapshots(true)
                            .setSources(true)
            );

            log.info("[BUMERAN] Before newPage");

            Page page = context.newPage();

            log.info("[BUMERAN] After newPage");

            page.onRequest(request ->
                    log.info("[BUMERAN] REQUEST {}", request.url())
            );

            page.onResponse(response ->
                    log.info("[BUMERAN] RESPONSE {} {}",
                            response.status(),
                            response.url())
            );

            page.onRequestFailed(request ->
                    log.error("[BUMERAN] REQUEST FAILED {} {}",
                            request.failure(),
                            request.url())
            );

            page.onConsoleMessage(msg ->
                    log.info("[BUMERAN] CONSOLE {}", msg.text())
            );

            page.onPageError(error ->
                    log.error("[BUMERAN] PAGE ERROR {}", error)
            );

            try {

                log.info("[BUMERAN] Starting navigate");

                Response response = page.navigate(
                        url,
                        new Page.NavigateOptions()
                                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                                .setTimeout(20_000)
                );

                log.info("[BUMERAN] Navigate finished after {} ms",
                        System.currentTimeMillis() - start);

                if (response != null) {
                    log.info("[BUMERAN] HTTP Status={}", response.status());
                }

                log.info("[BUMERAN] Current URL={}", page.url());

                log.info("[BUMERAN] Title={}", page.title());

                page.waitForTimeout(3000);

                String html = page.content();

                log.info("[BUMERAN] HTML length={}", html.length());

                Files.writeString(
                        Path.of("/tmp/bumeran.html"),
                        html
                );

                List<Map<String, Object>> rawJobs =
                        (List<Map<String, Object>>) page.evaluate("""
                        () => {
                            return Array.from(
                                document.querySelectorAll('main#listado-avisos > div')
                            )
                            .slice(1, -1)
                            .map(job => {

                                const h3s = job.querySelectorAll('h3');
                                const ratingText = h3s[2]?.innerText || '';
                                const isRating = ratingText.length < 4;

                                return {
                                    title: job.querySelector('h2')?.innerText || '',
                                    url: job.querySelector('a')?.href || '',
                                    postedDate: job.querySelector('h3')?.innerText || '',
                                    description:
                                        job.querySelector('p')?.innerText
                                            ?.replace(/\\s+/g,' ')
                                            .slice(0,140) || '',
                                    companyImage: job.querySelector('img')?.src || '',
                                    company: h3s[1]?.innerText || '',
                                    companyRating: isRating ? h3s[2]?.innerText : '',
                                    location: isRating ? h3s[3]?.innerText : h3s[2]?.innerText,
                                    workMode: isRating ? h3s[4]?.innerText : h3s[3]?.innerText
                                };
                            });
                        }
                        """);

                log.info("[BUMERAN] Raw jobs={}", rawJobs.size());

                return rawJobs.stream()
                        .map(mapper::toDomain)
                        .toList();

            } finally {

                try {
                    context.tracing().stop(
                            new Tracing.StopOptions()
                                    .setPath(Path.of("/tmp/bumeran-trace.zip"))
                    );
                } catch (Exception ignored) {
                }

                context.close();

                browser.close();
            }

        } catch (Exception ex) {

            log.error("[BUMERAN] Error after {} ms",
                    System.currentTimeMillis() - start,
                    ex);

            throw new RuntimeException(ex);
        }
    }
}