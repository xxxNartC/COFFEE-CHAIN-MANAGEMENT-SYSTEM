/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.UserDAO;
import model.User;
import java.util.List;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public static class ServiceResult<T> {

        private final boolean success;
        private final String message;
        private final T data;

        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ServiceResult<T> ok(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }

        public static <T> ServiceResult<T> ok(T data) {
            return new ServiceResult<>(true, null, data);
        }

        public static <T> ServiceResult<T> fail(String message) {
            return new ServiceResult<>(false, message, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public T getData() {
            return data;
        }
    }

    // Tạo user mới (password đã phải là hash nếu hệ thống yêu cầu)
// Tạo user mới (password đã phải là hash nếu hệ thống yêu cầu)
    public ServiceResult<User> createUser(User user) {
        if (user == null) {
            return ServiceResult.fail("Dữ liệu user rỗng");
        }
        if (StringUtils.isNullOrEmpty(user.getUserName())) {
            return ServiceResult.fail("Username là bắt buộc");
        }
        if (StringUtils.isNullOrEmpty(user.getPasswordHash())) {
            return ServiceResult.fail("Password là bắt buộc");
        }
        if (StringUtils.isNullOrEmpty(user.getEmail())) {
            return ServiceResult.fail("Email là bắt buộc");
        }
        if (StringUtils.isNullOrEmpty(user.getPhoneNumber())) {
            return ServiceResult.fail("Số điện thoại là bắt buộc");
        }
        // validate định dạng số điện thoại (Việt Nam, 10 chữ số)
        if (!user.getPhoneNumber().matches("^0\\d{9}$")) {
            return ServiceResult.fail("Số điện thoại không hợp lệ. Vui lòng nhập 10 chữ số, bắt đầu bằng 0");
        }

        try {
            if (userDAO.isUsernameExists(user.getUserName())) {
                return ServiceResult.fail("Username đã tồn tại");
            }
            if (userDAO.isEmailExists(user.getEmail())) {
                return ServiceResult.fail("Email đã tồn tại");
            }

            boolean created = userDAO.createUser(user);
            if (!created) {
                return ServiceResult.fail("Tạo user thất bại");
            }

            User createdUser = userDAO.findByEmail(user.getEmail());
            return ServiceResult.ok(createdUser, "Tạo user thành công");

        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi tạo user: " + ex.getMessage());
        }
    }

    // Cập nhật user
    public ServiceResult<User> updateUser(User user) {
        if (user == null) {
            return ServiceResult.fail("Dữ liệu user rỗng");
        }
        if (StringUtils.isNullOrEmpty(user.getEmail())) {
            return ServiceResult.fail("Email là bắt buộc");
        }
        if (StringUtils.isNullOrEmpty(user.getPhoneNumber())) {
            return ServiceResult.fail("Số điện thoại là bắt buộc");
        }
        if (!user.getPhoneNumber().matches("^0\\d{9}$")) {
            return ServiceResult.fail("Số điện thoại không hợp lệ. Vui lòng nhập 10 chữ số, bắt đầu bằng 0");
        }

        try {

            boolean updated = userDAO.updateUser(user);
            if (!updated) {
                return ServiceResult.fail("Cập nhật user thất bại");
            }

            User updatedUser = userDAO.findByUserId(user.getUserId());
            return ServiceResult.ok(updatedUser, "Cập nhật thành công");

        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi cập nhật user: " + ex.getMessage());
        }
    }

    // Tìm theo id
    public ServiceResult<User> findByUserId(String userId) {
        if (StringUtils.isNullOrEmpty(userId)) {
            return ServiceResult.fail("UserId rỗng");
        }
        try {
            User u = userDAO.findByUserId(userId);
            if (u == null) {
                return ServiceResult.fail("Không tìm thấy user");
            }
            return ServiceResult.ok(u);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi: " + ex.getMessage());
        }
    }

    // Lấy danh sách
    public ServiceResult<List<User>> getAllUsers() {
        try {
            List<User> list = userDAO.getAllUsers();
            return ServiceResult.ok(list);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lấy danh sách: " + ex.getMessage());
        }
    }

    public ServiceResult<List<User>> searchUsersByName(String name) {
        try {
            List<User> list = userDAO.searchUsersByName(name == null ? "" : name);
            return ServiceResult.ok(list);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi tìm kiếm: " + ex.getMessage());
        }
    }

    public ServiceResult<List<User>> getUsersByRole(int roleSettingId) {
        try {
            List<User> users = userDAO.getUsersByRole(roleSettingId);
            return ServiceResult.ok(users);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lọc theo vai trò: " + ex.getMessage());
        }
    }

    public ServiceResult<List<User>> getUsersByShopId(int shopId) {
        try {
            List<User> list = userDAO.getUsersByShopId(shopId);
            return ServiceResult.ok(list);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lấy users của shop: " + ex.getMessage());
        }
    }

    public ServiceResult<User> toggleStatus(String userId) {
        if (StringUtils.isNullOrEmpty(userId)) {
            return ServiceResult.fail("UserId rỗng");
        }
        try {
            int id = Integer.parseInt(userId);
            // Ensure only users with role "User" (rolesettingid == 13) can be toggled by HR
            User target = userDAO.findByUserId(id);
            if (target == null) {
                return ServiceResult.fail("Không tìm thấy người dùng");
            }
            // Role ID 13 is the regular 'User' role in the system. Disallow toggling other roles.
            if (target.getRoleSettingID() != 13) {
                return ServiceResult.fail("Chỉ có thể thay đổi trạng thái người dùng có vai trò 'User'.");
            }

            boolean ok = userDAO.toggleUserStatus(id);
            if (!ok) {
                return ServiceResult.fail("Không thể thay đổi trạng thái (không tìm thấy hoặc cập nhật thất bại).");
            }
            User updated = userDAO.findByUserId(id);
            if (updated == null) {
                return ServiceResult.fail("Cập nhật xong nhưng không thể tải lại dữ liệu.");
            }
            return ServiceResult.ok(updated, "Thay đổi trạng thái thành công.");
        } catch (NumberFormatException ex) {
            return ServiceResult.fail("UserId không hợp lệ.");
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi thay đổi trạng thái: " + ex.getMessage());
        }
    }
}
