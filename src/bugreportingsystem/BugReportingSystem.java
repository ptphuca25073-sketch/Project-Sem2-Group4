package bugreportingsystem;

import bugreportingsystem.db.DatabaseInitializer;
import bugreportingsystem.ui.LoginDialog;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class BugReportingSystem {

    public static void main(String[] args) {
        // Tự động kiểm tra và khởi tạo CSDL + các bảng nếu chưa có
        DatabaseInitializer.initializeDatabase();

        // Set modern system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // fallback to default
        }

        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog();
            login.setVisible(true);
        });
    }
}

