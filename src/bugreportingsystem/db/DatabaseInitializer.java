package bugreportingsystem.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Tự động kiểm tra và khởi tạo Database cùng các bảng từ script database_setup.sql.
 * Không cần mở SQL Server Management Studio (SSMS) để chạy lệnh bằng tay.
 */
public class DatabaseInitializer {

    private static final String HOST = "localhost";
    private static final int PORT = 1433;
    private static final String DB_NAME = "BugReportingDB";

    /**
     * Thực hiện kiểm tra: nếu DB chưa tồn tại thì tạo DB và khởi chạy schema + dữ liệu mẫu.
     */
    public static void initializeDatabase() {
        System.out.println("--> Đang kiểm tra cơ sở dữ liệu " + DB_NAME + "...");
        Connection masterConn = null;
        try {
            masterConn = getMasterConnection();
            if (masterConn == null) {
                System.err.println("Không thể kết nối đến SQL Server (master). Vui lòng đảm bảo SQL Server đang chạy.");
                return;
            }

            // Kiểm tra DB đã tồn tại chưa
            boolean dbExists = checkDatabaseExists(masterConn, DB_NAME);
            if (!dbExists) {
                System.out.println("Cơ sở dữ liệu '" + DB_NAME + "' chưa tồn tại. Đang tiến hành tạo mới...");
                try (Statement stmt = masterConn.createStatement()) {
                    stmt.executeUpdate("CREATE DATABASE " + DB_NAME);
                    System.out.println("Đã tạo cơ sở dữ liệu '" + DB_NAME + "' thành công.");
                }
            } else {
                System.out.println("Cơ sở dữ liệu '" + DB_NAME + "' đã tồn tại.");
            }

            // Kiểm tra xem bảng Users đã có chưa, nếu chưa có bảng thì chạy script schema
            checkAndRunScriptIfTablesMissing();

        } catch (Exception ex) {
            System.err.println("Lỗi trong quá trình khởi tạo cơ sở dữ liệu: " + ex.getMessage());
        } finally {
            if (masterConn != null) {
                try {
                    masterConn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    private static Connection getMasterConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver SQL Server JDBC không tìm thấy: " + e.getMessage());
        }

        // Thử SQL Authentication trước
        String masterUrl = "jdbc:sqlserver://" + HOST + ":" + PORT + ";databaseName=master;trustServerCertificate=true";
        try {
            return DriverManager.getConnection(masterUrl, "sa", "sa");
        } catch (SQLException e1) {
            // Thử Windows Integrated Authentication
            String winAuthUrl = "jdbc:sqlserver://" + HOST + ":" + PORT + ";databaseName=master;integratedSecurity=true;trustServerCertificate=true";
            try {
                return DriverManager.getConnection(winAuthUrl);
            } catch (SQLException e2) {
                System.err.println("Không thể kết nối tới SQL Server master với cả 'sa' và Windows Auth: " + e2.getMessage());
                return null;
            }
        }
    }

    private static boolean checkDatabaseExists(Connection conn, String dbName) throws SQLException {
        String sql = "SELECT database_id FROM sys.databases WHERE name = '" + dbName.replace("'", "''") + "'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        }
    }

    private static void checkAndRunScriptIfTablesMissing() {
        try (Connection conn = DBConnection.getConnection()) {
            // Kiểm tra xem bảng Users đã tồn tại chưa
            boolean usersTableExists = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT 1 FROM sys.tables WHERE name = 'Users'")) {
                if (rs.next()) {
                    usersTableExists = true;
                }
            }

            if (!usersTableExists) {
                System.out.println("Chưa có các bảng dữ liệu trong '" + DB_NAME + "'. Bắt đầu thực thi database_setup.sql...");
                executeSetupScript(conn);
                System.out.println("Khởi tạo bảng và dữ liệu mẫu thành công!");
            } else {
                System.out.println("Các bảng dữ liệu đã tồn tại sẵn. Sẵn sàng sử dụng.");
            }
        } catch (Exception ex) {
            System.err.println("Lỗi kiểm tra bảng dữ liệu: " + ex.getMessage());
        }
    }

    private static void executeSetupScript(Connection conn) {
        String scriptContent = loadScriptContent();
        if (scriptContent == null || scriptContent.trim().isEmpty()) {
            System.err.println("Không tìm thấy nội dung tệp database_setup.sql.");
            return;
        }

        // SQL Server script thường chia theo lệnh GO
        List<String> batches = splitSqlBatches(scriptContent);
        for (String batch : batches) {
            String sql = batch.trim();
            if (sql.isEmpty()) continue;
            // Bỏ qua các lệnh USE BugReportingDB hoặc GO
            if (sql.equalsIgnoreCase("USE BugReportingDB") || sql.startsWith("USE ")) {
                continue;
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            } catch (SQLException e) {
                System.err.println("Cảnh báo khi chạy batch SQL: " + e.getMessage());
            }
        }
    }

    private static String loadScriptContent() {
        // Thử đọc từ thư mục dự án
        try {
            if (Files.exists(Paths.get("database_setup.sql"))) {
                return new String(Files.readAllBytes(Paths.get("database_setup.sql")), StandardCharsets.UTF_8);
            }
        } catch (Exception ignored) {}

        // Thử đọc từ resource classpath
        try (InputStream is = DatabaseInitializer.class.getResourceAsStream("/database_setup.sql")) {
            if (is != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                return sb.toString();
            }
        } catch (Exception ignored) {}

        return null;
    }

    private static List<String> splitSqlBatches(String script) {
        List<String> batches = new ArrayList<>();
        String[] lines = script.split("\\r?\\n");
        StringBuilder currentBatch = new StringBuilder();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.equalsIgnoreCase("GO")) {
                if (currentBatch.length() > 0) {
                    batches.add(currentBatch.toString());
                    currentBatch.setLength(0);
                }
            } else {
                currentBatch.append(line).append("\n");
            }
        }

        if (currentBatch.length() > 0) {
            batches.add(currentBatch.toString());
        }

        return batches;
    }
}
