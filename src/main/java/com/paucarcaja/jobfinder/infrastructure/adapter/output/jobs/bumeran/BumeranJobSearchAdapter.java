package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.bumeran;

import com.paucarcaja.jobfinder.application.port.output.IJobSearchProvider;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class BumeranJobSearchAdapter implements IJobSearchProvider {

    private final BumeranScraper bumeranScraper;

    @Override
    public JobSource source() {
        return JobSource.BUMERAN;
    }

    @Override
    public List<JobOffer> search(String countryCode, String keyword) {
        return bumeranScraper.scrape(countryCode, keyword);
    }
}
