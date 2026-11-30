package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Orders.
 */
public class OrderDAO {

    public List<Order> getAll() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.OrderId, o.OrderNumber, o.CustomerId, o.ProductId, o.Quantity, o.OrderDate, o.OrderStatus, o.OrderNotes, "
                + "c.CustomerName, c.Phone AS CustomerPhone, p.ProductName, p.ProductCode "
                + "FROM Orders o "
                + "JOIN Customers c ON o.CustomerId = c.CustomerId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + "ORDER BY o.OrderId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Order getByOrderNumber(String orderNumber) throws SQLException {
        String sql = "SELECT o.OrderId, o.OrderNumber, o.CustomerId, o.ProductId, o.Quantity, o.OrderDate, o.OrderStatus, o.OrderNotes, "
                + "c.CustomerName, c.Phone AS CustomerPhone, p.ProductName, p.ProductCode "
                + "FROM Orders o "
                + "JOIN Customers c ON o.CustomerId = c.CustomerId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + "WHERE o.OrderNumber = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Order getById(int orderId) throws SQLException {
        String sql = "SELECT o.OrderId, o.OrderNumber, o.CustomerId, o.ProductId, o.Quantity, o.OrderDate, o.OrderStatus, o.OrderNotes, "
                + "c.CustomerName, c.Phone AS CustomerPhone, p.ProductName, p.ProductCode "
                + "FROM Orders o "
                + "JOIN Customers c ON o.CustomerId = c.CustomerId "
                + "JOIN Products p ON o.ProductId = p.ProductId "
                + "WHERE o.OrderId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int insert(Order o) throws SQLException {
        String sql = "INSERT INTO Orders (OrderNumber, CustomerId, ProductId, Quantity, OrderStatus, OrderNotes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOrderNumber());
            ps.setInt(2, o.getCustomerId());
            ps.setInt(3, o.getProductId());
            ps.setInt(4, o.getQuantity());
            ps.setString(5, o.getOrderStatus());
            ps.setString(6, o.getOrderNotes());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void updateStatus(int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE Orders SET OrderStatus = ? WHERE OrderId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public void update(Order o) throws SQLException {
        String sql = "UPDATE Orders SET CustomerId = ?, ProductId = ?, Quantity = ?, OrderStatus = ?, OrderNotes = ? WHERE OrderId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, o.getCustomerId());
            ps.setInt(2, o.getProductId());
            ps.setInt(3, o.getQuantity());
            ps.setString(4, o.getOrderStatus());
            ps.setString(5, o.getOrderNotes());
            ps.setInt(6, o.getOrderId());
            ps.executeUpdate();
        }
    }

    public void delete(int orderId) throws SQLException {
        String sql = "DELETE FROM Orders WHERE OrderId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("OrderId"));
        o.setOrderNumber(rs.getString("OrderNumber"));
        o.setCustomerId(rs.getInt("CustomerId"));
        o.setProductId(rs.getInt("ProductId"));
        o.setQuantity(rs.getInt("Quantity"));
        o.setOrderDate(rs.getTimestamp("OrderDate"));
        o.setOrderStatus(rs.getString("OrderStatus"));
        o.setOrderNotes(rs.getString("OrderNotes"));
        o.setCustomerName(rs.getString("CustomerName"));
        o.setCustomerPhone(rs.getString("CustomerPhone"));
        o.setProductName(rs.getString("ProductName"));
        o.setProductCode(rs.getString("ProductCode"));
        return o;
    }
}
