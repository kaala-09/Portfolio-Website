package com.example.portfolio.service;

import com.example.portfolio.entity.Education;
import com.example.portfolio.repository.EducationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EducationServiceImpl implements EducationService {
    private static final Logger log = LoggerFactory.getLogger(EducationServiceImpl.class);

    private final EducationRepository educationRepository;

    public EducationServiceImpl(EducationRepository educationRepository) {
        this.educationRepository = educationRepository;
    }

    @Override
    public List<Education> getAllEducation() {
        List<Education> educations = educationRepository.findAll();
        log.debug("Fetched {} education records from DB", educations.size());
        return educations.stream()
            .sorted((a, b) -> {
                try {
                    return Integer.parseInt(b.getStartYear()) - Integer.parseInt(a.getStartYear());
                } catch (Exception e) {
                    return b.getStartYear().compareTo(a.getStartYear());
                }
            })
            .toList();
    }

    @Override
    public Optional<Education> findById(Long id) {
        return educationRepository.findById(id);
    }

    @Override
    public Education saveEducation(Education education) {
        Education saved = educationRepository.save(education);
        log.debug("Saved education record with id={}", saved.getId());
        return saved;
    }

    @Override
    public void deleteEducation(Long id) {
        educationRepository.deleteById(id);
        log.debug("Deleted education record with id={}", id);
    }
}
