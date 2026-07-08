package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.indeed;

import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class IndeedUrlBuilder {

    public String build(String countryCode, String keyword) {
        return String.format(
                "https://%s.indeed.com/jobs?q=%s",
                countryCode,
                URLEncoder.encode(keyword, StandardCharsets.UTF_8)
        );
    }

    public String baseUrl(String countryCode) {
        return "https://" + countryCode + ".indeed.com";
    }
}