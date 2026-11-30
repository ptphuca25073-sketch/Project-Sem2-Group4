package bugreportingsystem.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection helper for Microsoft SQL Server.
 * Supports Windows Integrated Authentication and SQL Authentication (sa).
 */
public class DBConnection {

    // Default connection string with TrustServerCertificate=true for modern SQL Server TLS
    private static final String DB_NAME = "BugReportingDB";
    private static final String HOST = "localhost";
    private static final int PORT = 1433;

    // Windows Auth URL (preferred if integratedSecurity works or sa password)
    private static String connectionUrl = "jdbc:sqlserver://" + HOST + ":" + PORT 
            + ";databaseName=" + DB_NAME 
            + ";trustServerCertificate=true";

    // Alternate SQL Server Auth fallback
    private static String user = "sa";
    private static String password = "sa"; // default fallback or configurable

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("SQL Server JDBC Driver not found: " + e.getMessage());
        }

        try {
            // First attempt: standard SQL Server auth (fastest and most reliable)
            return DriverManager.getConnection(connectionUrl, user, password);
        } catch (SQLException ex) {
            // Second attempt: Integrated security fallback
            String winAuthUrl = "jdbc:sqlserver://" + HOST + ":" + PORT 
                    + ";databaseName=" + DB_NAME 
                    + ";integratedSecurity=true;trustServerCertificate=true";
            try {
                return DriverManager.getConnection(winAuthUrl);
            } catch (SQLException ex2) {
                // Return original or rethrow with clear diagnostic
                throw new SQLException("Could not connect to SQL Server database '" + DB_NAME 
                        + "'. SQL auth failed: (" + ex.getMessage() 
                        + ") and Integrated auth failed: (" + ex2.getMessage() + ")", ex2);
            }
        }
    }

    public static void setCredentials(String username, String pass) {
        user = username;
        password = pass;
    }
}
