package com.campusplacement.database;

import com.campusplacement.exceptions.ProjectException;

import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseTransaction {

    private DatabaseTransaction() {
    }

    @FunctionalInterface
    public interface TransactionOperation<T> {

        T execute(Connection connection)
                throws SQLException, ProjectException;
    }

    public static <T> T execute(TransactionOperation<T> operation)
            throws ProjectException {

        if (operation == null) {
            throw new ProjectException(
                    "Transaction operation cannot be null.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                T result = operation.execute(connection);

                connection.commit();

                return result;

            } catch (SQLException | ProjectException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                if (e instanceof ProjectException) {
                    throw (ProjectException) e;
                }

                throw new ProjectException(
                        "Transaction failed. Database changes could not be completed.",
                        e);
            }

        } catch (SQLException e) {

            throw new ProjectException(
                    "Unable to complete database transaction.", e);
        }
    }
}