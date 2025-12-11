  package controller;

import dao.UserDAO;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;
import service.StringUtils;

/**
 * Consolidated ProfileController - quản lý profile và đổi mật khẩu
 * Routes: /profile, /profile/view, /profile/change-password
 * 
 * Architecture: MVC/.NET style với action-based routing
 */
@WebServlet(name = "ProfileController", urlPatterns = {
    "/profile", "/profile/view", "/profile/change-password"
})
public class UserController extends HttpServlet {

    private final String profileJSP = "/view/profile/user-profile.jsp";
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.userDAO = new UserDAO();
    }

    /**
     * Route handler cho GET requests
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = getActionFromPath(request.getRequestURI(), request.getContextPath());
        
        try {
            switch (action) {
                case "view":
                case "":  // /profile default action
                    handleProfileView(request, response);
                    break;
                case "change-password":
                    // GET change-password redirect to profile view
                    response.sendRedirect(request.getContextPath() + "/profile/view");
                    break;
                default:
                    handleProfileView(request, response);
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in ProfileController GET: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra trong hệ thống");
            try {
                handleProfileView(request, response);
            } catch (Exception ex) {
                Logger.getLogger(UserController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Route handler cho POST requests
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = getActionFromPath(request.getRequestURI(), request.getContextPath());
        
        try {
            switch (action) {
                case "":  // /profile - update profile
                case "view":
                    handleProfileUpdate(request, response);
                    break;
                case "change-password":
                    handleChangePassword(request, response);
                    break;
                default:
                    handleProfileUpdate(request, response);
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error in ProfileController POST: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra trong hệ thống");
            try {
                handleProfileView(request, response);
            } catch (Exception ex) {
                Logger.getLogger(UserController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Trích xuất action từ URL path
     */
    private String getActionFromPath(String requestURI, String contextPath) {
        String path = requestURI.substring(contextPath.length());
        
        if (path.equals("/profile") || path.equals("/profile/")) {
            return "";
        }
        
        if (path.startsWith("/profile/")) {
            return path.substring("/profile/".length());
        }
        
        return "";
    }

    /**
     * Xử lý hiển thị profile - GET /profile, /profile/view
     */
    private void handleProfileView(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        // Kiểm tra đăng nhập
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("isLoggedIn") == null || 
            !(Boolean) session.getAttribute("isLoggedIn")) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String userId = (String) session.getAttribute("userId");
        if (StringUtils.isNullOrEmpty(userId)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        try {
            // Lấy thông tin user từ database
            User user = userDAO.findByUserId(userId);
            if (user == null) {
                request.setAttribute("error", "Không tìm thấy thông tin người dùng");
                response.sendRedirect(request.getContextPath() + "/auth/login");
                return;
            }

            // Set attributes cho JSP
            request.setAttribute("user", user);
            request.setAttribute("pageTitle", "Hồ sơ cá nhân");
            
            // Lấy thông tin bổ sung từ session
            String username = (String) session.getAttribute("username");
            String role = (String) session.getAttribute("role");
            
            request.setAttribute("currentUsername", username);
            request.setAttribute("currentRole", role);
            
            // Set individual user fields for easy access in JSP
            request.setAttribute("userFullName", user.getFullName() != null ? user.getFullName() : "Chưa cập nhật");
            request.setAttribute("userEmail", user.getEmail() != null ? user.getEmail() : "Chưa cập nhật");
            request.setAttribute("userPhone", user.getPhoneNumber() != null ? user.getPhoneNumber() : "Chưa cập nhật");
            request.setAttribute("userAddress", user.getAddress() != null ? user.getAddress() : "Chưa cập nhật");
            request.setAttribute("userStatus", user.getStatus() != null ? user.getStatus() : "Active");
            
            // For form pre-filling (empty string instead of "Chưa cập nhật")
            request.setAttribute("userFullNameValue", user.getFullName() != null ? user.getFullName() : "");
            request.setAttribute("userEmailValue", user.getEmail() != null ? user.getEmail() : "");
            request.setAttribute("userPhoneValue", user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
            request.setAttribute("userAddressValue", user.getAddress() != null ? user.getAddress() : "");

            request.getRequestDispatcher(profileJSP).forward(request, response);

        } catch (Exception e) {
            System.err.println("Lỗi khi load profile: " + e.getMessage());
            request.setAttribute("error", "Có lỗi xảy ra khi tải thông tin profile");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    /**
     * Xử lý cập nhật profile - POST /profile
     */
    private void handleProfileUpdate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        // Kiểm tra đăng nhập
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("isLoggedIn") == null || 
            !(Boolean) session.getAttribute("isLoggedIn")) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String userId = (String) session.getAttribute("userId");
        if (StringUtils.isNullOrEmpty(userId)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // Lấy dữ liệu từ form
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phoneNumber = request.getParameter("phoneNumber");
        String address = request.getParameter("address");
        
        // Validate input
        if (StringUtils.isNullOrEmpty(fullName) || StringUtils.isNullOrEmpty(email)) {
            request.setAttribute("error", "Tên đầy đủ và email không được để trống");
            handleProfileView(request, response);
            return;
        }

        // Validate fullName length using StringUtils
        if (!StringUtils.isValidFullNameLength(fullName)) {
            request.setAttribute("error", "Tên đầy đủ không được vượt quá 30 ký tự, phải chứa ký tự có nghĩa và không được có khoảng trắng ở đầu hoặc cuối");
            handleProfileView(request, response);
            return;
        }
        
        // Validate phone number if provided
        if (!StringUtils.isNullOrEmpty(phoneNumber)) {
            if (!StringUtils.isValidPhone(phoneNumber)) {
                request.setAttribute("error", "Số điện thoại không hợp lệ. Số điện thoại phải bắt đầu bằng số 0 và có 10-11 chữ số");
                handleProfileView(request, response);
                return;
            }
        }
        
        // Validate email format
        if (!StringUtils.isValidEmail(email)) {
            request.setAttribute("error", "Định dạng email không hợp lệ");
            handleProfileView(request, response);
            return;
        }

        try {
            // Lấy thông tin user hiện tại
            User user = userDAO.findByUserId(userId);

            if (user == null) {
                request.setAttribute("error", "Không tìm thấy thông tin người dùng");
                handleProfileView(request, response);
                return;
            }

            // Cập nhật thông tin
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhoneNumber(phoneNumber);
            user.setAddress(address);
            user.setRoleSettingID(user.getRoleSettingID());

            // Lưu vào database
            boolean updated = userDAO.updateUser(user);
            if (updated) {
                // Cập nhật session nếu email thay đổi
                session.setAttribute("username", email);
                request.setAttribute("success", "Cập nhật thông tin thành công");
            } else {
                request.setAttribute("error", "Không thể cập nhật thông tin. Vui lòng thử lại sau.");
            }

            handleProfileView(request, response);

        } catch (Exception e) {
            System.err.println("Lỗi khi cập nhật profile: " + e.getMessage());
            request.setAttribute("error", "Có lỗi xảy ra khi cập nhật thông tin");
            handleProfileView(request, response);
        }
    }

    /**
     * Xử lý đổi mật khẩu - POST /profile/change-password
     */
    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("isLoggedIn") == null ||
                !(Boolean) session.getAttribute("isLoggedIn")) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String userId = (String) session.getAttribute("userId");
        if (StringUtils.isNullOrEmpty(userId)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (StringUtils.isNullOrEmpty(currentPassword) || StringUtils.isNullOrEmpty(newPassword) || StringUtils.isNullOrEmpty(confirmPassword)) {
            request.setAttribute("error", "Vui lòng điền đầy đủ thông tin mật khẩu");
            handleProfileView(request, response);
            return;
        }
        
        // Check password length (minimum 8 characters)
        if (newPassword.length() < 8) {
            request.setAttribute("error", "Mật khẩu mới phải có ít nhất 8 ký tự");
            handleProfileView(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu mới và xác nhận mật khẩu không khớp");
            handleProfileView(request, response);
            return;
        }

        if (!StringUtils.isValidPassword(newPassword)) {
            request.setAttribute("error", "Mật khẩu mới không đạt yêu cầu (ít nhất 8 ký tự, có chữ hoa, chữ thường và số)");
            handleProfileView(request, response);
            return;
        }

        try {
            // Lấy người dùng hiện tại
            User user = userDAO.findByUserId(userId);
            if (user == null) {
                request.setAttribute("error", "Không tìm thấy người dùng");
                handleProfileView(request, response);
                return;
            }

            // Kiểm tra mật khẩu hiện tại
            String currentHash = user.getPasswordHash();
            if (!StringUtils.verifyPassword(currentPassword, currentHash)) {
                request.setAttribute("error", "Mật khẩu hiện tại không đúng");
                handleProfileView(request, response);
                return;
            }

            // Hash mật khẩu mới
            String newHashed = StringUtils.hashPassword(newPassword);
            
            // Kiểm tra mật khẩu mới có trùng với mật khẩu hiện tại không
            if (userDAO.isPasswordSameAsCurrent(Integer.parseInt(userId), newHashed)) {
                request.setAttribute("error", "Mật khẩu mới không được trùng với mật khẩu hiện tại");
                handleProfileView(request, response);
                return;
            }
            
            // Lưu mật khẩu mới
            boolean changed = userDAO.changePassword(userId, newHashed);
            if (changed) {
                session.setAttribute("ms", "Đổi mật khẩu thành công");
            } else {
                session.setAttribute("error", "Không thể đổi mật khẩu, vui lòng thử lại sau");
            }

            // Redirect về profile view để hiển thị kết quả
            response.sendRedirect(request.getContextPath() + "/profile/view");
            

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra khi đổi mật khẩu");
            handleProfileView(request, response);
        }
    }
}