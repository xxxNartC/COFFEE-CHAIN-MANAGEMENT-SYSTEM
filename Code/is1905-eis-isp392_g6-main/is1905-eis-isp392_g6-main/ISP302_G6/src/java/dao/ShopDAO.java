package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Shop;
import service.JDBCUtils;

/**
 * DAO class for Shop operations
 */
public class ShopDAO {

    // XÓA: getAllShops() và getActiveShops() không được sử dụng trong controller
    // Chỉ dùng các method có phân trang

    /**
     * Lấy shop theo ID
     * Trả về thông tin chi tiết của một shop cụ thể
     * @param shopId ID của shop cần lấy
     * @return Shop object hoặc null nếu không tìm thấy
     */
    public Shop getShopById(int shopId) {
     String sql = "SELECT shopid, shopname, address, apiendpoint, apikey, description, status FROM \"Shop\" WHERE shopid = ?";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, shopId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setApiKey(rs.getString("apikey"));
                    shop.setDescription(rs.getString("description"));
                    shop.setStatus(rs.getString("status"));
                    return shop;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Thêm shop mới và gán cho user (transactional)
     * Thực hiện trong một transaction để đảm bảo tính toàn vẹn dữ liệu
     * @param shop Shop object cần thêm
     * @param userId ID của user được gán quyền sở hữu shop
     * @return ID của shop vừa tạo, hoặc -1 nếu thất bại
     */
    public int addShop(Shop shop, int userId) {
        String shopSql = "INSERT INTO \"Shop\" (shopname, address, apiendpoint, apikey, status) VALUES (?, ?, ?, ?, ?) RETURNING shopid";
        String userShopSql = "INSERT INTO \"UserShop\" (\"UserID\", \"ShopID\", \"IsPrimary\") VALUES (?, ?, ?) ON CONFLICT DO NOTHING";
        Connection conn = null;
        PreparedStatement shopPs = null;
        PreparedStatement userShopPs = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtils.getConnection();
            conn.setAutoCommit(false);

            // Debug: Log dữ liệu đầu vào
            System.out.println("ShopDAO.addShop: shopName=" + shop.getShopName() + ", address=" + shop.getAddress() + ", apiEndpoint=" + shop.getApiEndpoint() + ", userId=" + userId);

            shopPs = conn.prepareStatement(shopSql);
            shopPs.setString(1, shop.getShopName());
            shopPs.setString(2, shop.getAddress());
            shopPs.setString(3, shop.getApiEndpoint());
            shopPs.setString(4, shop.getApiKey());
            shopPs.setString(5, shop.getStatus());

            rs = shopPs.executeQuery();
            int shopId = -1;
            if (rs.next()) {
                shopId = rs.getInt(1);
                System.out.println("ShopDAO.addShop: shop inserted successfully, shopId=" + shopId);
            } else {
                System.err.println("ShopDAO.addShop: no shopId returned from INSERT");
                conn.rollback();
                return -1;
            }

            // Insert into UserShop
            userShopPs = conn.prepareStatement(userShopSql);
            userShopPs.setInt(1, userId);
            userShopPs.setInt(2, shopId);
            userShopPs.setBoolean(3, true); // default IsPrimary = true
            int userShopResult = userShopPs.executeUpdate();
            System.out.println("ShopDAO.addShop: UserShop insert result=" + userShopResult);

            conn.commit();
            System.out.println("ShopDAO.addShop: transaction committed successfully");
            return shopId;
        } catch (SQLException e) {
            System.err.println("ShopDAO.addShop: SQL Exception: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (shopPs != null) shopPs.close(); } catch (Exception e) {}
            try { if (userShopPs != null) userShopPs.close(); } catch (Exception e) {}
            try { if (conn != null) conn.setAutoCommit(true); conn.close(); } catch (Exception e) {}
        }
        return -1;
    }

    /**
     * Thêm shop mới (legacy, không gán user)
     * Phương thức cũ, chỉ thêm shop mà không gán quyền cho user
     * @param shop Shop object cần thêm
     * @return ID của shop vừa tạo, hoặc -1 nếu thất bại
     */
    public int addShop(Shop shop) {
        String sql = "INSERT INTO \"Shop\" (shopname, address, apiendpoint, apikey, status) VALUES (?, ?, ?, ?, ?) RETURNING shopid";
        try (Connection conn = JDBCUtils.getConnection();
              PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, shop.getShopName());
            ps.setString(2, shop.getAddress());
            ps.setString(3, shop.getApiEndpoint());
            ps.setString(4, shop.getApiKey());
            ps.setString(5, shop.getStatus());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Cập nhật thông tin shop hiện có
     * Thực hiện UPDATE vào bảng Shop với dữ liệu mới
     * @param shop Shop object chứa dữ liệu đã cập nhật
     * @return true nếu cập nhật thành công, false nếu ngược lại
     */
    public boolean updateShop(Shop shop) {
      String sql = "UPDATE \"Shop\" SET shopname = ?, address = ?, apiendpoint = ?, apikey = ?, status = ? WHERE shopid = ?";

        try (Connection conn = JDBCUtils.getConnection();
              PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, shop.getShopName());
            ps.setString(2, shop.getAddress());
            ps.setString(3, shop.getApiEndpoint());
            ps.setString(4, shop.getApiKey());
            ps.setString(5, shop.getStatus());
            ps.setInt(6, shop.getShopID());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // XÓA: Không có chức năng xóa shop, chỉ có toggle status Active/Inactive

    // XÓA: Hàm countShops() không có tham số bị trùng với countShops(boolean showAll)
    // Chỉ giữ lại version có tham số showAll

    // XÓA: searchShopsByName() không được sử dụng trong controller
    // Chỉ dùng searchShopsWithPagination() và searchShopsForUserWithPagination()

    /**
     * Kiểm tra API endpoint đã tồn tại chưa
     * Đảm bảo tính duy nhất của API endpoint trong hệ thống
     * @param apiEndpoint API endpoint cần kiểm tra
     * @return true nếu đã tồn tại, false nếu ngược lại
     */
    public boolean apiEndpointExists(String apiEndpoint) {
        String sql = "SELECT 1 FROM \"Shop\" WHERE apiendpoint = ? LIMIT 1";
        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, apiEndpoint);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Lấy danh sách shops mà user có quyền truy cập thông qua bảng UserShop (many-to-many)
     * Sử dụng JOIN với bảng "UserShop" với các cột được quote "UserID" và "ShopID" (theo db11-10.sql)
     * @param userId ID của user
     * @return Danh sách shops mà user có quyền truy cập
     */
    public List<Shop> getShopsForUser(int userId) {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT s.shopid, s.shopname, s.address, s.apiendpoint, s.apikey, s.status "
                   + "FROM \"Shop\" s "
                   + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                   + "WHERE us.\"UserID\" = ? ORDER BY s.shopname";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                   
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            // If the UserShop table/columns don't exist or another SQL error occurs,
            // print stacktrace and return empty list. Higher-level service can fallback if needed.
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * Lấy shops của user với phân trang
     * Sử dụng LIMIT và OFFSET để tối ưu performance
     * @param userId ID của user
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @return Danh sách shops của user trên trang hiện tại
     */
    public List<Shop> getShopsForUserWithPagination(int userId, int page, int pageSize) {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT s.shopid, s.shopname, s.address, s.apiendpoint, s.apikey, s.status "
                   + "FROM \"Shop\" s "
                   + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                   + "WHERE us.\"UserID\" = ? ORDER BY s.shopname LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * Đếm số lượng shops mà user có quyền truy cập
     * Dùng để tính toán phân trang và thống kê
     * @param userId ID của user
     * @return Số lượng shops mà user có thể truy cập
     */
    public int countShopsForUser(int userId) {
        String sql = "SELECT COUNT(*) FROM \"Shop\" s "
                   + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                   + "WHERE us.\"UserID\" = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean insertUserShop(int userId, int shopId) {
        String sql = "INSERT INTO \"UserShop\" (\"UserID\", \"ShopID\") VALUES (?, ?)";
        
        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ps.setInt(2, shopId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Lấy danh sách shops với phân trang
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @param showAll true: hiển thị tất cả shops, false: chỉ hiển thị shops active
     * @return Danh sách shops trên trang hiện tại
     */
    public List<Shop> getShopsWithPagination(int page, int pageSize, boolean showAll) {
        List<Shop> shops = new ArrayList<>();
        String sql = showAll
            ? "SELECT shopid, shopname, address, apiendpoint, apikey, status FROM \"Shop\" ORDER BY shopid LIMIT ? OFFSET ?"
            : "SELECT shopid, shopname, address, apiendpoint, apikey, status FROM \"Shop\" WHERE status = 'Active' ORDER BY shopid LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * Lấy danh sách shops ACTIVE của user với phân trang
     * Chỉ lấy shops có status = 'Active' mà user có quyền truy cập
     * @param userId ID của user
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @return Danh sách shops active của user trên trang hiện tại
     */
    public List<Shop> getActiveShopsForUserWithPagination(int userId, int page, int pageSize) {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT s.shopid, s.shopname, s.address, s.apiendpoint, s.apikey, s.status "
                    + "FROM \"Shop\" s "
                    + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                    + "WHERE us.\"UserID\" = ? AND s.status = 'Active' ORDER BY s.shopname LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * Đếm số lượng shops ACTIVE mà user có quyền truy cập
     * Dùng để tính toán phân trang cho shops active của user
     * @param userId ID của user
     * @return Số lượng shops active mà user có thể truy cập
     */
    public int countActiveShopsForUser(int userId) {
        String sql = "SELECT COUNT(*) FROM \"Shop\" s "
                    + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                    + "WHERE us.\"UserID\" = ? AND s.status = 'Active'";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Shop> getInactiveShopsForUserWithPagination(int userId, int page, int pageSize) {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT s.shopid, s.shopname, s.address, s.apiendpoint, s.apikey, s.status FROM \"Shop\" s "
                    + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                    + "WHERE us.\"UserID\" = ? AND s.status = 'Inactive' ORDER BY s.shopname LIMIT ? OFFSET ?";
        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setApiKey(rs.getString("apikey"));
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    public int countInactiveShopsForUser(int userId) {
        String sql = "SELECT COUNT(*) FROM \"Shop\" s "
                    + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                    + "WHERE us.\"UserID\" = ? AND s.status = 'Inactive'";
        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get search shops with pagination
     * @param searchTerm Search term for shop name
     * @param page Current page (1-based)
     * @param pageSize Number of items per page
     * @return List of shops matching search term for the current page
     */
    public List<Shop> searchShopsWithPagination(String searchTerm, int page, int pageSize) {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT shopid, shopname, address, apiendpoint, apikey, status FROM \"Shop\" WHERE LOWER(shopname) LIKE LOWER(?) ORDER BY shopid LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + searchTerm.trim() + "%");
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * Search shops for user with pagination
     * @param userId User ID
     * @param searchTerm Search term for shop name
     * @param page Current page (1-based)
     * @param pageSize Number of items per page
     * @return List of shops matching search term for the user on the current page
     */
    public List<Shop> searchShopsForUserWithPagination(int userId, String searchTerm, int page, int pageSize) {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT s.shopid, s.shopname, s.address, s.apiendpoint, s.apikey, s.status "
                   + "FROM \"Shop\" s "
                   + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                   + "WHERE us.\"UserID\" = ? AND LOWER(s.shopname) LIKE LOWER(?) ORDER BY s.shopname LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, "%" + searchTerm.trim() + "%");
            ps.setInt(3, pageSize);
            ps.setInt(4, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Shop shop = new Shop();
                    shop.setShopID(rs.getInt("shopid"));
                    shop.setShopName(rs.getString("shopname"));
                    shop.setAddress(rs.getString("address"));
                    shop.setApiEndpoint(rs.getString("apiendpoint"));
                    shop.setStatus(rs.getString("status"));
                    shops.add(shop);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * Count search shops for user
     * @param userId User ID
     * @param searchTerm Search term for shop name
     * @return Number of shops matching search term for the user
     */
    public int countSearchShopsForUser(int userId, String searchTerm) {
        String sql = "SELECT COUNT(*) FROM \"Shop\" s "
                   + "JOIN \"UserShop\" us ON us.\"ShopID\" = s.shopid "
                   + "WHERE us.\"UserID\" = ? AND LOWER(s.shopname) LIKE LOWER(?)";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, "%" + searchTerm.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Count total shops
     * @param showAll If true, count all shops; if false, count only active shops
     * @return Total number of shops
     */
    public int countShops(boolean showAll) {
        String sql = showAll
            ? "SELECT COUNT(*) FROM \"Shop\""
            : "SELECT COUNT(*) FROM \"Shop\" WHERE status = 'Active'";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Count search shops
     * @param searchTerm Search term for shop name
     * @return Total number of shops matching search term
     */
    public int countSearchShops(String searchTerm) {
        String sql = "SELECT COUNT(*) FROM \"Shop\" WHERE LOWER(shopname) LIKE LOWER(?)";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + searchTerm.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Kiểm tra tên shop đã tồn tại chưa
     * @param shopName Tên shop cần kiểm tra
     * @return true nếu đã tồn tại, false nếu ngược lại
     */
    public boolean isShopNameExists(String shopName) {
        return isShopNameExists(shopName, -1); // Không loại trừ shop nào
    }

    /**
     * Kiểm tra tên shop đã tồn tại chưa (có thể loại trừ một shop cụ thể)
     * @param shopName Tên shop cần kiểm tra
     * @param excludeShopId ID shop cần loại trừ khỏi kiểm tra (dùng cho update)
     * @return true nếu đã tồn tại, false nếu ngược lại
     */
    public boolean isShopNameExists(String shopName, int excludeShopId) {
        String sql = excludeShopId > 0
            ? "SELECT COUNT(*) FROM \"Shop\" WHERE LOWER(shopname) = LOWER(?) AND shopid != ?"
            : "SELECT COUNT(*) FROM \"Shop\" WHERE LOWER(shopname) = LOWER(?)";

        try (Connection conn = JDBCUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, shopName.trim());
            if (excludeShopId > 0) {
                ps.setInt(2, excludeShopId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}