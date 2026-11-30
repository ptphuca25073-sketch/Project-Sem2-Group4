package bugreportingsystem.dao;

import bugreportingsystem.db.DBConnection;
import bugreportingsystem.model.ServiceCenter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Service Centers.
 */
public class ServiceCenterDAO {

    public List<ServiceCenter> getAll() throws SQLException {
        List<ServiceCenter> list = new ArrayList<>();
        String sql = "SELECT sc.CenterId, sc.CenterCode, sc.CenterName, sc.CityId, sc.Address, "
                + "sc.Phone, sc.Email, sc.ManagerName, sc.Status, "
                + "c.CityName, c.CityCode "
                + "FROM ServiceCenters sc "
                + "JOIN Cities c ON sc.CityId = c.CityId "
                + "ORDER BY sc.CenterId DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<ServiceCenter> getByCityId(int cityId) throws SQLException {
        List<ServiceCenter> list = new ArrayList<>();
        String sql = "SELECT sc.CenterId, sc.CenterCode, sc.CenterName, sc.CityId, sc.Address, "
                + "sc.Phone, sc.Email, sc.ManagerName, sc.Status, "
                + "c.CityName, c.CityCode "
                + "FROM ServiceCenters sc "
                + "JOIN Cities c ON sc.CityId = c.CityId "
                + "WHERE sc.CityId = ? "
                + "ORDER BY sc.CenterName";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cityId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(ServiceCenter sc) throws SQLException {
        String sql = "INSERT INTO ServiceCenters (CenterCode, CenterName, CityId, Address, Phone, Email, ManagerName, Status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sc.getCenterCode());
            ps.setString(2, sc.getCenterName());
            ps.setInt(3, sc.getCityId());
            ps.setString(4, sc.getAddress());
            ps.setString(5, sc.getPhone());
            ps.setString(6, sc.getEmail());
            ps.setString(7, sc.getManagerName());
            ps.setString(8, sc.getStatus() != null ? sc.getStatus() : "ACTIVE");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public void update(ServiceCenter sc) throws SQLException {
        String sql = "UPDATE ServiceCenters SET CenterCode = ?, CenterName = ?, CityId = ?, "
                + "Address = ?, Phone = ?, Email = ?, ManagerName = ?, Status = ? WHERE CenterId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sc.getCenterCode());
            ps.setString(2, sc.getCenterName());
            ps.setInt(3, sc.getCityId());
            ps.setString(4, sc.getAddress());
            ps.setString(5, sc.getPhone());
            ps.setString(6, sc.getEmail());
            ps.setString(7, sc.getManagerName());
            ps.setString(8, sc.getStatus());
            ps.setInt(9, sc.getCenterId());
            ps.executeUpdate();
        }
    }

    public void delete(int centerId) throws SQLException {
        String sql = "DELETE FROM ServiceCenters WHERE CenterId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, centerId);
            ps.executeUpdate();
        }
    }

    private ServiceCenter mapRow(ResultSet rs) throws SQLException {
        ServiceCenter sc = new ServiceCenter();
        sc.setCenterId(rs.getInt("CenterId"));
        sc.setCenterCode(rs.getString("CenterCode"));
        sc.setCenterName(rs.getString("CenterName"));
        sc.setCityId(rs.getInt("CityId"));
        sc.setAddress(rs.getString("Address"));
        sc.setPhone(rs.getString("Phone"));
        sc.setEmail(rs.getString("Email"));
        sc.setManagerName(rs.getString("ManagerName"));
        sc.setStatus(rs.getString("Status"));
        sc.setCityName(rs.getString("CityName"));
        sc.setCityCode(rs.getString("CityCode"));
        return sc;
    }
}

