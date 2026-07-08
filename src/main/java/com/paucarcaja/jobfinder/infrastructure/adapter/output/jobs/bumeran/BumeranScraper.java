package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.bumeran;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitUntilState;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.infrastructure.adapter.output.mapper.JobSearchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import com.microsoft.playwright.Response;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class BumeranScraper {

    private final Browser browser;
    private final BumeranUrlBuilder urlBuilder;
    private final JobSearchMapper mapper;

    @SuppressWarnings("unchecked")
    public List<JobOffer> scrape(String countryCode, String keyword) {

        long start = System.currentTimeMillis();

        String url = urlBuilder.build(countryCode, keyword);
        log.debug("[BUMERAN] Target URL built: {}", url);

        log.info("[BUMERAN] Creating context");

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

        log.info("[BUMERAN] Starting tracing");

        context.tracing().start(
                new Tracing.StartOptions()
                        .setScreenshots(true)
                        .setSnapshots(true)
                        .setSources(true)
        );

        log.info("[BUMERAN] Before newPage");

        long t = System.currentTimeMillis();

        Page page = context.newPage();

        log.info(
                "[BUMERAN] After newPage {} ms",
                System.currentTimeMillis() - t
        );

        log.info("[BUMERAN] Page created after {} ms",
                System.currentTimeMillis() - start);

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
                log.info("[BUMERAN] HTTP Status = {}", response.status());
            }

            log.info("[BUMERAN] Current URL = {}", page.url());

            log.info("[BUMERAN] Page title = {}", page.title());

            log.info("[BUMERAN] Waiting 3 seconds");

            page.waitForTimeout(3000);

            log.info("[BUMERAN] Timeout finished after {} ms",
                    System.currentTimeMillis() - start);

            log.info("[BUMERAN] Reading HTML");

            String html = page.content();

            log.info("[BUMERAN] HTML length = {}", html.length());

            try {
                Files.writeString(
                        Path.of("/tmp/bumeran.html"),
                        html
                );

                log.info("[BUMERAN] HTML saved at /tmp/bumeran.html");

            } catch (Exception e) {
                log.error("[BUMERAN] Error saving HTML", e);
            }

            log.info("[BUMERAN] HTML saved at /tmp/bumeran.html");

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
                                        ?.replace(/\\s+/g, ' ')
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

            log.info("[BUMERAN] Raw jobs found = {}", rawJobs.size());

            List<JobOffer> jobs = rawJobs.stream()
                    .map(mapper::toDomain)
                    .toList();

            log.info("[BUMERAN] Scraping finished | results={}", jobs.size());

            return jobs;

        } catch (Exception ex) {

            log.error("[BUMERAN] Exception after {} ms",
                    System.currentTimeMillis() - start,
                    ex);

            throw ex;

        } finally {

            try {

                context.tracing().stop(
                        new Tracing.StopOptions()
                                .setPath(Path.of("/tmp/bumeran-trace.zip"))
                );

                log.info("[BUMERAN] Trace saved");

            } catch (Exception e) {

                log.error("[BUMERAN] Error saving trace", e);

            }

            context.close();

            log.info("[BUMERAN] Context closed");
        }
    }
}