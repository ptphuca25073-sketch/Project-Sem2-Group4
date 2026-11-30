package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Role Management and Permission Matrix (UC 14).
 * Handles:
 * - Insert Role Configuration
 * - Update Role Configuration
 * - Check User Links & Delete Role
 * - View Updated Role Matrix
 */
public class RoleDAO {
    private static volatile boolean defaultRolesEnsured = false;

    public List<Role> getAll() throws SQLException {
        ensureDefaultRoles();
        List<Role> list = new ArrayList<>();
        String sql = "SELECT RoleId, RoleCode, RoleName, Description, "
                + "CanManageUsers, CanLodgeComplaints, CanUpdateComplaints, "
                + "CanManageDispatches, CanManageOrders, CanManageProducts, "
                + "CanApproveRequisitions, CanViewReports, Status "
                + "FROM Roles ORDER BY RoleId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Role getById(int roleId) throws SQLException {
        String sql = "SELECT RoleId, RoleCode, RoleName, Description, "
                + "CanManageUsers, CanLodgeComplaints, CanUpdateComplaints, "
                + "CanManageDispatches, CanManageOrders, CanManageProducts, "
                + "CanApproveRequisitions, CanViewReports, Status "
                + "FROM Roles WHERE RoleId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Role getByCode(String roleCode) throws SQLException {
        String sql = "SELECT RoleId, RoleCode, RoleName, Description, "
                + "CanManageUsers, CanLodgeComplaints, CanUpdateComplaints, "
                + "CanManageDispatches, CanManageOrders, CanManageProducts, "
                + "CanApproveRequisitions, CanViewReports, Status "
                + "FROM Roles WHERE RoleCode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int insert(Role r) throws SQLException {
        String sql = "INSERT INTO Roles (RoleCode, RoleName, Description, "
                + "CanManageUsers, CanLodgeComplaints, CanUpdateComplaints, "
                + "CanManageDispatches, CanManageOrders, CanManageProducts, "
                + "CanApproveRequisitions, CanViewReports, Status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getRoleCode());
            ps.setString(2, r.getRoleName());
            ps.setString(3, r.getDescription());
            ps.setBoolean(4, r.isCanManageUsers());
            ps.setBoolean(5, r.isCanLodgeComplaints());
            ps.setBoolean(6, r.isCanUpdateComplaints());
            ps.setBoolean(7, r.isCanManageDispatches());
            ps.setBoolean(8, r.isCanManageOrders());
            ps.setBoolean(9, r.isCanManageProducts());
            ps.setBoolean(10, r.isCanApproveRequisitions());
            ps.setBoolean(11, r.isCanViewReports());
            ps.setString(12, r.getStatus() != null ? r.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public boolean update(Role r) throws SQLException {
        String sql = "UPDATE Roles SET RoleName = ?, Description = ?, "
                + "CanManageUsers = ?, CanLodgeComplaints = ?, CanUpdateComplaints = ?, "
                + "CanManageDispatches = ?, CanManageOrders = ?, CanManageProducts = ?, "
                + "CanApproveRequisitions = ?, CanViewReports = ?, Status = ? "
                + "WHERE RoleId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getRoleName());
            ps.setString(2, r.getDescription());
            ps.setBoolean(3, r.isCanManageUsers());
            ps.setBoolean(4, r.isCanLodgeComplaints());
            ps.setBoolean(5, r.isCanUpdateComplaints());
            ps.setBoolean(6, r.isCanManageDispatches());
            ps.setBoolean(7, r.isCanManageOrders());
            ps.setBoolean(8, r.isCanManageProducts());
            ps.setBoolean(9, r.isCanApproveRequisitions());
            ps.setBoolean(10, r.isCanViewReports());
            ps.setString(11, r.getStatus());
            ps.setInt(12, r.getRoleId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Activity Diagram 14: Check User Links & Delete Role
     * Counts how many active or registered users are linked to this role code.
     */
    public int countLinkedUsers(String roleCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users WHERE Role = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public boolean delete(int roleId, String roleCode) throws SQLException {
        int linked = countLinkedUsers(roleCode);
        if (linked > 0) {
            throw new SQLException("Cannot delete role '" + roleCode + "': linked to " + linked + " user account(s).");
        }
        String sql = "DELETE FROM Roles WHERE RoleId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Ensures all core system roles exist in the Roles table so Manage Roles
     * always displays the complete set of application roles.
     */
    public void ensureDefaultRoles() throws SQLException {
        if (defaultRolesEnsured) return;
        String createSql = "IF OBJECT_ID('Roles', 'U') IS NULL "
                + "CREATE TABLE Roles ("
                + "RoleId INT IDENTITY(1,1) PRIMARY KEY, "
                + "RoleCode NVARCHAR(50) UNIQUE NOT NULL, "
                + "RoleName NVARCHAR(100) NOT NULL, "
                + "Description NVARCHAR(255) NULL, "
                + "CanManageUsers BIT DEFAULT 0, "
                + "CanLodgeComplaints BIT DEFAULT 0, "
                + "CanUpdateComplaints BIT DEFAULT 0, "
                + "CanManageDispatches BIT DEFAULT 0, "
                + "CanManageOrders BIT DEFAULT 0, "
                + "CanManageProducts BIT DEFAULT 0, "
                + "CanApproveRequisitions BIT DEFAULT 0, "
                + "CanViewReports BIT DEFAULT 0, "
                + "Status NVARCHAR(20) DEFAULT 'ACTIVE'"
                + ")";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(createSql)) {
            ps.execute();
        }

        Object[][] defaults = {
            {"ADMIN",          "Administrator",          "Full system administration, user/role management, and analytics reports", true,  true,  true,  true,  true,  true,  true,  true},
            {"CALL_CENTER",    "Call Center",            "Front desk support: manage customers, lodge complaints, and track progress", false, true,  true,  false, false, false, false, false},
            {"TECH_SUPPORT",   "Technical Support Team", "Handle assigned complaints, update repair status, and request equipment",   false, false, true,  false, false, false, false, false},
            {"DISPATCH_ORDER", "Dispatch & Order Dept",  "Manage products, categories, orders/invoices, customers, and dispatches",   false, false, false, true,  true,  true,  false, false},
            {"ACCOUNTS",       "Accounts Dept",          "Manage orders/invoices, approve/reject REQ-EQ, and view service charges",   false, false, true,  false, true,  false, true,  false},
            {"MAIL_TEAM",      "Back End Mail Team",     "Receive support emails, lodge complaints, and track repair progress",       false, true,  true,  false, false, false, false, false}
        };

        for (Object[] d : defaults) {
            String code = (String) d[0];
            if (getByCode(code) == null) {
                Role r = new Role();
                r.setRoleCode(code);
                r.setRoleName((String) d[1]);
                r.setDescription((String) d[2]);
                r.setCanManageUsers((Boolean) d[3]);
                r.setCanLodgeComplaints((Boolean) d[4]);
                r.setCanUpdateComplaints((Boolean) d[5]);
                r.setCanManageDispatches((Boolean) d[6]);
                r.setCanManageOrders((Boolean) d[7]);
                r.setCanManageProducts((Boolean) d[8]);
                r.setCanApproveRequisitions((Boolean) d[9]);
                r.setCanViewReports((Boolean) d[10]);
                r.setStatus("ACTIVE");
                insert(r);
            }
        }
        defaultRolesEnsured = true;
    }

    private Role mapRow(ResultSet rs) throws SQLException {
        Role r = new Role();
        r.setRoleId(rs.getInt("RoleId"));
        r.setRoleCode(rs.getString("RoleCode"));
        r.setRoleName(rs.getString("RoleName"));
        r.setDescription(rs.getString("Description"));
        r.setCanManageUsers(rs.getBoolean("CanManageUsers"));
        r.setCanLodgeComplaints(rs.getBoolean("CanLodgeComplaints"));
        r.setCanUpdateComplaints(rs.getBoolean("CanUpdateComplaints"));
        r.setCanManageDispatches(rs.getBoolean("CanManageDispatches"));
        r.setCanManageOrders(rs.getBoolean("CanManageOrders"));
        r.setCanManageProducts(rs.getBoolean("CanManageProducts"));
        r.setCanApproveRequisitions(rs.getBoolean("CanApproveRequisitions"));
        r.setCanViewReports(rs.getBoolean("CanViewReports"));
        r.setStatus(rs.getString("Status"));
        return r;
    }
}
