package com.example.placement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    private Job sampleJob;
    private User studentUser;
    private User recruiterUser;

    @BeforeEach
    void setUp() {
        applicationRepository.deleteAll();
        jobRepository.deleteAll();
        userRepository.deleteAll();

        sampleJob = jobRepository.save(new Job("DevOps Engineer", "Microsoft", "Hyderabad", "B.Tech/MCA"));
        studentUser = userRepository.save(new User("Ananya Sharma", "student@campus.edu", "student123", "STUDENT", "CSE", "8.9", "Java, Docker"));
        recruiterUser = userRepository.save(new User("Tech Recruiter", "recruiter@tech.com", "recruiter123", "RECRUITER", "HR", "N/A", "Recruitment"));
    }

    @Test
    @DisplayName("GET / unauthenticated should redirect to /login")
    void testRootUnauthenticatedRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("GET /login should display login page")
    void testLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("CampusHire")));
    }

    @Test
    @DisplayName("POST /login with valid student credentials should redirect to root")
    void testLoginSuccess() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "student@campus.edu")
                        .param("password", "student123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("message", containsString("Welcome back, Ananya Sharma!")));
    }

    @Test
    @DisplayName("GET / with student session should redirect to /student and render dashboard")
    void testStudentDashboard() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("currentUser", studentUser);

        mockMvc.perform(get("/").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student"));

        mockMvc.perform(get("/student").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("jobs"))
                .andExpect(model().attributeExists("currentUser"))
                .andExpect(content().string(containsString("CampusHire")))
                .andExpect(content().string(containsString("DevOps Engineer")));
    }

    @Test
    @DisplayName("POST /jobs with recruiter session should create a job and redirect to /recruiter/manage-jobs")
    void testCreateJob() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("currentUser", recruiterUser);

        mockMvc.perform(post("/jobs").session(session)
                        .param("title", "Frontend Developer")
                        .param("company", "Meta")
                        .param("location", "Bangalore")
                        .param("eligibility", "Proficient in React & JavaScript"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recruiter/manage-jobs"))
                .andExpect(flash().attribute("message", containsString("published successfully")));

        assertEquals(2, jobRepository.count());
    }

    @Test
    @DisplayName("POST /jobs/{id}/apply with valid data should succeed and redirect to applications")
    void testApplySuccess() throws Exception {
        mockMvc.perform(post("/jobs/" + sampleJob.getId() + "/apply")
                        .param("studentName", "John Doe")
                        .param("email", "john.doe@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/applications"))
                .andExpect(flash().attribute("message", containsString("Application submitted successfully")));

        assertEquals(1, applicationRepository.count());
    }

    @Test
    @DisplayName("POST /jobs/{id}/apply with invalid email should be rejected and redirect to jobs")
    void testApplyInvalidEmail() throws Exception {
        mockMvc.perform(post("/jobs/" + sampleJob.getId() + "/apply")
                        .param("studentName", "John Doe")
                        .param("email", "invalid-email-address"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/jobs"))
                .andExpect(flash().attribute("error", containsString("Please provide a valid name and email address.")));

        assertEquals(0, applicationRepository.count());
    }

    @Test
    @DisplayName("GET /applications with student session should redirect to /student/applications")
    void testListApplications() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("currentUser", studentUser);

        mockMvc.perform(get("/applications").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/applications"));
    }

    @Test
    @DisplayName("POST /applications/{id}/status should update applicant status")
    void testUpdateApplicationStatus() throws Exception {
        JobApplication app = applicationRepository.save(new JobApplication("Jane Doe", "jane@example.com", sampleJob));

        mockMvc.perform(post("/applications/" + app.getId() + "/status")
                        .param("status", "Shortlisted")
                        .param("redirect", "/recruiter/applicants"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recruiter/applicants"))
                .andExpect(flash().attribute("message", containsString("Candidate status successfully updated to 'Shortlisted'.")));

        JobApplication updated = applicationRepository.findById(app.getId()).orElseThrow();
        assertEquals("Shortlisted", updated.getStatus());
    }

    @Test
    @DisplayName("POST /applications/{id}/status with invalid status should reject")
    void testUpdateInvalidStatus() throws Exception {
        JobApplication app = applicationRepository.save(new JobApplication("Jane Doe", "jane@example.com", sampleJob));

        mockMvc.perform(post("/applications/" + app.getId() + "/status")
                        .param("status", "UnknownStatus")
                        .param("redirect", "/recruiter/applicants"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recruiter/applicants"))
                .andExpect(flash().attribute("error", containsString("Invalid status value.")));
    }
}
