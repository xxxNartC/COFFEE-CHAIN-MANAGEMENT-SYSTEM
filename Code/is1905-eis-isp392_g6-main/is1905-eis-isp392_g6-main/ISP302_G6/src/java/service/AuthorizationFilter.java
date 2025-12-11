package service;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import service.PermissionService;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 🎯 FILTER PHÂN QUYỀN TỰ ĐỘNG
 *
 * Filter này hoạt động như một "Gate Keeper" đứng trước tất cả request
 * để kiểm tra quyền truy cập dựa trên path. Đây là điểm kiểm soát tập trung
 * toàn bộ logic bảo mật của ứng dụng.
 *
 * 🔄 LUỒNG HOẠT ĐỘNG:
 * 1. Mọi request HTTP đều đi qua filter này trước (nhờ @WebFilter("/*"))
 * 2. Filter kiểm tra: public path → session → admin → permission → cho phép/từ chối
 * 3. Nếu có quyền → request tiếp tục đến Controller
 * 4. Nếu không có quyền → trả về 403 Forbidden
 */
@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    private PermissionService permissionService;
    //api
    // Danh sách các path không cần kiểm tra quyền
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/auth/login",
            "/auth/logout",
            "/auth/google",
            "/auth/google/callback",
            "/auth/forgot-password",
            "/auth/forgot-password/email",
            "/auth/forgot-password/otp",
            "/auth/forgot-password/reset",
            "/auth/forgot-password/resend",
            "/css/",
            "/js/",
            "/images/",
            "/plugins/",
            "/assets/",
            "/assets/", // ✅ Thêm dòng này để bỏ qua tài nguyên trong /assets/
            "/api/",
            "/favicon.ico",
            "/error"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.permissionService = new PermissionService();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        // In log path để debug
        System.out.println("Request path: " + path);

        // Bỏ qua kiểm tra quyền cho các đường dẫn công khai
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Kiểm tra đăng nhập
        HttpSession session = httpRequest.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            httpRequest.getSession().setAttribute("error", "Vui lòng đăng nhập");
            httpResponse.sendRedirect(contextPath + "/auth/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            httpRequest.getSession().setAttribute("error", "Vui lòng đăng nhập");
            httpResponse.sendRedirect(contextPath + "/auth/login");
            return;
        }

        // Nếu là admin thì bỏ qua kiểm tra quyền
        if (permissionService.isAdmin(user)) {
            chain.doFilter(request, response);
            return;
        }

        // Kiểm tra quyền truy cập của user
        if (!permissionService.hasPermission(user, path)) {
            System.out.println("Access denied for path: " + path);
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang này.");
            return;
        }
        if (!permissionService.hasPermission(user, path)) {
            System.out.println("Access denied for path: " + path);
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang này.");
            return;
        }
//        if (!permissionService.hasPermission(user, path)) {   // mở ra nếu muốn về dashboard
//            System.out.println("Path địt mẹ mày" + path);
//        } // Không có quyền, redirect về dashboard hoặc hiển thị lỗi 
//        httpRequest.setAttribute("error", "Bạn không có quyền truy cập trang này"); 
//        httpRequest.getRequestDispatcher("/dashboard").forward(httpRequest, httpResponse); return; }

        // Có quyền → tiếp tục
        chain.doFilter(request, response);
    }

    /**
     * Kiểm tra xem đường dẫn có nằm trong danh sách công khai hoặc file tĩnh
     * không.
     */
    private boolean isPublicPath(String path) {
        if (path == null) {
            return true;
        }

        // Loại bỏ query string nếu có
        String cleanPath = path;
        int qIndex = cleanPath.indexOf('?');
        if (qIndex >= 0) {
            cleanPath = cleanPath.substring(0, qIndex);
        }

        // Kiểm tra thư mục public
        for (String publicPath : PUBLIC_PATHS) {
            if (cleanPath.equals(publicPath) || cleanPath.startsWith(publicPath)) {
                return true;
            }
        }

        // Kiểm tra phần mở rộng file tĩnh
        if (cleanPath.matches(".*\\.(css|js|png|jpe?g|gif|ico|woff2?|ttf|svg|map)$")) {
            return true;
        }

        return false;
    }

    @Override
    public void destroy() {
        // Không cần cleanup
    }
}
