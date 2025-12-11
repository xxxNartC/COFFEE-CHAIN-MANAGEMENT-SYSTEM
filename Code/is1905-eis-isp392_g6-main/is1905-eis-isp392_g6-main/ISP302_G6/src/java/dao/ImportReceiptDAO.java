/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author DELL
 */
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.ImportReceipt;
import model.ImportReceiptDetail;
import service.JDBCUtils;

public class ImportReceiptDAO {

    /**
     * Tạo phiếu nhập kho và cập nhật tồn kho trong một transaction.
     */
    public boolean createReceiptAndUpdateStock(ImportReceipt receipt) {

        // 1. SQL cho Phiếu Nhập (Cha)
        String sqlReceipt = "INSERT INTO \"ImportReceipt\" (purchaseorderid, receiveddate, invoicenumber, note, createdby, approvedby, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Approved')"; // Dùng 'Approved' vì đã nhập

        // 2. SQL cho Chi Tiết Phiếu Nhập (Con)
        String sqlDetail = "INSERT INTO \"ImportReceiptDetail\" (receiptid, ingredientid, batchcode, receivedquantity, unitprice, expirydate, note) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        // 3. SQL cho KHO LÔ (Bảng BATCH)
        String sqlBatch = "INSERT INTO \"IngredientBatch\" (ingredientid, batchcode, receiveddate, expirydate, quantity, remainingquantity, purchaseorderid, receiptid, note) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // 4. SQL Cập nhật TỒN KHO (Bảng INGREDIENT)
        String sqlStockUpdate = "UPDATE \"Ingredient\" SET currentstock = currentstock + ? WHERE ingredientid = ?";

        Connection conn = null;
        try {
            conn = JDBCUtils.getConnection();
            // BẮT ĐẦU GIAO DỊCH
            conn.setAutoCommit(false);

            int generatedReceiptId = -1;

            // === BƯỚC 1: LƯU PHIẾU NHẬP "CHA" (ImportReceipt) ===
            // Dùng 'Statement.RETURN_GENERATED_KEYS' để lấy ID vừa tạo
            try (PreparedStatement psReceipt = conn.prepareStatement(sqlReceipt, Statement.RETURN_GENERATED_KEYS)) {

                psReceipt.setInt(1, receipt.getPurchaseOrderID());
                
                psReceipt.setTimestamp(2, receipt.getReceivedDate());
                psReceipt.setString(3, receipt.getInvoiceNumber());
                psReceipt.setString(4, receipt.getNote());
                psReceipt.setInt(5, receipt.getCreatedBy());
                psReceipt.setInt(6, receipt.getCreatedBy()); // Tạm thời: Người duyệt = Người tạo


                int rowsAffected = psReceipt.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Tạo phiếu nhập thất bại, không có hàng nào được thêm.");
                }

                // Lấy receipt_id vừa được tạo
                try (ResultSet generatedKeys = psReceipt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        generatedReceiptId = generatedKeys.getInt("receiptid"); // Lấy theo tên cột
                    } else {
                        throw new SQLException("Tạo phiếu nhập thất bại, không lấy được ID.");
                    }
                }
            }

            // === BƯỚC 2, 3, 4: LẶP QUA CÁC MẶT HÀNG VÀ LƯU (DÙNG BATCH) ===
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail); PreparedStatement psBatch = conn.prepareStatement(sqlBatch); PreparedStatement psStock = conn.prepareStatement(sqlStockUpdate)) {

                for (ImportReceiptDetail detail : receipt.getDetails()) {

                    // --- 1. Chuẩn bị cho ImportReceiptDetail ---
                    psDetail.setInt(1, generatedReceiptId);
                    psDetail.setInt(2, detail.getIngredientID());
                    psDetail.setString(3, detail.getBatchCode());
                    psDetail.setBigDecimal(4, detail.getReceivedQuantity());
                    psDetail.setBigDecimal(5, detail.getUnitPrice());
                    psDetail.setDate(6, detail.getExpiryDate());
                    psDetail.setString(7, receipt.getNote()); // Dùng ghi chú chung
                    psDetail.addBatch(); // Thêm vào lô lệnh

                    
                    if (detail.getReceivedQuantity().compareTo(BigDecimal.ZERO) > 0) {

                        // --- 2. Chuẩn bị cho IngredientBatch ---
                        psBatch.setInt(1, detail.getIngredientID());
                        psBatch.setString(2, detail.getBatchCode());
                        psBatch.setTimestamp(3, new java.sql.Timestamp(receipt.getReceivedDate().getTime())); // Ngày nhập
                        psBatch.setDate(4, detail.getExpiryDate()); // Hạn sử dụng
                        psBatch.setBigDecimal(5, detail.getReceivedQuantity()); // Số lượng gốc
                        psBatch.setBigDecimal(6, detail.getReceivedQuantity()); // Số lượng còn lại (ban đầu)
                        psBatch.setInt(7, receipt.getPurchaseOrderID());
                        psBatch.setInt(8, generatedReceiptId);
                        psBatch.setString(9, receipt.getNote());
                        psBatch.addBatch(); // Thêm vào lô lệnh

                        // --- 3. Chuẩn bị Cập nhật Tồn kho (Ingredient) ---
                        psStock.setBigDecimal(1, detail.getReceivedQuantity()); // Cộng thêm số lượng
                        psStock.setInt(2, detail.getIngredientID());
                        psStock.addBatch(); // Thêm vào lô lệnh
                    }
                }

                // Thực thi đồng loạt 3 lệnh
                psDetail.executeBatch();
                psBatch.executeBatch();
                psStock.executeBatch();
            }

            // === BƯỚC 5: MỌI THỨ OK, LƯU GIAO DỊCH ===
            conn.commit();
            return true;

        } catch (Exception e) {
            // Có lỗi, HỦY BỎ mọi thay đổi
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("Transaction rolled back! Lỗi khi tạo phiếu nhập.");
                } catch (SQLException ex) {
                    JDBCUtils.printSQLException(ex);
                }
            }
            JDBCUtils.printSQLException((SQLException) e);
            return false;
        } finally {
            // Luôn trả lại kết nối về trạng thái tự động commit và đóng nó
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    JDBCUtils.printSQLException(e);
                }
            }
        }
    }

    private ImportReceiptDetail mapResultSetToReceiptDetail(ResultSet rs) throws SQLException {
        ImportReceiptDetail detail = new ImportReceiptDetail();

        // Lấy các cột từ bảng "ImportReceiptDetail" (dùng tên cột lowercase)
        detail.setReceiptID(rs.getInt("receiptid"));
        detail.setIngredientID(rs.getInt("ingredientid"));
        detail.setBatchCode(rs.getString("batchcode"));
        detail.setReceivedQuantity(rs.getBigDecimal("receivedquantity"));
        detail.setUnitPrice(rs.getBigDecimal("unitprice"));
        detail.setExpiryDate(rs.getDate("expirydate"));
        detail.setNote(rs.getString("note"));

        // Lấy cột "ingredientname" từ bảng "Ingredient" (đã JOIN)
        // (Hãy đảm bảo model ImportReceiptDetail có trường 'ingredientName' và hàm setIngredientName)
        detail.setIngredientName(rs.getString("ingredientname"));

        return detail;
    }

    /**
     * HÀM MỚI: Lấy danh sách các mặt hàng chi tiết của một phiếu nhập
     * (ImportReceipt)
     */
    public List<ImportReceiptDetail> getDetailsForReceipt(int receiptId) {
        List<ImportReceiptDetail> list = new ArrayList<>();

        // SQL JOIN với bảng "Ingredient" để lấy "ingredientname"
        String sql = "SELECT "
                + "  ird.*, "
                + "  i.ingredientname "
                + "FROM \"ImportReceiptDetail\" ird "
                + "LEFT JOIN \"Ingredient\" i ON ird.ingredientid = i.ingredientid "
                + "WHERE ird.receiptid = ? "
                + "ORDER BY i.ingredientname";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, receiptId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToReceiptDetail(rs));
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return list;
    }

    private ImportReceipt mapResultSetToReceipt(ResultSet rs) throws SQLException {
        ImportReceipt receipt = new ImportReceipt();
        receipt.setReceiptID(rs.getInt("receiptid"));
        receipt.setPurchaseOrderID(rs.getInt("purchaseorderid"));
        receipt.setReceivedDate(rs.getTimestamp("receiveddate"));
        receipt.setInvoiceNumber(rs.getString("invoicenumber"));
        receipt.setTotalReceivedAmount(rs.getBigDecimal("totalreceivedamount"));
        receipt.setStatus(rs.getString("status"));
        receipt.setNote(rs.getString("note"));
        receipt.setCreatedBy(rs.getInt("createdby"));

        // Giả sử model ImportReceipt có 2 trường này
        if (rs.getMetaData().getColumnCount() > 8) { // Kiểm tra xem có cột join không
            receipt.setCreatorName(rs.getString("creatorname"));
        }
        return receipt;
    }

    /**
     * HÀM MỚI: Lấy tổng số phiếu nhập (để phân trang)
     */
    public int getTotalReceiptCount(String searchTerm) {
        String sql = "SELECT COUNT(*) FROM \"ImportReceipt\" ir "
                + "LEFT JOIN \"User\" u ON ir.createdby = u.userid "
                + "WHERE (ir.invoicenumber ILIKE ? OR u.fullname ILIKE ?)";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            String searchPattern = "%" + (searchTerm == null ? "" : searchTerm) + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return 0;
    }

    /**
     * HÀM MỚI: Lấy danh sách phiếu nhập (có phân trang và tìm kiếm)
     */
    public List<ImportReceipt> getAllReceipts(int page, int pageSize, String searchTerm) {
        List<ImportReceipt> list = new ArrayList<>();

        String sql = "SELECT ir.*, u.fullname as creatorname "
                + "FROM \"ImportReceipt\" ir "
                + "LEFT JOIN \"User\" u ON ir.createdby = u.userid "
                + "WHERE (ir.invoicenumber ILIKE ? OR u.fullname ILIKE ?) " // Lọc theo số HĐ hoặc Tên người tạo
                + "ORDER BY ir.receiveddate DESC " // Mới nhất lên đầu
                + "LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            String searchPattern = "%" + (searchTerm == null ? "" : searchTerm) + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setInt(3, pageSize);
            ps.setInt(4, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToReceipt(rs));
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return list;
    }

    public static void main(String[] args) {
        System.out.println("--- Starting Test for createReceiptAndUpdateStock ---");

        // 1. Initialize the DAO
        ImportReceiptDAO receiptDAO = new ImportReceiptDAO();

        // 2. === PREPARE MOCK DATA ===
        // This simulates the data coming from your JSP form.
        
        int purchaseOrderIdToReceive = 1; // ID of an 'Approved' Purchase Order
        int receivingUserId = 2;          // ID of the user (e.g., Inventory Staff) performing the receipt
        int ingredientId_1 = 1;           // First ingredient being received
        int ingredientId_2 = 2;           // Second ingredient being received

        // --- Create the main receipt object ---
        ImportReceipt newReceipt = new ImportReceipt();
        newReceipt.setPurchaseOrderID(purchaseOrderIdToReceive);
        newReceipt.setInvoiceNumber("INV-2025-1018");
        newReceipt.setNote("Hàng giao buổi sáng, chất lượng tốt.");
        newReceipt.setCreatedBy(receivingUserId);

        // --- Create a list of received items ---
        List<ImportReceiptDetail> details = new ArrayList<>();

        // --- Item 1 ---
        ImportReceiptDetail detail1 = new ImportReceiptDetail();
        detail1.setIngredientID(ingredientId_1);
        detail1.setReceivedQuantity(new BigDecimal("10.5")); // Received 10.5 units
        detail1.setUnitPrice(new BigDecimal("50000"));       // Price per unit
        detail1.setBatchCode("LOHANG-001");
        // detail1.setExpiryDate(Date.valueOf("2026-10-18")); // Uncomment if you want to test expiry date

        details.add(detail1);

        // --- Item 2 ---
        ImportReceiptDetail detail2 = new ImportReceiptDetail();
        detail2.setIngredientID(ingredientId_2);
        detail2.setReceivedQuantity(new BigDecimal("20.0")); // Received 20 units
        detail2.setUnitPrice(new BigDecimal("15000"));
        detail2.setBatchCode("LOHANG-002");

        details.add(detail2);

        // Add the list of details to the main receipt
        newReceipt.setDetails(details);

        System.out.println("Attempting to create receipt for PO ID: " + purchaseOrderIdToReceive);

        // 3. === CALL THE DAO METHOD ===
        boolean success = receiptDAO.createReceiptAndUpdateStock(newReceipt);

        // 4. === PRINT THE RESULT ===
        if (success) {
            System.out.println("\n✅ SUCCESS: Transaction completed successfully!");
            System.out.println("   - New Import Receipt should be created.");
            System.out.println("   - Stock for ingredients " + ingredientId_1 + " and " + ingredientId_2 + " should be updated.");
        } else {
            System.out.println("\n❌ FAILED: Transaction failed and was rolled back.");
            System.out.println("   - Check for SQL errors in the console above.");
            System.out.println("   - Ensure the PO ID and Ingredient IDs are correct.");
        }

        System.out.println("--- Test Finished ---");
    }

}
