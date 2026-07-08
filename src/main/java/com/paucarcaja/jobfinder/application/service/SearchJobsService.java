package com.paucarcaja.jobfinder.application.service;

import com.paucarcaja.jobfinder.application.port.input.ISearchJobsUseCase;
import com.paucarcaja.jobfinder.application.port.output.IJobSearchProvider;
import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchJobsService implements ISearchJobsUseCase {

    private final List<IJobSearchProvider> providers;

    public SearchJobsService(List<IJobSearchProvider> providers){
        this.providers = providers;
    }

    @Override
    @Cacheable(
            value = "job-search",
            key = "#source + ':' + #countryCode + ':' + #keyword"
    )
    public List<JobOffer> search(String countryCode, String keyword, JobSource source) {
        IJobSearchProvider provider = providers.stream()
                .filter(p -> p.source() == source)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "JobSource not supported: " + source));

        return provider.search(countryCode, keyword);
    }
}
