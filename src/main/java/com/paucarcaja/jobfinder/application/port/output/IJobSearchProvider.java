package com.paucarcaja.jobfinder.application.port.output;

import com.paucarcaja.jobfinder.domain.model.JobOffer;
import com.paucarcaja.jobfinder.domain.valueobject.JobSource;

import java.util.List;

public interface IJobSearchProvider {

    JobSource source();

    List<JobOffer> search(String countryCode, String keyword);

}
