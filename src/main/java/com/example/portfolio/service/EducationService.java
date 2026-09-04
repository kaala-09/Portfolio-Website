package com.example.portfolio.service;

import com.example.portfolio.entity.Education;

import java.util.List;
import java.util.Optional;

public interface EducationService {
    List<Education> getAllEducation();
    Optional<Education> findById(Long id);
    Education saveEducation(Education education);
    void deleteEducation(Long id);
}
