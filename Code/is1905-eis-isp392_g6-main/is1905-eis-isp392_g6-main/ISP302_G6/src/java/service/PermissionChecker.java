package service;

import model.User;
import service.PermissionService;

/**
 * Utility class để check quyền truy cập theo path
 * Có thể dùng trong controller hoặc filter
 */
public class PermissionChecker {

    private static PermissionService permissionService = new PermissionService();

    /**
     * Check xem user có quyền truy cập path không
     * @param user User object từ session
     * @param path Đường dẫn cần check (vd: "/shops", "/ingredients/list")
     * @return true nếu có quyền, false nếu không
     */
    public static boolean hasPermission(User user, String path) {
        if (user == null || user.getUserID() == null) {
            return false;
        }
        return permissionService.hasPermission(user, path);
    }

    /**
     * Check quyền với user ID
     * @param userId ID của user
     * @param path Đường dẫn cần check
     * @return true nếu có quyền
     */
    public static boolean hasPermission(int userId, String path) {
        return permissionService.hasPermission(userId, path);
    }

    /**
     * Check quyền với action cụ thể
     * @param user User object
     * @param path Đường dẫn
     * @param action Action (view, add, edit, delete)
     * @return true nếu có quyền
     */
    public static boolean hasPermissionWithAction(User user, String path, String action) {
        return permissionService.hasPermissionWithAction(user.getUserID(), path, action);
    }

    /**
     * Lấy permission theo path
     * @param path Đường dẫn
     * @return Permission object hoặc null
     */
//    public static model.Permission getPermissionByPath(String path) {
//        return permissionService.getPermissionByPath(path);
//    }
}