package controller;

import service.LoginServices;
import dao.UserDAO;
import dao.OtpDAO;
import model.User;
import service.StringUtils;
import service.EmailServices;
import service.JWTUtils;
import service.AuthServices;
import service.ConfigService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

// Apache HttpClient imports
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.message.BasicNameValuePair;

// Gson imports
import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Controller chính cho tất cả chức năng authentication
 * Gộp login, logout, Google OAuth, forgot password vào một controller theo mô hình MVC
 *
 * URL Patterns:
 * - /auth/login: GET (hiển thị form), POST (xử lý login)
 * - /auth/logout: GET/POST (đăng xuất)
 * - /auth/google: GET (khởi tạo OAuth)
 * - /auth/google/callback: GET (xử lý callback từ Google)
 * - /auth/forgot-password/*: Quên mật khẩu flow
 */
@WebServlet(name = "AuthController", urlPatterns = {
    "/auth/login",
    "/auth/logout", 
    "/auth/google",
    "/auth/google/callback",
    "/auth/forgot-password",
    "/auth/forgot-password/email",
    "/auth/forgot-password/otp",
    "/auth/forgot-password/reset",
    "/auth/forgot-password/resend"
})
public class AuthController extends HttpServlet {

    // JSP paths - Định nghĩa các đường dẫn đến các trang JSP
    private static final String SIGN_IN_JSP = "/view/auth/sign-in.jsp";
    private static final String FORGOT_EMAIL_JSP = "/view/auth/forgot-password-email.jsp";
    private static final String FORGOT_OTP_JSP = "/view/auth/forgot-password-otp.jsp";
    private static final String FORGOT_RESET_JSP = "/view/auth/forgot-password-reset.jsp";

    // Services - Khởi tạo các service cần thiết cho authentication
    private LoginServices loginServices;    // Xử lý logic đăng nhập
    private AuthServices authServices;      // Xử lý permissions và modules
    private UserDAO userDAO;               // Database access cho User
    private OtpDAO otpDAO;                 // Database access cho OTP
    private EmailServices emailServices;   // Gửi email
    private ConfigService config;          // Lấy cấu hình hệ thống

    /**
     * Phương thức init() - Được gọi khi servlet được khởi tạo
     * Khởi tạo tất cả các service và DAO cần thiết cho authentication
     */
    @Override
    public void init() throws ServletException {
        super.init();
        this.loginServices = new LoginServices();     // Service xử lý logic đăng nhập
        this.authServices = new AuthServices();       // Service xử lý permissions và modules
        this.userDAO = new UserDAO();                 // DAO truy cập database User
        this.otpDAO = new OtpDAO();                   // DAO truy cập database OTP
        this.emailServices = new EmailServices();     // Service gửi email
        this.config = ConfigService.getInstance();    // Service lấy cấu hình hệ thống
    }

    /**
     * doGet() - Xử lý tất cả yêu cầu GET
     * Phân luồng đến các handler tương ứng dựa trên action từ URI
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = getActionFromPath(request.getRequestURI()); // Trích xuất action từ URI

        switch (action) {
            case "login":
                handleLoginGet(request, response);           // Hiển thị form đăng nhập
                break;
            case "logout":
                handleLogout(request, response);             // Đăng xuất người dùng
                break;
            case "google":
                handleGoogleOAuth(request, response);        // Khởi tạo Google OAuth
                break;
            case "google/callback":
                handleGoogleCallback(request, response);     // Xử lý callback từ Google
                break;
            case "forgot-password":
            case "forgot-password/email":
                handleForgotPasswordEmailGet(request, response); // Form nhập email quên mật khẩu
                break;
            case "forgot-password/otp":
                handleForgotPasswordOtpGet(request, response);    // Form nhập OTP
                break;
            case "forgot-password/reset":
                handleForgotPasswordResetGet(request, response);  // Form đặt lại mật khẩu
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND); // 404 nếu action không hợp lệ
        }
    }

    /**
     * doPost() - Xử lý tất cả yêu cầu POST
     * Phân luồng đến các handler tương ứng dựa trên action từ URI
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = getActionFromPath(request.getRequestURI());

        switch (action) {
            case "login":
                handleLoginPost(request, response);
                break;
            case "logout":
                handleLogout(request, response);
                break;
            case "forgot-password":
            case "forgot-password/email":
                handleForgotPasswordEmailPost(request, response);
                break;
            case "forgot-password/otp":
                handleForgotPasswordOtpPost(request, response);
                break;
            case "forgot-password/reset":
                handleForgotPasswordResetPost(request, response);
                break;
            case "forgot-password/resend":
                handleResendOtpPost(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
    
    /**
     * Trích xuất action từ request URI
     * Ví dụ: "/auth/login" -> "login"
     */
    private String getActionFromPath(String requestURI) {
        if (requestURI.contains("/auth/")) {
            return requestURI.substring(requestURI.indexOf("/auth/") + 6);
        }
        return "";
    }

    // ===== LOGIN ACTIONS =====
    
    /**
     * GET /auth/login - Hiển thị form đăng nhập
     * Kiểm tra trạng thái đăng nhập và chuyển hướng nếu cần
     */
    private void handleLoginGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra xem user đã đăng nhập chưa, nếu rồi thì chuyển về dashboard
        if (isUserLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Kiểm tra cookie "Remember Me" để tự động đăng nhập
        if (checkRememberMeCookie(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Thiết lập tiêu đề trang và hiển thị form đăng nhập
        request.setAttribute("pageTitle", "Đăng nhập");
        request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
    }
    
    /**
     * POST /auth/login - Xử lý đăng nhập từ form
     * Validate input, authenticate user, setup session
     */
    private void handleLoginPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy dữ liệu từ form đăng nhập
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");

        // Validate: Kiểm tra email và password không được rỗng
        if (StringUtils.isNullOrEmpty(email) || StringUtils.isNullOrEmpty(password)) {
            request.setAttribute("error", "Email và mật khẩu không được để trống");
            request.setAttribute("pageTitle", "Đăng nhập");
            request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
            return;
        }

        try {
            // Gọi LoginServices để xác thực thông tin đăng nhập
            List<String> loginResult = loginServices.login(email, password);

            if (loginResult != null && !loginResult.isEmpty()) {
                String status = loginResult.get(0);  // "success" hoặc "error"
                String message = loginResult.size() > 1 ? loginResult.get(1) : "";

                if ("success".equals(status)) {
                    // Lấy thông tin user từ kết quả đăng nhập thành công
                    String token = loginResult.size() > 2 ? loginResult.get(2) : "";
                    String userIdStr = loginResult.size() > 3 ? loginResult.get(3) : "";
                    String role = loginResult.size() > 4 ? loginResult.get(4) : "";

                    // Validate JWT token để đảm bảo tính hợp lệ
                    List<String> validateResult = loginServices.validateToken(token);
                    if ("success".equals(validateResult.get(0))) {
                        // Thiết lập session đầy đủ cho user đã đăng nhập
                        setupUserSession(request, userIdStr, email, role, token);

                        // Nếu user chọn "Remember Me", set cookie để tự động đăng nhập sau
                        if ("on".equals(remember)) {
                            setRememberMeCookie(response, token);
                        }

                        // Redirect về trang trước đó hoặc dashboard
                        String returnUrl = (String) request.getSession().getAttribute("returnUrl");
                        if (returnUrl != null) {
                            request.getSession().removeAttribute("returnUrl");
                            response.sendRedirect(returnUrl);
                        } else {
                            response.sendRedirect(request.getContextPath() + "/dashboard");
                        }
                        return;
                    }
                }

                // Xử lý trường hợp đăng nhập thất bại
                request.setAttribute("error", message.isEmpty() ? "Đăng nhập thất bại" : message);
            } else {
                request.setAttribute("error", "Lỗi hệ thống khi đăng nhập");
            }

        } catch (Exception e) {
            request.setAttribute("error", "Có lỗi xảy ra khi đăng nhập");
            e.printStackTrace();
        }

        // Hiển thị lại form đăng nhập với thông báo lỗi
        request.setAttribute("pageTitle", "Đăng nhập");
        request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
    }

    // ===== LOGOUT ACTION =====
    
    /**
     * GET/POST /auth/logout - Đăng xuất user khỏi hệ thống
     * Invalidate session và xóa remember me cookie
     */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy session hiện tại (nếu có) và invalidate để xóa tất cả dữ liệu
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();  // Xóa toàn bộ session data
        }

        // Xóa Remember Me cookie bằng cách set maxAge = 0
        Cookie rememberMeCookie = new Cookie("rememberMe", "");
        rememberMeCookie.setMaxAge(0);  // Cookie sẽ bị xóa ngay lập tức
        rememberMeCookie.setPath("/");  // Áp dụng cho toàn bộ domain
        response.addCookie(rememberMeCookie);

        // Redirect về trang đăng nhập
        response.sendRedirect(request.getContextPath() + "/auth/login");
    }

    // ===== GOOGLE OAUTH ACTIONS =====
    
    /**
     * GET /auth/google - Khởi tạo Google OAuth flow
     * Tạo URL OAuth và redirect user đến Google để authorize
     */
    private void handleGoogleOAuth(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy cấu hình Google OAuth từ ConfigService
        String clientId = config.getGoogleClientId();        // Client ID của app
        String redirectUri = config.getGoogleRedirectUri();  // URI callback sau khi authorize
        String scope = "openid email profile";               // Phạm vi quyền yêu cầu

        try {
            // Encode các tham số để tránh ký tự đặc biệt trong URL
            String encodedRedirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8.toString());
            String encodedScope = URLEncoder.encode(scope, StandardCharsets.UTF_8.toString());

            // Xây dựng Google OAuth URL với các tham số bắt buộc
            // API Endpoint: https://accounts.google.com/o/oauth2/v2/auth
            // Đây là Google Authorization Endpoint - điểm cuối để yêu cầu ủy quyền
            String googleAuthUrl = "https://accounts.google.com/o/oauth2/v2/auth"
                    + "?client_id=" + clientId                    // ID của ứng dụng
                    + "&redirect_uri=" + encodedRedirectUri      // URL callback
                    + "&scope=" + encodedScope                    // Quyền yêu cầu (email, profile)
                    + "&response_type=code"                       // Yêu cầu authorization code
                    + "&access_type=offline"                      // Để nhận refresh token
                    + "&prompt=select_account";                   // Luôn hiện dialog chọn tài khoản

            System.out.println("Google OAuth URL: " + googleAuthUrl);
            // Redirect user đến Google để đăng nhập và authorize
            response.sendRedirect(googleAuthUrl);
        } catch (Exception e) {
            // Xử lý lỗi khi tạo URL OAuth
            System.err.println("Lỗi tạo Google OAuth URL: " + e.getMessage());
            request.setAttribute("error", "Không thể kết nối với Google");
            request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
        }
    }
    
    /**
     * GET /auth/google/callback - Xử lý callback từ Google OAuth
     *
     * Quy trình hoạt động:
     * 1. Nhận authorization code từ Google (trong parameter "code")
     * 2. Đổi authorization code lấy access token từ Google
     * 3. Sử dụng access token để lấy thông tin user từ Google
     * 4. Kiểm tra email user có tồn tại trong hệ thống không
     * 5. Tạo JWT token và thiết lập session cho user
     * 6. Redirect về trang đích (dashboard hoặc returnUrl)
     */
    private void handleGoogleCallback(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Bước 1: Lấy authorization code từ URL parameter
        // Google sẽ redirect về với parameter "code" chứa authorization code
        String code = request.getParameter("code");
        if (StringUtils.isNullOrEmpty(code)) {
            request.setAttribute("error", "Không nhận được mã xác thực từ Google");
            request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
            return;
        }

        try {
            // Bước 2: Đổi authorization code lấy access token
            // Gọi Google Token Endpoint để trao đổi code lấy access token
            String accessToken = getGoogleToken(code);

            // Bước 3: Sử dụng access token để lấy thông tin user từ Google
            // Gọi Google User Info API để lấy thông tin profile của user
            model.GoogleAccount account = getGoogleUserInfo(accessToken);

            // Kiểm tra xem có lấy được thông tin user từ Google không
            if (account == null || StringUtils.isNullOrEmpty(account.getEmail())) {
                request.setAttribute("error", "Không lấy được email từ Google");
                request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
                return;
            }

            // Bước 4: Kiểm tra email có tồn tại trong hệ thống không
            // Chỉ cho phép đăng nhập nếu email đã được đăng ký trong hệ thống
            User user = null;
            try {
                user = userDAO.findByEmail(account.getEmail());
            } catch (Exception dbError) {
                System.err.println("Database connection error: " + dbError.getMessage());
                request.setAttribute("error", "Lỗi kết nối cơ sở dữ liệu. Vui lòng thử lại sau.");
                request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
                return;
            }

            // Nếu email không tồn tại trong hệ thống, từ chối đăng nhập
            if (user == null) {
                request.getSession().setAttribute("error", "Tài khoản Google này chưa được cấp quyền. Vui lòng liên hệ quản trị viên.");
                response.sendRedirect(request.getContextPath() + "/auth/login");
                return;
            }

            // Bước 5: Tạo JWT token và thiết lập session đầy đủ cho user
            // Lấy thông tin user ID và role từ database
            String userId = user.getUserId() != null ? user.getUserId() :
                           (user.getUserID() != null ? user.getUserID().toString() : "");
            String role = user.getRoleSettingName() != null ? user.getRoleSettingName() : "user";

            // Tạo JWT token để xác thực phiên đăng nhập
            String token = JWTUtils.createToken(userId, user.getUserName(), role);

            // Thiết lập session với đầy đủ thông tin user
            HttpSession session = request.getSession();
            session.setAttribute("userId", userId);
            session.setAttribute("username", user.getUserName());
            session.setAttribute("role", role);
            session.setAttribute("token", token);
            session.setAttribute("isLoggedIn", true);

            // Load đối tượng User đầy đủ từ database để lưu vào session
            try {
                User loggedUser = userDAO.findByUserId(userId);
                session.setAttribute("user", loggedUser);
            } catch (Exception e) {
                System.err.println("Failed to load User object for session: " + e.getMessage());
                session.setAttribute("user", null);
            }

            // Load danh sách quyền (permissions) và modules cho user
            // Để kiểm soát truy cập và hiển thị menu phù hợp
            try {
                List<model.Permission> perms = authServices.getPermissionsForUser(userId);
                session.setAttribute("permissions", perms);
                List<model.Module> modules = authServices.getModulesForUser(userId);
                session.setAttribute("modules", modules);
            } catch (Exception e) {
                // Nếu có lỗi khi load permissions, set danh sách rỗng
                session.setAttribute("permissions", new java.util.ArrayList<>());
                session.setAttribute("modules", new java.util.ArrayList<>());
            }

            // Bước 6: Redirect về trang đích
            // Ưu tiên redirect về returnUrl (nếu có), nếu không thì về dashboard
            String returnUrl = (String) session.getAttribute("returnUrl");
            if (StringUtils.isNotNullAndNotEmpty(returnUrl)) {
                session.removeAttribute("returnUrl");
                response.sendRedirect(returnUrl);
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }

        } catch (Exception e) {
            // Xử lý lỗi tổng thể trong quá trình OAuth callback
            request.setAttribute("error", "Lỗi khi xử lý đăng nhập Google: " + e.getMessage());
            request.getRequestDispatcher(SIGN_IN_JSP).forward(request, response);
        }
    }

    // ===== FORGOT PASSWORD ACTIONS =====
    
    /**
     * GET /auth/forgot-password - Hiển thị form nhập email
     */
    private void handleForgotPasswordEmailGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(FORGOT_EMAIL_JSP).forward(request, response);
    }
    
    /**
     * POST /auth/forgot-password - Xử lý gửi OTP
     */
    private void handleForgotPasswordEmailPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        
        if (StringUtils.isNullOrEmpty(email)) {
            request.setAttribute("error", "Vui lòng nhập email");
            request.getRequestDispatcher(FORGOT_EMAIL_JSP).forward(request, response);
            return;
        }
        
        // Lưu email vào session để các bước tiếp theo sử dụng
        HttpSession session = request.getSession();
        session.setAttribute("forgotEmail", email);

        // Tạo OTP và gửi
        String otp = StringUtils.generateNumericOtp(6);
        boolean sent = emailServices.sendOtp(email, otp);
        if (!sent) {
            request.setAttribute("error", "Không thể gửi email OTP. Vui lòng thử lại sau.");
            request.getRequestDispatcher(FORGOT_EMAIL_JSP).forward(request, response);
            return;
        }

        // Dọn dẹp OTP cũ trước khi tạo mới
        User user = userDAO.findByEmail(email);
        if (user != null) {
            int cleanedCount = otpDAO.cleanupExpiredOtps(user.getUserID());
            System.out.println("Đã dọn dẹp " + cleanedCount + " OTP cũ cho user: " + email);
        }

        // Lưu OTP vào database
        Instant expiry = Instant.now().plus(10, ChronoUnit.MINUTES);
        boolean otpSaved = otpDAO.createOtpByEmail(email, otp, expiry);
        if (!otpSaved) {
            request.setAttribute("error", "Không thể tạo OTP. Vui lòng thử lại sau.");
            request.getRequestDispatcher(FORGOT_EMAIL_JSP).forward(request, response);
            return;
        }

        session.setAttribute("ms", "Đã có một mã OTP được gửi về email của bạn. Vui lòng kiểm tra tin nhắn");
        response.sendRedirect(request.getContextPath() + "/auth/forgot-password/otp");
    }
    
    /**
     * GET /auth/forgot-password/otp - Hiển thị form nhập OTP
     */
    private void handleForgotPasswordOtpGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        String email = (String) session.getAttribute("forgotEmail");
        
        if (StringUtils.isNullOrEmpty(email)) {
            response.sendRedirect(request.getContextPath() + "/auth/forgot-password");
            return;
        }
        
        request.setAttribute("email", email);
        request.getRequestDispatcher(FORGOT_OTP_JSP).forward(request, response);
    }
    
    /**
     * POST /auth/forgot-password/otp - Xác thực OTP
     */
    private void handleForgotPasswordOtpPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        String otp = request.getParameter("otp");
        
        if (StringUtils.isNullOrEmpty(email)) {
            response.sendRedirect(request.getContextPath() + "/auth/forgot-password");
            return;
        }

        if (StringUtils.isNullOrEmpty(otp)) {
            request.setAttribute("error", "Vui lòng nhập mã OTP");
            request.setAttribute("email", email);
            request.getRequestDispatcher(FORGOT_OTP_JSP).forward(request, response);
            return;
        }

        // Xác thực OTP từ database
        model.Otp validOtp = otpDAO.validateOtpByEmail(email, otp);
        
        if (validOtp == null) {
            request.setAttribute("error", "Mã OTP không đúng hoặc đã hết hạn. Vui lòng gửi lại yêu cầu.");
            request.setAttribute("email", email);
            request.getRequestDispatcher(FORGOT_OTP_JSP).forward(request, response);
            return;
        }

        // Đánh dấu OTP đã được sử dụng
        boolean marked = otpDAO.markOtpAsUsed(validOtp.getOtpId());
        if (!marked) {
            request.setAttribute("error", "Có lỗi xảy ra. Vui lòng thử lại.");
            request.setAttribute("email", email);
            request.getRequestDispatcher(FORGOT_OTP_JSP).forward(request, response);
            return;
        }

        // Lưu email đã xác thực vào session để bước tiếp theo
        request.getSession().setAttribute("verifiedEmail", email);
        response.sendRedirect(request.getContextPath() + "/auth/forgot-password/reset");
    }
    
    /**
     * GET /auth/forgot-password/reset - Hiển thị form đặt lại mật khẩu
     */
    private void handleForgotPasswordResetGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
    }
    
    /**
     * POST /auth/forgot-password/reset - Đặt lại mật khẩu
     * Validate mật khẩu mới và cập nhật vào database
     */
    private void handleForgotPasswordResetPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy dữ liệu từ form
        String email = request.getParameter("email");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        HttpSession session = request.getSession();
        String verifiedEmail = (String) session.getAttribute("verifiedEmail");

        // Kiểm tra xem email đã được xác thực qua OTP chưa
        if (StringUtils.isNullOrEmpty(verifiedEmail)) {
            request.setAttribute("error", "Phiên làm việc đã hết hạn. Vui lòng thực hiện lại từ đầu.");
            request.getRequestDispatcher(FORGOT_EMAIL_JSP).forward(request, response);
            return;
        }

        // Validate dữ liệu đầu vào
        if (StringUtils.isNullOrEmpty(newPassword) || StringUtils.isNullOrEmpty(confirmPassword)) {
            request.setAttribute("error", "Vui lòng nhập mật khẩu mới và xác nhận mật khẩu");
            request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
            return;
        }

        // Kiểm tra độ dài mật khẩu (tối thiểu 8 ký tự)
        if (newPassword.length() < 8) {
            request.setAttribute("error", "Mật khẩu phải có ít nhất 8 ký tự");
            request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
            return;
        }

        // Kiểm tra mật khẩu xác nhận có khớp không
        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp");
            request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
            return;
        }

        // Validate độ mạnh mật khẩu (tùy chọn nhưng khuyến nghị)
        if (!StringUtils.isValidPassword(newPassword)) {
            request.setAttribute("error", "Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường và số");
            request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
            return;
        }

        try {
            // Hash mật khẩu mới
            String hashedPassword = StringUtils.hashPassword(newPassword);

            // Kiểm tra mật khẩu mới có trùng với mật khẩu hiện tại không
            if (userDAO.isPasswordSameAsCurrent(verifiedEmail, hashedPassword)) {
                request.setAttribute("error", "Mật khẩu mới không được trùng với mật khẩu hiện tại");
                request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
                return;
            }

            // Cập nhật mật khẩu trong database
            boolean updated = userDAO.changePasswordFromEmail(verifiedEmail, hashedPassword);

            if (updated) {
                // Xóa thông tin xác thực khỏi session
                session.removeAttribute("verifiedEmail");
                session.removeAttribute("forgotEmail");

                // Set thông báo thành công và redirect về login
                session.setAttribute("ms", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập.");
                response.sendRedirect(request.getContextPath() + "/auth/login");
            } else {
                request.setAttribute("error", "Không thể đặt lại mật khẩu. Vui lòng thử lại.");
                request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
            }

        } catch (Exception e) {
            request.setAttribute("error", "Có lỗi xảy ra khi đặt lại mật khẩu");
            request.getRequestDispatcher(FORGOT_RESET_JSP).forward(request, response);
        }
    }
    
    /**
     * POST /auth/forgot-password/resend - Gửi lại OTP
     */
    private void handleResendOtpPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        
        // TODO: Implement resend OTP logic
        
        request.setAttribute("message", "OTP đã được gửi lại");
        request.getRequestDispatcher(FORGOT_OTP_JSP).forward(request, response);
    }

    // ===== PHƯƠNG THỨC HỖ TRỢ =====

    /**
     * Thiết lập session cho người dùng đã đăng nhập
     * Load đầy đủ thông tin user, permissions và modules
     */
    private void setupUserSession(HttpServletRequest request, String userIdStr, String email, String role, String token) {
        HttpSession session = request.getSession();

        try {
            // Lưu thông tin cơ bản của user
            session.setAttribute("userId", userIdStr);
            session.setAttribute("username", email);
            session.setAttribute("role", role);
            session.setAttribute("token", token);
            session.setAttribute("isLoggedIn", true);

            // Load đầy đủ User object từ database
            User user = userDAO.findByUserId(userIdStr);
            if (user != null) {
                session.setAttribute("user", user);
            }

            // Load danh sách quyền của user
            List<model.Permission> permissions = authServices.getPermissionsForUser(userIdStr);
            session.setAttribute("permissions", permissions);

            // Load danh sách modules để hiển thị sidebar
            List<model.Module> modules = authServices.getModulesForUser(userIdStr);
            session.setAttribute("modules", modules);

        } catch (Exception e) {
            System.err.println("Lỗi khi thiết lập session: " + e.getMessage());
            session.setAttribute("permissions", new java.util.ArrayList<>());
            session.setAttribute("modules", new java.util.ArrayList<>());
        }
    }
    
    /**
     * Kiểm tra user đã đăng nhập chưa
     */
    private boolean isUserLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Boolean isLoggedIn = (Boolean) session.getAttribute("isLoggedIn");
            return Boolean.TRUE.equals(isLoggedIn);
        }
        return false;
    }
    
    /**
     * Set Remember Me cookie
     */
    private void setRememberMeCookie(HttpServletResponse response, String token) {
        Cookie rememberMeCookie = new Cookie("rememberMe", token);
        rememberMeCookie.setMaxAge(30 * 24 * 60 * 60); // 30 ngày
        rememberMeCookie.setPath("/");
        rememberMeCookie.setHttpOnly(true);
        response.addCookie(rememberMeCookie);
    }
    
    /**
     * Kiểm tra Remember Me cookie
     */
    private boolean checkRememberMeCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("rememberMe".equals(cookie.getName())) {
                    String token = cookie.getValue();
                    List<String> result = loginServices.validateToken(token);
                    if ("success".equals(result.get(0))) {
                        // Tự động đăng nhập - result format: [success, userId, username, role]
                        HttpSession session = request.getSession();
                        session.setAttribute("userId", result.get(1));
                        session.setAttribute("username", result.get(2));
                        session.setAttribute("role", result.get(3));
                        session.setAttribute("token", token);
                        session.setAttribute("isLoggedIn", true);
                        
                        // Load full User object into session
                        try {
                            User rememberedUser = userDAO.findByUserId(result.get(1));
                            session.setAttribute("user", rememberedUser);
                        } catch (Exception e) {
                            System.err.println("Failed to load remembered User: " + e.getMessage());
                            session.setAttribute("user", null);
                        }
                        
                        // Load permissions for user and store in session
                        try {
                            List<model.Permission> perms = authServices.getPermissionsForUser(result.get(1));
                            session.setAttribute("permissions", perms);
                            List<model.Module> modules = authServices.getModulesForUser(result.get(1));
                            session.setAttribute("modules", modules);
                        } catch (Exception e) {
                            System.err.println("Failed to load permissions for user " + result.get(1) + ": " + e.getMessage());
                            session.setAttribute("permissions", new java.util.ArrayList<>());
                            session.setAttribute("modules", new java.util.ArrayList<>());
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    // ===== GOOGLE OAUTH HELPER METHODS =====

    /**
     * Đổi authorization code lấy access token từ Google
     * API Endpoint: https://oauth2.googleapis.com/token (Google Token Endpoint)
     * Đây là điểm cuối để trao đổi authorization code lấy access token
     */
    private String getGoogleToken(String code) throws IOException {
        HttpClient client = HttpClients.createDefault();
        String tokenEndpoint = config.getGoogleTokenEndpoint(); // https://oauth2.googleapis.com/token
        HttpPost post = new HttpPost(tokenEndpoint);

        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("client_id", config.getGoogleClientId()));
        params.add(new BasicNameValuePair("client_secret", config.getGoogleClientSecret()));
        params.add(new BasicNameValuePair("redirect_uri", config.getGoogleRedirectUri()));
        params.add(new BasicNameValuePair("code", code));
        params.add(new BasicNameValuePair("grant_type", config.getGoogleGrantType()));

        post.setEntity(new UrlEncodedFormEntity(params));

        try (CloseableHttpResponse response = (CloseableHttpResponse) client.execute(post)) {
            byte[] bytes = response.getEntity().getContent().readAllBytes();
            String json = new String(bytes, StandardCharsets.UTF_8);
            JsonObject jobj = new Gson().fromJson(json, JsonObject.class);
            return jobj.get("access_token").getAsString();
        }
    }

    /**
     * Lấy thông tin user từ Google sử dụng access token
     * API Endpoint: https://www.googleapis.com/oauth2/v2/userinfo (Google User Info Endpoint)
     * Đây là điểm cuối để lấy thông tin profile của user sau khi có access token
     */
    private model.GoogleAccount getGoogleUserInfo(String accessToken) throws IOException {
        HttpClient client = HttpClients.createDefault();
        String infoEndpoint = config.getGoogleUserInfoEndpoint() + accessToken; // https://www.googleapis.com/oauth2/v2/userinfo?access_token=...
        HttpGet get = new HttpGet(infoEndpoint);

        try (CloseableHttpResponse response = (CloseableHttpResponse) client.execute(get)) {
            byte[] bytes = response.getEntity().getContent().readAllBytes();
            String json = new String(bytes, StandardCharsets.UTF_8);
            return new Gson().fromJson(json, model.GoogleAccount.class);
        }
    }
}