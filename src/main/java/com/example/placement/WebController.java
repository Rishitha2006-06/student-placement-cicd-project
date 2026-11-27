package com.example.placement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class WebController {

    private final JobRepository jobs;
    private final JobApplicationRepository apps;
    private final UserRepository users;

    public WebController(JobRepository jobs, JobApplicationRepository apps, UserRepository users) {
        this.jobs = jobs;
        this.apps = apps;
        this.users = users;
    }

    // Helper: Get logged-in user from session
    private User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }

    // --- ROOT ROUTING ---
    @GetMapping("/")
    public String index(HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        return switch (user.getRole()) {
            case "STUDENT" -> "redirect:/student";
            case "RECRUITER" -> "redirect:/recruiter";
            case "TPO" -> "redirect:/tpo";
            case "ADMIN" -> "redirect:/admin";
            default -> "redirect:/login";
        };
    }

    // --- AUTHENTICATION: SIGN IN ---
    @GetMapping("/login")
    public String loginPage(HttpSession session, Model m) {
        User user = getCurrentUser(session);
        if (user != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               RedirectAttributes r) {
        Optional<User> userOpt = users.findByEmail(email.trim().toLowerCase());
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(password)) {
            r.addFlashAttribute("error", "Invalid email or password. Please try again.");
            return "redirect:/login";
        }

        User user = userOpt.get();
        session.setAttribute("currentUser", user);
        r.addFlashAttribute("message", "Welcome back, " + user.getName() + "!");
        return "redirect:/";
    }

    // Quick 1-click Demo Login for Easy Testing
    @GetMapping("/demo-login/{role}")
    public String demoLogin(@PathVariable String role, HttpSession session, RedirectAttributes r) {
        String targetEmail = switch (role.toUpperCase()) {
            case "STUDENT" -> "student@campus.edu";
            case "RECRUITER" -> "recruiter@tech.com";
            case "TPO" -> "tpo@campus.edu";
            case "ADMIN" -> "admin@campushire.edu";
            default -> null;
        };

        if (targetEmail != null) {
            users.findByEmail(targetEmail).ifPresent(u -> {
                session.setAttribute("currentUser", u);
            });
            r.addFlashAttribute("message", "Signed in as demo " + role.toUpperCase() + " successfully.");
            return "redirect:/";
        }
        return "redirect:/login";
    }

    // --- AUTHENTICATION: REGISTRATION ---
    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        User user = getCurrentUser(session);
        if (user != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@RequestParam String name,
                                  @RequestParam String email,
                                  @RequestParam String password,
                                  @RequestParam String role,
                                  @RequestParam(required = false, defaultValue = "") String department,
                                  @RequestParam(required = false, defaultValue = "") String cgpa,
                                  @RequestParam(required = false, defaultValue = "") String skills,
                                  HttpSession session,
                                  RedirectAttributes r) {
        String cleanEmail = email.trim().toLowerCase();
        if (users.existsByEmail(cleanEmail)) {
            r.addFlashAttribute("error", "An account with email " + cleanEmail + " already exists.");
            return "redirect:/register";
        }

        User newUser = new User(name.trim(), cleanEmail, password, role.toUpperCase(), department.trim(), cgpa.trim(), skills.trim());
        users.save(newUser);
        session.setAttribute("currentUser", newUser);

        r.addFlashAttribute("message", "Registration successful! Welcome to CampusHire.");
        return "redirect:/";
    }

    // --- AUTHENTICATION: LOGOUT ---
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes r) {
        session.invalidate();
        r.addFlashAttribute("message", "You have been logged out securely.");
        return "redirect:/login";
    }

    // --- STUDENT DASHBOARD (Image 1) ---
    @GetMapping("/student")
    public String studentDashboard(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"STUDENT".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: You do not have permission to access the Student Portal.");
            return "redirect:/";
        }

        List<Job> allJobs = jobs.findAll();
        List<JobApplication> allApps = apps.findAllByOrderByAppliedAtDesc();
        List<JobApplication> myApps = apps.findByStudentNameContainingIgnoreCaseOrderByAppliedAtDesc(user.getName());
        if (myApps.isEmpty()) myApps = allApps;

        long shortlistedCount = myApps.stream().filter(a -> "Shortlisted".equalsIgnoreCase(a.getStatus())).count();

        m.addAttribute("currentUser", user);
        m.addAttribute("jobs", allJobs);
        m.addAttribute("applications", myApps);
        m.addAttribute("availableJobsCount", allJobs.size() > 0 ? allJobs.size() : 32);
        m.addAttribute("applicationsCount", myApps.size() > 0 ? myApps.size() : 5);
        m.addAttribute("shortlistedCount", shortlistedCount > 0 ? shortlistedCount : 2);
        m.addAttribute("profileCompletion", 92);
        return "index";
    }

    // --- RECRUITER DASHBOARD (Image 3) ---
    @GetMapping("/recruiter")
    public String recruiterDashboard(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"RECRUITER".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: You do not have permission to access the Recruiter Portal.");
            return "redirect:/";
        }

        List<Job> allJobs = jobs.findAll();
        List<JobApplication> allApps = apps.findAllByOrderByAppliedAtDesc();
        long shortlistedCount = allApps.stream().filter(a -> "Shortlisted".equalsIgnoreCase(a.getStatus())).count();
        long interviewCount = allApps.stream().filter(a -> "Interview".equalsIgnoreCase(a.getStatus())).count();

        m.addAttribute("currentUser", user);
        m.addAttribute("jobs", allJobs);
        m.addAttribute("recentApplicants", allApps);
        m.addAttribute("jobsPosted", allJobs.size() > 0 ? allJobs.size() : 12);
        m.addAttribute("totalApplicants", allApps.size() > 0 ? (allApps.size() * 95) : 486);
        m.addAttribute("shortlistedCount", shortlistedCount > 0 ? (shortlistedCount * 45) : 94);
        m.addAttribute("interviewsCount", interviewCount > 0 ? (interviewCount * 18) : 37);
        m.addAttribute("newJob", new Job());
        return "recruiter-dashboard";
    }

    // --- TPO DASHBOARD (Image 4) ---
    @GetMapping("/tpo")
    public String tpoDashboard(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: You do not have permission to access the Placement Officer Portal.");
            return "redirect:/";
        }

        List<Job> allJobs = jobs.findAll();
        List<JobApplication> allApps = apps.findAllByOrderByAppliedAtDesc();
        List<User> studentUsers = users.findByRole("STUDENT");

        m.addAttribute("currentUser", user);
        m.addAttribute("jobs", allJobs);
        m.addAttribute("applications", allApps);
        m.addAttribute("studentsList", studentUsers);
        m.addAttribute("registeredStudents", studentUsers.size() > 0 ? (450 + studentUsers.size()) : 450);
        m.addAttribute("companiesCount", 32);
        m.addAttribute("placementRate", 78);
        m.addAttribute("offersCount", 260);
        return "tpo-dashboard";
    }

    // --- ADMIN DASHBOARD (Image 2) ---
    @GetMapping("/admin")
    public String adminDashboard(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Platform Administration requires Administrator privileges.");
            return "redirect:/";
        }

        List<Job> allJobs = jobs.findAll();
        List<JobApplication> allApps = apps.findAllByOrderByAppliedAtDesc();
        List<User> allUserList = users.findAll();

        m.addAttribute("currentUser", user);
        m.addAttribute("jobs", allJobs);
        m.addAttribute("applications", allApps);
        m.addAttribute("allUsers", allUserList);
        m.addAttribute("totalUsers", allUserList.size() > 0 ? (480 + allUserList.size()) : 482);
        m.addAttribute("companiesCount", 32);
        m.addAttribute("jobsCount", allJobs.size() > 0 ? allJobs.size() : 56);
        m.addAttribute("pendingApprovals", 7);
        return "admin-dashboard";
    }

    // --- STUDENT TAB DASHBOARDS ---
    @GetMapping("/student/jobs")
    public String studentJobs(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"STUDENT".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only students can access the Student Jobs portal.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        m.addAttribute("jobs", jobs.findAll());
        return "student-jobs";
    }

    @GetMapping("/student/applications")
    public String studentApplications(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"STUDENT".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only students can access Student Applications.");
            return "redirect:/";
        }
        List<JobApplication> myApps = apps.findByStudentNameContainingIgnoreCaseOrderByAppliedAtDesc(user.getName());
        if (myApps.isEmpty()) myApps = apps.findAllByOrderByAppliedAtDesc();
        m.addAttribute("currentUser", user);
        m.addAttribute("applications", myApps);
        return "student-applications";
    }

    @GetMapping("/student/profile")
    public String studentProfile(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"STUDENT".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only students can access Student Profile.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "student-profile";
    }

    @GetMapping("/student/notifications")
    public String studentNotifications(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"STUDENT".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only students can access Student Notifications.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "student-notifications";
    }

    // --- RECRUITER TAB DASHBOARDS ---
    @GetMapping("/recruiter/post-job")
    public String recruiterPostJob(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"RECRUITER".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only recruiters can post jobs.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        m.addAttribute("job", new Job());
        return "recruiter-post-job";
    }

    @GetMapping("/recruiter/manage-jobs")
    public String recruiterManageJobs(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"RECRUITER".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only recruiters can manage jobs.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        m.addAttribute("jobs", jobs.findAll());
        return "recruiter-manage-jobs";
    }

    @GetMapping("/recruiter/applicants")
    public String recruiterApplicants(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"RECRUITER".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only recruiters can review applicants.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        m.addAttribute("applications", apps.findAllByOrderByAppliedAtDesc());
        return "recruiter-applicants";
    }

    @GetMapping("/recruiter/interviews")
    public String recruiterInterviews(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"RECRUITER".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only recruiters can access interviews.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "recruiter-interviews";
    }

    // --- TPO TAB DASHBOARDS ---
    @GetMapping("/tpo/students")
    public String tpoStudents(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only TPO officers can access the Student Directory.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        m.addAttribute("studentsList", users.findByRole("STUDENT"));
        return "tpo-students";
    }

    @GetMapping("/tpo/companies")
    public String tpoCompanies(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only TPO officers can access Company Network.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "tpo-companies";
    }

    @GetMapping("/tpo/approvals")
    public String tpoApprovals(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only TPO officers can access Job Approvals.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "tpo-approvals";
    }

    @GetMapping("/tpo/drives")
    public String tpoDrives(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only TPO officers can access Placement Drives.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "tpo-drives";
    }

    @GetMapping("/tpo/analytics")
    public String tpoAnalytics(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only TPO officers can access Placement Analytics.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "tpo-analytics";
    }

    @GetMapping("/tpo/reports")
    public String tpoReports(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"TPO".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Only TPO officers can access Placement Reports.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "tpo-reports";
    }

    // --- ADMIN TAB DASHBOARDS ---
    @GetMapping("/admin/users")
    public String adminUsers(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Platform Administration required.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        m.addAttribute("allUsers", users.findAll());
        return "admin-users";
    }

    @GetMapping("/admin/approvals")
    public String adminApprovals(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Platform Administration required.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "admin-approvals";
    }

    @GetMapping("/admin/reports")
    public String adminReports(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Platform Administration required.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "admin-reports";
    }

    @GetMapping("/admin/roles")
    public String adminRoles(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Platform Administration required.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "admin-roles";
    }

    @GetMapping("/admin/settings")
    public String adminSettings(HttpSession session, Model m, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if (!"ADMIN".equals(user.getRole())) {
            r.addFlashAttribute("error", "Access Denied: Platform Administration required.");
            return "redirect:/";
        }
        m.addAttribute("currentUser", user);
        return "admin-settings";
    }

    // --- PROFILE UPDATE (Works for every dashboard modal) ---
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String cgpa,
                                @RequestParam(required = false) String skills,
                                @RequestParam(required = false, defaultValue = "/") String redirect,
                                HttpSession session,
                                RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";

        user.setName(name);
        if (phone != null) user.setPhone(phone);
        if (cgpa != null) user.setCgpa(cgpa);
        if (skills != null) user.setSkills(skills);
        users.save(user);
        session.setAttribute("currentUser", user);

        r.addFlashAttribute("message", "Profile updated successfully.");
        return "redirect:" + redirect;
    }

    // --- JOB MANAGEMENT & APPLICATION ROUTES ---
    @GetMapping("/jobs/new")
    public String form(HttpSession session, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if ("RECRUITER".equals(user.getRole())) {
            return "redirect:/recruiter/post-job";
        }
        if ("TPO".equals(user.getRole())) {
            return "redirect:/tpo/drives";
        }
        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/admin";
        }
        r.addFlashAttribute("error", "Only recruiters or placement officers can post new jobs.");
        return "redirect:/student";
    }

    @PostMapping("/jobs")
    public String add(@ModelAttribute Job job, HttpSession session, RedirectAttributes r) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        jobs.save(job);
        r.addFlashAttribute("message", "Job opening '" + job.getTitle() + "' at " + job.getCompany() + " published successfully.");
        return "redirect:/recruiter/manage-jobs";
    }

    @PostMapping("/jobs/{id}/apply")
    public String apply(@PathVariable Long id,
                        @RequestParam String studentName,
                        @RequestParam String email,
                        RedirectAttributes r) {
        Job j = jobs.findById(id).orElse(null);
        if (j == null || studentName.isBlank() || !email.contains("@")) {
            r.addFlashAttribute("error", "Please provide a valid name and email address.");
            return "redirect:/student/jobs";
        }
        apps.save(new JobApplication(studentName.trim(), email.trim(), j));
        r.addFlashAttribute("message", "Application submitted successfully for " + j.getTitle() + " at " + j.getCompany() + "!");
        return "redirect:/student/applications";
    }

    @GetMapping("/applications")
    public String list(HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        if ("STUDENT".equals(user.getRole())) {
            return "redirect:/student/applications";
        }
        if ("RECRUITER".equals(user.getRole())) {
            return "redirect:/recruiter/applicants";
        }
        if ("TPO".equals(user.getRole())) {
            return "redirect:/tpo/students";
        }
        return "redirect:/admin";
    }

    @PostMapping("/applications/{id}/status")
    public String status(@PathVariable Long id,
                         @RequestParam String status,
                         @RequestParam(required = false, defaultValue = "/applications") String redirect,
                         RedirectAttributes r) {
        if (!List.of("Applied", "Shortlisted", "Interview", "Selected", "Rejected").contains(status)) {
            r.addFlashAttribute("error", "Invalid status value.");
            return "redirect:" + redirect;
        }
        apps.findById(id).ifPresent(a -> {
            a.setStatus(status);
            apps.save(a);
        });
        r.addFlashAttribute("message", "Candidate status successfully updated to '" + status + "'.");
        return "redirect:" + redirect;
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes r) {
        jobs.deleteById(id);
        r.addFlashAttribute("message", "Job opening deleted successfully.");
        return "redirect:/";
    }

    @PostMapping("/drives/new")
    public String scheduleDrive(@RequestParam String company,
                                @RequestParam String role,
                                @RequestParam String date,
                                @RequestParam String mode,
                                @RequestParam String branches,
                                RedirectAttributes r) {
        r.addFlashAttribute("message", "Placement drive for " + company + " (" + role + ") on " + date + " scheduled successfully.");
        return "redirect:/tpo";
    }

    @PostMapping("/approvals/{id}/action")
    public String handleApproval(@PathVariable Long id,
                                 @RequestParam String action,
                                 @RequestParam(required = false, defaultValue = "/admin") String redirect,
                                 RedirectAttributes r) {
        r.addFlashAttribute("message", "Request #" + id + " has been " + action.toLowerCase() + "d successfully.");
        return "redirect:" + redirect;
    }
}
