package com.campusplacement.utility;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class InputHelper {

    private static final Scanner scanner = new Scanner(System.in);

    private InputHelper() {
    }

    public static String readString(String prompt) {

        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("Input cannot be empty.");
        }
    }

    public static String readOptionalString(String prompt) {

        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt) {

        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    public static int readInt(String prompt, int min, int max) {

        while (true) {
            int value = readInt(prompt);

            if (value >= min && value <= max) {
                return value;
            }

            System.out.println(
                    "Enter a value between " + min + " and " + max + ".");
        }
    }

    public static double readDouble(String prompt) {

        while (true) {
            try {
                System.out.print(prompt);

                double value = Double.parseDouble(
                        scanner.nextLine().trim());

                if (Double.isFinite(value)) {
                    return value;
                }

                System.out.println("Please enter a finite number.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static double readDouble(String prompt,
                                    double min, double max) {

        while (true) {
            double value = readDouble(prompt);

            if (value >= min && value <= max) {
                return value;
            }

            System.out.println(
                    "Enter a value between " + min + " and " + max + ".");
        }
    }

    public static LocalDate readDate(String prompt) {

        while (true) {
            try {
                System.out.print(prompt + " (YYYY-MM-DD): ");

                return LocalDate.parse(scanner.nextLine().trim());

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD format.");
            }
        }
    }

    public static LocalDate readOptionalDate(String prompt) {

        while (true) {
            System.out.print(
                    prompt + " (YYYY-MM-DD, Enter to skip): ");

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return null;
            }

            try {
                return LocalDate.parse(input);

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD format.");
            }
        }
    }

    public static boolean readConfirmation(String prompt) {

        while (true) {
            System.out.print(prompt + " (Y/N): ");

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("Y")) {
                return true;
            }

            if (input.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Please enter Y or N.");
        }
    }

    public static String selectOption(String title, String[] options) {

        System.out.println("\n" + title);

        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }

        int choice = readInt(
                "Enter your choice: ", 1, options.length);

        return options[choice - 1];
    }

    public static void pause() {

        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    public static void close() {
        scanner.close();
    }
}