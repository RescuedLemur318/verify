package com.example.JobApplication.controller;

import com.example.JobApplication.model.JobApplication;
import com.example.JobApplication.service.JobApplicationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Optional;

@RestController
public class JobApplicationController {

  private static final Logger logger = LoggerFactory.getLogger(JobApplicationController.class);

@Autowired
private JobApplicationService jobApplicationService;

@GetMapping("/index")
public String showForm() {
  logger.info("Accessed job application form (/index)");
return "index";
}

@GetMapping("/login")
public String login(@RequestParam(value = "error", required = false) String error,
                   @RequestParam(value = "expired", required = false) String expired,
                   @RequestParam(value = "logout", required = false) String logout) {
    logger.info("Login page accessed with params - error: {}, expired: {}, logout: {}", error, expired, logout);
    return "login";
}

@PostMapping("/api/submit")
public ResponseEntity<String> submitApplicationJson(@RequestBody JobApplication application) {
    logger.info("Received Job Application JSON: {}", application.getFullname());
    logger.info("Application details: {}", application);
  
    try {
        // Validate required fields
        if (application.getFullname() == null || application.getFullname().trim().isEmpty()) {
            logger.error("Validation failed: Full name is required");
            return ResponseEntity.badRequest().body("Full name is required");
        }
        
        jobApplicationService.saveApplication(application);
        logger.info("Application saved successfully for user: {}", application.getFullname());
        return ResponseEntity.ok("Application Submitted Successfully!");
    } catch (Exception e) {
        logger.error("Error saving application: {}", e.getMessage(), e);
        return ResponseEntity.status(500).body("Error saving application: " + e.getMessage());
    }
}

@GetMapping("/api/applications")
public ResponseEntity<List<JobApplication>> getAllApplications() {
    logger.info("Retrieving all applications for dashboard");
    List<JobApplication> applications = jobApplicationService.getAllApplications();
    return ResponseEntity.ok(applications);
}

@GetMapping("/api/applications/{id}")
public ResponseEntity<JobApplication> getApplicationById(@PathVariable Long id) {
    logger.info("Retrieving application with ID: {}", id);
    Optional<JobApplication> application = jobApplicationService.getApplicationById(id);
    
    if (application.isPresent()) {
        return ResponseEntity.ok(application.get());
    } else {
        return ResponseEntity.notFound().build();
    }
}

@PutMapping("/api/applications/{id}")
public ResponseEntity<JobApplication> updateApplication(@PathVariable Long id, @RequestBody JobApplication updatedApplication) {
    logger.info("Updating application with ID: {}", id);
    JobApplication result = jobApplicationService.updateApplication(id, updatedApplication);
    
    if (result != null) {
        return ResponseEntity.ok(result);
    } else {
        return ResponseEntity.notFound().build();
    }
}

@DeleteMapping("/api/applications/{id}")
public ResponseEntity<String> deleteApplication(@PathVariable Long id) {
    logger.info("Deleting application with ID: {}", id);
    jobApplicationService.deleteApplication(id);
    return ResponseEntity.ok("Application deleted successfully");
}

@GetMapping("/api/current-user")
public ResponseEntity<String> getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    logger.info("Current user: {}", username);
    return ResponseEntity.ok(username);
}

@GetMapping("/api/session-status")
public ResponseEntity<String> getSessionStatus() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.isAuthenticated() && 
        !authentication.getName().equals("anonymousUser")) {
        logger.info("Session is valid for user: {}", authentication.getName());
        return ResponseEntity.ok("valid");
    } else {
        logger.info("Session is invalid or expired");
        return ResponseEntity.status(401).body("expired");
    }
}

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/applications/{id}/verify")
    public ResponseEntity<?> verifyApplication(@PathVariable Long id, Authentication authentication) {
        Optional<JobApplication> applicationOpt = jobApplicationService.getApplicationById(id);
        if (applicationOpt.isPresent()) {
            JobApplication app = applicationOpt.get();
            app.setVerifiedBy(authentication.getName());
            app.setVerifiedDate(java.time.LocalDate.now());
            jobApplicationService.saveApplication(app);
            return ResponseEntity.ok("Application verified");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/applications/{id}/unverify")
    public ResponseEntity<?> unverifyApplication(@PathVariable Long id) {
        Optional<JobApplication> applicationOpt = jobApplicationService.getApplicationById(id);
        if (applicationOpt.isPresent()) {
            JobApplication app = applicationOpt.get();
            app.setVerifiedBy(null);
            app.setVerifiedDate(null);
            jobApplicationService.saveApplication(app);
            return ResponseEntity.ok("Verification removed");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/api/is-admin", produces = "application/json")
    public ResponseEntity<Boolean> isAdmin() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || 
                authentication.getName().equals("anonymousUser")) {
                logger.warn("No valid authentication found for admin check");
                return ResponseEntity.ok(false);
            }

            boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            
            logger.info("Checking admin status for user {}: {} with authorities: {}", 
                authentication.getName(), 
                isAdmin,
                authentication.getAuthorities());
            
            return ResponseEntity.ok(isAdmin);
        } catch (Exception e) {
            logger.error("Error checking admin status: {}", e.getMessage(), e);
            return ResponseEntity.ok(false);
        }
    }
}