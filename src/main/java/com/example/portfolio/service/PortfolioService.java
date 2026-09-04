package com.example.portfolio.service;

import com.example.portfolio.entity.*;
import com.example.portfolio.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PortfolioService {
    private final ProfileRepository profileRepository;
    private final AboutRepository aboutRepository;
    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;
    private final CertificateRepository certificateRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final ResumeRepository resumeRepository;

    public PortfolioService(ProfileRepository profileRepository, AboutRepository aboutRepository,
                            SkillRepository skillRepository, ProjectRepository projectRepository,
                            ExperienceRepository experienceRepository, EducationRepository educationRepository,
                            CertificateRepository certificateRepository, ContactMessageRepository contactMessageRepository,
                            ResumeRepository resumeRepository) {
        this.profileRepository = profileRepository;
        this.aboutRepository = aboutRepository;
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
        this.experienceRepository = experienceRepository;
        this.educationRepository = educationRepository;
        this.certificateRepository = certificateRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.resumeRepository = resumeRepository;
    }

    public Profile getProfile() {
        return profileRepository.findAll().stream()
            .max(Comparator.comparing(Profile::getId, Comparator.nullsFirst(Comparator.naturalOrder())))
            .orElseGet(Profile::new);
    }

    public About getAbout() {
        return aboutRepository.findAll().stream().findFirst().orElseGet(About::new);
    }

    public List<Skill> getSkills() {
        return skillRepository.findAll();
    }

    public List<Project> getProjects() {
        List<Project> projects = projectRepository.findAll();
        projects.sort(Comparator.comparing(Project::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
        return projects;
    }

    public List<Experience> getExperiences() {
        return experienceRepository.findAll();
    }

    public List<Education> getAllEducation() {
        return educationRepository.findAll();
    }

    public List<Education> getEducation() {
        return getAllEducation();
    }

    public List<Certificate> getCertificates() {
        return certificateRepository.findAll();
    }

    public List<ContactMessage> getMessages() {
        return contactMessageRepository.findAll();
    }

    public Resume getResume() {
        return resumeRepository.findAll().stream().findFirst().orElse(null);
    }

    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("projects", projectRepository.count());
        stats.put("messages", contactMessageRepository.count());
        stats.put("experience", experienceRepository.count());
        stats.put("resume", resumeRepository.count());
        stats.put("profile", profileRepository.count());
        stats.put("about", aboutRepository.count());
        return stats;
    }
}
