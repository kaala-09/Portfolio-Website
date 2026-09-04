package com.example.portfolio.controller;

import com.example.portfolio.entity.*;
import com.example.portfolio.repository.*;
import com.example.portfolio.service.EducationService;
import com.example.portfolio.service.FileStorageService;
import com.example.portfolio.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Optional;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PortfolioService portfolioService;
    private final ProfileRepository profileRepository;
    private final AboutRepository aboutRepository;
    private final ProjectRepository projectRepository;
    private final ExperienceRepository experienceRepository;
    private final ResumeRepository resumeRepository;
    private final SkillRepository skillRepository;
    private final EducationRepository educationRepository;
    private final EducationService educationService;
    private final CertificateRepository certificateRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;
    private final AdminRepository adminRepository;

    public AdminController(PortfolioService portfolioService, ProfileRepository profileRepository, AboutRepository aboutRepository,
                           ProjectRepository projectRepository, ExperienceRepository experienceRepository,
                           ResumeRepository resumeRepository, SkillRepository skillRepository,
                           EducationRepository educationRepository, EducationService educationService, CertificateRepository certificateRepository,
                           ContactMessageRepository contactMessageRepository, FileStorageService fileStorageService,
                           PasswordEncoder passwordEncoder, AdminRepository adminRepository) {
        this.portfolioService = portfolioService;
        this.profileRepository = profileRepository;
        this.aboutRepository = aboutRepository;
        this.projectRepository = projectRepository;
        this.experienceRepository = experienceRepository;
        this.resumeRepository = resumeRepository;
        this.skillRepository = skillRepository;
        this.educationRepository = educationRepository;
        this.educationService = educationService;
        this.certificateRepository = certificateRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.fileStorageService = fileStorageService;
        this.passwordEncoder = passwordEncoder;
        this.adminRepository = adminRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", portfolioService.getDashboardStats());
        model.addAttribute("messages", portfolioService.getMessages());
        return "admin/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(Model model) {
        Profile profile = portfolioService.getProfile();
        Profile p = profile == null ? new Profile() : profile;
        // If the stored photo path points to a missing file, try to use the latest uploaded profile image.
        try {
            String photoRel = p.getPhoto() == null ? "" : p.getPhoto().replaceFirst("^/", "");
            Path targetCheck = Paths.get("target/classes/static", photoRel);
            Path srcCheck = Paths.get("src/main/resources/static", photoRel);
            boolean existsInTarget = photoRel.isBlank() ? false : Files.exists(targetCheck);
            boolean existsInSrc = photoRel.isBlank() ? false : Files.exists(srcCheck);
            if (p.getPhoto() == null || p.getPhoto().isBlank() || (!existsInTarget && !existsInSrc)) {
                // Prefer latest uploaded file from runtime target folder, then src folder.
                Path uploadsTarget = Paths.get("target/classes/static/uploads/profiles");
                Path uploadsSrc = Paths.get("src/main/resources/static/uploads/profiles");
                Optional<Path> latest = Optional.empty();
                if (Files.exists(uploadsTarget)) {
                    latest = Files.list(uploadsTarget)
                        .filter(Files::isRegularFile)
                        .max(Comparator.comparingLong(path -> path.toFile().lastModified()));
                }
                if (latest.isEmpty() && Files.exists(uploadsSrc)) {
                    latest = Files.list(uploadsSrc)
                        .filter(Files::isRegularFile)
                        .max(Comparator.comparingLong(path -> path.toFile().lastModified()));
                }
                if (latest.isPresent()) {
                    p.setPhoto("/uploads/profiles/" + latest.get().getFileName().toString());
                }
            }
        } catch (Exception ignored) {
        }
        model.addAttribute("profile", p);
        return "admin/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@ModelAttribute Profile profile, @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                              RedirectAttributes redirectAttributes) throws IOException {
        Profile savedProfile = profileRepository.findAll().stream().findFirst().orElse(new Profile());
        if (savedProfile.getId() != null) {
            profile.setId(savedProfile.getId());
        }
        if (photoFile != null && !photoFile.isEmpty()) {
            String photoPath = fileStorageService.storeFile(photoFile, "profiles");
            profile.setPhoto(photoPath);
        } else if (savedProfile.getPhoto() != null && (profile.getPhoto() == null || profile.getPhoto().isBlank())) {
            profile.setPhoto(savedProfile.getPhoto());
        }
        profileRepository.save(profile);
        redirectAttributes.addFlashAttribute("successMessage", "Profile saved successfully.");
        return "redirect:/admin/profile";
    }

    @GetMapping("/about")
    public String aboutPage(Model model) {
        About about = portfolioService.getAbout();
        model.addAttribute("about", about == null ? new About() : about);
        return "admin/about";
    }

    @PostMapping("/about")
    public String saveAbout(@ModelAttribute About about, RedirectAttributes redirectAttributes) {
        aboutRepository.save(about);
        redirectAttributes.addFlashAttribute("successMessage", "About information saved successfully.");
        return "redirect:/admin/about";
    }

    @GetMapping("/projects")
    public String projectsPage(Model model) {
        model.addAttribute("projects", portfolioService.getProjects());
        model.addAttribute("project", new Project());
        return "admin/projects";
    }

    @PostMapping("/projects")
    public String saveProject(@ModelAttribute Project project, @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                              RedirectAttributes redirectAttributes) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            project.setImage(fileStorageService.storeFile(imageFile, "projects"));
        }
        projectRepository.save(project);
        redirectAttributes.addFlashAttribute("successMessage", "Project saved successfully.");
        return "redirect:/admin/projects";
    }

    @GetMapping("/projects/delete/{id}")
    public String deleteProject(@PathVariable Long id, RedirectAttributes redirectAttributes) throws IOException {
        Optional<Project> project = projectRepository.findById(id);
        if (project.isPresent()) {
            if (project.get().getImage() != null) fileStorageService.deleteFile(project.get().getImage());
            projectRepository.deleteById(id);
        }
        redirectAttributes.addFlashAttribute("successMessage", "Project deleted successfully.");
        return "redirect:/admin/projects";
    }

    @GetMapping("/experience")
    public String experiencePage(Model model) {
        model.addAttribute("experiences", portfolioService.getExperiences());
        model.addAttribute("experience", new Experience());
        return "admin/experience";
    }

    @PostMapping("/experience")
    public String saveExperience(@ModelAttribute Experience experience, RedirectAttributes redirectAttributes) {
        experienceRepository.save(experience);
        redirectAttributes.addFlashAttribute("successMessage", "Experience saved successfully.");
        return "redirect:/admin/experience";
    }

    @GetMapping("/experience/delete/{id}")
    public String deleteExperience(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        experienceRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Experience deleted successfully.");
        return "redirect:/admin/experience";
    }

    @GetMapping("/resume")
    public String resumePage(Model model) {
        model.addAttribute("resume", portfolioService.getResume());
        return "admin/resume";
    }

    @PostMapping("/resume")
    public String uploadResume(@RequestParam("resumeFile") MultipartFile resumeFile, RedirectAttributes redirectAttributes) throws IOException {
        if (resumeRepository.count() > 0) {
            Resume existing = resumeRepository.findAll().get(0);
            if (existing.getFilePath() != null) fileStorageService.deleteFile(existing.getFilePath());
            resumeRepository.deleteById(existing.getId());
        }
        Resume resume = new Resume();
        resume.setFileName(resumeFile.getOriginalFilename());
        resume.setFilePath(fileStorageService.storeFile(resumeFile, "resumes"));
        resumeRepository.save(resume);
        redirectAttributes.addFlashAttribute("successMessage", "Resume uploaded successfully.");
        return "redirect:/admin/resume";
    }

    @GetMapping("/resume/delete")
    public String deleteResume(RedirectAttributes redirectAttributes) throws IOException {
        if (resumeRepository.count() > 0) {
            Resume existing = resumeRepository.findAll().get(0);
            if (existing.getFilePath() != null) fileStorageService.deleteFile(existing.getFilePath());
            resumeRepository.deleteById(existing.getId());
        }
        redirectAttributes.addFlashAttribute("successMessage", "Resume deleted successfully.");
        return "redirect:/admin/resume";
    }

    @GetMapping("/skills")
    public String skillsPage(Model model) {
        model.addAttribute("skills", skillRepository.findAll());
        model.addAttribute("skill", new Skill());
        return "admin/skills";
    }

    @PostMapping("/skills")
    public String saveSkill(@ModelAttribute Skill skill, RedirectAttributes redirectAttributes) {
        skillRepository.save(skill);
        redirectAttributes.addFlashAttribute("successMessage", "Skill saved successfully.");
        return "redirect:/admin/skills";
    }

    @GetMapping("/skills/delete/{id}")
    public String deleteSkill(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        skillRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Skill deleted successfully.");
        return "redirect:/admin/skills";
    }

    @GetMapping("/education")
    public String educationPage(Model model) {
        model.addAttribute("educationList", educationService.getAllEducation());
        model.addAttribute("educationForm", new Education());
        return "admin/education";
    }

    @GetMapping("/education/edit/{id}")
    public String editEducation(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Education education = educationService.findById(id).orElse(null);
        if (education == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Education record not found.");
            return "redirect:/admin/education";
        }
        model.addAttribute("educationList", educationService.getAllEducation());
        model.addAttribute("educationForm", education);
        return "admin/education";
    }

    @PostMapping("/education")
    public String saveEducation(@ModelAttribute("educationForm") Education education, RedirectAttributes redirectAttributes) {
        educationService.saveEducation(education);
        redirectAttributes.addFlashAttribute("successMessage", "Education saved successfully.");
        return "redirect:/admin/education";
    }

    @GetMapping("/education/delete/{id}")
    public String deleteEducation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        educationService.deleteEducation(id);
        redirectAttributes.addFlashAttribute("successMessage", "Education deleted successfully.");
        return "redirect:/admin/education";
    }

    @GetMapping("/certificates")
    public String certificatePage(Model model) {
        model.addAttribute("certificates", certificateRepository.findAll());
        model.addAttribute("certificate", new Certificate());
        return "admin/certificates";
    }

    @PostMapping("/certificates")
    public String saveCertificate(@ModelAttribute Certificate certificate,
                                  @RequestParam(value = "imageFile", required = false) org.springframework.web.multipart.MultipartFile imageFile,
                                  RedirectAttributes redirectAttributes) throws IOException {
        // If an image file was uploaded, store it and set the certificate image path.
        if (imageFile != null && !imageFile.isEmpty()) {
            String stored = fileStorageService.storeFile(imageFile, "certificates");
            certificate.setImage(stored);
        }
        certificateRepository.save(certificate);
        redirectAttributes.addFlashAttribute("successMessage", "Certificate saved successfully.");
        return "redirect:/admin/certificates";
    }

    @GetMapping("/certificates/delete/{id}")
    public String deleteCertificate(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        certificateRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Certificate deleted successfully.");
        return "redirect:/admin/certificates";
    }

    @GetMapping("/messages")
    public String messagesPage(Model model) {
        model.addAttribute("messages", contactMessageRepository.findAll());
        return "admin/messages";
    }

    @GetMapping("/change-password")
    public String changePasswordPage() {
        return "admin/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        if (newPassword == null || newPassword.isBlank() || !newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "New password and confirmation do not match.");
            return "redirect:/admin/change-password";
        }

        Admin admin = (Admin) adminRepository.findByUsername(authentication.getName()).orElse(null);
        if (admin == null || !passwordEncoder.matches(currentPassword, admin.getPassword())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Current password is incorrect.");
            return "redirect:/admin/change-password";
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
        redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
        return "redirect:/admin";
    }
}
