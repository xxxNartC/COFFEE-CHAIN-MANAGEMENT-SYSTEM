package service;

import dao.PermissionDAO;
import java.util.List;
import model.Permission;
import model.User;

/**
 * Service để kiểm tra quyền truy cập dựa trên path
 * Sử dụng trong filter chain của servlet
 */
public class PermissionService {

    private PermissionDAO permissionDAO;

    public PermissionService() {
        this.permissionDAO = new PermissionDAO();
    }

    /**
     * Kiểm tra user có quyền truy cập path không
     * - Đây là hàm wrapper đơn giản, nhận User object từ session.
     * - Sự khác nhau: Chỉ kiểm tra cơ bản user hợp lệ, sau đó gọi hàm core với userID.
     * - Chức năng trong luồng phân quyền: Dùng trong AuthorizationFilter để kiểm tra path-based permission.
     *   Nếu user chưa đăng nhập hoặc không có quyền, request bị chặn (403 Forbidden).
     * - Kiểu phân quyền: Path-based (dựa trên đường dẫn), không phân biệt action.
     * @param user User object từ session
     * @param path Đường dẫn cần check (vd: "/shops", "/ingredients/list")
     * @return true nếu có quyền, false nếu không
     */
    public boolean hasPermission(User user, String path) {
        if (user == null || user.getUserID() == null) {
            return false;
        }
        return hasPermission(user.getUserID(), path);
    }

    /**
     * Kiểm tra quyền với user ID
     * - Đây là hàm core thực hiện logic kiểm tra quyền chính.
     * - Sự khác nhau: Nhận userID thay vì User object, lấy permissions từ database và so sánh path.
     * - Chức năng trong luồng phân quyền: Thực hiện path-based checking chi tiết, hỗ trợ wildcard (/*) và prefix matching.
     *   Dùng trong controller hoặc service khi cần kiểm tra quyền mà không phụ thuộc session.
     * - Kiểu phân quyền: Path-based, trả về true nếu path request khớp với permission của user.
     * @param userId ID của user
     * @param path Đường dẫn cần check
     * @return true nếu có quyền
     */
    public boolean hasPermission(int userId, String path) {
        try {
            // Lấy danh sách permissions của user
            List<Permission> userPermissions = permissionDAO.getPermissionsByUserId(userId);

            // Kiểm tra xem path có match với permission path không
            for (Permission permission : userPermissions) {
                if (matchesPath(permission.getPermissionPath(), path)) {
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            System.err.println("Lỗi kiểm tra quyền: " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiểm tra quyền với action cụ thể
     * - Đây là hàm mở rộng hàm hasPermission(int userId, String path), thêm tham số action.
     * - Sự khác nhau: Chuẩn bị cho granular permissions (quyền tinh vi), kiểm tra cả path và action (view/add/edit/delete).
     * - Chức năng trong luồng phân quyền: Dùng cho action-based checking, ví dụ: user có thể view nhưng không edit.
     *   Hiện tại chỉ check path (TODO: cần implement action khi có bảng RolePermission với CanView, CanAdd, etc.).
     * - Kiểu phân quyền: Action-based kết hợp path-based, trả về true nếu path khớp (action chưa check đầy đủ).
     * @param userId ID của user
     * @param path Đường dẫn
     * @param action Action (view, add, edit, delete)
     * @return true nếu có quyền
     */
    public boolean hasPermissionWithAction(int userId, String path, String action) {
        try {
            // Lấy danh sách permissions của user
            List<Permission> userPermissions = permissionDAO.getPermissionsByUserId(userId);

            // Kiểm tra xem path có match và có quyền action không
            for (Permission permission : userPermissions) {
                if (matchesPath(permission.getPermissionPath(), path)) {
                    // TODO: Implement action checking khi có bảng RolePermission với CanView, CanAdd, etc.
                    // Hiện tại chỉ check path match
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            System.err.println("Lỗi kiểm tra quyền với action: " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiểm tra path pattern matching
     * @param permissionPath Path từ database (vd: "/shops", "/ingredients/*")
     * @param requestPath Path từ request (vd: "/shops", "/ingredients/list")
     * @return true nếu match
     */
    private boolean matchesPath(String permissionPath, String requestPath) {
        if (permissionPath == null || requestPath == null) {
            return false;
        }

        // Normalize paths (remove trailing slashes)
        permissionPath = permissionPath.trim();
        requestPath = requestPath.trim();

        if (permissionPath.endsWith("/")) {
            permissionPath = permissionPath.substring(0, permissionPath.length() - 1);
        }
        if (requestPath.endsWith("/")) {
            requestPath = requestPath.substring(0, requestPath.length() - 1);
        }

        // Exact match
        if (permissionPath.equals(requestPath)) {
            return true;
        }

        // Wildcard match (*)
        if (permissionPath.endsWith("/*")) {
            String basePath = permissionPath.substring(0, permissionPath.length() - 2);
            return requestPath.startsWith(basePath + "/") || requestPath.equals(basePath);
        }

        // Prefix match (for sub-paths)
        if (permissionPath.endsWith("/")) {
            return requestPath.startsWith(permissionPath);
        }

        return false;
    }

    /**
     * Lấy danh sách permissions của user (dùng cho debug)
     * @param userId ID của user
     * @return List of Permission objects
     */
    public List<Permission> getUserPermissions(int userId) {
        return permissionDAO.getPermissionsByUserId(userId);
    }

    /**
     * Kiểm tra user có phải admin không (có tất cả quyền)
     * @param user User object
     * @return true nếu là admin
     */
    public boolean isAdmin(User user) {
        if (user == null || user.getRoleSettingName() == null) {
            return false;
        }
        return "Admin".equalsIgnoreCase(user.getRoleSettingName());
    }
}