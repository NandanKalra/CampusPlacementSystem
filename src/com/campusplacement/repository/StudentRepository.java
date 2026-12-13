package com.campusplacement.repository;

import com.campusplacement.model.Student;
import com.campusplacement.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentRepository {

    private final UserRepository userRepository = new UserRepository();

    public boolean insert(Connection connection, Student student)
            throws SQLException {

        String sql = "INSERT INTO students "
                + "(student_id, branch, semester, cgpa) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, student.getUserId());
            statement.setString(2, student.getBranch());
            statement.setInt(3, student.getSemester());
            statement.setDouble(4, student.getCgpa());

            return statement.executeUpdate() > 0;
        }
    }

    public Optional<Student> findById(Connection connection, int studentId)
            throws SQLException {

        Optional<User> user =
                userRepository.findById(connection, studentId);

        if (user.isPresent() && user.get() instanceof Student) {
            return Optional.of((Student) user.get());
        }

        return Optional.empty();
    }

    public List<Student> findAll(Connection connection)
            throws SQLException {

        List<Student> students = new ArrayList<>();

        List<User> users = userRepository.findAllByRole(
                connection, User.ROLE_STUDENT);

        for (User user : users) {
            if (user instanceof Student) {
                students.add((Student) user);
            }
        }

        return students;
    }

    public List<Student> findByBranch(Connection connection, String branch)
            throws SQLException {

        List<Student> students = new ArrayList<>();

        for (Student student : findAll(connection)) {

            if (branch.equalsIgnoreCase(student.getBranch())) {
                students.add(student);
            }
        }

        return students;
    }

    public boolean update(Connection connection, Student student)
            throws SQLException {

        String sql = "UPDATE students "
                + "SET branch = ?, semester = ?, cgpa = ? "
                + "WHERE student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, student.getBranch());
            statement.setInt(2, student.getSemester());
            statement.setDouble(3, student.getCgpa());
            statement.setInt(4, student.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsById(Connection connection, int studentId)
            throws SQLException {

        String sql = "SELECT 1 FROM students WHERE student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public int count(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM students";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    public int countByBranch(Connection connection, String branch)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM students WHERE branch = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, branch);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    public List<Student> findEligibleStudents(Connection connection,
                                              double minimumCgpa,
                                              int minimumSemester,
                                              int maximumSemester)
            throws SQLException {

        List<Student> eligibleStudents = new ArrayList<>();

        for (Student student : findAll(connection)) {

            if (student.isActive()
                    && student.getCgpa() >= minimumCgpa
                    && student.getSemester() >= minimumSemester
                    && student.getSemester() <= maximumSemester) {

                eligibleStudents.add(student);
            }
        }

        return eligibleStudents;
    }
}