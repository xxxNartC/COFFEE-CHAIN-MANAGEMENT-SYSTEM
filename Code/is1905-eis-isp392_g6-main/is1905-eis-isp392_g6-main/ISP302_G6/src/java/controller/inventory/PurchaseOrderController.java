package controller.inventory;

import com.google.gson.Gson;
import dao.IngredientDAO;
import dao.PoDAO;
import dao.SupplierDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.ImportReceipt;
import model.Ingredient;
import model.POReceiptProgress;
import model.PurchaseOrder;
import model.PurchaseOrderDetail;
import model.Supplier;
import model.User;

/**
 * Servlet này là Front Controller cho TẤT CẢ các hành động của Purchase Order.
 * Nó lắng nghe nhiều URL và phân luồng dựa trên đường dẫn truy cập.
 */
// QUAN TRỌNG: Đăng ký tất cả các URL mà servlet này sẽ xử lý
@WebServlet(name = "PurchaseOrderController", urlPatterns = {
    "/purchase-orders/list",
    "/purchase-orders/create",
    "/purchase-orders/update",
    "/purchase-orders/approve", // URL để duyệt
    "/purchase-orders/reject",
    "/purchase-orders/cancel",
    "/purchase-orders/stock-history"// URL để từ chối
})
public class PurchaseOrderController extends HttpServlet {

    private static final int PAGE_SIZE = 5;

    //================================================================================
    // PHƯƠNG THỨC GET: Dùng để HIỂN THỊ CÁC TRANG
    //================================================================================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy đường dẫn URL mà người dùng đã truy cập để phân luồng
        String path = request.getServletPath();

        switch (path) {
            case "/purchase-orders/create":
                showCreateForm(request, response);
                break;
            case "/purchase-orders/update":
                showUpdateForm(request, response);
                break;
            case "/purchase-orders/list":
            default:
                listPurchaseOrders(request, response);
                break;
//            case "/purchase-orders/stock-history":
//                showStockHistory(request, response);
//                break;
        }
    }

    //================================================================================
    // PHƯƠNG THỨC POST: Dùng để XỬ LÝ DỮ LIỆU TỪ FORM
    //================================================================================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        switch (path) {
            case "/purchase-orders/create":
                createNewPurchaseOrder(request, response);
                break;
            case "/purchase-orders/update":
                updateExistingPurchaseOrder(request, response);
                break;
            case "/purchase-orders/approve": // Case mới
                approvePurchaseOrder(request, response);
                break;
            case "/purchase-orders/reject": // Case mới
                rejectPurchaseOrder(request, response);
                break;

            case "/purchase-orders/cancel":
                cancelPurchaseOrder(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list");
                break;
        }
    }

    //================================================================================
    // CÁC HÀNH ĐỘNG RIÊNG LẺ (Private Methods) - Gộp từ các controller cũ
    //================================================================================
    /**
     * TOÀN BỘ LOGIC TỪ: PoListController.doGet
     */
    private void showStockHistory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int poId = Integer.parseInt(request.getParameter("id"));
            PoDAO poDAO = new PoDAO();

            // Lấy thông tin PO cơ bản
            PurchaseOrder po = poDAO.findPurchaseOrderById(poId);

            if (po != null) {
                // Lấy tiến độ nhập hàng
                List<POReceiptProgress> progressList = poDAO.getReceiptProgressByPO(poId);

                request.setAttribute("po", po);
                request.setAttribute("progressList", progressList);

                request.getRequestDispatcher("/view/purchaseorders/po-details-update.jsp").forward(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Purchase Order not found.");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Purchase Order ID.");
        }
    }

    private void listPurchaseOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PoDAO poDAO = new PoDAO();
        String searchTerm = request.getParameter("search");
        String status = request.getParameter("status");

        int currentPage = 1;
        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.trim().isEmpty()) {
                currentPage = Integer.parseInt(pageParam);
            }
        } catch (NumberFormatException e) {
            currentPage = 1;
        }
        if (currentPage < 1) {
            currentPage = 1;
        }

        List<PurchaseOrder> poList = poDAO.searchAndFilterPurchaseOrders(searchTerm, status, currentPage, PAGE_SIZE);
        int totalRecords = poDAO.getPurchaseOrderCount(searchTerm, status);
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
        if (totalPages == 0) {
            totalPages = 1;
        }

        request.setAttribute("poList", poList);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("searchTerm", searchTerm != null ? searchTerm : "");
        request.setAttribute("status", status != null ? status : "");

        request.getRequestDispatcher("/view/purchaseorders/po-list.jsp").forward(request, response);
    }

    /**
     * TOÀN BỘ LOGIC TỪ: PoAddController.doGet
     */
    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SupplierDAO supplierDAO = new SupplierDAO();
        IngredientDAO ingredientDAO = new IngredientDAO();

        List<Ingredient> activeIngredients = ingredientDAO.getAllActiveIngredients();
        String ingredientsJson = new Gson().toJson(activeIngredients);

        request.setAttribute("supplierList", supplierDAO.getAllSuppliers());
        request.setAttribute("ingredientsJson", ingredientsJson);
        request.setAttribute("ingredientList", activeIngredients);

        request.getRequestDispatcher("/view/purchaseorders/po-add-new.jsp").forward(request, response);
    }

    /**
     * TOÀN BỘ LOGIC TỪ: PoUpdateController.doGet
     */
    private void showUpdateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int poId = Integer.parseInt(request.getParameter("id"));

            // Khởi tạo các DAO cần thiết
            PoDAO poDAO = new PoDAO();
            SupplierDAO supplierDAO = new SupplierDAO();
            IngredientDAO ingredientDAO = new IngredientDAO();

            // Lấy thông tin chính của PO
            PurchaseOrder po = poDAO.findPurchaseOrderById(poId);

            if (po == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Purchase Order not found.");
                return;
            }

            // --- BƯỚC 1: LẤY DỮ LIỆU CHO TAB 1 (Thông tin Đơn hàng) ---
            List<PurchaseOrderDetail> details = poDAO.findDetailsByPoId(poId);
            po.setItems(details);

            List<Supplier> supplierList = supplierDAO.getAllSuppliers();
            List<Ingredient> ingredientList = ingredientDAO.getAllActiveIngredients();
            String ingredientsJson = new Gson().toJson(ingredientList);

            // --- BƯỚC 2: LẤY DỮ LIỆU CHO TAB 2 (Lịch sử Nhập kho) ---
            List<POReceiptProgress> progressList = poDAO.getReceiptProgressByPO(poId);
            
            List<ImportReceipt> receiptList = poDAO.getReceiptsByPOID(poId);
            
            request.setAttribute("receiptList", receiptList);
            // --- BƯỚC 3: GỬI TẤT CẢ DỮ LIỆU SANG JSP ---
            request.setAttribute("po", po);
            request.setAttribute("supplierList", supplierList);
            request.setAttribute("ingredientList", ingredientList);
            request.setAttribute("ingredientsJson", ingredientsJson);
            request.setAttribute("progressList", progressList); // Dữ liệu cho Tab 2

            request.getRequestDispatcher("/view/purchaseorders/po-details-update.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Purchase Order ID.");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
        }
    }

    /**
     * TOÀN BỘ LOGIC TỪ: PoAddController.doPost
     */
    private void createNewPurchaseOrder(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User loggedInUser = (User) request.getSession().getAttribute("user");
            if (loggedInUser == null) {
                response.sendRedirect(request.getContextPath() + "/auth/login");
                return;
            }

            int supplierId = Integer.parseInt(request.getParameter("supplierId"));
            String expectedDateStr = request.getParameter("expectedDate");
            Date expectedDate = null;
            if (expectedDateStr != null && !expectedDateStr.isEmpty()) {
                expectedDate = Date.valueOf(expectedDateStr);
            }

            List<PurchaseOrderDetail> details = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;

            java.util.Enumeration<String> paramNames = request.getParameterNames();

            //add ingredient trong po
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                if (paramName.startsWith("quantity_")) {
                    int ingredientId = Integer.parseInt(paramName.substring(9));

                    String quantityParam = request.getParameter(paramName);
                    String priceParam = request.getParameter("price_" + ingredientId);

                    if (quantityParam != null && priceParam != null) {
                        PurchaseOrderDetail detail = new PurchaseOrderDetail();
                        detail.setIngredientID(ingredientId);
                        BigDecimal qty = new BigDecimal(quantityParam);
                        BigDecimal price = new BigDecimal(priceParam);
                        detail.setQuantity(qty);
                        detail.setPricePerUnit(price);
                        details.add(detail);
                        totalAmount = totalAmount.add(qty.multiply(price));
                    }
                }
            }

            if (details.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/create?status=no_items");
                return;
            }

            PurchaseOrder po = new PurchaseOrder();
            po.setSupplierID(supplierId);
            po.setExpectedDeliveryDate(expectedDate);
            po.setTotalAmount(totalAmount);
            po.setCreatedBy(loggedInUser.getUserID());
            po.setOrderDate(new Timestamp(System.currentTimeMillis()));
            po.setStatus("Pending");

            PoDAO poDAO = new PoDAO();
            boolean success = poDAO.createPurchaseOrder(po, details);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?create_status=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/create?status=failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/purchase-orders/create?status=error");
        }
    }

    /**
     * TOÀN BỘ LOGIC TỪ: PoUpdateController.doPost
     */
    private void updateExistingPurchaseOrder(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int poId = Integer.parseInt(request.getParameter("poId"));
            int supplierId = Integer.parseInt(request.getParameter("supplierId"));
            String expectedDateStr = request.getParameter("expectedDate");
            Date expectedDate = null;
            if (expectedDateStr != null && !expectedDateStr.isEmpty()) {
                expectedDate = Date.valueOf(expectedDateStr);
            }

            List<PurchaseOrderDetail> updatedDetails = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;

            java.util.Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                if (paramName.startsWith("quantity_")) {
                    int ingredientId = Integer.parseInt(paramName.substring(9));

                    String quantityParam = request.getParameter(paramName);
                    String priceParam = request.getParameter("price_" + ingredientId);

                    if (quantityParam != null && !quantityParam.isEmpty() && priceParam != null && !priceParam.isEmpty()) {
                        PurchaseOrderDetail detail = new PurchaseOrderDetail();
                        detail.setIngredientID(ingredientId);
                        BigDecimal qty = new BigDecimal(quantityParam);
                        BigDecimal price = new BigDecimal(priceParam);
                        detail.setQuantity(qty);
                        detail.setPricePerUnit(price);
                        updatedDetails.add(detail);
                        totalAmount = totalAmount.add(qty.multiply(price));
                    }
                }
            }

            if (updatedDetails.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/update?id=" + poId + "&error=empty");
                return;
            }

            PurchaseOrder poToUpdate = new PurchaseOrder();
            poToUpdate.setPurchaseOrderID(poId);
            poToUpdate.setSupplierID(supplierId);
            poToUpdate.setExpectedDeliveryDate(expectedDate);
            poToUpdate.setTotalAmount(totalAmount);

            PoDAO poDAO = new PoDAO();
            boolean success = poDAO.updatePurchaseOrder(poToUpdate, updatedDetails);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?update=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/update?id=" + poId + "&error=failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=true");
        }
    }

    // BƯỚC 3: Thêm 2 phương thức xử lý mới
    /**
     * Xử lý hành động duyệt PO.
     */
    private void approvePurchaseOrder(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Kiểm tra quyền nên được thực hiện bởi Filter
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("user");

        try {
            int poId = Integer.parseInt(request.getParameter("poId"));
            PoDAO poDAO = new PoDAO();
            boolean success = poDAO.approvePurchaseOrder(poId, user.getUserID());

            if (success) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?confirm=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=approve_failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=system");
        }
    }

    /**
     * Xử lý hành động từ chối PO.
     */
    private void rejectPurchaseOrder(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("user");

        try {
            int poId = Integer.parseInt(request.getParameter("poId"));
            String rejectReason = request.getParameter("rejectReason");

            // Validate lý do
            if (rejectReason == null || rejectReason.trim().length() < 10) {
                // Nếu lỗi, chuyển hướng lại trang list với thông báo
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=reject_reason_required");
                return;
            }

            PoDAO poDAO = new PoDAO();
            boolean success = poDAO.rejectPurchaseOrder(poId, user.getUserID(), rejectReason);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?confirm=rejected");
            } else {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=reject_failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=system");
        }
    }

    private void cancelPurchaseOrder(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("user");

        try {
            int poId = Integer.parseInt(request.getParameter("poId"));
            PoDAO poDAO = new PoDAO();

            // (Nâng cao) Có thể thêm bước kiểm tra xem user hiện tại có phải là người tạo PO không
            // PurchaseOrder po = poDAO.findPurchaseOrderById(poId);
            // if (po.getCreatedBy() != user.getUserID()) { ... }
            // Giả sử bạn đã có hàm cancelPurchaseOrder trong DAO
            boolean success = poDAO.cancelPurchaseOrder(poId, user.getUserID());

            if (success) {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?cancel=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=cancel_failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=system");
        }
    }
}
