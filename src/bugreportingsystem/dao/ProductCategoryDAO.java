package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.ProductCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Product Categories.
 * Supports UC 03: Manage Product Categories (Add, Update, Delete, Search, and Linked Products check).
 */
public class ProductCategoryDAO {

    public List<ProductCategory> getAll() throws SQLException {
        List<ProductCategory> list = new ArrayList<>();
        String sql = "SELECT CategoryId, CategoryCode, CategoryName, Description, CreatedDate, Status FROM ProductCategories ORDER BY CategoryName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<ProductCategory> search(String keyword) throws SQLException {
        List<ProductCategory> list = new ArrayList<>();
        String sql = "SELECT CategoryId, CategoryCode, CategoryName, Description, CreatedDate, Status FROM ProductCategories "
                   + "WHERE CategoryCode LIKE ? OR CategoryName LIKE ? OR Description LIKE ? "
                   + "ORDER BY CategoryName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + (keyword != null ? keyword.trim() : "") + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public ProductCategory getById(int categoryId) throws SQLException {
        String sql = "SELECT CategoryId, CategoryCode, CategoryName, Description, CreatedDate, Status FROM ProductCategories WHERE CategoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public ProductCategory getByCode(String categoryCode) throws SQLException {
        String sql = "SELECT CategoryId, CategoryCode, CategoryName, Description, CreatedDate, Status FROM ProductCategories WHERE CategoryCode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryCode != null ? categoryCode.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public boolean codeExists(String categoryCode, int excludeCategoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ProductCategories WHERE CategoryCode = ? AND CategoryId <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryCode != null ? categoryCode.trim() : "");
            ps.setInt(2, excludeCategoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public int insert(ProductCategory cat) throws SQLException {
        String sql = "INSERT INTO ProductCategories (CategoryCode, CategoryName, Description, Status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cat.getCategoryCode() != null ? cat.getCategoryCode().trim() : "");
            ps.setString(2, cat.getCategoryName() != null ? cat.getCategoryName().trim() : "");
            ps.setString(3, cat.getDescription() != null ? cat.getDescription().trim() : null);
            ps.setString(4, cat.getStatus() != null ? cat.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(ProductCategory cat) throws SQLException {
        String sql = "UPDATE ProductCategories SET CategoryCode = ?, CategoryName = ?, Description = ?, Status = ? WHERE CategoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cat.getCategoryCode() != null ? cat.getCategoryCode().trim() : "");
            ps.setString(2, cat.getCategoryName() != null ? cat.getCategoryName().trim() : "");
            ps.setString(3, cat.getDescription() != null ? cat.getDescription().trim() : null);
            ps.setString(4, cat.getStatus() != null ? cat.getStatus() : "ACTIVE");
            ps.setInt(5, cat.getCategoryId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Checks how many products are linked to this category name.
     */
    public int countLinkedProducts(String categoryName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Products WHERE Category = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryName != null ? categoryName.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public boolean delete(int categoryId) throws SQLException {
        String sql = "DELETE FROM ProductCategories WHERE CategoryId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return ps.executeUpdate() > 0;
        }
    }

    private ProductCategory mapRow(ResultSet rs) throws SQLException {
        ProductCategory c = new ProductCategory();
        c.setCategoryId(rs.getInt("CategoryId"));
        c.setCategoryCode(rs.getString("CategoryCode"));
        c.setCategoryName(rs.getString("CategoryName"));
        c.setDescription(rs.getString("Description"));
        Timestamp ts = rs.getTimestamp("CreatedDate");
        if (ts != null) {
            c.setCreatedDate(ts.toLocalDateTime());
        }
        c.setStatus(rs.getString("Status"));
        return c;
    }
}
