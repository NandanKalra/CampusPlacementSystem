package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.InputValidator;
import com.campusplacement.validation.PlacementValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class JobService {

    private final JobRepository jobRepository =
            new JobRepository();

    private final CompanyRepository companyRepository =
            new CompanyRepository();

    private final ApplicationRepository applicationRepository =
            new ApplicationRepository();

    private final SkillRepository skillRepository =
            new SkillRepository();

    public int createJob(int loggedInRecruiterId, Job job)
            throws ProjectException {

        if (job == null) {
            throw new ValidationException(
                    "Job details are required.");
        }

        return DatabaseTransaction.execute(connection -> {

            Recruiter recruiter =
                    RecruiterService.requireApprovedRecruiter(
                            connection, loggedInRecruiterId);

            job.setRecruiterId(loggedInRecruiterId);
            job.setCompanyId(recruiter.getCompanyId());

            job.setApprovalStatus(Job.APPROVAL_PENDING);
            job.setJobStatus(Job.STATUS_OPEN);

            PlacementValidator.validateJob(job);

            int jobId = jobRepository.insert(connection, job);

            job.setJobId(jobId);

            return jobId;
        });
    }

    public void updateJob(int loggedInRecruiterId, Job job)
            throws ProjectException {

        if (job == null) {
            throw new ValidationException(
                    "Job details are required.");
        }

        InputValidator.validateId(job.getJobId(), "Job ID");

        DatabaseTransaction.execute(connection -> {

            Recruiter recruiter =
                    RecruiterService.requireApprovedRecruiter(
                            connection, loggedInRecruiterId);

            Job existingJob = jobRepository.findByIdForUpdate(
                    connection, job.getJobId())
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            if (existingJob.getRecruiterId() != loggedInRecruiterId
                    || existingJob.getCompanyId()
                    != recruiter.getCompanyId()) {

                throw new ProjectException(
                        "You can only update your own jobs.");
            }

            if (!existingJob.isOpen()) {
                throw new ValidationException(
                        "Closed jobs cannot be edited.");
            }

            if (applicationRepository.countByJobId(
                    connection, job.getJobId()) > 0) {

                throw new ValidationException(
                        "Jobs with submitted applications cannot be edited.");
            }

            job.setRecruiterId(loggedInRecruiterId);
            job.setCompanyId(existingJob.getCompanyId());
            job.setApprovalStatus(Job.APPROVAL_PENDING);
            job.setJobStatus(existingJob.getJobStatus());

            PlacementValidator.validateJob(job);

            if (!jobRepository.update(connection, job)) {
                throw new ProjectException(
                        "Unable to update job.");
            }

            return null;
        });
    }

    public void closeJob(int loggedInRecruiterId, int jobId)
            throws ProjectException {

        InputValidator.validateId(jobId, "Job ID");

        DatabaseTransaction.execute(connection -> {

            RecruiterService.requireRecruiter(
                    connection, loggedInRecruiterId);

            Job job = jobRepository.findByIdForUpdate(
                    connection, jobId)
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            if (job.getRecruiterId() != loggedInRecruiterId) {
                throw new ProjectException(
                        "You can only close your own jobs.");
            }

            if (!job.isOpen()) {
                throw new ValidationException(
                        "This job is already closed.");
            }

            if (!jobRepository.updateJobStatus(
                    connection, jobId, Job.STATUS_CLOSED)) {

                throw new ProjectException(
                        "Unable to close job.");
            }

            return null;
        });
    }

    public List<Job> getAvailableJobs(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            StudentService.requireStudent(
                    connection, loggedInStudentId);

            return jobRepository.findAvailableJobs(connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve available jobs.", e);
        }
    }

    public List<Job> getJobsByRecruiter(int loggedInRecruiterId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            RecruiterService.requireRecruiter(
                    connection, loggedInRecruiterId);

            return jobRepository.findByRecruiterId(
                    connection, loggedInRecruiterId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve recruiter jobs.", e);
        }
    }

    public Job getJobDetails(int loggedInUserId, int jobId)
            throws ProjectException {

        InputValidator.validateId(jobId, "Job ID");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            User user = AuthenticationService.requireActiveUser(
                    connection, loggedInUserId);

            Job job = jobRepository.findById(connection, jobId)
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            if (User.ROLE_ADMIN.equals(user.getRole())) {
                return job;
            }

            if (User.ROLE_RECRUITER.equals(user.getRole())
                    && job.getRecruiterId() == loggedInUserId) {

                return job;
            }

            if (User.ROLE_STUDENT.equals(user.getRole())) {

                boolean alreadyApplied =
                        applicationRepository.existsByStudentIdAndJobId(
                                connection, loggedInUserId, jobId);

                if (alreadyApplied
                        || isJobAvailable(connection, job)) {

                    return job;
                }
            }

            throw new ProjectException(
                    "You are not authorized to view this job.");

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve job details.", e);
        }
    }

    public List<Job> searchJobs(int loggedInStudentId,
                                 String keyword)
            throws ProjectException {

        InputValidator.validateRequired(
                keyword, "Search keyword", 150);

        String search = keyword.trim()
                .toLowerCase(Locale.ROOT);

        return getAvailableJobs(loggedInStudentId)
                .stream()
                .filter(job ->
                        containsKeyword(job.getJobTitle(), search)
                        || containsKeyword(job.getLocation(), search)
                        || containsKeyword(job.getEmploymentType(), search)
                        || containsKeyword(job.getRequiredSkills(), search)
                        || containsKeyword(job.getJobDescription(), search))
                .collect(Collectors.toList());
    }

    public List<Job> sortJobsBySalary(int loggedInStudentId)
            throws ProjectException {

        return getAvailableJobs(loggedInStudentId)
                .stream()
                .sorted(Comparator.comparingDouble(
                        Job::getMaximumSalary).reversed())
                .collect(Collectors.toList());
    }

    public List<Job> sortJobsByDeadline(int loggedInStudentId)
            throws ProjectException {

        return getAvailableJobs(loggedInStudentId)
                .stream()
                .sorted(Comparator.comparing(
                        Job::getApplicationDeadline))
                .collect(Collectors.toList());
    }

    public boolean checkEligibility(int loggedInStudentId,
                                    int jobId)
            throws ProjectException {

        InputValidator.validateId(jobId, "Job ID");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            Student student = StudentService.requireStudent(
                    connection, loggedInStudentId);

            Job job = jobRepository.findById(connection, jobId)
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            if (!isJobAvailable(connection, job)) {
                return false;
            }

            return meetsEligibility(connection, student, job);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to check placement eligibility.", e);
        }
    }

    public List<Job> getEligibleJobs(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            Student student = StudentService.requireStudent(
                    connection, loggedInStudentId);

            List<Job> eligibleJobs = new ArrayList<>();

            for (Job job :
                    jobRepository.findAvailableJobs(connection)) {

                if (meetsEligibility(connection, student, job)) {
                    eligibleJobs.add(job);
                }
            }

            return eligibleJobs;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve eligible jobs.", e);
        }
    }

    public boolean meetsEligibility(Connection connection,
                                    Student student, Job job)
            throws SQLException {

        if (!student.isActive()
                || student.getCgpa() < job.getMinimumCgpa()
                || student.getSemester() < job.getMinimumSemester()
                || student.getSemester() > job.getMaximumSemester()) {

            return false;
        }

        if (job.getRequiredSkills() == null
                || job.getRequiredSkills().isBlank()) {

            return true;
        }

        Set<String> studentSkills = new HashSet<>();

        List<Skill> skills = skillRepository.findByStudentId(
                connection, student.getUserId());

        for (Skill skill : skills) {

            studentSkills.add(
                    skill.getSkillName().trim()
                            .toLowerCase(Locale.ROOT));
        }

        String[] requiredSkills =
                job.getRequiredSkills().split(",");

        for (String requiredSkill : requiredSkills) {

            String normalizedSkill = requiredSkill.trim()
                    .toLowerCase(Locale.ROOT);

            if (!normalizedSkill.isEmpty()
                    && !studentSkills.contains(normalizedSkill)) {

                return false;
            }
        }

        return true;
    }

    public boolean isJobAvailable(Connection connection, Job job)
            throws SQLException {

        if (!job.isAvailable()) {
            return false;
        }

        Company company = companyRepository.findById(
                connection, job.getCompanyId())
                .orElse(null);

        if (company == null || !company.isApproved()) {
            return false;
        }

        RecruiterRepository recruiterRepository =
                new RecruiterRepository();

        Recruiter recruiter = recruiterRepository.findById(
                connection, job.getRecruiterId())
                .orElse(null);

        if (recruiter == null
                || !recruiter.isActive()
                || !recruiter.isApproved()
                || !recruiter.hasCompany()
                || recruiter.getCompanyId() != job.getCompanyId()) {

            return false;
        }

        int selectedCount =
                applicationRepository.countSelectedByJobId(
                        connection, job.getJobId());

        return selectedCount < job.getVacancies();
    }

    private boolean containsKeyword(String value, String keyword) {

        return value != null
                && value.toLowerCase(Locale.ROOT)
                        .contains(keyword);
    }
}