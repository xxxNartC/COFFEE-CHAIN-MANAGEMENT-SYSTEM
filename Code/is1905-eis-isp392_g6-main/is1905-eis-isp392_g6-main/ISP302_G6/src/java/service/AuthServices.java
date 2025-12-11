package service;

import dao.PermissionDAO;
import java.util.Collections;
import java.util.List;
import model.Permission;

/**
 * Service xử lý xác thực và lấy quyền (permissions) cho user
 */
public class AuthServices {
    private final PermissionDAO permissionDAO;

    public AuthServices() {
        this.permissionDAO = new PermissionDAO();
    }

    /**
     * Lấy danh sách quyền cho user theo userId (string)
     * @param userIdStr ID người dùng dưới dạng String
     * @return List<Permission> (rỗng nếu lỗi hoặc không có quyền)
     */
    public List<Permission> getPermissionsForUser(String userIdStr) {
        // Kiểm tra input hợp lệ
        if (userIdStr == null || userIdStr.trim().isEmpty()) return Collections.emptyList();
        try {
            // Chuyển đổi string sang int
            int userId = Integer.parseInt(userIdStr);
            // Gọi DAO để lấy permissions
            return permissionDAO.getPermissionsByUserId(userId);
        } catch (NumberFormatException e) {
            // Xử lý lỗi parse userId
            System.err.println("AuthServices.getPermissionsForUser: userId không hợp lệ=" + userIdStr);
            return Collections.emptyList();
        } catch (Exception e) {
            // Xử lý lỗi chung
            System.err.println("AuthServices.getPermissionsForUser lỗi: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    /**
     * Lấy modules cùng permissions cho user (dùng để render sidebar theo module)
     * @param userIdStr ID người dùng dưới dạng String
     * @return List<Module> danh sách modules với permissions
     */
    public java.util.List<model.Module> getModulesForUser(String userIdStr) {
        // Kiểm tra input hợp lệ
        if (userIdStr == null || userIdStr.trim().isEmpty()) return java.util.Collections.emptyList();
        try {
            // Chuyển đổi string sang int
            int userId = Integer.parseInt(userIdStr);
            // Tạo instance PermissionDAO để truy vấn
            dao.PermissionDAO pdao = new dao.PermissionDAO();
            // Gọi DAO để lấy modules với permissions
            return pdao.getModulesWithPermissionsByUserId(userId);
        } catch (NumberFormatException e) {
            // Xử lý lỗi parse userId
            System.err.println("AuthServices.getModulesForUser: userId không hợp lệ=" + userIdStr);
            return java.util.Collections.emptyList();
        } catch (Exception e) {
            // Xử lý lỗi chung
            System.err.println("AuthServices.getModulesForUser lỗi: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }
    
    public static void main(String[] args) {
        AuthServices auth = new AuthServices();
        List<Permission> per = auth.getPermissionsForUser("1");
        System.out.println(per.size());
    }

    
}
        
