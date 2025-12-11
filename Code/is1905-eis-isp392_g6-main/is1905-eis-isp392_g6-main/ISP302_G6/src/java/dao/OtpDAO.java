package dao;

import java.sql.*;
import java.time.Instant;
import model.Otp;
import service.JDBCUtils;
import service.StringUtils;

/**
 * Data Access Object cho OTP - xử lý các thao tác database liên quan đến OTP
 */
public class OtpDAO {

    /**
     * Tạo một OTP mới trong database
     * @param userId ID người dùng
     * @param otpCode Mã OTP
     * @param expiresAt Thời điểm hết hạn
     * @return true nếu tạo thành công
     */
    public boolean createOtp(int userId, String otpCode, Instant expiresAt) {
        if (StringUtils.isNullOrEmpty(otpCode) || expiresAt == null) {
            return false;
        }

        String sql = "INSERT INTO \"OTP\" (userid, otpcode, expiresat) VALUES (?, ?, ?)";

        try (Connection conn = JDBCUtils.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, otpCode);
            ps.setTimestamp(3, Timestamp.from(expiresAt));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi khi tạo OTP: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tìm OTP hợp lệ (chưa sử dụng và chưa hết hạn) cho user
     * @param userId ID người dùng
     * @param otpCode Mã OTP cần kiểm tra
     * @return Otp object nếu tìm thấy và hợp lệ, null nếu không
     */
    public Otp findValidOtp(int userId, String otpCode) {
        if (StringUtils.isNullOrEmpty(otpCode)) {
            return null;
        }

        String sql = "SELECT otpid, userid, otpcode, createdat, expiresat, isused, usedat " +
                    "FROM \"OTP\" " +
                    "WHERE userid = ? AND otpcode = ? AND isused = FALSE AND expiresat > NOW() " +
                    "ORDER BY createdat DESC LIMIT 1";

        try (Connection conn = JDBCUtils.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, otpCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOtp(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi khi tìm OTP hợp lệ: " + e.getMessage());
        }

        return null;
    }

    /**
     * Đánh dấu OTP đã được sử dụng
     * @param otpId ID của OTP
     * @return true nếu cập nhật thành công
     */
    public boolean markOtpAsUsed(int otpId) {
        String sql = "UPDATE \"OTP\" SET isused = TRUE, usedat = NOW() WHERE otpid = ?";

        try (Connection conn = JDBCUtils.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, otpId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi khi đánh dấu OTP đã sử dụng: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa tất cả OTP cũ đã hết hạn hoặc đã sử dụng của user
     * @param userId ID người dùng
     * @return số lượng OTP đã xóa
     */
    public int cleanupExpiredOtps(int userId) {
        String sql = "DELETE FROM \"OTP\" WHERE userid = ? AND (expiresat < NOW() OR isused = TRUE)";

        try (Connection conn = JDBCUtils.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Lỗi khi dọn dẹp OTP hết hạn: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Tìm user bằng email và tạo OTP mới
     * @param email Email người dùng
     * @param otpCode Mã OTP
     * @param expiresAt Thời điểm hết hạn
     * @return true nếu tạo thành công
     */
    public boolean createOtpByEmail(String email, String otpCode, Instant expiresAt) {
        if (StringUtils.isNullOrEmpty(email) || StringUtils.isNullOrEmpty(otpCode) || expiresAt == null) {
            return false;
        }

        // Tìm userId từ email
        String findUserSql = "SELECT userid FROM \"User\" WHERE email = ? AND status = 'Active'";
        String insertOtpSql = "INSERT INTO \"OTP\" (userid, otpcode, expiresat) VALUES (?, ?, ?)";

        try (Connection conn = JDBCUtils.getConnection()) {
            // Tìm user ID
            int userId = -1;
            try (PreparedStatement ps = conn.prepareStatement(findUserSql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getInt("userid");
                    } else {
                        return false; // User không tồn tại
                    }
                }
            }

            // Dọn dẹp OTP cũ trước khi tạo mới
            cleanupExpiredOtps(userId);

            // Tạo OTP mới
            try (PreparedStatement ps = conn.prepareStatement(insertOtpSql)) {
                ps.setInt(1, userId);
                ps.setString(2, otpCode);
                ps.setTimestamp(3, Timestamp.from(expiresAt));
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.err.println("Lỗi khi tạo OTP bằng email: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xác thực OTP bằng email
     * @param email Email người dùng
     * @param otpCode Mã OTP
     * @return Otp object nếu hợp lệ, null nếu không
     */
    public Otp validateOtpByEmail(String email, String otpCode) {
        if (StringUtils.isNullOrEmpty(email) || StringUtils.isNullOrEmpty(otpCode)) {
            return null;
        }

        String sql = "SELECT o.otpid, o.userid, o.otpcode, o.createdat, o.expiresat, o.isused, o.usedat " +
                    "FROM \"OTP\" o " +
                    "JOIN \"User\" u ON u.userid = o.userid " +
                    "WHERE u.email = ? AND o.otpcode = ? AND o.isused = FALSE AND o.expiresat > NOW() " +
                    "ORDER BY o.createdat DESC LIMIT 1";

        try (Connection conn = JDBCUtils.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, otpCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOtp(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi khi xác thực OTP bằng email: " + e.getMessage());
        }

        return null;
    }

    /**
     * Map ResultSet thành Otp object
     */
    private Otp mapResultSetToOtp(ResultSet rs) throws SQLException {
        Otp otp = new Otp();
        otp.setOtpId(rs.getInt("otpid"));
        otp.setUserId(rs.getInt("userid"));
        otp.setOtpCode(rs.getString("otpcode"));
        
        Timestamp createdAt = rs.getTimestamp("createdat");
        if (createdAt != null) {
            otp.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp expiresAt = rs.getTimestamp("expiresat");
        if (expiresAt != null) {
            otp.setExpiresAt(expiresAt.toLocalDateTime());
        }
        
        otp.setUsed(rs.getBoolean("isused"));
        
        Timestamp usedAt = rs.getTimestamp("usedat");
        if (usedAt != null) {
            otp.setUsedAt(usedAt.toLocalDateTime());
        }
        
        return otp;
    }

    /**
     * Kiểm tra xem có OTP nào được tạo gần đây (trong vòng X phút) cho email này không
     * @param email Email người dùng  
     * @param minutesAgo Số phút trước đó để kiểm tra
     * @return true nếu có OTP gần đây, false nếu không
     */
    public boolean hasRecentOtpByEmail(String email, int minutesAgo) {
        if (StringUtils.isNullOrEmpty(email) || minutesAgo <= 0) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM \"OTP\" o " +
                    "JOIN \"User\" u ON u.userid = o.userid " +
                    "WHERE u.email = ? AND o.createdat > NOW() - INTERVAL '" + minutesAgo + " minutes'";

        try (Connection conn = JDBCUtils.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi khi kiểm tra OTP gần đây: " + e.getMessage());
        }

        return false;
    }
}