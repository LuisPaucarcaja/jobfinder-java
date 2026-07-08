package com.paucarcaja.jobfinder.domain.model;

public class JobOffer {

    private String title;
    private String company;
    private String location;
    private String postedDate;
    private String url;
    private String workMode;
    private String salaryEstimate;
    private String description;
    private String companyRating;
    private String companyImage;

    // Constructor vacío (frameworks)
    public JobOffer() {
    }

    // Constructor completo (dominio)
    public JobOffer(
            String title,
            String company,
            String location,
            String postedDate,
            String url,
            String workMode,
            String salaryEstimate,
            String description,
            String companyRating,
            String companyImage
    ) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.postedDate = postedDate;
        this.url = url;
        this.workMode = workMode;
        this.salaryEstimate = salaryEstimate;
        this.description = description;
        this.companyRating = companyRating;
        this.companyImage = companyImage;
    }

    // Getters y setters (si los necesitas)
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPostedDate() { return postedDate; }
    public void setPostedDate(String postedDate) { this.postedDate = postedDate; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getWorkMode() { return workMode; }
    public void setWorkMode(String workMode) { this.workMode = workMode; }

    public String getSalaryEstimate() { return salaryEstimate; }
    public void setSalaryEstimate(String salaryEstimate) { this.salaryEstimate = salaryEstimate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCompanyRating() { return companyRating; }
    public void setCompanyRating(String companyRating) { this.companyRating = companyRating; }

    public String getCompanyImage() { return companyImage; }
    public void setCompanyImage(String companyImage) { this.companyImage = companyImage; }

    // ========= BUILDER =========
    public static class Builder {

        private String title;
        private String company;
        private String location;
        private String postedDate;
        private String url;
        private String workMode;
        private String salaryEstimate;
        private String description;
        private String companyRating;
        private String companyImage;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder company(String company) {
            this.company = company;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder postedDate(String postedDate) {
            this.postedDate = postedDate;
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder workMode(String workMode) {
            this.workMode = workMode;
            return this;
        }

        public Builder salaryEstimate(String salaryEstimate) {
            this.salaryEstimate = salaryEstimate;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder companyRating(String companyRating) {
            this.companyRating = companyRating;
            return this;
        }

        public Builder companyImage(String companyImage) {
            this.companyImage = companyImage;
            return this;
        }

        public JobOffer build() {
            return new JobOffer(
                    title,
                    company,
                    location,
                    postedDate,
                    url,
                    workMode,
                    salaryEstimate,
                    description,
                    companyRating,
                    companyImage
            );
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}