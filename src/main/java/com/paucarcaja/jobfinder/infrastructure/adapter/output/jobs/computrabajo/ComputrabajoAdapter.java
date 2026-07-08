package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.computrabajo;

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
public class ComputrabajoAdapter implements IJobSearchProvider {

    private final ComputrabajoUrlBuilder urlBuilder;
    private final ScraperApiClient scraperApiClient;
    private final ComputrabajoJobMapper jobMapper;

    @Override
    public JobSource source() {
        return JobSource.COMPUTRABAJO;
    }

    @Override
    public List<JobOffer> search(String countryCode, String keyword) {

        String targetUrl = urlBuilder.build(countryCode, keyword);
        log.debug("[COMPUTRABAJO] Target URL built: {}", targetUrl);

        try {
            String html = scraperApiClient.fetchHtml(targetUrl);
            Document document = Jsoup.parse(html);

            List<JobOffer> jobs = jobMapper.map(document);

            log.info(
                    "[COMPUTRABAJO] Search finished | results={}",
                    jobs.size()
            );

            return jobs;

        } catch (Exception ex) {
            log.error(
                    "[COMPUTRABAJO] Error during scraping | countryCode={} | keyword={}",
                    countryCode,
                    keyword,
                    ex
            );
            throw ex;
        }
    }
}