package com.paucarcaja.jobfinder.application.port.input;

import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;

import java.util.List;

public interface ISearchJobsUseCase {


    List<JobOffer> search(
            String countryCode,
            String keyword,
            JobSource source
    );

}
