package com.campusplacement.repository;

import com.campusplacement.model.Company;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompanyRepository {

    public int insert(Connection connection, Company company)
            throws SQLException {

        String sql = "INSERT INTO companies "
                + "(company_name, industry, website, description, "
                + "location, contact_email, contact_number, approval_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, company.getCompanyName());
            statement.setString(2, company.getIndustry());
            statement.setString(3, company.getWebsite());
            statement.setString(4, company.getDescription());
            statement.setString(5, company.getLocation());
            statement.setString(6, company.getContactEmail());
            statement.setString(7, company.getContactNumber());
            statement.setString(8, company.getApprovalStatus());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to register company.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException("Unable to retrieve company ID.");
        }
    }

    public Optional<Company> findById(Connection connection,
                                      int companyId)
            throws SQLException {

        String sql = "SELECT * FROM companies WHERE company_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, companyId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapCompany(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Company> findAll(Connection connection)
            throws SQLException {

        List<Company> companies = new ArrayList<>();

        String sql = "SELECT * FROM companies ORDER BY company_name";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                companies.add(mapCompany(resultSet));
            }
        }

        return companies;
    }

    public List<Company> findByApprovalStatus(Connection connection,
                                              String approvalStatus)
            throws SQLException {

        List<Company> companies = new ArrayList<>();

        String sql = "SELECT * FROM companies "
                + "WHERE approval_status = ? ORDER BY company_name";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    companies.add(mapCompany(resultSet));
                }
            }
        }

        return companies;
    }

    public List<Company> findApprovedCompanies(Connection connection)
            throws SQLException {

        return findByApprovalStatus(
                connection, Company.APPROVAL_APPROVED);
    }

    public boolean existsByName(Connection connection,
                                 String companyName)
            throws SQLException {

        String sql = "SELECT 1 FROM companies WHERE company_name = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, companyName);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean existsByNameExcludingCompany(
            Connection connection, String companyName, int companyId)
            throws SQLException {

        String sql = "SELECT 1 FROM companies "
                + "WHERE company_name = ? AND company_id <> ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, companyName);
            statement.setInt(2, companyId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean update(Connection connection, Company company)
            throws SQLException {

        String sql = "UPDATE companies SET "
                + "company_name = ?, industry = ?, website = ?, "
                + "description = ?, location = ?, contact_email = ?, "
                + "contact_number = ?, approval_status = 'PENDING' "
                + "WHERE company_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, company.getCompanyName());
            statement.setString(2, company.getIndustry());
            statement.setString(3, company.getWebsite());
            statement.setString(4, company.getDescription());
            statement.setString(5, company.getLocation());
            statement.setString(6, company.getContactEmail());
            statement.setString(7, company.getContactNumber());
            statement.setInt(8, company.getCompanyId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateApprovalStatus(Connection connection,
                                        int companyId,
                                        String approvalStatus)
            throws SQLException {

        String sql = "UPDATE companies SET approval_status = ? "
                + "WHERE company_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);
            statement.setInt(2, companyId);

            return statement.executeUpdate() > 0;
        }
    }

    public int count(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM companies";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    public int countByApprovalStatus(Connection connection,
                                     String approvalStatus)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM companies "
                + "WHERE approval_status = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    private Company mapCompany(ResultSet resultSet)
            throws SQLException {

        Timestamp createdAt = resultSet.getTimestamp("created_at");

        return new Company(
                resultSet.getInt("company_id"),
                resultSet.getString("company_name"),
                resultSet.getString("industry"),
                resultSet.getString("website"),
                resultSet.getString("description"),
                resultSet.getString("location"),
                resultSet.getString("contact_email"),
                resultSet.getString("contact_number"),
                resultSet.getString("approval_status"),
                createdAt == null ? null : createdAt.toLocalDateTime()
        );
    }
}