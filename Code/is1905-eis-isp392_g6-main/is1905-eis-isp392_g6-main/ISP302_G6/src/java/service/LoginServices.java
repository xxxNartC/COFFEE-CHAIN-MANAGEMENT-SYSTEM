/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.UserDAO;
import java.util.ArrayList;
import java.util.List;
import model.User;

/**
 * Service xử lý logic đăng nhập và xác thực
 *
 * @author fptshop
 */
public class LoginServices {

    private UserDAO userDAO;

    public LoginServices() {
        this.userDAO = new UserDAO();
    }

    /**
     * Đăng nhập với email và password
     *
     * @param email Email đăng nhập
     * @param password Mật khẩu thuần (chưa hash)
     * @return List<String>: [0]=success/error, [1]=message, [2]=token (nếu thành công), [3]=userId, [4]=userRole
     */
    public List<String> login(String email, String password) {
        List<String> result = new ArrayList<>();

        // Validate dữ liệu đầu vào
        if (StringUtils.isNullOrEmpty(email) || StringUtils.isNullOrEmpty(password)) {
            result.add("error");
            result.add("Email và mật khẩu không được để trống");
            return result;
        }

        // Hash mật khẩu để so sánh với database
        String hashedPassword = StringUtils.hashPassword(password);
        System.out.println(email + " xác thực " + hashedPassword);

        // Xác thực thông tin đăng nhập với database
        User user = userDAO.authenticateUser(email, hashedPassword);

        if (user == null) {
            result.add("error");
            result.add("Email hoặc mật khẩu không đúng");
            return result;
        }

        // Kiểm tra trạng thái tài khoản có active không
        if (!"Active".equals(user.getStatus())) {
            result.add("error");
            result.add("Tài khoản đã bị khóa hoặc vô hiệu hóa");
            return result;
        }

        // Tạo JWT token cho phiên đăng nhập
        String userId = user.getUserID() != null ? user.getUserID().toString() : "";
        String token = JWTUtils.createToken(userId, user.getUserName(), "user");

        if (StringUtils.isNullOrEmpty(token)) {
            result.add("error");
            result.add("Lỗi tạo token xác thực");
            return result;
        }

        // Trả về kết quả thành công
        result.add("success");
        result.add("Đăng nhập thành công");
        result.add(token);
        result.add(userId);
        result.add(user.getRoleSettingName()); // role của user

        return result;
    }

    /**
     * Đăng ký tài khoản mới
     *
     * @param username Tên đăng nhập
     * @param password Mật khẩu thuần (chưa hash)
     * @param email Email đăng ký
     * @param fullName Họ tên đầy đủ
     * @return List<String>: [0]=success/error, [1]=message
     */
    public List<String> register(String username, String password, String email, String fullName) {
        List<String> result = new ArrayList<>();

        // Validate dữ liệu đầu vào
        if (!StringUtils.areAllNotNullAndNotEmpty(username, password, email, fullName)) {
            result.add("error");
            result.add("Tất cả các trường đều bắt buộc");
            return result;
        }

        // Validate định dạng dữ liệu
        if (!StringUtils.isValidEmail(email)) {
            result.add("error");
            result.add("Định dạng email không hợp lệ");
            return result;
        }

        if (!StringUtils.isValidPassword(password)) {
            result.add("error");
            result.add("Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, thường và số");
            return result;
        }

        // Kiểm tra username đã tồn tại trong hệ thống
        if (userDAO.isUsernameExists(username)) {
            result.add("error");
            result.add("Tên đăng nhập đã tồn tại");
            return result;
        }

        // Kiểm tra email đã được sử dụng
        if (userDAO.isEmailExists(email)) {
            result.add("error");
            result.add("Email đã được sử dụng");
            return result;
        }

        // Hash mật khẩu trước khi lưu
        String hashedPassword = StringUtils.hashPassword(password);

        // Tạo đối tượng User mới
        User newUser = new User(username, email, hashedPassword, fullName);

        // Lưu thông tin user vào database
        boolean created = userDAO.createUser(newUser);

        if (created) {
            result.add("success");
            result.add("Đăng ký thành công");
        } else {
            result.add("error");
            result.add("Lỗi khi tạo tài khoản");
        }

        return result;
    }

    /**
     * Xác thực token JWT
     *
     * @param token JWT token cần xác thực
     * @return List<String>: Success=[0]=success, [1]=userId, [2]=username, [3]=role; Error=[0]=error, [1]=message
     */
    public List<String> validateToken(String token) {
        List<String> result = new ArrayList<>();

        // Kiểm tra token có rỗng không
        if (StringUtils.isNullOrEmpty(token)) {
            result.add("error");
            result.add("Token không được để trống");
            return result;
        }

        try {
            // Xác thực tính hợp lệ của token
            if (!JWTUtils.validateToken(token)) {
                result.add("error");
                result.add("Token không hợp lệ hoặc đã hết hạn");
                return result;
            }

            // Trích xuất thông tin user từ token
            String userId = JWTUtils.getUserId(token);
            String username = JWTUtils.getUsername(token);
            String role = JWTUtils.getRole(token);

            // Kiểm tra thông tin user có đầy đủ không
            if (StringUtils.isNullOrEmpty(userId) || StringUtils.isNullOrEmpty(username)) {
                result.add("error");
                result.add("Token không chứa thông tin user hợp lệ");
                return result;
            }

            // Xác thực user có tồn tại trong database không
            User user = userDAO.findByUserId(userId);
            if (user == null) {
                result.add("error");
                result.add("Không tìm thấy người dùng");
                return result;
            }

            // Trả về kết quả thành công
            result.add("success");
            result.add(userId);
            result.add(username);
            result.add(role != null ? role : "user");

            return result;

        } catch (Exception e) {
            // Xử lý lỗi trong quá trình xác thực
            result.add("error");
            result.add("Lỗi xác thực token: " + e.getMessage());
            return result;
        }
    }

    /**
     * Đổi mật khẩu cho user
     *
     * @param userId ID người dùng (string)
     * @param oldPassword Mật khẩu cũ (chưa hash)
     * @param newPassword Mật khẩu mới (chưa hash)
     * @return List<String>: [0]=success/error, [1]=message
     */
    public List<String> changePassword(String userId, String oldPassword, String newPassword) {
        List<String> result = new ArrayList<>();

        // Validate dữ liệu đầu vào
        if (!StringUtils.areAllNotNullAndNotEmpty(userId, oldPassword, newPassword)) {
            result.add("error");
            result.add("Tất cả các trường đều bắt buộc");
            return result;
        }

        // Validate độ mạnh mật khẩu mới
        if (!StringUtils.isValidPassword(newPassword)) {
            result.add("error");
            result.add("Mật khẩu mới phải có ít nhất 8 ký tự, bao gồm chữ hoa, thường và số");
            return result;
        }

        // Lấy thông tin user hiện tại từ database
        User user = userDAO.findByUserId(userId);
        if (user == null) {
            result.add("error");
            result.add("Không tìm thấy người dùng");
            return result;
        }

        // Xác thực mật khẩu cũ có đúng không
        if (!StringUtils.verifyPassword(oldPassword, user.getPasswordHash())) {
            result.add("error");
            result.add("Mật khẩu cũ không đúng");
            return result;
        }

        // Hash mật khẩu mới trước khi lưu
        String hashedNewPassword = StringUtils.hashPassword(newPassword);

        // Cập nhật mật khẩu mới trong database
        boolean updated = userDAO.changePassword(userId, hashedNewPassword);

        if (updated) {
            result.add("success");
            result.add("Đổi mật khẩu thành công");
        } else {
            result.add("error");
            result.add("Lỗi khi cập nhật mật khẩu");
        }

        return result;
    }

    /**
     * Refresh JWT token để gia hạn phiên đăng nhập
     *
     * @param token Token cũ cần refresh
     * @return List<String>: Success=[0]=success, [1]=newToken; Error=[0]=error, [1]=message
     */
    public List<String> refreshToken(String token) {
        List<String> result = new ArrayList<>();

        // Kiểm tra token đầu vào
        if (StringUtils.isNullOrEmpty(token)) {
            result.add("error");
            result.add("Token không được để trống");
            return result;
        }

        try {
            // Tạo token mới từ token cũ
            String newToken = JWTUtils.refreshToken(token);
            if (newToken != null) {
                result.add("success");
                result.add(newToken);
            } else {
                result.add("error");
                result.add("Không thể refresh token");
            }
        } catch (Exception e) {
            // Xử lý lỗi trong quá trình refresh
            result.add("error");
            result.add("Lỗi khi refresh token: " + e.getMessage());
        }

        return result;
    }

    /**
     * Kiểm tra email có tồn tại trong hệ thống không
     * @param email Email cần kiểm tra
     * @return true nếu email đã tồn tại, false nếu chưa
     */
    public boolean checkEmail(String email) {
        // Validate email đầu vào
        if (StringUtils.isNullOrEmpty(email)) {
            return false;
        }
        // Gọi DAO để kiểm tra trong database
        return userDAO.checkExistEmail(email);
    }
}
