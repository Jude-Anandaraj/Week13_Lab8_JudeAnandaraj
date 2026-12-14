/*
 * Jude Anandaraj
 * 2026/12/11
 * Week 13 Lab 8 - Lotto Number Generator
 */

package lotto.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Connects Java to MySQL database
public class DatabaseConnection {

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/lotto_db";

    private static final String DB_USER = "root";

    private static final String DB_PASSWORD = "Judegerry@1705";

    // Open database connection
    public static Connection getConnection() throws SQLException {

        if (DB_PASSWORD == null || DB_PASSWORD.isEmpty()) {
            throw new SQLException("MySQL password is not configured.");
        }

        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
