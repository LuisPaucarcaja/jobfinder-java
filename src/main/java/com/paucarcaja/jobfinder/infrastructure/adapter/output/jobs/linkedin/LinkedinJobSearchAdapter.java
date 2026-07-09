package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.linkedin;

import com.paucarcaja.jobfinder.application.port.output.IJobSearchProvider;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;
import com.paucarcaja.jobfinder.infrastructure.adapter.output.http.ScraperApiClient;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LinkedinJobSearchAdapter implements IJobSearchProvider {

    private final LinkedinScraper scraper;
    private final LinkedinUrlBuilder urlBuilder;
    private final ScraperApiClient scraperApiClient;

    @Override
    public JobSource source() {
        return JobSource.LINKEDIN;
    }

    @Override
    public List<JobOffer> search(String countryCode, String keyword) {
        String targetUrl = urlBuilder.build(countryCode, keyword);
        String html = scraperApiClient.fetchHtml(targetUrl);
        System.out.println("html: " + html);
        Document document = Jsoup.parse(html);
        System.out.println("document: " + document);

        return scraper.scrape(countryCode, keyword);
    }
}
