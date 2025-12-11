package service;

import dao.ShopDAO;
import java.util.List;
import model.Shop;
import model.ShopStatistics;

/**
 * Service xử lý logic nghiệp vụ cho Shop management
 * Cung cấp các phương thức để quản lý cửa hàng, tìm kiếm, phân trang
 */
public class ShopService {
    private ShopDAO shopDAO;

    public ShopService() {
        this.shopDAO = new ShopDAO();
    }

    // XÓA: getAllShops() và getActiveShops() không được sử dụng trong controller
    // Chỉ dùng các method có phân trang

    /**
     * Lấy shop theo ID
     * @param shopId ID của shop
     * @return Shop object hoặc null nếu không tìm thấy
     */
    public Shop getShopById(int shopId) {
        return shopDAO.getShopById(shopId);
    }

    /**
     * Tạo shop mới với validation
     * @param shop Shop object cần tạo
     * @param userId ID của user tạo shop
     * @return Shop ID nếu thành công, -1 nếu thất bại
     */
    public int createShop(Shop shop, int userId) {
        // Validate cơ bản
        if (shop == null) {
            System.err.println("ShopService.createShop: shop is null");
            return -1;
        }

        if (shop.getShopName() == null || shop.getShopName().trim().isEmpty()) {
            System.err.println("ShopService.createShop: shopName is null or empty");
            return -1;
        }

        if (shop.getAddress() == null || shop.getAddress().trim().isEmpty()) {
            System.err.println("ShopService.createShop: address is null or empty");
            return -1;
        }

        if (shop.getApiEndpoint() == null || shop.getApiEndpoint().trim().isEmpty()) {
            System.err.println("ShopService.createShop: apiEndpoint is null or empty");
            return -1;
        }

        // Set trạng thái mặc định nếu không được cung cấp
        if (shop.getStatus() == null || shop.getStatus().trim().isEmpty()) {
            shop.setStatus("Active");
        }

        // Set description mặc định nếu không có
        if (shop.getDescription() == null) {
            shop.setDescription("");
        }

        // Kiểm tra tên shop trùng lặp
        if (isShopNameExists(shop.getShopName().trim())) {
            System.err.println("ShopService.createShop: shop name already exists: " + shop.getShopName());
            return -2; // Mã lỗi riêng cho trùng tên
        }

        System.out.println("ShopService.createShop: calling shopDAO.addShop with shop=" + shop.getShopName() + ", userId=" + userId);
        int result = shopDAO.addShop(shop, userId);
        System.out.println("ShopService.createShop: shopDAO.addShop returned: " + result);

        return result;
    }

    /**
     * Tạo unique API endpoint dựa trên username, shopName và userId.
     * Format: {username}-{shopSlug}-{randomSuffix}-{userId}
     */
    public String generateUniqueApiEndpoint(String username, String shopName, int userId) {
        if (username == null) username = "user" + userId;
        if (shopName == null) shopName = "shop";

        // Slugify username và shopName: lowercase, alphanumeric và hyphens
        String slugUser = username.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        String slugShop = shopName.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        ShopDAO dao = new ShopDAO();
        String candidate = null;
        int attempt = 0;
        while (attempt < 10) {
            String rand = Long.toString(Math.abs((long) (Math.random() * 89999L) + 10000L));
            candidate = String.format("%s-%s-%s-%d", slugUser, slugShop, rand, userId);
            // Đảm bảo không có dấu gạch ngang liên tiếp
            candidate = candidate.replaceAll("-+", "-");
            if (!dao.apiEndpointExists(candidate)) {
                return candidate;
            }
            attempt++;
        }

        // Phương án cuối cùng: thêm timestamp
        candidate = String.format("%s-%s-%d", slugUser, slugShop, System.currentTimeMillis());
        return candidate;
    }

    /**
     * Cập nhật shop hiện có với validation
     * @param shop Shop object với dữ liệu đã cập nhật
     * @return true nếu cập nhật thành công, false nếu ngược lại
     */
    public boolean updateShop(Shop shop) {
        if (shop == null || shop.getShopID() <= 0) {
            return false;
        }

        Shop existingShop = shopDAO.getShopById(shop.getShopID());
        if (existingShop == null) {
            return false;
        }

        String normalizedName = shop.getShopName() != null ? shop.getShopName().trim() : "";
        if (normalizedName.isEmpty()) {
            return false;
        }

        if (shopDAO.isShopNameExists(normalizedName, shop.getShopID())) {
            return false;
        }

        shop.setShopName(normalizedName);
        shop.setApiEndpoint(existingShop.getApiEndpoint());

        String normalizedAddress = shop.getAddress() != null ? shop.getAddress().trim() : "";
        if (normalizedAddress.isEmpty()) {
            normalizedAddress = existingShop.getAddress();
        }
        shop.setAddress(normalizedAddress);


        String status = shop.getStatus();
        if (!"Active".equals(status) && !"Inactive".equals(status)) {
            shop.setStatus(existingShop.getStatus());
        }

        return shopDAO.updateShop(shop);
    }

    // XÓA: Không có chức năng xóa shop, chỉ có toggle status Active/Inactive

    // XÓA: searchShops() không được sử dụng trong controller
    // Chỉ dùng searchShopsWithPagination() và searchShopsForUserWithPagination()

    /**
     * Lấy danh sách shops được liên kết với user thông qua bảng UserShop
     * Một user có thể sở hữu nhiều shops và truy cập nhiều shops khác
     * @param userId ID của user
     * @return Danh sách shops mà user có quyền truy cập
     */
    public List<Shop> getShopsForUser(int userId) {
        return shopDAO.getShopsForUser(userId);
    }

    /**
     * Lấy shops của user với phân trang
     * Hỗ trợ hiển thị danh sách shops theo từng trang
     * @param userId ID của user
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @return Danh sách shops của user trên trang hiện tại
     */
    public List<Shop> getShopsForUserWithPagination(int userId, int page, int pageSize) {
        return shopDAO.getShopsForUserWithPagination(userId, page, pageSize);
    }

    /**
     * Lấy shops ACTIVE của user với phân trang
     * Chỉ lấy shops có status = 'Active' mà user có quyền truy cập
     * @param userId ID của user
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @return Danh sách shops active của user trên trang hiện tại
     */
    public List<Shop> getActiveShopsForUserWithPagination(int userId, int page, int pageSize) {
        return shopDAO.getActiveShopsForUserWithPagination(userId, page, pageSize);
    }

    /**
     * Đếm tổng số shops mà user có quyền truy cập
     * Dùng để tính toán phân trang
     * @param userId ID của user
     * @return Số lượng shops mà user có thể truy cập
     */
    public int countShopsForUser(int userId) {
        return shopDAO.countShopsForUser(userId);
    }

    /**
     * Đếm số lượng shops ACTIVE mà user có quyền truy cập
     * Dùng để tính toán phân trang cho shops active của user
     * @param userId ID của user
     * @return Số lượng shops active mà user có thể truy cập
     */
    public int countActiveShopsForUser(int userId) {
        return shopDAO.countActiveShopsForUser(userId);
    }

    public List<Shop> getInactiveShopsForUserWithPagination(int userId, int page, int pageSize) {
        return shopDAO.getInactiveShopsForUserWithPagination(userId, page, pageSize);
    }

    public int countInactiveShopsForUser(int userId) {
        return shopDAO.countInactiveShopsForUser(userId);
    }

    /**
     * Lấy thống kê tổng quan về shops của user
     * Bao gồm tổng số shops, số shops active và inactive
     * @param userId ID của user cần lấy thống kê
     * @return Đối tượng ShopStatistics chứa thông tin thống kê
     */
    public ShopStatistics getShopStatistics(int userId) {
        // Lấy tất cả shops của user
        List<Shop> allShops = shopDAO.getShopsForUser(userId);
        int totalShops = allShops.size();

        // Đếm số shops đang active (sử dụng stream API)
        int activeShops = (int) allShops.stream().filter(Shop::isActive).count();

        // Tính số shops inactive
        int inactiveShops = totalShops - activeShops;

        // Trả về đối tượng thống kê
        return new ShopStatistics(totalShops, activeShops, inactiveShops);
    }

    /**
     * Validate dữ liệu shop trước khi lưu vào database
     * Kiểm tra các trường bắt buộc và định dạng dữ liệu
     * @param shop Đối tượng Shop cần validate
     * @return true nếu dữ liệu hợp lệ, false nếu ngược lại
     */
    public boolean validateShop(Shop shop) {
        // Kiểm tra shop object có null không
        if (shop == null) {
            return false;
        }

        // Tên shop là trường bắt buộc
        if (shop.getShopName() == null || shop.getShopName().trim().isEmpty()) {
            return false;
        }

        // Kiểm tra độ dài tên shop (không quá 255 ký tự)
        if (shop.getShopName().length() > 255) {
            return false;
        }

        // Validate trạng thái shop (chỉ cho phép Active hoặc Inactive)
        if (shop.getStatus() != null &&
            !shop.getStatus().equals("Active") && !shop.getStatus().equals("Inactive")) {
            return false;
        }

        return true;
    }

    /**
     * Kiểm tra tên shop đã tồn tại trong hệ thống chưa
     * Dùng cho việc tạo shop mới hoặc cập nhật shop cũ
     * @param shopName Tên shop cần kiểm tra
     * @param excludeShopId ID shop cần loại trừ khỏi kiểm tra (dùng cho update)
     * @return true nếu tên đã tồn tại, false nếu ngược lại
     */
    public boolean isShopNameExists(String shopName, int excludeShopId) {
        // Nếu tên shop rỗng thì coi như không tồn tại
        if (shopName == null || shopName.trim().isEmpty()) {
            return false;
        }
        // Gọi DAO để kiểm tra trong database
        return shopDAO.isShopNameExists(shopName, excludeShopId);
    }

    /**
     * Thêm mối quan hệ giữa user và shop vào bảng UserShop
     * Cho phép user truy cập vào shop
     * @param userId ID của user
     * @param shopId ID của shop
     * @return true nếu thêm thành công, false nếu ngược lại
     */
    public boolean insertUserShop(int userId, int shopId) {
        return shopDAO.insertUserShop(userId, shopId);
    }

    /**
     * Lấy danh sách shops với phân trang
     * Hỗ trợ hiển thị theo từng trang để tối ưu performance
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @param showAll true: hiển thị tất cả shops, false: chỉ hiển thị shops active
     * @return Danh sách shops trên trang hiện tại
     */
    public List<Shop> getShopsWithPagination(int page, int pageSize, boolean showAll) {
        return shopDAO.getShopsWithPagination(page, pageSize, showAll);
    }

    /**
     * Tìm kiếm shops với phân trang
     * Kết hợp tìm kiếm theo tên và phân trang
     * @param searchTerm Từ khóa tìm kiếm theo tên shop
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @return Danh sách shops khớp với từ khóa trên trang hiện tại
     */
    public List<Shop> searchShopsWithPagination(String searchTerm, int page, int pageSize) {
        return shopDAO.searchShopsWithPagination(searchTerm, page, pageSize);
    }

    /**
     * Tìm kiếm shops của user với phân trang
     * Chỉ tìm trong phạm vi shops mà user có quyền truy cập
     * @param userId ID của user
     * @param searchTerm Từ khóa tìm kiếm theo tên shop
     * @param page Trang hiện tại (bắt đầu từ 1)
     * @param pageSize Số lượng items mỗi trang
     * @return Danh sách shops khớp với từ khóa của user trên trang hiện tại
     */
    public List<Shop> searchShopsForUserWithPagination(int userId, String searchTerm, int page, int pageSize) {
        return shopDAO.searchShopsForUserWithPagination(userId, searchTerm, page, pageSize);
    }

    /**
     * Đếm số lượng shops tìm được của user
     * Dùng để tính toán tổng số trang cho phân trang
     * @param userId ID của user
     * @param searchTerm Từ khóa tìm kiếm
     * @return Tổng số shops khớp với từ khóa của user
     */
    public int countSearchShopsForUser(int userId, String searchTerm) {
        return shopDAO.countSearchShopsForUser(userId, searchTerm);
    }

    /**
     * Đếm tổng số shops trong hệ thống
     * @param showAll true: đếm tất cả shops, false: chỉ đếm shops active
     * @return Tổng số lượng shops
     */
    public int countShops(boolean showAll) {
        return shopDAO.countShops(showAll);
    }

    /**
     * Đếm số lượng shops khớp với từ khóa tìm kiếm
     * @param searchTerm Từ khóa tìm kiếm theo tên shop
     * @return Tổng số shops khớp với từ khóa
     */
    public int countSearchShops(String searchTerm) {
        return shopDAO.countSearchShops(searchTerm);
    }

    /**
     * Kiểm tra tên shop đã tồn tại trong hệ thống chưa
     * Dùng cho việc tạo shop mới (không loại trừ shop nào)
     * @param shopName Tên shop cần kiểm tra
     * @return true nếu tên đã tồn tại, false nếu ngược lại
     */
    public boolean isShopNameExists(String shopName) {
        return shopDAO.isShopNameExists(shopName);
    }
    
//    /**
//     * Check if shop name already exists excluding a specific shop ID (for updates)
//     * @param shopName Shop name to check
//     * @param excludeShopId Shop ID to exclude from check
//     * @return true if exists, false otherwise
//     */
//    public boolean isShopNameExists(String shopName, int excludeShopId) {
//        return shopDAO.isShopNameExists(shopName, excludeShopId);
//    }
}