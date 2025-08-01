package com.example.JobApplication.service;

import com.example.JobApplication.model.JobApplication;
import com.example.JobApplication.repository.JobApplicationRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

@Service
public class JobApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(JobApplicationService.class);

    @Autowired
    private JobApplicationRepository repository;

    public void saveApplication(JobApplication application) {
        logger.info("Validating application for: {}", application.getFullname());
        logger.info("Saving job application to database...");
        
        // Set application date to current date if not set
        if (application.getApplicationDate() == null) {
            application.setApplicationDate(LocalDate.now());
            logger.info("Set application date to: {}", application.getApplicationDate());
        }
        
        // Set last edited date to current date for new applications
        application.setLastEditedDate(LocalDate.now());
        logger.info("Set last edited date to: {}", application.getLastEditedDate());
        
        // Save verifiedBy and verifiedDate as is (preserve if present)
        repository.save(application);

        logger.info("Application data: {}", application);
        logger.info("Application saved successfully.");
              
    }
    
    public List<JobApplication> getAllApplications() {
        logger.info("Retrieving all job applications from database...");
        List<JobApplication> applications = repository.findAll();
        logger.info("Retrieved {} applications", applications.size());
        return applications;
    }
    
    public Optional<JobApplication> getApplicationById(Long id) {
        logger.info("Retrieving application with ID: {}", id);
        return repository.findById(id);
    }
    
    public void deleteApplication(Long id) {
        logger.info("Deleting application with ID: {}", id);
        repository.deleteById(id);
        logger.info("Application with ID {} deleted successfully", id);
    }
    
    public JobApplication updateApplication(Long id, JobApplication updatedApplication) {
        logger.info("Updating application with ID: {}", id);
        logger.info("Received applicationDate: {}", updatedApplication.getApplicationDate());
        logger.info("Received lastEditedDate: {}", updatedApplication.getLastEditedDate());
        Optional<JobApplication> existingApplication = repository.findById(id);
        
        if (existingApplication.isPresent()) {
            JobApplication application = existingApplication.get();
            logger.info("Original applicationDate: {}", application.getApplicationDate());
            logger.info("Original lastEditedDate: {}", application.getLastEditedDate());
            application.setFullname(updatedApplication.getFullname());
            application.setDob(updatedApplication.getDob());
            application.setPhone(updatedApplication.getPhone());
            application.setEmail(updatedApplication.getEmail());
            application.setPortfolio(updatedApplication.getPortfolio());
            application.setLocation(updatedApplication.getLocation());
            application.setEducation(updatedApplication.getEducation());
            application.setExperience(updatedApplication.getExperience());
            application.setYears(updatedApplication.getYears());
            application.setSkills(updatedApplication.getSkills());
            application.setOtherSkills(updatedApplication.getOtherSkills());
            application.setProjects(updatedApplication.getProjects());
            application.setReference(updatedApplication.getReference());
            application.setReason(updatedApplication.getReason());
            application.setDeclaration(updatedApplication.isDeclaration());
            // Preserve the original application date if the updated one is null
            if (updatedApplication.getApplicationDate() != null) {
                application.setApplicationDate(updatedApplication.getApplicationDate());
                logger.info("Updated applicationDate to: {}", application.getApplicationDate());
            } else {
                logger.info("Keeping original applicationDate: {}", application.getApplicationDate());
            }
            
            // Set last edited date to current date
            application.setLastEditedDate(LocalDate.now());
            logger.info("Set lastEditedDate to: {}", application.getLastEditedDate());
            logger.info("About to save application with lastEditedDate: {}", application.getLastEditedDate());
            
            // Also set application date if it's null (for new applications)
            if (application.getApplicationDate() == null) {
                application.setApplicationDate(LocalDate.now());
                logger.info("Set applicationDate to current date: {}", application.getApplicationDate());
            }
            
            // Preserve verifiedBy and verifiedDate if present
            application.setVerifiedBy(updatedApplication.getVerifiedBy());
            application.setVerifiedDate(updatedApplication.getVerifiedDate());
            JobApplication saved = repository.save(application);
            logger.info("Application with ID {} updated successfully", id);
            logger.info("Final applicationDate after save: {}", saved.getApplicationDate());
            return saved;
        } else {
            logger.warn("Application with ID {} not found for update", id);
            return null;
        }
    }

    // Admin verification method
    public JobApplication verifyApplication(Long id, String adminName) {
        Optional<JobApplication> existingApplication = repository.findById(id);
        if (existingApplication.isPresent()) {
            JobApplication application = existingApplication.get();
            application.setVerifiedBy(adminName);
            application.setVerifiedDate(LocalDate.now());
            return repository.save(application);
        }
        return null;
    }
}
