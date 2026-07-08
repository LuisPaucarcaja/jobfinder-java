package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.computrabajo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ComputrabajoUrlBuilder {


    public String build(String countryCode, String keyword) {
        String normalizedKeyWord = normalize(keyword);
        return String.format(
                "https://%s.computrabajo.com/trabajo-de-%s",
                countryCode,
                normalizedKeyWord
        );
    }

    private String normalize(String keyword) {
        return keyword
                .toLowerCase()
                .trim()
                .replaceAll("\\s+", "-");
    }
}
