package com.paucarcaja.jobfinder.infrastructure.adapter.output.mapper;

import com.paucarcaja.jobfinder.domain.model.JobOffer;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class JobSearchMapper {

    public JobOffer toDomain(Map<String, Object> data) {

        JobOffer job = new JobOffer();

        job.setTitle((String) data.get("title"));
        job.setCompany((String) data.get("company"));
        job.setLocation((String) data.get("location"));
        job.setUrl((String) data.get("url"));
        job.setWorkMode((String) data.get("workMode"));
        job.setPostedDate((String) data.get("postedDate"));
        job.setCompanyRating((String) data.get("companyRating"));
        job.setCompanyImage((String) data.get("companyImage"));
        job.setDescription((String) data.get("description"));

        return job;
    }
}
