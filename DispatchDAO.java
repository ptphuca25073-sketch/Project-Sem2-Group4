package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.Dispatch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Dispatches and Warranty Cards.
 */
public class DispatchDAO {

    public List<Dispatch> getAll() throws SQLException {
        List<Dispatch> list = new ArrayList<>();
        String sql = "SELECT d.DispatchId, d.DispatchNumber, d.OrderId, d.DispatchDate, d.WarrantyPeriodMonths, "
                + "d.WarrantyStartDate, d.WarrantyEndDate, d.WarrantyCardNo, d.CarrierName, d.TrackingNo, d.DispatchStatus, "
                + "o.OrderNumber, c.CustomerName, c.Phone AS CustomerPhone, p.ProductName "
                + "FROM Dispatches d "
                + "JOIN Orders o ON d.OrderId = o.OrderId "
                + "JOIN Customers c ON o.CustomerId = c.CustomerId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + "ORDER BY d.DispatchId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Dispatch getByDispatchNumber(String dispatchNo) throws SQLException {
        String sql = "SELECT d.DispatchId, d.DispatchNumber, d.OrderId, d.DispatchDate, d.WarrantyPeriodMonths, "
                + "d.WarrantyStartDate, d.WarrantyEndDate, d.WarrantyCardNo, d.CarrierName, d.TrackingNo, d.DispatchStatus, "
                + "o.OrderNumber, c.CustomerName, c.Phone AS CustomerPhone, p.ProductName "
                + "FROM Dispatches d "
                + "JOIN Orders o ON d.OrderId = o.OrderId "
                + "JOIN Customers c ON o.CustomerId = c.CustomerId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + "WHERE d.DispatchNumber = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dispatchNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Dispatch getByOrderId(int orderId) throws SQLException {
        String sql = "SELECT d.DispatchId, d.DispatchNumber, d.OrderId, d.DispatchDate, d.WarrantyPeriodMonths, "
                + "d.WarrantyStartDate, d.WarrantyEndDate, d.WarrantyCardNo, d.CarrierName, d.TrackingNo, d.DispatchStatus, "
                + "o.OrderNumber, c.CustomerName, c.Phone AS CustomerPhone, p.ProductName "
                + "FROM Dispatches d "
                + "JOIN Orders o ON d.OrderId = o.OrderId "
                + "JOIN Customers c ON o.CustomerId = c.CustomerId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + "WHERE d.OrderId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int insert(Dispatch d) throws SQLException {
        String sql = "INSERT INTO Dispatches (DispatchNumber, OrderId, WarrantyPeriodMonths, WarrantyStartDate, WarrantyEndDate, WarrantyCardNo, CarrierName, TrackingNo, DispatchStatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getDispatchNumber());
            ps.setInt(2, d.getOrderId());
            ps.setInt(3, d.getWarrantyPeriodMonths());
            ps.setDate(4, d.getWarrantyStartDate());
            ps.setDate(5, d.getWarrantyEndDate());
            ps.setString(6, d.getWarrantyCardNo());
            ps.setString(7, d.getCarrierName());
            ps.setString(8, d.getTrackingNo());
            ps.setString(9, d.getDispatchStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void update(Dispatch d) throws SQLException {
        String sql = "UPDATE Dispatches SET CarrierName = ?, TrackingNo = ?, DispatchStatus = ?, WarrantyPeriodMonths = ?, "
                + "WarrantyStartDate = ?, WarrantyEndDate = ?, WarrantyCardNo = ? WHERE DispatchId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getCarrierName());
            ps.setString(2, d.getTrackingNo());
            ps.setString(3, d.getDispatchStatus());
            ps.setInt(4, d.getWarrantyPeriodMonths());
            ps.setDate(5, d.getWarrantyStartDate());
            ps.setDate(6, d.getWarrantyEndDate());
            ps.setString(7, d.getWarrantyCardNo());
            ps.setInt(8, d.getDispatchId());
            ps.executeUpdate();
        }
    }

    public void delete(int dispatchId) throws SQLException {
        String sql = "DELETE FROM Dispatches WHERE DispatchId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dispatchId);
            ps.executeUpdate();
        }
    }

    private Dispatch mapRow(ResultSet rs) throws SQLException {
        Dispatch d = new Dispatch();
        d.setDispatchId(rs.getInt("DispatchId"));
        d.setDispatchNumber(rs.getString("DispatchNumber"));
        d.setOrderId(rs.getInt("OrderId"));
        d.setDispatchDate(rs.getTimestamp("DispatchDate"));
        d.setWarrantyPeriodMonths(rs.getInt("WarrantyPeriodMonths"));
        d.setWarrantyStartDate(rs.getDate("WarrantyStartDate"));
        d.setWarrantyEndDate(rs.getDate("WarrantyEndDate"));
        d.setWarrantyCardNo(rs.getString("WarrantyCardNo"));
        d.setCarrierName(rs.getString("CarrierName"));
        d.setTrackingNo(rs.getString("TrackingNo"));
        d.setDispatchStatus(rs.getString("DispatchStatus"));
        d.setOrderNumber(rs.getString("OrderNumber"));
        d.setCustomerName(rs.getString("CustomerName"));
        d.setCustomerPhone(rs.getString("CustomerPhone"));
        d.setProductName(rs.getString("ProductName"));
        return d;
    }
}
