package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Products.
 */
public class ProductDAO {

    public List<Product> getAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT ProductId, ProductCode, ProductName, Category, Features, WarrantyMonths, UnitPrice FROM Products ORDER BY ProductName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Product> search(String keyword) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT ProductId, ProductCode, ProductName, Category, Features, WarrantyMonths, UnitPrice FROM Products "
                   + "WHERE ProductCode LIKE ? OR ProductName LIKE ? OR Category LIKE ? OR Features LIKE ? "
                   + "ORDER BY ProductName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + (keyword != null ? keyword.trim() : "") + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean codeExists(String productCode, int excludeProductId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Products WHERE ProductCode = ? AND ProductId <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productCode != null ? productCode.trim() : "");
            ps.setInt(2, excludeProductId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public Product getById(int productId) throws SQLException {
        String sql = "SELECT ProductId, ProductCode, ProductName, Category, Features, WarrantyMonths, UnitPrice FROM Products WHERE ProductId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Product getByCodeOrName(String code, String name) throws SQLException {
        String sql = "SELECT ProductId, ProductCode, ProductName, Category, Features, WarrantyMonths, UnitPrice FROM Products WHERE (ProductCode = ? AND ? <> '') OR (ProductName = ? AND ? <> '')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code != null ? code.trim() : "");
            ps.setString(2, code != null ? code.trim() : "");
            ps.setString(3, name != null ? name.trim() : "");
            ps.setString(4, name != null ? name.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int insert(Product p) throws SQLException {
        String sql = "INSERT INTO Products (ProductCode, ProductName, Category, Features, WarrantyMonths, UnitPrice) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getProductCode());
            ps.setString(2, p.getProductName());
            ps.setString(3, p.getCategory());
            ps.setString(4, p.getFeatures());
            ps.setInt(5, p.getWarrantyMonths());
            ps.setBigDecimal(6, p.getUnitPrice());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Product p) throws SQLException {
        String sql = "UPDATE Products SET ProductCode = ?, ProductName = ?, Category = ?, Features = ?, WarrantyMonths = ?, UnitPrice = ? WHERE ProductId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getProductCode());
            ps.setString(2, p.getProductName());
            ps.setString(3, p.getCategory());
            ps.setString(4, p.getFeatures());
            ps.setInt(5, p.getWarrantyMonths());
            ps.setBigDecimal(6, p.getUnitPrice());
            ps.setInt(7, p.getProductId());
            return ps.executeUpdate() > 0;
        }
    }

    public int countLinkedOrders(int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Orders WHERE ProductId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean delete(int productId) throws SQLException {
        String sql = "DELETE FROM Products WHERE ProductId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("ProductId"));
        p.setProductCode(rs.getString("ProductCode"));
        p.setProductName(rs.getString("ProductName"));
        p.setCategory(rs.getString("Category"));
        p.setFeatures(rs.getString("Features"));
        p.setWarrantyMonths(rs.getInt("WarrantyMonths"));
        p.setUnitPrice(rs.getBigDecimal("UnitPrice"));
        return p;
    }
}
