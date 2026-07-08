package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.bumeran;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitUntilState;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.infrastructure.adapter.output.mapper.JobSearchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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

        String url = urlBuilder.build(countryCode, keyword);
        log.debug("[BUMERAN] Target URL built: {}", url);

        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions()
                        .setUserAgent(
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                        "Chrome/122.0.0.0 Safari/537.36"
                        )
        );

        Page page = context.newPage();

        try {
            page.navigate(
                    url,
                    new Page.NavigateOptions()
                            .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                            .setTimeout(20_000)
            );

            log.info("Title: {}", page.title());

            page.waitForTimeout(3_000);
            String html = page.content();

            log.info(html.substring(0, Math.min(html.length(), 3000)));
            log.info("Current URL: {}", page.url());

            List<Map<String, Object>> rawJobs =
                    (List<Map<String, Object>>) page.evaluate(/* JS */ """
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
                                            .slice(0, 140) || '',
                                    companyImage: job.querySelector('img')?.src || '',
                                    company: h3s[1]?.innerText || '',
                                    companyRating: isRating ? h3s[2]?.innerText : '',
                                    location: isRating ? h3s[3]?.innerText : h3s[2]?.innerText,
                                    workMode: isRating ? h3s[4]?.innerText : h3s[3]?.innerText
                                };
                            });
                        }
                    """);

            List<JobOffer> jobs = rawJobs.stream()
                    .map(mapper::toDomain)
                    .toList();

            log.info(
                    "[BUMERAN] Scraping finished | results={}",
                    jobs.size()
            );

            return jobs;

        } catch (Exception ex) {
            log.error(
                    "[BUMERAN] Error scraping | country={} | keyword={}",
                    countryCode,
                    keyword,
                    ex
            );
            throw ex;
        } finally {
            context.close();
        }
    }
}