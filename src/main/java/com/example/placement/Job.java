package com.example.placement;

import jakarta.persistence.*;

@Entity
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String company;
    private String location;
    private String eligibility;

    private String jobType = "Full-time";
    private String packageLpa = "₹ 6.0 LPA";
    private String skills = "Java, SQL, Spring Boot";
    private String cgpaRequired = "CGPA ≥ 7.0";
    private String status = "Open";

    public Job() {}

    public Job(String title, String company, String location, String eligibility) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.eligibility = eligibility;
    }

    public Job(String title, String company, String location, String eligibility, String jobType, String packageLpa, String skills, String cgpaRequired) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.eligibility = eligibility;
        this.jobType = jobType;
        this.packageLpa = packageLpa;
        this.skills = skills;
        this.cgpaRequired = cgpaRequired;
        this.status = "Open";
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String v) { title = v; }

    public String getCompany() { return company; }
    public void setCompany(String v) { company = v; }

    public String getLocation() { return location; }
    public void setLocation(String v) { location = v; }

    public String getEligibility() { return eligibility; }
    public void setEligibility(String v) { eligibility = v; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public String getPackageLpa() { return packageLpa; }
    public void setPackageLpa(String packageLpa) { this.packageLpa = packageLpa; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getCgpaRequired() { return cgpaRequired; }
    public void setCgpaRequired(String cgpaRequired) { this.cgpaRequired = cgpaRequired; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String[] getSkillsList() {
        if (skills == null || skills.isBlank()) return new String[0];
        return skills.split(",\\s*");
    }
}
