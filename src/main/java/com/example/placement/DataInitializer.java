package com.example.placement;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final JobRepository jobs;
    private final JobApplicationRepository apps;
    private final UserRepository users;

    public DataInitializer(JobRepository jobs, JobApplicationRepository apps, UserRepository users) {
        this.jobs = jobs;
        this.apps = apps;
        this.users = users;
    }

    @Override
    public void run(String... args) {
        try {
            // Seed Role-based Demo Accounts
            if (users.count() == 0) {
                users.save(new User("Ananya Sharma", "student@campus.edu", "student123", "STUDENT", "CSE · 2027", "8.6", "Java, SQL, Spring Boot, React, DSA"));
                users.save(new User("Rajesh Verma", "recruiter@tech.com", "recruiter123", "RECRUITER", "Tech Talent Acquisition"));
                users.save(new User("Dr. K. Sharma", "tpo@campus.edu", "tpo123", "TPO", "Placement Administration"));
                users.save(new User("Platform Admin", "admin@campushire.edu", "admin123", "ADMIN", "Superuser Operations"));
            }

            // Seed Sample Jobs & Applications
            if (jobs.count() < 3) {
                Job j1 = jobs.save(new Job(
                    "Software Engineer", "Infosys", "Hyderabad, Telangana",
                    "B.Tech CSE/IT, CGPA >= 7.0", "Full-time", "₹ 6.0 LPA",
                    "Java, SQL, DSA", "CGPA ≥ 7.0"
                ));

                Job j2 = jobs.save(new Job(
                    "Graduate Trainee", "TCS", "Bangalore, Karnataka",
                    "All B.Tech / MCA Branches", "Full-time", "₹ 4.5 LPA",
                    "Python, SQL, Communication", "CGPA ≥ 6.5"
                ));

                Job j3 = jobs.save(new Job(
                    "Associate Developer", "Accenture", "Pune, Maharashtra",
                    "B.Tech / MCA / M.Tech", "Full-time", "₹ 6.5 LPA",
                    "React, JavaScript, APIs", "CGPA ≥ 7.0"
                ));

                jobs.save(new Job(
                    "SDE Intern", "Amazon", "Chennai, Tamil Nadu",
                    "B.Tech CSE / IT, 2026/2027 batch", "Internship", "₹ 12.0 LPA",
                    "Java, AWS, Algorithms", "CGPA ≥ 8.0"
                ));

                jobs.save(new Job(
                    "Project Engineer", "Wipro", "Visakhapatnam, AP",
                    "All Engineering Graduates", "Full-time", "₹ 5.0 LPA",
                    "C++, SQL, Linux", "CGPA ≥ 6.5"
                ));

                if (apps.count() < 3) {
                    apps.save(new JobApplication("Ananya Sharma", "student@campus.edu", j1, "Shortlisted", LocalDateTime.now().minusDays(5)));
                    apps.save(new JobApplication("Ananya Sharma", "student@campus.edu", j2, "Interview", LocalDateTime.now().minusDays(7)));
                    apps.save(new JobApplication("Ananya Sharma", "student@campus.edu", j3, "Applied", LocalDateTime.now().minusDays(9)));
                    apps.save(new JobApplication("Rahul Kumar", "rahul.k@campus.edu", j1, "Interview", LocalDateTime.now().minusDays(4)));
                    apps.save(new JobApplication("Sneha Reddy", "sneha.r@campus.edu", j3, "Applied", LocalDateTime.now().minusDays(3)));
                }
            }
        } catch (Exception e) {
            System.err.println("DataInitializer notice: " + e.getMessage());
        }
    }
}
