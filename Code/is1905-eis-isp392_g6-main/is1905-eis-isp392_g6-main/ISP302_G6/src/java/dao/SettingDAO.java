/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.util.ArrayList;
import java.util.List;
import model.Setting;
import service.JDBCUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author DELL
 */
public class SettingDAO {

    public static List<Setting> getSettingsByType(String settingType) {
        List<Setting> settings = new ArrayList<>();
        // Tên bảng PascalCase, tên cột chữ thường
        String sql = "SELECT * FROM \"Setting\" WHERE settingtype = ? AND status = 'Active' ORDER BY settingvalue ASC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, settingType);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Setting setting = new Setting();
                    // Sửa lại tên cột thành chữ thường khi đọc dữ liệu
                    setting.setSettingID(rs.getInt("settingid"));
                    setting.setSettingType(rs.getString("settingtype"));
                    setting.setSettingValue(rs.getString("settingvalue"));
                    setting.setDescription(rs.getString("description"));
                    setting.setStatus(rs.getString("status"));
                    settings.add(setting);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return settings;
    }

    public static void main(String[] args) {
        // Khởi tạo đối tượng DAO
        SettingDAO settingDAO = new SettingDAO();

        System.out.println("--- Bắt đầu kiểm tra hàm getSettingsByType ---");

        // Loại setting chúng ta muốn kiểm tra, ví dụ: 'UNIT'
        String typeToTest = "UNIT";
        System.out.println("\nĐang thử lấy tất cả các setting có type = '" + typeToTest + "'...");

        try {
            // Gọi hàm chức năng
            List<Setting> result = settingDAO.getSettingsByType(typeToTest);

            // Kiểm tra kết quả
            if (result != null) {
                System.out.println("✅ THÀNH CÔNG! Hàm đã chạy mà không gây ra lỗi.");
                System.out.println("  -> Tìm thấy: " + result.size() + " bản ghi (đúng như mong đợi trên DB trống).");
            } else {
                System.out.println("❌ THẤT BẠI! Hàm trả về giá trị null.");
            }

        } catch (Exception e) {
            System.err.println("❌ ĐÃ XẢY RA LỖI KHI THỰC THI HÀM:");
            e.printStackTrace();
        }

        System.out.println("\n--- Kết thúc kiểm tra ---");
    }

    public List<Setting> getAllSettings() {
        List<Setting> settings = new ArrayList<>();
        String sql = "SELECT * FROM \"Setting\" ORDER BY SettingID ASC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Setting setting = new Setting();
                setting.setSettingID(rs.getInt("SettingID"));
                setting.setSettingType(rs.getString("SettingType"));
                setting.setSettingValue(rs.getString("SettingValue"));
                setting.setDescription(rs.getString("Description"));
                setting.setStatus(rs.getString("Status"));
                settings.add(setting);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return settings;
    }

    public Setting getSettingById(int id) {
        Setting setting = null;
        String sql = "SELECT * FROM \"Setting\" WHERE SettingID = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    setting = new Setting();
                    setting.setSettingID(rs.getInt("SettingID"));
                    setting.setSettingType(rs.getString("SettingType"));
                    setting.setSettingValue(rs.getString("SettingValue"));
                    setting.setDescription(rs.getString("Description"));
                    setting.setStatus(rs.getString("Status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return setting;
    }

    public boolean createSetting(Setting setting) {
        String sql = "INSERT INTO \"Setting\" (SettingType, SettingValue, Description, Status) VALUES (?, ?, ?, ?)";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, setting.getSettingType());
            ps.setString(2, setting.getSettingValue());
            ps.setString(3, setting.getDescription());
            ps.setString(4, setting.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateSetting(Setting setting) {
        String sql = "UPDATE \"Setting\" SET SettingValue = ?, Description = ?, Status = ? WHERE SettingID = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, setting.getSettingValue());
            ps.setString(2, setting.getDescription());
            ps.setString(3, setting.getStatus());
            ps.setInt(4, setting.getSettingID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getDistinctTypes() {
        List<String> types = new ArrayList<>();
        String sql = "SELECT DISTINCT SettingType FROM \"Setting\"";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                types.add(rs.getString("SettingType"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return types;
    }

    public List<Setting> searchSettingsByValue(String valuePattern) {
        List<Setting> settings = new ArrayList<>();
        if (valuePattern == null) {
            valuePattern = "";
        }
        String sql = "SELECT * FROM \"Setting\" WHERE settingvalue ILIKE ? ORDER BY settingtype, settingvalue";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + valuePattern.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Setting setting = new Setting();
                    setting.setSettingID(rs.getInt("settingid"));
                    setting.setSettingType(rs.getString("settingtype"));
                    setting.setSettingValue(rs.getString("settingvalue"));
                    setting.setDescription(rs.getString("description"));
                    setting.setStatus(rs.getString("status"));
                    settings.add(setting);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return settings;
    }

    public boolean existsByValueAndType(String value, String type, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM \"Setting\" WHERE LOWER(settingvalue) = LOWER(?) AND settingtype = ?";
        if (excludeId != null) {
            sql += " AND settingid != ?";
        }

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, value.trim());
            ps.setString(2, type);
            if (excludeId != null) {
                ps.setInt(3, excludeId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return false;
    }

    public boolean toggleSettingStatus(int settingId) {
        String sql = "UPDATE \"Setting\" SET Status = CASE WHEN Status = 'Active' THEN 'Inactive' ELSE 'Active' END WHERE SettingID = ?";
        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, settingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return false;
    }

}
