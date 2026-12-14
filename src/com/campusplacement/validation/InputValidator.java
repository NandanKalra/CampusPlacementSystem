package com.campusplacement.validation;

import com.campusplacement.exceptions.ValidationException;

import java.time.LocalDate;

public final class InputValidator {

    private InputValidator() {
    }

    public static void validateRequired(String value,
                                        String fieldName,
                                        int maxLength)
            throws ValidationException {

        if (value == null || value.isBlank()) {
            throw new ValidationException(
                    fieldName + " cannot be empty.");
        }

        if (value.length() > maxLength) {
            throw new ValidationException(
                    fieldName + " cannot exceed "
                    + maxLength + " characters.");
        }
    }

    public static void validateOptional(String value,
                                        String fieldName,
                                        int maxLength)
            throws ValidationException {

        if (value != null && value.length() > maxLength) {
            throw new ValidationException(
                    fieldName + " cannot exceed "
                    + maxLength + " characters.");
        }
    }

    public static void validateName(String name)
            throws ValidationException {

        validateRequired(name, "Name", 100);

        if (!name.matches("[\\p{L}][\\p{L} .'-]*")) {
            throw new ValidationException(
                    "Name contains invalid characters.");
        }
    }

    public static void validateEmail(String email)
            throws ValidationException {

        validateRequired(email, "Email", 150);

        if (!email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+"
                + "(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")) {

            throw new ValidationException(
                    "Invalid email address.");
        }
    }

    public static void validatePassword(String password)
            throws ValidationException {

        validateRequired(password, "Password", 64);

        if (password.length() < 8) {
            throw new ValidationException(
                    "Password must contain at least 8 characters.");
        }

        if (!password.matches(".*[A-Z].*")) {
            throw new ValidationException(
                    "Password must contain an uppercase letter.");
        }

        if (!password.matches(".*[a-z].*")) {
            throw new ValidationException(
                    "Password must contain a lowercase letter.");
        }

        if (!password.matches(".*[0-9].*")) {
            throw new ValidationException(
                    "Password must contain a digit.");
        }

        if (!password.matches(".*[^A-Za-z0-9\\s].*")) {
            throw new ValidationException(
                    "Password must contain a special character.");
        }

        if (password.matches("(?s).*\\s.*")) {
            throw new ValidationException(
                    "Password cannot contain whitespace.");
        }
    }

    public static void validateContact(String contact)
            throws ValidationException {

        validateRequired(contact, "Contact number", 20);

        if (!contact.matches("\\+?[0-9]{10,15}")) {
            throw new ValidationException(
                    "Contact number must contain 10 to 15 digits.");
        }
    }

    public static void validateId(int id, String fieldName)
            throws ValidationException {

        if (id <= 0) {
            throw new ValidationException(
                    fieldName + " must be a positive integer.");
        }
    }

    public static void validateIntRange(int value,
                                        int min,
                                        int max,
                                        String fieldName)
            throws ValidationException {

        if (value < min || value > max) {
            throw new ValidationException(
                    fieldName + " must be between "
                    + min + " and " + max + ".");
        }
    }

    public static void validateDoubleRange(double value,
                                           double min,
                                           double max,
                                           String fieldName)
            throws ValidationException {

        if (!Double.isFinite(value)
                || value < min || value > max) {

            throw new ValidationException(
                    fieldName + " must be between "
                    + min + " and " + max + ".");
        }
    }

    public static void validateChoice(String value,
                                      String[] allowedValues,
                                      String fieldName)
            throws ValidationException {

        if (value != null) {
            for (String allowedValue : allowedValues) {
                if (allowedValue.equals(value)) {
                    return;
                }
            }
        }

        throw new ValidationException(
                "Invalid " + fieldName + ". Allowed values: "
                + String.join(", ", allowedValues));
    }

    public static void validateUrl(String url,
                                    String fieldName,
                                    int maxLength)
            throws ValidationException {

        validateOptional(url, fieldName, maxLength);

        if (url == null || url.isBlank()) {
            return;
        }

        if (!url.matches(
                "(?i)^https?://[a-z0-9-]+"
                + "(\\.[a-z0-9-]+)+"
                + "(:[0-9]{1,5})?([/?#][^\\s]*)?$")) {

            throw new ValidationException(
                    fieldName + " must be a valid HTTP or HTTPS URL.");
        }
    }

    public static void validateDate(LocalDate date,
                                     String fieldName)
            throws ValidationException {

        if (date == null) {
            throw new ValidationException(
                    fieldName + " cannot be empty.");
        }

        if (date.getYear() < 1000 || date.getYear() > 9999) {
            throw new ValidationException(
                    fieldName + " is outside the supported date range.");
        }
    }

    public static void validateFutureDate(LocalDate date,
                                           String fieldName)
            throws ValidationException {

        validateDate(date, fieldName);

        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException(
                    fieldName + " cannot be in the past.");
        }
    }

    public static void validateDateRange(LocalDate startDate,
                                         LocalDate endDate)
            throws ValidationException {

        validateDate(startDate, "Start date");

        if (endDate != null) {

            validateDate(endDate, "End date");

            if (endDate.isBefore(startDate)) {
                throw new ValidationException(
                        "End date cannot be before start date.");
            }
        }
    }
}