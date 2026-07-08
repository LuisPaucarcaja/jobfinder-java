package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.indeed;

import com.paucarcaja.jobfinder.application.port.output.IJobSearchProvider;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;
import com.paucarcaja.jobfinder.infrastructure.adapter.output.http.ScraperApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class IndeedAdapter implements IJobSearchProvider {

    private final IndeedUrlBuilder urlBuilder;
    private final ScraperApiClient scraperApiClient;
    private final IndeedJobMapper jobMapper;

    @Override
    public JobSource source() {
        return JobSource.INDEED;
    }

    @Override
    public List<JobOffer> search(String countryCode, String keyword) {

        String targetUrl = urlBuilder.build(countryCode, keyword);
        log.debug("[INDEED] Target URL built: {}", targetUrl);

        try {
            String html = scraperApiClient.fetchHtml(targetUrl);
            Document document = Jsoup.parse(html);

            List<JobOffer> jobs = jobMapper.map(document, urlBuilder.baseUrl(countryCode));

            log.info(
                    "[INDEED] Search finished | results={}",
                    jobs.size()
            );

            return jobs;

        } catch (Exception ex) {
            log.error(
                    "[INDEED] Error during scraping | countryCode={} | keyword={}",
                    countryCode,
                    keyword,
                    ex
            );
            throw ex;
        }
    }
}