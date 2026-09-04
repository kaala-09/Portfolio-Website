package com.example.portfolio.config;

import com.example.portfolio.entity.*;
import com.example.portfolio.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final ProfileRepository profileRepository;
    private final AboutRepository aboutRepository;
    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;
    private final CertificateRepository certificateRepository;
    private final ResumeRepository resumeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AdminRepository adminRepository,
                           ProfileRepository profileRepository,
                           AboutRepository aboutRepository,
                           SkillRepository skillRepository,
                           ProjectRepository projectRepository,
                           ExperienceRepository experienceRepository,
                           EducationRepository educationRepository,
                           CertificateRepository certificateRepository,
                           ResumeRepository resumeRepository,
                           PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.profileRepository = profileRepository;
        this.aboutRepository = aboutRepository;
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
        this.experienceRepository = experienceRepository;
        this.educationRepository = educationRepository;
        this.certificateRepository = certificateRepository;
        this.resumeRepository = resumeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminRepository.findByUsername("admin").isEmpty()) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            adminRepository.save(admin);
        }

        if (profileRepository.count() == 0) {
            Profile profile = new Profile();
            profile.setName("Bharathkumar Kaala");
            profile.setTitle("Aspiring Software Developer");
            profile.setEmail("bharathkumarkaala@gmail.com");
            profile.setPhone("8978444785");
            profile.setLinkedIn("https://www.linkedin.com/in/bharathkumar-kaala");
            profile.setGitHub("https://github.com/bharathkumar");
            profile.setAddress("Kadapa, Andhra Pradesh");
            profile.setSummary("I am an aspiring Java Full-Stack Developer and Computer Science Engineering student with a strong interest in software development and web technologies.");
            profile.setPhoto("/uploads/profile.svg");
            profileRepository.save(profile);
        }

        if (aboutRepository.count() == 0) {
            About about = new About();
            about.setSummary("I enjoy solving real-world problems and building responsive applications.");
            about.setSkillsDescription("Java, Spring Boot, SQL, HTML, CSS, JavaScript, Bootstrap, Python");
            about.setLinkedIn("https://www.linkedin.com/in/bharathkumar-kaala");
            about.setGitHub("https://github.com/bharathkumar");
            about.setEmail("bharathkumarkaala@gmail.com");
            about.setPhone("8978444785");
            aboutRepository.save(about);
        }

        if (skillRepository.count() == 0) {
            skillRepository.saveAll(List.of(
                new Skill("Java", "Programming"),
                new Skill("Python", "Programming"),
                new Skill("C", "Programming"),
                new Skill("SQL", "Programming"),
                new Skill("JavaScript", "Programming"),
                new Skill("HTML", "Frontend"),
                new Skill("CSS", "Frontend"),
                new Skill("Bootstrap", "Frontend"),
                new Skill("Responsive Design", "Frontend"),
                new Skill("Spring Boot", "Backend"),
                new Skill("Spring MVC", "Backend"),
                new Skill("Hibernate", "Backend"),
                new Skill("JPA", "Backend"),
                new Skill("MySQL", "Database"),
                new Skill("Git", "Tools"),
                new Skill("GitHub", "Tools"),
                new Skill("VS Code", "Tools"),
                new Skill("IntelliJ IDEA", "Tools"),
                new Skill("Eclipse", "Tools"),
                new Skill("Microsoft Excel", "Tools"),
                new Skill("Problem Solving", "Soft Skills"),
                new Skill("Communication", "Soft Skills"),
                new Skill("Leadership", "Soft Skills"),
                new Skill("Teamwork", "Soft Skills")
            ));
        }

        if (projectRepository.count() == 0) {
            projectRepository.saveAll(List.of(
                new Project("Dynamic CRUD", "A responsive CRUD application built with Spring Boot and Thymeleaf.", "Java, Spring Boot, Thymeleaf, Bootstrap", "https://github.com/bharathkumar/dynamic-crud", "https://example.com", "/uploads/project-1.svg", LocalDate.of(2025, 6, 15)),
                new Project("AI Assistant Portal", "An intelligent dashboard showcasing AI-driven content generation and analytics.", "Java, Spring Boot, Bootstrap, JavaScript", "https://github.com/bharathkumar/ai-portal", "https://example.com", "/uploads/project-2.svg", LocalDate.of(2025, 8, 20))
            ));
        }

        if (experienceRepository.count() == 0) {
            experienceRepository.saveAll(List.of(
                new Experience("TechNova Labs", "Java Developer Intern", "2025 - Present", "Built REST APIs and dashboards for internal tools.", "Remote"),
                new Experience("CodeCraft Studio", "Full Stack Intern", "2024 - 2025", "Contributed to multiple client-side web applications and UI enhancements.", "Hyderabad")
            ));
        }

        if (educationRepository.count() == 0) {
            educationRepository.saveAll(List.of(
                new Education("Rajeev Gandhi Memorial College of Engineering and Technology", "Bachelor of Technology", "Computer Science and Engineering", "2023", "2027", "8.0", "Completed with strong academic performance"),
                new Education("Narayana Junior College", "Intermediate", "MPC", "2021", "2023", null, "Completed with distinction"),
                new Education("Vaagdevi High School", "SSC", "General", "2020", "2021", null, "Completed with academic excellence")
            ));
        }

        if (certificateRepository.count() == 0) {
            certificateRepository.save(new Certificate("Oracle Cloud Infrastructure 2025 Certified Generative AI Professional", "Oracle", LocalDate.of(2025, 2, 10), "https://education.oracle.com" , "/uploads/certificate.svg"));
        }

        if (resumeRepository.count() == 0) {
            Resume resume = new Resume();
            resume.setFileName("sample_resume.pdf");
            resume.setFilePath("/uploads/resumes/sample_resume.pdf");
            resumeRepository.save(resume);
        }
    }
}
