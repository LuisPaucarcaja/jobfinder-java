package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.linkedin;

import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class LinkedinUrlBuilder {

    public String build(String geoId, String keyword){
        return String.format(
                "https://www.linkedin.com/jobs/search/?geoId=%s&keywords=%s&f_TPR=r2592000&sortBy=R",
                geoId,
                URLEncoder.encode(keyword, StandardCharsets.UTF_8)
        );
    }

}
