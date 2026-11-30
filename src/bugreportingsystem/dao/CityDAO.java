package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.City;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Cities.
 */
public class CityDAO {

    public List<City> getAll() throws SQLException {
        List<City> list = new ArrayList<>();
        String sql = "SELECT CityId, CityCode, CityName, Region, Status FROM Cities ORDER BY CityName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public City getById(int cityId) throws SQLException {
        String sql = "SELECT CityId, CityCode, CityName, Region, Status FROM Cities WHERE CityId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cityId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int insert(City c) throws SQLException {
        String sql = "INSERT INTO Cities (CityCode, CityName, Region, Status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCityCode());
            ps.setString(2, c.getCityName());
            ps.setString(3, c.getRegion());
            ps.setString(4, c.getStatus() != null ? c.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void update(City c) throws SQLException {
        String sql = "UPDATE Cities SET CityCode = ?, CityName = ?, Region = ?, Status = ? WHERE CityId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCityCode());
            ps.setString(2, c.getCityName());
            ps.setString(3, c.getRegion());
            ps.setString(4, c.getStatus());
            ps.setInt(5, c.getCityId());
            ps.executeUpdate();
        }
    }

    public void delete(int cityId) throws SQLException {
        String sql = "DELETE FROM Cities WHERE CityId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cityId);
            ps.executeUpdate();
        }
    }

    private City mapRow(ResultSet rs) throws SQLException {
        City c = new City();
        c.setCityId(rs.getInt("CityId"));
        c.setCityCode(rs.getString("CityCode"));
        c.setCityName(rs.getString("CityName"));
        c.setRegion(rs.getString("Region"));
        c.setStatus(rs.getString("Status"));
        return c;
    }
}

