package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.bumeran;

import org.springframework.stereotype.Component;

@Component
public class BumeranUrlBuilder {

    public String build(String countryCode, String keyword){
        String url = String.format(
                "https://www.bumeran.com.%s/empleos-busqueda-%s.html",
                countryCode,
                this.normalizeWorkTerm(keyword)
        );

        return url;
    }

    private String normalizeWorkTerm(String workTerm) {
        return workTerm
                .toLowerCase()
                .trim()
                .replaceAll("\\s+", "-");
    }

}
