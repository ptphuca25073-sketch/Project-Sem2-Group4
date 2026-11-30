package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User accounts.
 */
public class UserDAO {
    private static boolean regionColumnChecked = false;

    private static void ensureRegionColumn(Connection conn) throws SQLException {
        if (regionColumnChecked) return;
        String sql = "IF COL_LENGTH('Users', 'Region') IS NULL "
                + "ALTER TABLE Users ADD Region NVARCHAR(50) NULL DEFAULT 'ALL'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.execute();
            regionColumnChecked = true;
        }
    }

    /**
     * Authenticate user credentials and return matching User or null.
     */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT UserId, Username, Password, FullName, Role, Email, Status, ISNULL(Region, 'ALL') AS Region FROM Users WHERE Username = ? AND Password = ?";
        try (Connection conn = DBConnection.getConnection()) {
            ensureRegionColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    /**
     * List all technicians for complaint assignment.
     */
    public List<User> getTechnicians() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT UserId, Username, Password, FullName, Role, Email, Status, ISNULL(Region, 'ALL') AS Region FROM Users WHERE Role LIKE 'TECH_SUPPORT%' ORDER BY FullName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * List all system users for admin view.
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT UserId, Username, Password, FullName, Role, Email, Status, ISNULL(Region, 'ALL') AS Region FROM Users ORDER BY UserId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("UserId"));
        u.setUsername(rs.getString("Username"));
        u.setPassword(rs.getString("Password"));
        u.setFullName(rs.getString("FullName"));
        u.setRole(rs.getString("Role"));
        u.setEmail(rs.getString("Email"));
        u.setStatus(rs.getString("Status"));
        try {
            u.setRegion(rs.getString("Region"));
        } catch (SQLException ignored) {}
        return u;
    }
}
