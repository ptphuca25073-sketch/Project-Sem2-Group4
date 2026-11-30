package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.Complaint;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Complaints / Bug Reports.
 * Implements strict rules:
 * - NO deletion allowed (Requirement 11: "Ensure that the complaints lodged cannot be deleted, it can only be updated").
 * - Automatic sequential complaint number generation (Requirement 8).
 * - Multi-criteria search by Complaint No, Order No, Dispatch No, or Customer ID.
 */
public class ComplaintDAO {

    public List<Complaint> getAll() throws SQLException {
        List<Complaint> list = new ArrayList<>();
        String sql = buildSelectQuery("") + " ORDER BY c.ComplaintId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Complaint getByComplaintNumber(String compNo) throws SQLException {
        String sql = buildSelectQuery("WHERE c.ComplaintNumber = ?");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, compNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Complaint> getByOrderNumber(String orderNo) throws SQLException {
        List<Complaint> list = new ArrayList<>();
        String sql = buildSelectQuery("WHERE o.OrderNumber = ?") + " ORDER BY c.ComplaintId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Complaint> getByDispatchNumber(String dispatchNo) throws SQLException {
        List<Complaint> list = new ArrayList<>();
        String sql = buildSelectQuery("WHERE d.DispatchNumber = ?") + " ORDER BY c.ComplaintId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dispatchNo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Complaint> getByCustomerId(int customerId) throws SQLException {
        List<Complaint> list = new ArrayList<>();
        String sql = buildSelectQuery("WHERE c.CustomerId = ?") + " ORDER BY c.ComplaintId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lodges a new complaint with automatically generated sequential complaint number CMP-XXXX.
     */
    public synchronized String insert(Complaint cmp) throws SQLException {
        String nextCompNumber = generateNextComplaintNumber();
        cmp.setComplaintNumber(nextCompNumber);

        String sql = "INSERT INTO Complaints (ComplaintNumber, OrderId, DispatchId, CustomerId, Source, FaultType, "
                + "Description, HasWarrantyCard, IsUnderWarranty, EstimatedCost, Status, AssignedTechId, LodgeDate) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cmp.getComplaintNumber());
            ps.setInt(2, cmp.getOrderId());
            if (cmp.getDispatchId() != null && cmp.getDispatchId() > 0) {
                ps.setInt(3, cmp.getDispatchId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }
            ps.setInt(4, cmp.getCustomerId());
            ps.setString(5, cmp.getSource() != null ? cmp.getSource() : "CALL_CENTER");
            ps.setString(6, cmp.getFaultType());
            ps.setString(7, cmp.getDescription());
            ps.setBoolean(8, cmp.isHasWarrantyCard());
            ps.setBoolean(9, cmp.isUnderWarranty());
            ps.setBigDecimal(10, cmp.getEstimatedCost() != null ? cmp.getEstimatedCost() : java.math.BigDecimal.ZERO);
            ps.setString(11, cmp.getStatus() != null ? cmp.getStatus() : "Open");
            if (cmp.getAssignedTechId() != null && cmp.getAssignedTechId() > 0) {
                ps.setInt(12, cmp.getAssignedTechId());
            } else {
                ps.setNull(12, java.sql.Types.INTEGER);
            }

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cmp.setComplaintId(rs.getInt(1));
                }
            }
        }
        return nextCompNumber;
    }

    /**
     * Updates complaint details, status, technician, or resolution notes.
     * Note: NO delete method is provided as per project requirement.
     */
    public void update(Complaint cmp) throws SQLException {
        String sql = "UPDATE Complaints SET FaultType = ?, Description = ?, HasWarrantyCard = ?, "
                + "IsUnderWarranty = ?, EstimatedCost = ?, Status = ?, AssignedTechId = ?, "
                + "ResolvedDate = ?, ResolutionNotes = ? WHERE ComplaintId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cmp.getFaultType());
            ps.setString(2, cmp.getDescription());
            ps.setBoolean(3, cmp.isHasWarrantyCard());
            ps.setBoolean(4, cmp.isUnderWarranty());
            ps.setBigDecimal(5, cmp.getEstimatedCost());
            ps.setString(6, cmp.getStatus());
            if (cmp.getAssignedTechId() != null && cmp.getAssignedTechId() > 0) {
                ps.setInt(7, cmp.getAssignedTechId());
            } else {
                ps.setNull(7, java.sql.Types.INTEGER);
            }

            if ("Resolved".equalsIgnoreCase(cmp.getStatus()) || "Closed".equalsIgnoreCase(cmp.getStatus())) {
                if (cmp.getResolvedDate() != null) {
                    ps.setTimestamp(8, cmp.getResolvedDate());
                } else {
                    ps.setTimestamp(8, new java.sql.Timestamp(System.currentTimeMillis()));
                }
            } else {
                ps.setNull(8, java.sql.Types.TIMESTAMP);
            }

            ps.setString(9, cmp.getResolutionNotes());
            ps.setInt(10, cmp.getComplaintId());

            ps.executeUpdate();
        }
    }

    /**
     * Computes next sequential complaint ID (e.g., CMP-00001 or CMP-01003).
     */
    public String getNextSequentialComplaintNumber() throws SQLException {
        return generateNextComplaintNumber();
    }

    private String generateNextComplaintNumber() throws SQLException {
        String sql = "SELECT ISNULL(MAX(ComplaintId), 0) + 1 AS NextId FROM Complaints";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int nextId = rs.getInt("NextId");
                return String.format("CMP-%05d", nextId);
            }
        }
        return "CMP-" + System.currentTimeMillis();
    }

    private String buildSelectQuery(String whereClause) {
        return "SELECT c.ComplaintId, c.ComplaintNumber, c.OrderId, c.DispatchId, c.CustomerId, "
                + "c.Source, c.FaultType, c.Description, c.HasWarrantyCard, c.IsUnderWarranty, "
                + "c.EstimatedCost, c.Status, c.AssignedTechId, c.LodgeDate, c.ResolvedDate, c.ResolutionNotes, "
                + "cust.CustomerName, cust.Phone AS CustomerPhone, o.OrderNumber, d.DispatchNumber, "
                + "prod.ProductName, u.FullName AS TechName "
                + "FROM Complaints c "
                + "JOIN Customers cust ON c.CustomerId = cust.CustomerId "
                + "JOIN Orders o ON c.OrderId = o.OrderId "
                + "LEFT JOIN Dispatches d ON c.DispatchId = d.DispatchId "
                + "JOIN Products prod ON o.ProductId = prod.ProductId "
                + "LEFT JOIN Users u ON c.AssignedTechId = u.UserId "
                + (whereClause.isEmpty() ? "" : " " + whereClause);
    }

    private Complaint mapRow(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setComplaintId(rs.getInt("ComplaintId"));
        c.setComplaintNumber(rs.getString("ComplaintNumber"));
        c.setOrderId(rs.getInt("OrderId"));
        int dispId = rs.getInt("DispatchId");
        if (!rs.wasNull()) c.setDispatchId(dispId);
        c.setCustomerId(rs.getInt("CustomerId"));
        c.setSource(rs.getString("Source"));
        c.setFaultType(rs.getString("FaultType"));
        c.setDescription(rs.getString("Description"));
        c.setHasWarrantyCard(rs.getBoolean("HasWarrantyCard"));
        c.setUnderWarranty(rs.getBoolean("IsUnderWarranty"));
        c.setEstimatedCost(rs.getBigDecimal("EstimatedCost"));
        c.setStatus(rs.getString("Status"));
        int techId = rs.getInt("AssignedTechId");
        if (!rs.wasNull()) c.setAssignedTechId(techId);
        c.setLodgeDate(rs.getTimestamp("LodgeDate"));
        c.setResolvedDate(rs.getTimestamp("ResolvedDate"));
        c.setResolutionNotes(rs.getString("ResolutionNotes"));
        c.setCustomerName(rs.getString("CustomerName"));
        c.setCustomerPhone(rs.getString("CustomerPhone"));
        c.setOrderNumber(rs.getString("OrderNumber"));
        c.setDispatchNumber(rs.getString("DispatchNumber"));
        c.setProductName(rs.getString("ProductName"));
        c.setTechName(rs.getString("TechName"));
        return c;
    }

    /**
     * Counts active (Open / In Progress) complaints assigned to a technician
     * to support overload checking during technician assignment (UC 08).
     */
    public int countActiveTicketsByTech(int techId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Complaints WHERE AssignedTechId = ? AND Status IN ('Open', 'In Progress')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, techId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}
