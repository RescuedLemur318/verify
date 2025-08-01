package com.example.JobApplication.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.GeneratedValue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
public class JobApplication {

    private static final Logger logger = LoggerFactory.getLogger(JobApplication.class);

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    private String fullname;
    private LocalDate dob;
    private String phone;
    private String email;
    private String portfolio;
    private String location;
    private String education;
    private String experience;
    private String years;
    private List<String> skills;
    private String otherSkills;
    private String projects;
    private String reference;
    private String reason;
    private boolean declaration;
    private LocalDate applicationDate;
    private LocalDate lastEditedDate;
    private String verifiedBy;
    private LocalDate verifiedDate;
   
    @ElementCollection

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

   public String getFullname() {
    return fullname;
    }

    public JobApplication(){
        logger.debug("JobApplication model instance created");
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(String portfolio) {
        this.portfolio = portfolio;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getYears() {
        return years;
    }

    public void setYears(String years) {
        this.years = years;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getOtherSkills() {
        return otherSkills;
    }

    public void setOtherSkills(String otherSkills) {
        this.otherSkills = otherSkills;
    }

    public String getProjects() {
        return projects;
    }

    public void setProjects(String projects) {
        this.projects = projects;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isDeclaration() {
        return declaration;
    }

    public void setDeclaration(boolean declaration) {
        this.declaration = declaration;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public LocalDate getLastEditedDate() {
        return lastEditedDate;
    }

    public void setLastEditedDate(LocalDate lastEditedDate) {
        this.lastEditedDate = lastEditedDate;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }
    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }
    public LocalDate getVerifiedDate() {
        return verifiedDate;
    }
    public void setVerifiedDate(LocalDate verifiedDate) {
        this.verifiedDate = verifiedDate;
    }

    @Override
    public String toString() {
        return "JobApplication{" +
               "fullname='" + fullname + '\'' +
               ", dob=" + dob +
               ", phone='" + phone + '\'' +
               ", email='" + email + '\'' +
               ", portfolio='" + portfolio + '\'' +
               ", location='" + location + '\'' +
               ", education='" + education + '\'' +
               ", experience='" + experience + '\'' +
               ", years='" + years + '\'' +
               ", skills=" + skills +
               ", otherSkills='" + otherSkills + '\'' +
               ", projects='" + projects + '\'' +
               ", reference='" + reference + '\'' +
               ", reason='" + reason + '\'' +
               ", declaration=" + declaration +
               '}';
    }
}