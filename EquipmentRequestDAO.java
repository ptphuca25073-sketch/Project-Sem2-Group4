package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.EquipmentRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Equipment / Spare Part Requests.
 */
public class EquipmentRequestDAO {

    public List<EquipmentRequest> getAll() throws SQLException {
        List<EquipmentRequest> list = new ArrayList<>();
        String sql = buildSelectQuery("") + " ORDER BY eq.RequestId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<EquipmentRequest> getByTechId(int techId) throws SQLException {
        List<EquipmentRequest> list = new ArrayList<>();
        String sql = buildSelectQuery("WHERE eq.RequestedByTechId = ?") + " ORDER BY eq.RequestId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, techId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<EquipmentRequest> getByComplaintId(int complaintId) throws SQLException {
        List<EquipmentRequest> list = new ArrayList<>();
        String sql = buildSelectQuery("WHERE eq.ComplaintId = ?") + " ORDER BY eq.RequestId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(EquipmentRequest req) throws SQLException {
        String code = generateNextCode();
        req.setRequestCode(code);
        String sql = "INSERT INTO EquipmentRequests (RequestCode, ComplaintId, RequestedByTechId, EquipmentName, Quantity, UnitCost, TotalCost, Urgency, Reason, Status, RequestDate) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, req.getRequestCode());
            ps.setInt(2, req.getComplaintId());
            ps.setInt(3, req.getRequestedByTechId());
            ps.setString(4, req.getEquipmentName());
            ps.setInt(5, req.getQuantity());
            ps.setBigDecimal(6, req.getUnitCost());
            ps.setBigDecimal(7, req.getTotalCost());
            ps.setString(8, req.getUrgency() != null ? req.getUrgency() : "Normal");
            ps.setString(9, req.getReason());
            ps.setString(10, req.getStatus() != null ? req.getStatus() : "Pending");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void updateStatus(int requestId, String newStatus, Integer approvedByUserId) throws SQLException {
        String sql = "UPDATE EquipmentRequests SET Status = ?, ApprovedBy = ?, ProcessedDate = GETDATE() WHERE RequestId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            if (approvedByUserId != null && approvedByUserId > 0) {
                ps.setInt(2, approvedByUserId);
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setInt(3, requestId);
            ps.executeUpdate();
        }
    }

    public boolean update(EquipmentRequest req) throws SQLException {
        String sql = "UPDATE EquipmentRequests SET EquipmentName = ?, Quantity = ?, UnitCost = ?, TotalCost = ?, Urgency = ?, Reason = ?, Status = ? WHERE RequestId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.getEquipmentName());
            ps.setInt(2, req.getQuantity());
            ps.setBigDecimal(3, req.getUnitCost());
            ps.setBigDecimal(4, req.getTotalCost());
            ps.setString(5, req.getUrgency());
            ps.setString(6, req.getReason());
            ps.setString(7, req.getStatus());
            ps.setInt(8, req.getRequestId());
            return ps.executeUpdate() > 0;
        }
    }

    public List<EquipmentRequest> search(String keyword) throws SQLException {
        List<EquipmentRequest> list = new ArrayList<>();
        String where = "WHERE eq.RequestCode LIKE ? OR eq.EquipmentName LIKE ? OR eq.Status LIKE ? OR c.ComplaintNumber LIKE ? OR u.FullName LIKE ?";
        String sql = buildSelectQuery(where) + " ORDER BY eq.RequestId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + (keyword != null ? keyword.trim() : "") + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setString(4, kw);
            ps.setString(5, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void delete(int requestId) throws SQLException {
        String sql = "DELETE FROM EquipmentRequests WHERE RequestId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.executeUpdate();
        }
    }

    public String peekNextCode() throws SQLException {
        return generateNextCode();
    }

    private String generateNextCode() throws SQLException {
        String sql = "SELECT ISNULL(MAX(RequestId), 0) + 1 AS NextId FROM EquipmentRequests";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int nextId = rs.getInt("NextId");
                return String.format("REQ-EQ-%04d", nextId);
            }
        }
        return "REQ-EQ-" + (System.currentTimeMillis() % 10000);
    }

    private String buildSelectQuery(String whereClause) {
        return "SELECT eq.RequestId, eq.RequestCode, eq.ComplaintId, eq.RequestedByTechId, "
                + "eq.EquipmentName, eq.Quantity, eq.UnitCost, eq.TotalCost, eq.Urgency, eq.Reason, "
                + "eq.Status, eq.ApprovedBy, eq.RequestDate, eq.ProcessedDate, "
                + "c.ComplaintNumber, u.FullName AS TechName, cust.CustomerName, p.ProductName "
                + "FROM EquipmentRequests eq "
                + "JOIN Complaints c ON eq.ComplaintId = c.ComplaintId "
                + "JOIN Users u ON eq.RequestedByTechId = u.UserId "
                + "JOIN Customers cust ON c.CustomerId = cust.CustomerId "
                + "JOIN Orders o ON c.OrderId = o.OrderId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + (whereClause.isEmpty() ? "" : " " + whereClause);
    }

    private EquipmentRequest mapRow(ResultSet rs) throws SQLException {
        EquipmentRequest r = new EquipmentRequest();
        r.setRequestId(rs.getInt("RequestId"));
        r.setRequestCode(rs.getString("RequestCode"));
        r.setComplaintId(rs.getInt("ComplaintId"));
        r.setRequestedByTechId(rs.getInt("RequestedByTechId"));
        r.setEquipmentName(rs.getString("EquipmentName"));
        r.setQuantity(rs.getInt("Quantity"));
        r.setUnitCost(rs.getBigDecimal("UnitCost"));
        r.setTotalCost(rs.getBigDecimal("TotalCost"));
        r.setUrgency(rs.getString("Urgency"));
        r.setReason(rs.getString("Reason"));
        r.setStatus(rs.getString("Status"));
        int appBy = rs.getInt("ApprovedBy");
        if (!rs.wasNull()) r.setApprovedBy(appBy);
        r.setRequestDate(rs.getTimestamp("RequestDate"));
        r.setProcessedDate(rs.getTimestamp("ProcessedDate"));
        r.setComplaintNumber(rs.getString("ComplaintNumber"));
        r.setTechName(rs.getString("TechName"));
        r.setCustomerName(rs.getString("CustomerName"));
        r.setProductName(rs.getString("ProductName"));
        return r;
    }
}

