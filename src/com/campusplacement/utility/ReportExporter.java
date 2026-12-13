package com.campusplacement.utility;

import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.Student;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public final class ReportExporter {

    // Generated files are stored outside the project folder.
    private static final String EXPORT_DIRECTORY =
            System.getProperty("user.home")
                    + File.separator + "CampusPlacementExports";

    private ReportExporter() {
    }

    public static String exportResume(int studentId,
                                      String resumeContent)
            throws ProjectException {

        if (studentId <= 0) {
            throw new ValidationException("Invalid student ID.");
        }

        return writeFile(
                "Resume_" + studentId + "_",
                ".txt",
                resumeContent);
    }

    public static String exportPlacementReport(String reportContent)
            throws ProjectException {

        return writeFile(
                "Placement_Report_",
                ".txt",
                reportContent);
    }

    public static String exportStatistics(
            String reportName,
            Map<String, Integer> statistics)
            throws ProjectException {

        if (statistics == null || statistics.isEmpty()) {
            throw new ValidationException(
                    "No statistics available for export.");
        }

        StringBuilder csv = new StringBuilder();

        csv.append("Category,Count\n");

        for (Map.Entry<String, Integer> entry
                : statistics.entrySet()) {

            csv.append(escapeCsv(entry.getKey()))
                    .append(",")
                    .append(entry.getValue())
                    .append("\n");
        }

        return writeFile(
                sanitizeFileName(reportName) + "_",
                ".csv",
                csv.toString());
    }

    public static String exportStudentReport(
            String reportName, List<Student> students)
            throws ProjectException {

        if (students == null || students.isEmpty()) {
            throw new ValidationException(
                    "No student records available for export.");
        }

        StringBuilder csv = new StringBuilder();

        csv.append("Student ID,Name,Email,Contact,")
                .append("Branch,Semester,CGPA,Account Status\n");

        for (Student student : students) {

            csv.append(student.getUserId()).append(",")
                    .append(escapeCsv(student.getName())).append(",")
                    .append(escapeCsv(student.getEmail())).append(",")
                    .append(escapeCsv(student.getContact())).append(",")
                    .append(escapeCsv(student.getBranch())).append(",")
                    .append(student.getSemester()).append(",")
                    .append(student.getCgpa()).append(",")
                    .append(escapeCsv(student.getAccountStatus()))
                    .append("\n");
        }

        return writeFile(
                sanitizeFileName(reportName) + "_",
                ".csv",
                csv.toString());
    }

    private static String writeFile(String prefix,
                                    String extension,
                                    String content)
            throws ProjectException {

        if (content == null || content.isBlank()) {
            throw new ValidationException(
                    "File content cannot be empty.");
        }

        File directory = new File(EXPORT_DIRECTORY);

        if (!directory.exists() && !directory.mkdirs()) {
            throw new ProjectException(
                    "Unable to create export directory.");
        }

        if (!directory.isDirectory()) {
            throw new ProjectException(
                    "Invalid export directory.");
        }

        File file = null;

        try {

            file = File.createTempFile(
                    prefix, extension, directory);

            try (FileWriter writer =
                         new FileWriter(
                                 file, StandardCharsets.UTF_8)) {

                writer.write(content);
            }

            return file.getAbsolutePath();

        } catch (IOException e) {

            if (file != null) {
                file.delete();
            }

            throw new ProjectException(
                    "Unable to export file.", e);
        }
    }

    private static String sanitizeFileName(String fileName) {

        if (fileName == null || fileName.isBlank()) {
            return "Report";
        }

        String sanitized = fileName.trim()
                .replaceAll("[^a-zA-Z0-9_-]", "_");

        if (sanitized.length() > 60) {
            sanitized = sanitized.substring(0, 60);
        }

        if (sanitized.length() < 3) {
            return "Report_" + sanitized;
        }

        return sanitized;
    }

    private static String escapeCsv(String value) {

        if (value == null) {
            return "\"\"";
        }

        String trimmed = value.stripLeading();

        // Prevent spreadsheet formula injection.
        if (trimmed.startsWith("=")
                || trimmed.startsWith("+")
                || trimmed.startsWith("-")
                || trimmed.startsWith("@")
                || value.startsWith("\t")
                || value.startsWith("\r")
                || value.startsWith("\n")) {

            value = "'" + value;
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}