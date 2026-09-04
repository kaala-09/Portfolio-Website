package com.example.portfolio.controller;

import com.example.portfolio.entity.*;
import com.example.portfolio.repository.*;
import com.example.portfolio.service.EducationService;
import com.example.portfolio.service.PortfolioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    private final ProfileRepository profileRepository;
    private final AboutRepository aboutRepository;
    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;
    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final ExperienceRepository experienceRepository;
    private final CertificateRepository certificateRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final ResumeRepository resumeRepository;
    private final PortfolioService portfolioService;
    private final EducationService educationService;

    public HomeController(ProfileRepository profileRepository, AboutRepository aboutRepository,
                          SkillRepository skillRepository, ProjectRepository projectRepository,
                          ExperienceRepository experienceRepository,
                          CertificateRepository certificateRepository, ContactMessageRepository contactMessageRepository,
                          ResumeRepository resumeRepository, PortfolioService portfolioService,
                          EducationService educationService) {
        this.profileRepository = profileRepository;
        this.aboutRepository = aboutRepository;
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
        this.experienceRepository = experienceRepository;
        this.certificateRepository = certificateRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.resumeRepository = resumeRepository;
        this.portfolioService = portfolioService;
        this.educationService = educationService;
    }

    // Resolve a path under runtime static directories. Prefer target/classes/static, then src/main/resources/static.
    private Path resolveStaticPath(String relative) {
        try {
            Path target = Paths.get("target/classes/static", relative.replaceFirst("^/", ""));
            if (Files.exists(target) || Files.notExists(target) == false) {
                // return target even if not exists so callers can check
                return target;
            }
        } catch (Exception ignored) {}
        try {
            Path src = Paths.get("src/main/resources/static", relative.replaceFirst("^/", ""));
            return src;
        } catch (Exception ignored) {}
        return null;
    }

    @GetMapping("/")
    public String homePage(Model model) {
        Profile profile = profileRepository.findAll().stream().findFirst().orElse(new Profile());
        // Prefer the saved profile photo path if valid; otherwise fallback to the latest uploaded profile image.
        boolean hasValidPhoto = false;
        if (profile.getPhoto() != null && !profile.getPhoto().isBlank() && !"/uploads/profile.svg".equals(profile.getPhoto())) {
            Path existingPhoto = resolveStaticPath(profile.getPhoto().replaceFirst("^/", ""));
            if (existingPhoto != null && Files.exists(existingPhoto)) {
                hasValidPhoto = true;
            }
        }
        if (!hasValidPhoto) {
            try {
                Path uploadsDir = resolveStaticPath("uploads/profiles");
                if (uploadsDir != null && Files.exists(uploadsDir)) {
                    Optional<Path> latest = Files.list(uploadsDir)
                        .filter(Files::isRegularFile)
                        .max(Comparator.comparingLong(p -> p.toFile().lastModified()));
                    if (latest.isPresent()) {
                        profile.setPhoto("/uploads/profiles/" + latest.get().getFileName().toString());
                    }
                }
            } catch (IOException e) {
                // ignore and continue with default
            }
        }
        About about = aboutRepository.findAll().stream().findFirst().orElse(new About());
        List<Skill> skills = skillRepository.findAll();
        List<Project> projects = projectRepository.findAll();
        // Safely sort projects by date descending; handle null dates to avoid NPE during compare
        projects.sort((p1, p2) -> {
            java.time.LocalDate d1 = p1.getDate();
            java.time.LocalDate d2 = p2.getDate();
            if (d1 == null && d2 == null) return 0;
            if (d1 == null) return 1; // nulls last
            if (d2 == null) return -1;
            return d2.compareTo(d1); // descending
        });
        List<Experience> experiences = experienceRepository.findAll();
        List<Education> educations = educationService.getAllEducation();
        List<Certificate> certificates = certificateRepository.findAll();
        List<Resume> resumes = resumeRepository.findAll();

        log.debug("Loaded {} education records for the public portfolio page", educations.size());

        model.addAttribute("profile", profile);
        model.addAttribute("about", about);
        model.addAttribute("skills", skills);
        model.addAttribute("projects", projects);
        model.addAttribute("experiences", experiences);
        model.addAttribute("educations", educations);
        model.addAttribute("certificates", certificates);
        model.addAttribute("resume", resumes.isEmpty() ? null : resumes.get(0));
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/contact")
    public String contactPage(Model model) {
        model.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@Valid @ModelAttribute("contactMessage") ContactMessage contactMessage,
                                BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "contact";
        }
        contactMessageRepository.save(contactMessage);
        redirectAttributes.addFlashAttribute("successMessage", "Your message has been sent successfully.");
        return "redirect:/";
    }

    @GetMapping("/resume/download")
    public ResponseEntity<Resource> downloadResume(@RequestParam(required = false) Long id) {
        if (id == null) {
            return ResponseEntity.notFound().build();
        }
        Optional<Resume> resumeOptional = resumeRepository.findById(id);
        if (resumeOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String filePath = resumeOptional.get().getFilePath();
        if (filePath == null || filePath.isBlank()) {
            return ResponseEntity.notFound().build();
        }

        String relativePath = filePath.replaceFirst("^/uploads/", "");
        Path path = resolveStaticPath("uploads/" + relativePath);
        if (path == null) {
            return ResponseEntity.notFound().build();
        }
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(path.toFile());
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resumeOptional.get().getFileName() + "\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(resource);
    }
}
