package com.paucarcaja.jobfinder.infrastructure.adapter.output.jobs.computrabajo;

import com.paucarcaja.jobfinder.domain.model.JobOffer;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
@Component
public class ComputrabajoJobMapper {

    public List<JobOffer> map(Document doc) {

        List<JobOffer> jobs = new ArrayList<>();

        for (Element jobEl : doc.select("article.box_offer")) {

            JobOffer job = JobOffer.builder()
                    .title(jobEl.select("a.js-o-link").text())
                    .company(extractCompany(jobEl))
                    .location(extractLocation(jobEl))
                    .url(jobEl.select("a.js-o-link").attr("href"))
                    .salaryEstimate(extractSalary(jobEl))
                    .postedDate(extractPostedDate(jobEl))
                    .companyRating(extractRating(jobEl))
                    .workMode("") // Computrabajo no lo expone
                    .build();

            jobs.add(job);
        }

        return jobs;
    }

    private String extractCompany(Element el) {
        return el.select("a[offer-grid-article-company-url]").text();
    }

    private String extractLocation(Element el) {
        return el.select("p.fs16.fc_base.mt5 span.mr10").text();
    }

    private String extractPostedDate(Element el) {
        return el.select("p.fs13.fc_aux.mt15").text();
    }

    private String extractRating(Element el) {
        return el.select("span.fwB").text();
    }

    private String extractSalary(Element el) {
        Element salaryIcon = el.select("span.icon.i_salary").first();
        return salaryIcon != null
                ? salaryIcon.parent().ownText().trim()
                : "";
    }
}