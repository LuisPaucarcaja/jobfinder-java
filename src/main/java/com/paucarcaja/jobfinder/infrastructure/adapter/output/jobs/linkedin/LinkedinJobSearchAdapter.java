package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.linkedin;

import com.paucarcaja.jobfinder.application.port.output.IJobSearchProvider;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LinkedinJobSearchAdapter implements IJobSearchProvider {

    private final LinkedinScraper scraper;

    @Override
    public JobSource source() {
        return JobSource.LINKEDIN;
    }

    @Override
    public List<JobOffer> search(String countryCode, String keyword) {
        return scraper.scrape(countryCode, keyword);
    }
}
