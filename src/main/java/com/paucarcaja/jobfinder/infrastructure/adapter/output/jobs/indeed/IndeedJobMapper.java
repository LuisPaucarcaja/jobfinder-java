package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.indeed;

import com.paucarcaja.jobfinder.domain.model.JobOffer;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class IndeedJobMapper {

    public List<JobOffer> map(Document doc, String baseUrl) {

        List<JobOffer> jobs = new ArrayList<>();

        for (Element link : doc.select("#mosaic-provider-jobcards a[data-jk]")) {

            Element card = link.closest("li");
            if (card == null) continue;

            JobOffer job = JobOffer.builder()
                    .title(text(link.selectFirst("span")))
                    .company(text(card.selectFirst("[data-testid=company-name]")))
                    .location(text(card.selectFirst("[data-testid=text-location]")))
                    .salaryEstimate(
                            text(card.selectFirst("[data-testid=salary-snippet-container] span"))
                    )
                    .workMode(
                            text(card.selectFirst("[data-testid=attribute_snippet_testid] span"))
                    )
                    .url(buildUrl(baseUrl, link.attr("href")))
                    .postedDate("")
                    .companyRating("")
                    .build();

            jobs.add(job);
        }

        return jobs;
    }

    // helpers

    private String text(Element el) {
        return el != null ? el.text().trim() : "";
    }

    private String buildUrl(String baseUrl, String href) {
        return href.startsWith("http") ? href : baseUrl + href;
    }
}