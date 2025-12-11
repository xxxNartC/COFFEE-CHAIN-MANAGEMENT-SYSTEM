/**
 * HrController - Quản lý các chức năng HR (Human Resources)
 * Xử lý CRUD operations cho User management trong hệ thống
 *
 * URL Patterns:
 * - /hr/users: Danh sách users với search, filter, pagination
 * - /hr/users/create: Form tạo user mới
 * - /hr/users/edit: Form chỉnh sửa user
 * - /hr/users/toggle: Toggle trạng thái user (Active/Inactive)
 *
 * Features:
 * - Tạo user mới với email chào mừng
 * - Validation unique email và username
 * - Confirmation dialog cho toggle status
 * - Search theo tên, filter theo role
 * - Pagination cho danh sách users
 */
package controller.hr;

import dao.SettingDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Setting;
import model.User;
import service.UserService;
import service.StringUtils;
import service.EmailServices;

/**
 * WebServlet annotation để map các URL patterns cho HR controller
 */
@WebServlet(urlPatterns = {
    "/hr/users",           // GET: Danh sách users, POST: Toggle status
    "/hr/users/create",    // GET: Form tạo user, POST: Xử lý tạo user
    "/hr/users/edit",      // GET: Form edit user, POST: Xử lý update user
    "/hr/users/toggle"     // POST: Toggle user status
})
public class HrController extends HttpServlet {

    // Services và DAOs
    private final UserService userService = new UserService();
    private final SettingDAO settingDAO = new SettingDAO();
    private final EmailServices emailService = new EmailServices();

    // Constants
    private final int USER_ROLE_ID = 13; // Role ID cho User thường (không phải Admin)
    private final int PAGE_SIZE = 5;     // Số items mỗi trang

    /**
     * Xử lý các GET requests
     * Route requests đến các handler methods tương ứng
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Debug logging (có thể remove trong production)
        System.err.println("=== HrController.doGet START ===");
        System.err.println("RequestURI: " + request.getRequestURI());
        System.err.println("ContextPath: " + request.getContextPath());
        System.err.println("ServletPath: " + request.getServletPath());
        System.err.println("PathInfo: " + request.getPathInfo());
        System.err.println("QueryString: " + request.getQueryString());

        String path = request.getServletPath();
        System.err.println("HrController.doGet: path=" + path);

        // Route đến handler tương ứng
        switch (path) {
            case "/hr/users":
                handleListUsers(request, response);      // Hiển thị danh sách users
                break;
            case "/hr/users/create":
                showCreateForm(request, response);       // Hiển thị form tạo user
                break;
            case "/hr/users/edit":
                showEditForm(request, response);          // Hiển thị form edit user
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND); // 404 Not Found
        }
    }

    /**
     * Xử lý các POST requests
     * Route requests đến các handler methods tương ứng
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Route đến handler tương ứng
        switch (path) {
            case "/hr/users/create":
                handleCreateUser(request, response);     // Xử lý tạo user mới
                break;
            case "/hr/users/edit":
                handleEditUser(request, response);       // Xử lý cập nhật user
                break;
            case "/hr/users/toggle":
                handleToggleUser(request, response);     // Xử lý toggle status user
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND); // 404 Not Found
        }
    }

    /**
     * Xử lý hiển thị danh sách users với search, filter và pagination
     * GET /hr/users
     */
    private void handleListUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy tham số từ request
        String searchName = request.getParameter("searchName"); // Từ khóa tìm kiếm theo tên
        String roleId = request.getParameter("roleId");         // Filter theo role ID

        // Lấy danh sách roles để hiển thị trong dropdown filter
        List<Setting> roles = settingDAO.getSettingsByType("ROLE");
        request.setAttribute("roles", roles);

        // Logic lấy danh sách users dựa trên filter
        UserService.ServiceResult<List<User>> sr;
        if (roleId != null && !roleId.isEmpty()) {
            // Filter theo role ID
            try {
                int roleSettingId = Integer.parseInt(roleId);
                sr = userService.getUsersByRole(roleSettingId);
            } catch (NumberFormatException e) {
                // Nếu roleId không hợp lệ, mặc định lấy role User
                sr = userService.getUsersByRole(USER_ROLE_ID);
            }
        } else if (searchName != null && !searchName.trim().isEmpty()) {
            // Tìm kiếm theo tên trong danh sách users có role User
            UserService.ServiceResult<List<User>> allUserRoleResult = userService.getUsersByRole(USER_ROLE_ID);
            if (allUserRoleResult.isSuccess() && allUserRoleResult.getData() != null) {
                // Filter users theo tên (case-insensitive)
                List<User> filteredUsers = allUserRoleResult.getData().stream()
                    .filter(u -> u.getFullName() != null && u.getFullName().toLowerCase().contains(searchName.toLowerCase()))
                    .collect(java.util.stream.Collectors.toList());
                sr = UserService.ServiceResult.ok(filteredUsers);
            } else {
                sr = allUserRoleResult;
            }
        } else {
            // Mặc định: hiển thị tất cả users có role User (ID=13)
            sr = userService.getUsersByRole(USER_ROLE_ID);
        }

        // Lấy danh sách users từ ServiceResult
        List<User> allUsers = sr.isSuccess() && sr.getData() != null ? sr.getData() : List.of();

        // Xử lý pagination
        int currentPage = 1;
        String pageParam = request.getParameter("page");
        try {
            if (pageParam != null) {
                currentPage = Integer.parseInt(pageParam);
                if (currentPage < 1) currentPage = 1;
            }
        } catch (NumberFormatException ex) {
            currentPage = 1; // Mặc định về trang 1 nếu parse lỗi
        }

        // Tính toán thông tin pagination
        int totalItems = allUsers.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        if (currentPage > totalPages) currentPage = totalPages;

        // Lấy sublist cho trang hiện tại
        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);
        List<User> pageUsers = totalItems == 0 ? List.of() : allUsers.subList(fromIndex, toIndex);

        // Set attributes cho JSP
        request.setAttribute("users", pageUsers);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("hasPrevious", currentPage > 1);
        request.setAttribute("hasNext", currentPage < totalPages);

        // Set error message nếu có
        if (!sr.isSuccess()) {
            request.setAttribute("error", sr.getMessage());
        }

        // Forward đến JSP
        request.getRequestDispatcher("/view/user/userlist.jsp").forward(request, response);
    }

    /**
     * Hiển thị form tạo user mới
     * GET /hr/users/create
     */
    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy danh sách roles để hiển thị trong dropdown
        List<Setting> roles = settingDAO.getSettingsByType("ROLE");
        request.setAttribute("roles", roles);

        // Forward đến form tạo user
        request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
    }

    /**
     * Xử lý tạo user mới với validation và gửi email chào mừng
     * POST /hr/users/create
     */
    private void handleCreateUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Lấy dữ liệu từ form
            String username = request.getParameter("username");
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phoneNumber = request.getParameter("phoneNumber");
            String password = request.getParameter("password");
            String status = request.getParameter("status");

            // Debug logging (có thể remove trong production)
            System.out.println("HrController.handleCreateUser: received username=" + username);
            System.out.println("HrController.handleCreateUser: received fullName=" + fullName);
            System.out.println("HrController.handleCreateUser: received email=" + email);
            System.out.println("HrController.handleCreateUser: received phoneNumber=" + phoneNumber);

            // Luôn set roleSettingID = USER_ROLE_ID (13) cho user mới (HR chỉ tạo user thường)
            Integer roleSettingID = USER_ROLE_ID;

            // ===== VALIDATION =====

            // Validate tên đăng nhập
            if (username == null || username.trim().isEmpty()) {
                request.setAttribute("error", "Tên đăng nhập không được để trống");
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
                return;
            }

            // Validate mật khẩu
            if (password == null || password.trim().isEmpty()) {
                request.setAttribute("error", "Mật khẩu không được để trống");
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
                return;
            }

            // Validate email
            if (email == null || email.trim().isEmpty()) {
                request.setAttribute("error", "Email không được để trống");
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
                return;
            }

            // Validate số điện thoại
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                request.setAttribute("error", "Số điện thoại không được để trống");
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
                return;
            }

            // Validate định dạng số điện thoại (Việt Nam, 10 chữ số bắt đầu bằng 0)
            if (!phoneNumber.trim().matches("^0\\d{9}$")) {
                request.setAttribute("error", "Số điện thoại không hợp lệ. Vui lòng nhập 10 chữ số, bắt đầu bằng 0");
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
                return;
            }

            // Validate định dạng email
            if (!email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                request.setAttribute("error", "Email không hợp lệ");
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
                return;
            }

            // ===== TẠO USER OBJECT =====

            // Hash password trước khi lưu
            String hashedPassword = StringUtils.hashPassword(password.trim());

            // Tạo User object
            User user = new User();
            user.setUserName(username.trim());
            user.setFullName(fullName != null ? fullName.trim() : "");
            user.setEmail(email.trim());
            user.setPhoneNumber(phoneNumber.trim());
            user.setPasswordHash(hashedPassword);
            user.setStatus(status != null ? status : "Active");
            user.setRoleSettingID(roleSettingID);
            user.setShopID(null); // User mới chưa gán shop

            // ===== LƯU VÀO DATABASE =====

            UserService.ServiceResult<User> result = userService.createUser(user);
            System.out.println("HrController.handleCreateUser: result=" + result.isSuccess() + ", msg=" + result.getMessage());

            if (result.isSuccess()) {
                // ===== GỬI EMAIL CHÀO MỪNG =====
                try {
                    emailService.sendWelcomeEmail(user.getEmail(), user.getFullName(), password);
                } catch (Exception e) {
                    System.err.println("Lỗi khi gửi email chào mừng: " + e.getMessage());
                    // Không làm gián đoạn flow tạo user nếu email thất bại
                }

                // Set success message và redirect về danh sách
                request.getSession().setAttribute("successMessage", "Tạo người dùng thành công!");
                response.sendRedirect(request.getContextPath() + "/hr/users");

            } else {
                // Trả lại form với lỗi và dữ liệu đã nhập
                request.setAttribute("error", result.getMessage());
                request.setAttribute("user", user);
                request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
                request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
            }

        } catch (Exception ex) {
            // Log lỗi và hiển thị thông báo chung
            ex.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra khi tạo người dùng: " + ex.getMessage());
            request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
            request.getRequestDispatcher("/view/user/newuser.jsp").forward(request, response);
        }
    }

    /**
     * Hiển thị form chỉnh sửa thông tin user
     * GET /hr/users/edit?id={userId}
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy user ID từ parameter
        String userId = request.getParameter("id");

        // Tìm user theo ID
        UserService.ServiceResult<User> sr = userService.findByUserId(userId);
        if (!sr.isSuccess()) {
            // Redirect về danh sách nếu không tìm thấy user
            response.sendRedirect(request.getContextPath() + "/hr/users?msg=notfound");
            return;
        }

        // Chỉ cho HR chỉnh sửa các user có vai trò 'User' (USER_ROLE_ID)
        if (sr.getData().getRoleSettingID() != USER_ROLE_ID) {
            request.getSession().setAttribute("errorMessage", "Bạn không có quyền chỉnh sửa người dùng có vai trò này.");
            response.sendRedirect(request.getContextPath() + "/hr/users");
            return;
        }

        // Lấy danh sách roles để hiển thị trong dropdown
        List<Setting> roles = settingDAO.getSettingsByType("ROLE");

        // Set attributes cho JSP
        request.setAttribute("user", sr.getData());
        request.setAttribute("roles", roles);

        // Forward đến form edit
        request.getRequestDispatcher("/view/user/userdetail.jsp").forward(request, response);
    }

    /**
     * Xử lý cập nhật thông tin user
     * POST /hr/users/edit
     */
    private void handleEditUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Tạo User object từ form data
        User user = new User();
        user.setUserId(request.getParameter("userId"));
        user.setFullName(request.getParameter("fullName"));
        user.setEmail(request.getParameter("email"));
        user.setPhoneNumber(request.getParameter("phoneNumber"));
        user.setStatus(request.getParameter("status"));

        // HR chỉ có quyền chỉnh sửa người dùng thường -> ép roleSettingID = USER_ROLE_ID
        user.setRoleSettingID(USER_ROLE_ID);

        // HR không thể thay đổi shop assignment
        user.setShopID(null);

        // Cập nhật user
        UserService.ServiceResult<User> result = userService.updateUser(user);

        if (result.isSuccess()) {
            // Redirect về danh sách với thông báo thành công
            response.sendRedirect(request.getContextPath() + "/hr/users?msg=updated");
        } else {
            // Trả lại form với lỗi
            request.setAttribute("error", result.getMessage());
            request.setAttribute("user", user);
            request.setAttribute("roles", settingDAO.getSettingsByType("ROLE"));
            request.getRequestDispatcher("/view/user/userdetail.jsp").forward(request, response);
        }
    }

    /**
     * Xử lý toggle trạng thái user (Active/Inactive)
     * POST /hr/users/toggle
     */
    private void handleToggleUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy tham số từ request
        String id = request.getParameter("id");           // User ID cần toggle
        String page = request.getParameter("page");       // Trang hiện tại (để preserve pagination)
        String searchName = request.getParameter("searchName"); // Từ khóa tìm kiếm
        String roleId = request.getParameter("roleId");   // Filter theo role

        try {
            // Gọi service để toggle status
            UserService.ServiceResult<User> res = userService.toggleStatus(id);

            if (res.isSuccess()) {
                // Set success message
                String successMsg = res.getMessage() != null ? res.getMessage() : "Thay đổi trạng thái thành công.";
                request.getSession().setAttribute("successMessage", successMsg);
            } else {
                // Set error message
                String errorMsg = res.getMessage() != null ? res.getMessage() : "Không thể thay đổi trạng thái.";
                request.getSession().setAttribute("errorMessage", errorMsg);
            }
        } catch (Exception ex) {
            // Log exception và set error message
            ex.printStackTrace();
            request.getSession().setAttribute("errorMessage", "Lỗi khi thay đổi trạng thái.");
        }

        // Build redirect URL để preserve filters và pagination
        StringBuilder redirect = new StringBuilder(request.getContextPath()).append("/hr/users");
        boolean first = true;

        try {
            // Preserve page
            if (page != null && !page.isEmpty()) {
                redirect.append("?page=").append(java.net.URLEncoder.encode(page, "UTF-8"));
                first = false;
            }

            // Preserve search term
            if (searchName != null && !searchName.isEmpty()) {
                redirect.append(first ? "?" : "&").append("searchName=").append(java.net.URLEncoder.encode(searchName, "UTF-8"));
                first = false;
            }

            // Preserve role filter
            if (roleId != null && !roleId.isEmpty()) {
                redirect.append(first ? "?" : "&").append("roleId=").append(java.net.URLEncoder.encode(roleId, "UTF-8"));
            }
        } catch (Exception e) {
            // Ignore encoding errors, redirect without parameters
        }

        // Redirect về danh sách users
        response.sendRedirect(redirect.toString());
    }

}
