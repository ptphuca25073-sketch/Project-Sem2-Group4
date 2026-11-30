package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Spare Parts & Components.
 */
public class ComponentDAO {

    public List<Component> getAll() throws SQLException {
        List<Component> list = new ArrayList<>();
        String sql = "SELECT * FROM Components ORDER BY ComponentId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Component getById(int componentId) throws SQLException {
        String sql = "SELECT * FROM Components WHERE ComponentId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, componentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Component> search(String keyword, String brand, String supplier) throws SQLException {
        List<Component> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Components WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (ComponentCode LIKE ? OR ComponentName LIKE ? OR Category LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (brand != null && !brand.trim().isEmpty() && !brand.equalsIgnoreCase("All Brands")) {
            sql.append("AND Brand = ? ");
            params.add(brand.trim());
        }
        if (supplier != null && !supplier.trim().isEmpty() && !supplier.equalsIgnoreCase("All Suppliers")) {
            sql.append("AND Supplier = ? ");
            params.add(supplier.trim());
        }

        sql.append("ORDER BY ComponentId DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<String> getAllBrands() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT Brand FROM Components WHERE Brand IS NOT NULL AND Brand <> '' ORDER BY Brand ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("Brand"));
            }
        }
        return list;
    }

    public List<String> getAllSuppliers() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT Supplier FROM Components WHERE Supplier IS NOT NULL AND Supplier <> '' ORDER BY Supplier ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("Supplier"));
            }
        }
        return list;
    }

    public int insert(Component c) throws SQLException {
        String sql = "INSERT INTO Components (ComponentCode, ComponentName, Category, Brand, Supplier, QuantityInStock, UnitPrice, WarrantyMonths, Status, Description) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getComponentCode());
            ps.setString(2, c.getComponentName());
            ps.setString(3, c.getCategory());
            ps.setString(4, c.getBrand());
            ps.setString(5, c.getSupplier());
            ps.setInt(6, c.getQuantityInStock());
            ps.setBigDecimal(7, c.getUnitPrice());
            ps.setInt(8, c.getWarrantyMonths());
            ps.setString(9, c.getStatus() != null ? c.getStatus() : "ACTIVE");
            ps.setString(10, c.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(Component c) throws SQLException {
        String sql = "UPDATE Components SET ComponentCode=?, ComponentName=?, Category=?, Brand=?, Supplier=?, "
                   + "QuantityInStock=?, UnitPrice=?, WarrantyMonths=?, Status=?, Description=? WHERE ComponentId=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getComponentCode());
            ps.setString(2, c.getComponentName());
            ps.setString(3, c.getCategory());
            ps.setString(4, c.getBrand());
            ps.setString(5, c.getSupplier());
            ps.setInt(6, c.getQuantityInStock());
            ps.setBigDecimal(7, c.getUnitPrice());
            ps.setInt(8, c.getWarrantyMonths());
            ps.setString(9, c.getStatus());
            ps.setString(10, c.getDescription());
            ps.setInt(11, c.getComponentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int componentId) throws SQLException {
        String sql = "DELETE FROM Components WHERE ComponentId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, componentId);
            return ps.executeUpdate() > 0;
        }
    }

    private Component mapRow(ResultSet rs) throws SQLException {
        Component c = new Component();
        c.setComponentId(rs.getInt("ComponentId"));
        c.setComponentCode(rs.getString("ComponentCode"));
        c.setComponentName(rs.getString("ComponentName"));
        c.setCategory(rs.getString("Category"));
        c.setBrand(rs.getString("Brand"));
        c.setSupplier(rs.getString("Supplier"));
        c.setQuantityInStock(rs.getInt("QuantityInStock"));
        c.setUnitPrice(rs.getBigDecimal("UnitPrice"));
        c.setWarrantyMonths(rs.getInt("WarrantyMonths"));
        c.setStatus(rs.getString("Status"));
        c.setDescription(rs.getString("Description"));
        return c;
    }
}

