/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller.inventory;

import dao.ImportReceiptDAO;
import dao.PoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import model.ImportReceipt;
import model.ImportReceiptDetail;
import model.POReceiptProgress;
import model.PurchaseOrder;
import model.PurchaseOrderDetail;
import model.User;

/**
 *
 * @author DELL
 */
@WebServlet(name = "ImportReceiptController", urlPatterns = {"/receipts/create"})
public class ImportReceiptController extends HttpServlet {

    /**
     * GET: Hiển thị trang form tạo phiếu nhập kho.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int poId = Integer.parseInt(request.getParameter("poId"));
            PoDAO poDAO = new PoDAO();

            // BƯỚC 1: Lấy thông tin chính của PO
            PurchaseOrder po = poDAO.findPurchaseOrderById(poId);

            if (po != null && "Approved".equals(po.getStatus())) {
                // BƯỚC 2 (QUAN TRỌNG): Lấy danh sách chi tiết các mặt hàng trong PO
                List<PurchaseOrderDetail> details = poDAO.findDetailsByPoId(poId);

                // BƯỚC 3 (QUAN TRỌNG): Gắn danh sách chi tiết vào đối tượng PO
                po.setItems(details);

                // BƯỚC 4: Gửi đối tượng PO đã có đầy đủ thông tin sang JSP
                request.setAttribute("po", po);
                request.getRequestDispatcher("/view/receipt/create-receipt.jsp").forward(request, response);

            } else {
                // Chuyển hướng nếu PO không hợp lệ hoặc không được duyệt
                response.sendRedirect(request.getContextPath() + "/purchase-orders/list?error=invalid_po_for_receipt");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid PO ID provided.");
        }
    }

    /**
     * POST: Xử lý dữ liệu từ form, tạo phiếu nhập và cập nhật tồn kho.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("user");
        int poId = Integer.parseInt(request.getParameter("poId"));
        PoDAO poDAO = new PoDAO();

        try {
            ImportReceipt receipt = new ImportReceipt();
            receipt.setPurchaseOrderID(poId);
            receipt.setInvoiceNumber(request.getParameter("invoiceNumber"));
            receipt.setNote(request.getParameter("note"));
            receipt.setCreatedBy(user.getUserID());

            // ✅ BẮT ĐẦU SỬA LỖI: Lấy ngày từ form và GỘP với GIỜ hiện tại
            String receivedDateStr = request.getParameter("receivedDate");
            Timestamp receivedTimestamp; // Dùng Timestamp

            if (receivedDateStr != null && !receivedDateStr.isEmpty()) {
                // 1. Lấy ngày (date) từ form (ví dụ: "2025-11-08")
                LocalDate formDate = LocalDate.parse(receivedDateStr);

                // 2. Lấy giờ (time) hiện tại của server
                LocalTime currentTime = LocalTime.now(); // (ví dụ: 22:15:30)

                // 3. Gộp ngày từ form và giờ hiện tại
                LocalDateTime combinedDateTime = LocalDateTime.of(formDate, currentTime);

                // 4. Chuyển đổi thành Timestamp của SQL để lưu
                receivedTimestamp = Timestamp.valueOf(combinedDateTime);

            } else {
                // Nếu form không gửi, dùng cả ngày VÀ giờ hiện tại
                receivedTimestamp = new Timestamp(System.currentTimeMillis());
            }

            receipt.setReceivedDate(receivedTimestamp); // Gán Timestamp vào đối tượng
            // ✅ KẾT THÚC 
            
            // ---VALIDATE SỐ LƯỢNG NHẬP ---
            // 1. Lấy "sự thật" (số lượng đã đặt)
            List<PurchaseOrderDetail> orderedItems = poDAO.findDetailsByPoId(poId);
            // 2. Lấy "tiến độ" (số lượng đã nhập)
            List<POReceiptProgress> progressList = poDAO.getReceiptProgressByPO(poId);
            // -- KẾT THÚC VALIDATE ---

            List<ImportReceiptDetail> details = new ArrayList<>();
            String[] ingredientIds = request.getParameterValues("ingredientId");

            if (ingredientIds != null) {
                for (String idStr : ingredientIds) {
                    int ingredientId = Integer.parseInt(idStr);

                    // SỬA LẠI: Đọc đúng tên parameter (không có gạch dưới)
                    String receivedQtyStr = request.getParameter("receivedQty_" + ingredientId);
                    BigDecimal newReceivedQty = new BigDecimal(receivedQtyStr);

                    // ---VALIDATE SỐ LƯỢNG NHẬP ---
                    if (newReceivedQty.compareTo(BigDecimal.ZERO) > 0) { // Chỉ check khi có nhập

                        // 3. Tìm số lượng đã đặt
                        BigDecimal orderedQty = orderedItems.stream()
                                .filter(item -> item.getIngredientID() == ingredientId)
                                .findFirst()
                                .orElseThrow(() -> new Exception("Invalid Ingredient ID: " + ingredientId))
                                .getQuantity();

                        // 4. Tìm số lượng đã nhập trước đó
                        BigDecimal alreadyReceivedQty = progressList.stream()
                                .filter(item -> item.getIngredientID() == ingredientId)
                                .findFirst()
                                .map(POReceiptProgress::getReceivedQuantity)
                                .orElse(BigDecimal.ZERO);

                        // 5. Kiểm tra (Số mới + Số cũ) > Số đặt
                        if (newReceivedQty.add(alreadyReceivedQty).compareTo(orderedQty) > 0) {
                            // Lỗi: Nhập vượt quá số lượng còn lại
                            throw new Exception("Số lượng nhập vượt quá số lượng đặt cho NVL ID " + ingredientId);
                        }
                    }
                    // ---KẾT THÚC VALIDATE ---

                    if (receivedQtyStr != null && !receivedQtyStr.isEmpty()) {
                        BigDecimal receivedQty = new BigDecimal(receivedQtyStr);

                        if (receivedQty.compareTo(BigDecimal.ZERO) >= 0) { // Cho phép nhập 0
                            ImportReceiptDetail detail = new ImportReceiptDetail();
                            detail.setIngredientID(ingredientId);
                            detail.setReceivedQuantity(receivedQty);

                            // SỬA LẠI: Đọc đúng tên parameter
                            String unitPriceStr = request.getParameter("unitPrice_" + ingredientId);
                            detail.setUnitPrice(new BigDecimal(unitPriceStr));

                            detail.setBatchCode(request.getParameter("batchCode_" + ingredientId));

                            String expiryDateStr = request.getParameter("expiryDate_" + ingredientId);
                            if (expiryDateStr != null && !expiryDateStr.isEmpty()) {
                                detail.setExpiryDate(Date.valueOf(expiryDateStr));
                            }
                            details.add(detail);
                        }
                    }
                }
            }

            receipt.setDetails(details);

            ImportReceiptDAO receiptDAO = new ImportReceiptDAO();
            boolean success = receiptDAO.createReceiptAndUpdateStock(receipt);

            if (success) {

                poDAO.updatePOStatusAfterReceipt(poId);
                response.sendRedirect(request.getContextPath() + "/purchase-orders/update?id=" + poId + "&tab=stock&receipt=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/receipts/create?poId=" + poId + "&error=failed");
            }

        } catch (Exception e) {
            e.printStackTrace();
            String errorMessage = java.net.URLEncoder.encode(e.getMessage(), "UTF-8");

            response.sendRedirect(request.getContextPath() + "/purchase-orders/update?id=" + poId
                    + "&tab=stock&error=receipt_failed&msg=" + errorMessage);
        }
    }
}
