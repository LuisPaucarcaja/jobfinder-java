package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.linkedin;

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
public class LinkedinScraper {

    //private final Browser browser;
    private final LinkedinUrlBuilder urlBuilder;
    private final JobSearchMapper mapper;

    @SuppressWarnings("unchecked")
    public List<JobOffer> scrape(String geoId, String keyword) {
        //String html = scraperApiClient.fetchHtml(url);

        //System.out.println(html);
        return null;
    }

//    @SuppressWarnings("unchecked")
//    public List<JobOffer> scrape2(String geoId, String keyword) {
//
//        String url = urlBuilder.build(geoId, keyword);
//        log.debug("[LINKEDIN] Target URL built: {}", url);
//
//        BrowserContext context = browser.newContext(
//                new Browser.NewContextOptions()
//                        .setUserAgent(
//                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
//                                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
//                                        "Chrome/122.0.0.0 Safari/537.36"
//                        )
//        );
//
//        Page page = context.newPage();
//
//        try {
//            page.navigate(
//                    url,
//                    new Page.NavigateOptions()
//                            .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
//                            .setTimeout(15_000)
//            );
//
//            page.waitForSelector(
//                    "ul.jobs-search__results-list",
//                    new Page.WaitForSelectorOptions().setTimeout(10_000)
//            );
//
//            // Scroll controlado (simula usuario real)
//            page.evaluate("""
//                () => {
//                    for (let i = 0; i < 5; i++) {
//                        window.scrollBy(0, 1000);
//                    }
//                }
//            """);
//
//            List<Map<String, Object>> rawJobs =
//                    (List<Map<String, Object>>) page.evaluate("""
//      () => {
//        return Array.from(
//          document.querySelectorAll('ul.jobs-search__results-list > li')
//        ).map(job => {
//
//          const img = job.querySelector('img');
//
//          return {
//            title: job.querySelector('h3')?.innerText.trim() || '',
//            company: job.querySelector('h4.base-search-card__subtitle')
//                      ?.innerText.trim() || '',
//            location: job.querySelector('.job-search-card__location') ?.textContent.trim() || '',
//            workMode: '',
//            url: job.querySelector('a')?.href || '',
//            postedDate: job.querySelector('time')?.innerText.trim() || '',
//            companyImage:
//              img?.getAttribute('data-delayed-url') ||
//              img?.currentSrc ||
//              img?.src ||
//              ''
//          };
//        });
//      }
//    """);
//            List<JobOffer> jobs = rawJobs.stream()
//                    .map(mapper::toDomain)
//                    .toList();
//
//            log.info(
//                    "[LINKEDIN] Scraping finished | results={}",
//                    jobs.size()
//            );
//
//            return jobs;
//
//        } catch (Exception ex) {
//            log.error(
//                    "[LINKEDIN] Error scraping | geoId={} | keyword={}",
//                    geoId,
//                    keyword,
//                    ex
//            );
//            throw ex;
//        } finally {
//            context.close();
//        }
//    }
//
}