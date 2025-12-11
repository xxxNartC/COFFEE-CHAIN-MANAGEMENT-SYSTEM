/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.IngredientBatch;
import service.JDBCUtils;

/**
 *
 * @author DELL
 */
public class InventoryTransactionDAO {

    public boolean disposeBatch(int batchId, int userId) throws SQLException {

        // SỬA: Thêm cột 'expirydate' vào câu SELECT
        String findBatchSql = "SELECT ingredientid, remainingquantity, expirydate FROM \"IngredientBatch\" WHERE batchid = ? FOR UPDATE";

        String updateBatchSql = "UPDATE \"IngredientBatch\" SET remainingquantity = 0 WHERE batchid = ?";
        String updateIngredientSql = "UPDATE \"Ingredient\" SET currentstock = currentstock - ? WHERE ingredientid = ?";
        String logTransactionSql = "INSERT INTO \"InventoryTransaction\" "
                + "(ingredientid, quantity, transactiontype, referencetype, referenceid, createdby, note) "
                + "VALUES (?, ?, 'ADJUST', 'IngredientBatch', ?, ?, ?)";

        Connection conn = null;
        try {
            conn = JDBCUtils.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            int ingredientId;
            BigDecimal quantityToDispose;
            java.sql.Date expiryDate; 

            // === BƯỚC 1: LẤY THÔNG TIN LÔ VÀ KHÓA HÀNG ===
            try (PreparedStatement psFind = conn.prepareStatement(findBatchSql)) {
                psFind.setInt(1, batchId);
                try (ResultSet rs = psFind.executeQuery()) {
                    if (rs.next()) {
                        ingredientId = rs.getInt("ingredientid");
                        quantityToDispose = rs.getBigDecimal("remainingquantity");
                        expiryDate = rs.getDate("expirydate");
                    } else {
                        throw new SQLException("Không tìm thấy lô hàng với ID: " + batchId);
                    }
                }
            }

            
            // Lấy ngày hôm nay (chỉ ngày, không tính giờ)
            long millis = System.currentTimeMillis();
            java.sql.Date today = new java.sql.Date(millis);

            // Kiểm tra: Nếu lô hàng CÓ HSD VÀ HSD đó VẪN SAU ngày hôm nay (chưa hết hạn)
            if (expiryDate != null && expiryDate.after(today)) {
                // Ví dụ: HSD là 20/11, hôm nay là 09/11 -> expiryDate.after(today) là TRUE
                conn.rollback(); // Hủy giao dịch
                throw new SQLException("Không thể xử lý. Lô hàng này CHƯA hết hạn (HSD: " + expiryDate + ").");
            }
            // (Nếu expiryDate là null hoặc expiryDate <= today, code sẽ chạy tiếp)
           

 
            // Nếu số lượng đã là 0, không cần làm gì
            if (quantityToDispose.compareTo(BigDecimal.ZERO) <= 0) {
                conn.rollback(); // Hủy giao dịch (vì không có gì để làm)
                return true; // Coi như thành công
            }

            // === SET LÔ HÀNG VỀ 0 ===
            try (PreparedStatement psUpdateBatch = conn.prepareStatement(updateBatchSql)) {
                psUpdateBatch.setInt(1, batchId);
                psUpdateBatch.executeUpdate();
            }

            // === CẬP NHẬT TỒN KHO CHUNG (TRỪ ĐI) ===
            try (PreparedStatement psUpdateIngredient = conn.prepareStatement(updateIngredientSql)) {
                psUpdateIngredient.setBigDecimal(1, quantityToDispose);
                psUpdateIngredient.setInt(2, ingredientId);
                psUpdateIngredient.executeUpdate();
            }

            // === GHI LOG GIAO DỊCH (ADJUST) ===
            try (PreparedStatement psLog = conn.prepareStatement(logTransactionSql)) {
                psLog.setInt(1, ingredientId);
                psLog.setBigDecimal(2, quantityToDispose.negate()); // Số âm
                psLog.setInt(3, batchId);
                psLog.setInt(4, userId);
                psLog.setString(5, "Xử lý hàng hết hạn/hỏng (Lô #" + batchId + ")");
                psLog.executeUpdate();
            }

            // ===COMMIT ===
            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e; // Ném lỗi ra ngoài
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}
