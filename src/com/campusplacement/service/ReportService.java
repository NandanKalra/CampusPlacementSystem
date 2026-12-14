package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.AccountValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ReportService {

    private final UserRepository userRepository =
            new UserRepository();

    private final StudentRepository studentRepository =
            new StudentRepository();

    private final RecruiterRepository recruiterRepository =
            new RecruiterRepository();

    private final CompanyRepository companyRepository =
            new CompanyRepository();

    private final JobRepository jobRepository =
            new JobRepository();

    private final ApplicationRepository applicationRepository =
            new ApplicationRepository();

    public Map<String, Integer> getDashboardStatistics(
            int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            Map<String, Integer> statistics =
                    new LinkedHashMap<>();

            statistics.put("Total Students",
                    studentRepository.count(connection));

            statistics.put("Active Students",
                    userRepository.countByRoleAndStatus(
                            connection,
                            User.ROLE_STUDENT,
                            User.STATUS_ACTIVE));

            statistics.put("Suspended Students",
                    userRepository.countByRoleAndStatus(
                            connection,
                            User.ROLE_STUDENT,
                            User.STATUS_SUSPENDED));

            statistics.put("Total Recruiters",
                    recruiterRepository.count(connection));

            statistics.put("Approved Recruiters",
                    recruiterRepository.countByApprovalStatus(
                            connection,
                            Recruiter.APPROVAL_APPROVED));

            statistics.put("Pending Recruiters",
                    recruiterRepository.countByApprovalStatus(
                            connection,
                            Recruiter.APPROVAL_PENDING));

            statistics.put("Total Companies",
                    companyRepository.count(connection));

            statistics.put("Approved Companies",
                    companyRepository.countByApprovalStatus(
                            connection,
                            Company.APPROVAL_APPROVED));

            statistics.put("Pending Companies",
                    companyRepository.countByApprovalStatus(
                            connection,
                            Company.APPROVAL_PENDING));

            statistics.put("Total Jobs",
                    jobRepository.count(connection));

            statistics.put("Approved Jobs",
                    jobRepository.countByApprovalStatus(
                            connection,
                            Job.APPROVAL_APPROVED));

            statistics.put("Pending Jobs",
                    jobRepository.countByApprovalStatus(
                            connection,
                            Job.APPROVAL_PENDING));

            statistics.put("Available Jobs",
                    jobRepository.findAvailableJobs(connection).size());

            statistics.put("Closed Jobs",
                    jobRepository.countByJobStatus(
                            connection,
                            Job.STATUS_CLOSED));

            statistics.put("Total Applications",
                    applicationRepository.count(connection));

            statistics.put("Selected Applications",
                    applicationRepository.countByStatus(
                            connection,
                            Application.STATUS_SELECTED));

            statistics.put("Placed Students",
                    applicationRepository.countPlacedStudents(
                            connection));

            return statistics;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to generate dashboard statistics.", e);
        }
    }

    public Map<String, Integer> getBranchWiseStudentCount(
            int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            Map<String, Integer> branchCounts =
                    new TreeMap<>();

            for (String branch : AccountValidator.getBranches()) {
                branchCounts.put(branch, 0);
            }

            List<Student> students =
                    studentRepository.findAll(connection);

            for (Student student : students) {

                String branch = student.getBranch();

                branchCounts.put(
                        branch,
                        branchCounts.getOrDefault(branch, 0) + 1);
            }

            return branchCounts;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to generate branch-wise student count.", e);
        }
    }

    public Map<String, Integer> getBranchWisePlacementCount(
            int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            Map<String, Integer> placementCounts =
                    new TreeMap<>();

            for (String branch : AccountValidator.getBranches()) {
                placementCounts.put(branch, 0);
            }

            List<Application> selectedApplications =
                    applicationRepository.findByStatus(
                            connection,
                            Application.STATUS_SELECTED);

            Set<Integer> placedStudentIds = new HashSet<>();

            for (Application application : selectedApplications) {
                placedStudentIds.add(application.getStudentId());
            }

            List<Student> students =
                    studentRepository.findAll(connection);

            for (Student student : students) {

                if (placedStudentIds.contains(student.getUserId())) {

                    String branch = student.getBranch();

                    placementCounts.put(
                            branch,
                            placementCounts.getOrDefault(branch, 0) + 1);
                }
            }

            return placementCounts;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to generate branch-wise placement count.", e);
        }
    }

    public Map<String, Integer> getApplicationStatistics(
            int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            Map<String, Integer> statistics =
                    new LinkedHashMap<>();

            String[] statuses = {
                    Application.STATUS_APPLIED,
                    Application.STATUS_UNDER_REVIEW,
                    Application.STATUS_SHORTLISTED,
                    Application.STATUS_REJECTED,
                    Application.STATUS_SELECTED
            };

            for (String status : statuses) {

                statistics.put(
                        status,
                        applicationRepository.countByStatus(
                                connection, status));
            }

            return statistics;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to generate application statistics.", e);
        }
    }

    public double getPlacementPercentage(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            int totalStudents =
                    studentRepository.count(connection);

            int placedStudents =
                    applicationRepository.countPlacedStudents(
                            connection);

            if (totalStudents == 0) {
                return 0.0;
            }

            // Each student is counted once, even with multiple selections.
            // All registered students are included in the denominator.
            double percentage =
                    (placedStudents * 100.0) / totalStudents;

            return Math.round(percentage * 100.0) / 100.0;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to calculate placement percentage.", e);
        }
    }

    public List<Student> getPlacedStudents(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            Set<Integer> placedStudentIds =
                    applicationRepository.findByStatus(
                            connection,
                            Application.STATUS_SELECTED)
                            .stream()
                            .map(Application::getStudentId)
                            .collect(Collectors.toSet());

            return studentRepository.findAll(connection)
                    .stream()
                    .filter(student ->
                            placedStudentIds.contains(
                                    student.getUserId()))
                    .collect(Collectors.toList());

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve placed students.", e);
        }
    }

    public List<Student> getUnplacedStudents(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AdminService.requireAdmin(
                    connection, loggedInAdminId);

            Set<Integer> placedStudentIds =
                    applicationRepository.findByStatus(
                            connection,
                            Application.STATUS_SELECTED)
                            .stream()
                            .map(Application::getStudentId)
                            .collect(Collectors.toSet());

            return studentRepository.findAll(connection)
                    .stream()
                    .filter(student ->
                            !placedStudentIds.contains(
                                    student.getUserId()))
                    .collect(Collectors.toList());

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve unplaced students.", e);
        }
    }

    public String generatePlacementReport(int loggedInAdminId)
            throws ProjectException {

        StringBuilder report = new StringBuilder();

        report.append("========================================\n");
        report.append("       CAMPUS PLACEMENT REPORT\n");
        report.append("========================================\n");

        report.append("\nOVERALL STATISTICS\n");
        report.append("----------------------------------------\n");

        appendStatistics(
                report,
                getDashboardStatistics(loggedInAdminId));

        report.append("\nBRANCH-WISE STUDENT COUNT\n");
        report.append("----------------------------------------\n");

        appendStatistics(
                report,
                getBranchWiseStudentCount(loggedInAdminId));

        report.append("\nBRANCH-WISE PLACEMENT COUNT\n");
        report.append("----------------------------------------\n");

        appendStatistics(
                report,
                getBranchWisePlacementCount(loggedInAdminId));

        report.append("\nAPPLICATION STATISTICS\n");
        report.append("----------------------------------------\n");

        appendStatistics(
                report,
                getApplicationStatistics(loggedInAdminId));

        report.append("\nOverall Placement Percentage: ")
                .append(getPlacementPercentage(loggedInAdminId))
                .append("%\n");

        report.append("========================================\n");

        return report.toString();
    }

    private void appendStatistics(StringBuilder report,
                                  Map<String, Integer> statistics) {

        for (Map.Entry<String, Integer> entry
                : statistics.entrySet()) {

            report.append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("\n");
        }
    }
}