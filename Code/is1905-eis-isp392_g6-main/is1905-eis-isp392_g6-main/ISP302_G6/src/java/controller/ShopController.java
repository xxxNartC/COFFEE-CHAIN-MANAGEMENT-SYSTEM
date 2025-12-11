package controller;

import model.Shop;
import model.User;
import model.Order;
import model.ShopStatistics;
import service.ShopService;
import service.StringUtils;
import dao.OrderDAO;
import dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller chính cho tất cả chức năng shop management
 * Gộp ShopList, ShopAdd, ShopDetails, ShopApiGenerate vào một controller theo mô hình MVC
 */
@WebServlet(name = "ShopController", urlPatterns = {
    "/shops",
    "/shops/create", 
    "/shops/edit",
    "/shops/details",
    "/shops/api/generate"
})
public class ShopController extends HttpServlet {

    // Services và DAOs
    private ShopService shopService;
    private OrderDAO orderDAO;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        this.shopService = new ShopService();
        this.orderDAO = new OrderDAO();
        this.userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = getActionFromPath(request.getRequestURI());
        
        switch (action) {
            case "shops":
                handleShopListGet(request, response);
                break;
            case "shops/create":
                handleShopAddGet(request, response);
                break;
            case "shops/edit":
                handleShopEditGet(request, response);
                break;
            case "shops/details":
                handleShopDetailsGet(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = getActionFromPath(request.getRequestURI());
        
        switch (action) {
            case "shops":
                handleShopListPost(request, response);
                break;
            case "shops/create":
                handleShopAddPost(request, response);
                break;
            case "shops/edit":
                handleShopEditPost(request, response);
                break;
            case "shops/api/generate":
                handleShopApiGenerate(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
    
    /**
     * Trích xuất action từ request URI
     * Ví dụ: "/shops/create" -> "shops/create"
     */
    private String getActionFromPath(String requestURI) {
        // Lấy path sau context path
        int lastSlash = requestURI.lastIndexOf('/');
        if (requestURI.contains("/shops")) {
            int shopsIndex = requestURI.indexOf("/shops");
            return requestURI.substring(shopsIndex + 1); // Bỏ dấu '/' đầu
        }
        return "";
    }

    // ===== SHOP LIST ACTIONS =====
    
    /**
     * GET /shops - Hiển thị danh sách shop với phân trang
     */
    private void handleShopListGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        try {
            // Lấy các tham số từ request
            String searchTerm = request.getParameter("search");
            String showAll = request.getParameter("showAll");
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");

            // Giá trị phân trang mặc định
            int page = 1;
            int pageSize = 10; // Mặc định 10 items mỗi trang

            try {
                if (pageStr != null && !pageStr.trim().isEmpty()) {
                    page = Integer.parseInt(pageStr);
                    if (page < 1) page = 1;
                }
                if (pageSizeStr != null && !pageSizeStr.trim().isEmpty()) {
                    pageSize = Integer.parseInt(pageSizeStr);
                    if (pageSize < 1) pageSize = 10;
                    if (pageSize > 100) pageSize = 100; // Tối đa 100 items mỗi trang
                }
            } catch (NumberFormatException e) {
                // Sử dụng giá trị mặc định nếu parse lỗi
            }

            List<Shop> shops = new ArrayList<>();
            ShopStatistics stats = null;
            int totalShops = 0;
            int totalPages = 0;

            // Xác định nguồn dữ liệu shops dựa trên tham số
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                // Trường hợp tìm kiếm: kiểm tra user đã đăng nhập để tìm kiếm theo user
                User sessUser = (User) request.getSession().getAttribute("user");
                if (sessUser != null) {
                    shops = shopService.searchShopsForUserWithPagination(sessUser.getUserID(), searchTerm, page, pageSize);
                    totalShops = shopService.countSearchShopsForUser(sessUser.getUserID(), searchTerm);
                } else {
                    // Fallback: tìm kiếm tất cả shops nếu không có user session
                    shops = shopService.searchShopsWithPagination(searchTerm, page, pageSize);
                    totalShops = shopService.countSearchShops(searchTerm);
                }
                request.setAttribute("searchTerm", searchTerm);
                request.setAttribute("searchMessage", "Kết quả tìm kiếm cho: \"" + searchTerm + "\" (" + totalShops + " cửa hàng)");
            } else if ("true".equals(showAll)) {
                // Nút "Tất cả" - hiển thị TẤT CẢ shops của user (Active + Inactive)
                User sessUser = (User) request.getSession().getAttribute("user");
                if (sessUser != null) {
                    shops = shopService.getShopsForUserWithPagination(sessUser.getUserID(), page, pageSize);
                    totalShops = shopService.countShopsForUser(sessUser.getUserID());
                    stats = shopService.getShopStatistics(sessUser.getUserID());
                    request.setAttribute("showingAll", true);
                } else {
                    // Fallback: hiển thị tất cả shops trong hệ thống
                    shops = shopService.getShopsWithPagination(page, pageSize, true);
                    totalShops = shopService.countShops(true);
                    request.setAttribute("showingAll", true);
                }
            } else if ("true".equals(request.getParameter("showInactive"))) {
                // Nút "Ngưng hoạt động" - chỉ hiển thị shops INACTIVE của user
                User sessUser = (User) request.getSession().getAttribute("user");
                if (sessUser != null) {
                    shops = shopService.getInactiveShopsForUserWithPagination(sessUser.getUserID(), page, pageSize);
                    totalShops = shopService.countInactiveShopsForUser(sessUser.getUserID());
                    stats = shopService.getShopStatistics(sessUser.getUserID());
                    request.setAttribute("showingInactive", true);
                } else {
                    // Fallback: hiển thị tất cả shops inactive trong hệ thống
                    shops = shopService.getShopsWithPagination(page, pageSize, false); // Cần method riêng cho inactive
                    totalShops = shopService.countShops(false);
                    request.setAttribute("showingInactive", true);
                }
            } else {
                // Mặc định: hiển thị shops ACTIVE của user (không có nút riêng)
                User sessUser = (User) request.getSession().getAttribute("user");
                if (sessUser != null) {
                    shops = shopService.getActiveShopsForUserWithPagination(sessUser.getUserID(), page, pageSize);
                    totalShops = shopService.countActiveShopsForUser(sessUser.getUserID());
                    stats = shopService.getShopStatistics(sessUser.getUserID());
                } else {
                    // Fallback: hiển thị tất cả shops active trong hệ thống
                    shops = shopService.getShopsWithPagination(page, pageSize, false);
                    totalShops = shopService.countShops(false);
                }
            }

            // Tính toán thông tin phân trang
            totalPages = (int) Math.ceil((double) totalShops / pageSize);

            // Thiết lập attributes cho JSP
            request.setAttribute("shops", shops);
            request.setAttribute("shopCount", totalShops);
            request.setAttribute("currentPage", page);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalShops", totalShops);
            request.setAttribute("hasPrevious", page > 1);
            request.setAttribute("hasNext", page < totalPages);
            request.setAttribute("previousPage", page - 1);
            request.setAttribute("nextPage", page + 1);

            if (stats != null) {
                request.setAttribute("stats", stats);
            }

            // Forward đến JSP
            request.getRequestDispatcher("/view/shop/shop-list.jsp").forward(request, response);
            
        } catch (Exception e) {
            request.setAttribute("error", "Có lỗi xảy ra khi tải danh sách cửa hàng: " + e.getMessage());
            request.getRequestDispatcher("/view/shop/shop-list.jsp").forward(request, response);
        }
    }
    
    /**
     * POST /shops - Xử lý các actions (update, toggle-status, delete)
     */
    private void handleShopListPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        String action = request.getParameter("action");
        
        try {
            if ("update".equals(action)) {
                handleUpdateShop(request, response);
            } else if ("toggle-status".equals(action)) {
                handleToggleShopStatus(request, response);
            } else {
                // Default redirect to GET
                response.sendRedirect(request.getContextPath() + "/shops");
            }
        } catch (Exception e) {
            HttpSession session = request.getSession();
            session.setAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/shops");
        }
    }

    // ===== SHOP ADD ACTIONS =====
    
    /**
     * GET /shops/create - Hiển thị form thêm shop
     */
    private void handleShopAddGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
    }
    
    /**
     * POST /shops/create - Xử lý tạo shop mới
     */
    private void handleShopAddPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        try {
            // Lấy dữ liệu từ form
            String shopName = request.getParameter("shopName");
            String address = request.getParameter("address");
            String apiEndpoint = request.getParameter("apiEndpoint");
            String status = request.getParameter("status");

            // Validate phía server
            if (shopName == null || shopName.trim().isEmpty()) {
                request.setAttribute("error", "Tên cửa hàng không được để trống");
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            if (address == null || address.trim().isEmpty()) {
                request.setAttribute("error", "Địa chỉ không được để trống");
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            if (apiEndpoint == null || apiEndpoint.trim().isEmpty()) {
                request.setAttribute("error", "API Endpoint không được để trống");
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            // Validate bổ sung
            if (!StringUtils.isValidShopNameLength(shopName)) {
                request.setAttribute("error", "Tên cửa hàng phải có ít nhất 2 ký tự và không được vượt quá 100 ký tự");
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            if (!StringUtils.isValidAddressLength(address)) {
                request.setAttribute("error", "Địa chỉ phải có ít nhất 10 ký tự và không được vượt quá 255 ký tự");
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            // Kiểm tra tên shop trùng lặp
            if (shopService.isShopNameExists(shopName.trim())) {
                request.setAttribute("error", "Tên cửa hàng \"" + shopName.trim() + "\" đã tồn tại. Vui lòng chọn tên khác.");
                request.setAttribute("shopName", shopName.trim());
                request.setAttribute("address", address.trim());
                request.setAttribute("apiEndpoint", apiEndpoint.trim());
                request.setAttribute("status", status);
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            // Tạo Shop object
            Shop shop = new Shop();
            shop.setShopName(shopName.trim());
            shop.setAddress(address.trim());
            shop.setApiEndpoint(apiEndpoint.trim());
            shop.setStatus(status != null ? status : "Active");

            // Lấy user hiện tại từ session
            User user = (User) request.getSession().getAttribute("user");
            if (user == null) {
                request.setAttribute("error", "Bạn cần đăng nhập để thêm cửa hàng");
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
                return;
            }

            // Tạo shop và tự động gán cho user (transactional)
            int result = shopService.createShop(shop, user.getUserID());

            if (result > 0) {
                HttpSession session = request.getSession();
                session.setAttribute("success", "Thêm cửa hàng thành công!");
                response.sendRedirect(request.getContextPath() + "/shops");
            } else {
                // Debug: Log chi tiết lỗi
                System.err.println("ShopController.handleShopAddPost: createShop failed, result=" + result);
                System.err.println("Shop data: name=" + shop.getShopName() + ", address=" + shop.getAddress() + ", api=" + shop.getApiEndpoint() + ", status=" + shop.getStatus());
                System.err.println("User ID: " + user.getUserID());

                String errorMessage = "Không thể thêm cửa hàng. Vui lòng thử lại.";
                if (result == -2) {
                    errorMessage = "Tên cửa hàng \"" + shopName.trim() + "\" đã tồn tại. Vui lòng chọn tên khác.";
                } else if (result == -1) {
                    errorMessage = "Dữ liệu không hợp lệ hoặc lỗi hệ thống. Vui lòng kiểm tra lại thông tin.";
                }

                request.setAttribute("error", errorMessage);
                request.setAttribute("shopName", shopName.trim());
                request.setAttribute("address", address.trim());
                request.setAttribute("apiEndpoint", apiEndpoint.trim());
                request.setAttribute("status", status);
                request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            request.setAttribute("error", "Có lỗi xảy ra khi thêm cửa hàng: " + e.getMessage());
            request.getRequestDispatcher("/view/shop/shop-add.jsp").forward(request, response);
        }
    }

    /**
     * GET /shops/edit?id=... - Hiển thị form chỉnh sửa shop
     */
    private void handleShopEditGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String shopIdStr = request.getParameter("id");
        if (shopIdStr == null || shopIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("error", "ID cửa hàng không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/shops");
            return;
        }

        try {
            int shopId = Integer.parseInt(shopIdStr);
            Shop shop = shopService.getShopById(shopId);
            if (shop == null) {
                request.getSession().setAttribute("error", "Không tìm thấy cửa hàng");
                response.sendRedirect(request.getContextPath() + "/shops");
                return;
            }

            request.setAttribute("shop", shop);
            request.getRequestDispatcher("/view/shop/shop-edit.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("error", "ID cửa hàng không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/shops");
        }
    }

    /**
     * POST /shops/edit - Xử lý cập nhật shop
     */
    private void handleShopEditPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String shopIdStr = request.getParameter("shopId");
        if (shopIdStr == null || shopIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("error", "ID cửa hàng không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/shops");
            return;
        }

        try {
            int shopId = Integer.parseInt(shopIdStr);
            ShopUpdateResult result = processShopUpdate(request, shopId);

            if (!result.success) {
                request.setAttribute("error", result.message);
                request.setAttribute("shop", result.shop != null ? result.shop : shopService.getShopById(shopId));
                request.getRequestDispatcher("/view/shop/shop-edit.jsp").forward(request, response);
                return;
            }

            request.getSession().setAttribute("ms", "Cập nhật cửa hàng thành công!");
            response.sendRedirect(request.getContextPath() + "/shops");

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("error", "ID cửa hàng không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/shops");
        }
    }

    // ===== SHOP DETAILS ACTIONS =====
    
    /**
     * GET /shops/details?id=... - Hiển thị chi tiết shop
     */
    private void handleShopDetailsGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì redirect về login
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            request.getSession().setAttribute("error", "Vui lòng đăng nhập để truy cập trang này");
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        try {
            String shopIdStr = request.getParameter("id");
            if (shopIdStr == null || shopIdStr.trim().isEmpty()) {
                request.setAttribute("error", "ID cửa hàng không hợp lệ");
                response.sendRedirect(request.getContextPath() + "/shops");
                return;
            }
            
            int shopId = Integer.parseInt(shopIdStr);
            
            // Load shop details
            Shop shop = shopService.getShopById(shopId);
            if (shop == null) {
                request.setAttribute("error", "Không tìm thấy cửa hàng");
                response.sendRedirect(request.getContextPath() + "/shops");
                return;
            }
            
            // Load recent orders
            List<Order> recentOrders = orderDAO.getRecentOrdersByShop(shopId, 10);
            
            // Load users of this shop
            List<User> shopUsers = userDAO.getUsersByShopId(shopId);
            
            // Set attributes
            request.setAttribute("shop", shop);
            request.setAttribute("recentOrders", recentOrders);
            request.setAttribute("shopUsers", shopUsers);
            
            // Forward to JSP
            request.getRequestDispatcher("/view/shop/shop-details.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID cửa hàng không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/shops");
        } catch (Exception e) {
            request.setAttribute("error", "Có lỗi xảy ra khi tải chi tiết cửa hàng: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/shops");
        }
    }

    // ===== SHOP API GENERATE ACTION =====
    
    /**
     * POST /shops/api/generate - Generate unique API endpoint (AJAX)
     */
    private void handleShopApiGenerate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra session - nếu không có session hoặc không có user thì trả về lỗi 401
        HttpSession checkSession = request.getSession(false);
        if (checkSession == null || checkSession.getAttribute("user") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"Vui lòng đăng nhập để truy cập API này\"}");
            out.flush();
            return;
        }
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            User user = (User) request.getSession().getAttribute("user");
            if (user == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print("{\"error\":\"unauthenticated\"}");
                return;
            }

            String shopName = request.getParameter("shopName");
            if (shopName == null || shopName.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"shopName is required\"}");
                return;
            }

            // Generate unique API endpoint
            String username = user.getUserName() != null ? user.getUserName() : "user";
            String apiEndpoint = shopService.generateUniqueApiEndpoint(username, shopName, user.getUserID());
            
            out.print("{\"apiEndpoint\":\"" + apiEndpoint + "\"}");
            
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Internal server error: " + e.getMessage() + "\"}");
        } finally {
            out.flush();
        }
    }

    // ===== HELPER METHODS FOR SHOP LIST ACTIONS =====

    /**
     * Validate và cập nhật shop dựa trên dữ liệu request
     * Trả về kết quả cập nhật với thông tin lỗi nếu có
     */
    private ShopUpdateResult processShopUpdate(HttpServletRequest request, int shopId) {
        ShopUpdateResult result = new ShopUpdateResult();

        // Lấy thông tin shop hiện tại từ database
        Shop existingShop = shopService.getShopById(shopId);
        if (existingShop == null) {
            result.message = "Không tìm thấy cửa hàng";
            return result;
        }

        // Lấy dữ liệu từ form request
        String shopNameParam = request.getParameter("shopName");
        String addressParam = request.getParameter("address");
        String apiEndpointParam = request.getParameter("apiEndpoint");
        String descriptionParam = request.getParameter("description");
        String statusParam = request.getParameter("status");

        // Trim whitespace
        String shopName = shopNameParam != null ? shopNameParam.trim() : "";
        String address = addressParam != null ? addressParam.trim() : "";
        String apiEndpoint = apiEndpointParam != null ? apiEndpointParam.trim() : "";
        String description = descriptionParam != null ? descriptionParam.trim() : "";
        String status = statusParam != null ? statusParam.trim() : "";

        // Chuẩn hóa trạng thái
        String normalizedStatus;
        if ("Active".equalsIgnoreCase(status)) {
            normalizedStatus = "Active";
        } else if ("Inactive".equalsIgnoreCase(status)) {
            normalizedStatus = "Inactive";
        } else {
            normalizedStatus = existingShop.getStatus(); // Giữ nguyên nếu không hợp lệ
        }

        // Tạo draft shop object để update
        Shop draftShop = new Shop();
        draftShop.setShopID(shopId);
        draftShop.setShopName(shopName);
        draftShop.setAddress(address);
        draftShop.setApiEndpoint(apiEndpoint); // Cho phép cập nhật API endpoint
        draftShop.setDescription(description);
        draftShop.setStatus(normalizedStatus);
        result.shop = draftShop;

        // Validate dữ liệu đầu vào
        if (shopName.isEmpty()) {
            result.message = "Tên cửa hàng không được để trống";
            return result;
        }

        if (!StringUtils.isValidShopNameLength(shopName)) {
            result.message = "Tên cửa hàng phải có ít nhất 2 ký tự và không được vượt quá 100 ký tự";
            return result;
        }

        if (!StringUtils.isValidAddressLength(address)) {
            result.message = "Địa chỉ phải có ít nhất 10 ký tự và không được vượt quá 255 ký tự";
            return result;
        }

        // Validate API endpoint
        if (apiEndpoint.isEmpty()) {
            result.message = "API Endpoint không được để trống";
            return result;
        }

        // Validate description
        if (description.length() > 500) {
            result.message = "Mô tả không được vượt quá 500 ký tự";
            return result;
        }

        // Kiểm tra tên shop trùng lặp (exclude shop hiện tại)
        if (shopService.isShopNameExists(shopName, shopId)) {
            result.message = "Tên cửa hàng \"" + shopName + "\" đã tồn tại. Vui lòng chọn tên khác.";
            return result;
        }

        // Cập nhật vào database
        boolean updated = shopService.updateShop(draftShop);
        if (!updated) {
            result.message = "Không thể cập nhật cửa hàng. Vui lòng thử lại.";
            return result;
        }

        // Thành công
        result.success = true;
        result.message = null;
        return result;
    }

    private static class ShopUpdateResult {
        boolean success;
        String message;
        Shop shop;
    }
    
    /**
     * Xử lý cập nhật thông tin shop từ form POST
     * Validate dữ liệu và cập nhật vào database
     */
    private void handleUpdateShop(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        String shopIdStr = request.getParameter("shopId");
        HttpSession session = request.getSession();

        try {
            int shopId = Integer.parseInt(shopIdStr);
            ShopUpdateResult result = processShopUpdate(request, shopId);

            if (result.success) {
                session.setAttribute("ms", "Cập nhật cửa hàng thành công!");
            } else {
                session.setAttribute("error", result.message != null
                        ? result.message
                        : "Không thể cập nhật cửa hàng. Vui lòng kiểm tra thông tin và thử lại.");
            }

        } catch (NumberFormatException e) {
            session.setAttribute("error", "ID cửa hàng không hợp lệ");
        }

        response.sendRedirect(request.getContextPath() + "/shops");
    }
    
    /**
     * Xử lý toggle trạng thái shop (Active ⟷ Inactive)
     * Thay đổi trạng thái từ Active sang Inactive hoặc ngược lại
     */
    private void handleToggleShopStatus(HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        String shopIdStr = request.getParameter("shopId");

        try {
            int shopId = Integer.parseInt(shopIdStr);

            // Lấy thông tin shop hiện tại từ database
            Shop shop = shopService.getShopById(shopId);
            if (shop == null) {
                HttpSession session = request.getSession();
                session.setAttribute("error", "Không tìm thấy cửa hàng");
                response.sendRedirect(request.getContextPath() + "/shops");
                return;
            }

            // Toggle status: Active → Inactive hoặc Inactive → Active
            String newStatus = "Active".equals(shop.getStatus()) ? "Inactive" : "Active";
            shop.setStatus(newStatus);

            // Cập nhật trạng thái mới vào database
            boolean updated = shopService.updateShop(shop);

            HttpSession session = request.getSession();
            if (updated) {
                String statusText = "Active".equals(newStatus) ? "kích hoạt" : "vô hiệu hóa";
                session.setAttribute("ms", "Đã " + statusText + " cửa hàng thành công!");
            } else {
                session.setAttribute("error", "Không thể thay đổi trạng thái cửa hàng");
            }

        } catch (NumberFormatException e) {
            HttpSession session = request.getSession();
            session.setAttribute("error", "ID cửa hàng không hợp lệ");
        }

        response.sendRedirect(request.getContextPath() + "/shops");
    }
}
