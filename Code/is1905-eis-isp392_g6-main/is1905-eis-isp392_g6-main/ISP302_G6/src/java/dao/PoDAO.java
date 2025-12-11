/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.PurchaseOrder;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.PurchaseOrderDetail;
import service.JDBCUtils;
import java.sql.Statement;
import model.ImportReceipt;
import model.POReceiptProgress;
import model.ReceiptDetailHistory;

/**
 *
 * @author DELL
 */
public class PoDAO {

    /**
     * Hàm chính để lấy danh sách PO, hỗ trợ tìm kiếm, lọc theo trạng thái và
     * phân trang.
     *
     * @param searchTerm Từ khóa tìm kiếm (mã PO, tên NCC, tên người tạo). Có
     * thể null.
     * @param status Trạng thái cần lọc. Có thể null.
     * @param page Trang hiện tại (bắt đầu từ 1).
     * @param pageSize Số lượng bản ghi trên mỗi trang.
     * @return Danh sách các đối tượng PurchaseOrder.
     */
    public List<PurchaseOrder> searchAndFilterPurchaseOrders(String searchTerm, String status, int page, int pageSize) {
        List<PurchaseOrder> poList = new ArrayList<>();

        String baseSql = "SELECT po.*, s.suppliername, u.fullname AS creatorname "
                + "FROM \"PurchaseOrder\" po "
                + "LEFT JOIN \"Supplier\" s ON po.supplierid = s.supplierid "
                + "LEFT JOIN \"User\" u ON po.createdby = u.userid";

        StringBuilder sqlBuilder = new StringBuilder(baseSql);
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;

        // --- FILTER BY STATUS ---
        if (status != null && !status.trim().isEmpty()) {
            sqlBuilder.append(" WHERE po.status = ?");
            params.add(status);
            hasWhere = true;
        }

        // --- SEARCH ---
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            if (hasWhere) {
                sqlBuilder.append(" AND (");
            } else {
                sqlBuilder.append(" WHERE (");
                hasWhere = true; // Đánh dấu đã có WHERE
            }

            sqlBuilder.append("CAST(po.purchaseorderid AS TEXT) ILIKE ? ");
            sqlBuilder.append("OR s.suppliername ILIKE ? ");
            sqlBuilder.append("OR u.fullname ILIKE ?");
            sqlBuilder.append(")"); // Đóng ngoặc search

            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        // --- ORDER & PAGINATION ---
        sqlBuilder.append(" ORDER BY po.orderdate DESC LIMIT ? OFFSET ?");
        params.add(pageSize); //số lượng page muốn phân trang
        params.add((page - 1) * pageSize); //skip

        // DEBUG: In ra SQL
        System.out.println("=== DEBUG SQL ===");
        System.out.println(sqlBuilder.toString());
        System.out.println("PARAMS: " + params);
        System.out.println("=================");

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    poList.add(mapResultSetToPurchaseOrder(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL trong searchAndFilterPurchaseOrders:");
            JDBCUtils.printSQLException(e);
        }
        return poList;
    }

    public int getPurchaseOrderCount(String searchTerm, String status) {
        int count = 0;

        String baseSql = "SELECT COUNT(*) FROM \"PurchaseOrder\" po "
                + "LEFT JOIN \"Supplier\" s ON po.supplierid = s.supplierid "
                + "LEFT JOIN \"User\" u ON po.createdby = u.userid";

        StringBuilder sqlBuilder = new StringBuilder(baseSql);
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;

//        System.out.println("DEBUG SQL: " + sqlBuilder.toString());
//        System.out.println("DEBUG PARAMS: " + params);
        // Filter by status
        if (status != null && !status.trim().isEmpty()) {
            sqlBuilder.append(" WHERE po.status = ?");
            params.add(status);
            hasWhere = true;
        }

        // Search
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            if (hasWhere) {
                sqlBuilder.append(" AND (");
            } else {
                sqlBuilder.append(" WHERE (");
                hasWhere = true;
            }

            sqlBuilder.append("CAST(po.purchaseorderid AS TEXT) ILIKE ? ");
            sqlBuilder.append("OR s.suppliername ILIKE ? ");
            sqlBuilder.append("OR u.fullname ILIKE ?");
            sqlBuilder.append(")");

            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return count;
    }

    private PurchaseOrder mapResultSetToPurchaseOrder(ResultSet rs) throws SQLException {
        PurchaseOrder po = new PurchaseOrder();
        po.setPurchaseOrderID(rs.getInt("purchaseorderid"));
        po.setOrderDate(rs.getTimestamp("orderdate"));

        BigDecimal totalAmount = rs.getBigDecimal("totalamount");
        if (totalAmount != null) {
            po.setTotalAmount(totalAmount);
        }

        po.setStatus(rs.getString("status"));
        po.setSupplierID(rs.getInt("supplierid"));
        po.setCreatedBy(rs.getInt("createdby"));

        po.setSupplierName(rs.getString("suppliername"));
        po.setCreatorName(rs.getString("creatorname"));
        po.setReceivedStatus(rs.getString("receivedstatus"));

        Date expectedDate = rs.getDate("expecteddeliverydate");
        if (expectedDate != null) {
            po.setExpectedDeliveryDate(expectedDate);
        }

        return po;
    }

    public boolean createPurchaseOrder(PurchaseOrder po, List<PurchaseOrderDetail> details) {
        String sqlPO = "INSERT INTO \"PurchaseOrder\" (orderdate, expecteddeliverydate, totalamount, status, supplierid, createdby) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlPODetail = "INSERT INTO \"PurchaseOrderDetail\" (purchaseorderid, ingredientid, quantity, priceperunit) VALUES (?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = JDBCUtils.getConnection();
            // Bắt đầu một Transaction, tắt chế độ tự động commit
            conn.setAutoCommit(false);

            // --- BƯỚC 1: Thêm bản ghi PurchaseOrder chính và lấy ID vừa tạo ---
            int generatedPoId = 0;
            try (PreparedStatement psPO = conn.prepareStatement(sqlPO, Statement.RETURN_GENERATED_KEYS)) {
                psPO.setTimestamp(1, po.getOrderDate());
                psPO.setDate(2, (Date) po.getExpectedDeliveryDate());
                psPO.setBigDecimal(3, po.getTotalAmount());
                psPO.setString(4, po.getStatus());
                psPO.setInt(5, po.getSupplierID());
                psPO.setInt(6, po.getCreatedBy());

                int affectedRows = psPO.executeUpdate();

                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = psPO.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            generatedPoId = generatedKeys.getInt(1); // Lấy ID của PO vừa được tạo
                        }
                    }
                }

                if (generatedPoId == 0) {
                    throw new SQLException("Tạo Purchase Order thất bại, không nhận được ID.");
                }
            }

            // --- BƯỚC 2: Thêm các bản ghi PurchaseOrderDetail chi tiết ---
            try (PreparedStatement psPODetail = conn.prepareStatement(sqlPODetail)) {
                for (PurchaseOrderDetail detail : details) {
                    psPODetail.setInt(1, generatedPoId); // Sử dụng ID của PO vừa tạo
                    psPODetail.setInt(2, detail.getIngredientID());
                    psPODetail.setBigDecimal(3, detail.getQuantity());
                    psPODetail.setBigDecimal(4, detail.getPricePerUnit());
                    psPODetail.addBatch(); // Thêm vào một lô để thực thi cùng lúc
                }
                psPODetail.executeBatch(); // Thực thi tất cả các lệnh INSERT cùng lúc
            }

            // --- BƯỚC 3: Nếu tất cả thành công, commit transaction ---
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Lỗi khi tạo Purchase Order, đang rollback transaction...");
            JDBCUtils.printSQLException(e);
            if (conn != null) {
                try {
                    // Nếu có lỗi, hủy bỏ tất cả các thay đổi trong transaction này
                    conn.rollback();
                } catch (SQLException ex) {
                    JDBCUtils.printSQLException(ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    // Luôn luôn trả lại chế độ auto-commit và đóng kết nối
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    JDBCUtils.printSQLException(e);
                }
            }
        }
    }

    public PurchaseOrder findPurchaseOrderById(int poId) {
        // Sửa lại các tên cột có dấu gạch dưới (_) thành viết liền
        String sql = "SELECT po.*, s.suppliername, u.fullname AS creatorname "
                + "FROM \"PurchaseOrder\" po "
                + "LEFT JOIN \"Supplier\" s ON po.supplierid = s.supplierid "
                + "LEFT JOIN \"User\" u ON po.createdby = u.userid "
                + "WHERE po.purchaseorderid = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, poId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Giả sử hàm map của bạn cũng đã được sửa để đọc tên cột chữ thường
                    return mapResultSetToPurchaseOrder(rs);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return null;
    }

    /**
     * Lấy danh sách tất cả các chi tiết (items) của một Purchase Order.
     *
     * @param poId ID của đơn hàng.
     * @return List các đối tượng PurchaseOrderDetail.
     */
    public List<PurchaseOrderDetail> findDetailsByPoId(int poId) {
        List<PurchaseOrderDetail> details = new ArrayList<>();
        // Sửa lại các tên cột có dấu gạch dưới (_) thành viết liền
        String sql = "SELECT pod.*, i.ingredientname "
                + "FROM \"PurchaseOrderDetail\" pod "
                + "JOIN \"Ingredient\" i ON pod.ingredientid = i.ingredientid "
                + "WHERE pod.purchaseorderid = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, poId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PurchaseOrderDetail detail = new PurchaseOrderDetail();
                    detail.setPurchaseOrderID(rs.getInt("purchaseorderid"));
                    detail.setIngredientID(rs.getInt("ingredientid"));
                    detail.setQuantity(rs.getBigDecimal("quantity"));
                    detail.setPricePerUnit(rs.getBigDecimal("priceperunit"));
                    detail.setIngredientName(rs.getString("ingredientname"));
                    details.add(detail);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return details;
    }

    // Thêm hàm này vào file DAO/PurchaseOrderDAO.java
    /**
     * Cập nhật một đơn hàng đã có, bao gồm cả các chi tiết của nó. Sử dụng
     * transaction: Xóa hết chi tiết cũ, sau đó thêm lại danh sách chi tiết mới.
     *
     * @param po Đối tượng PurchaseOrder chứa thông tin chung cần cập nhật.
     * @param details Danh sách các PurchaseOrderDetail mới.
     * @return true nếu cập nhật thành công.
     */
    public boolean updatePurchaseOrder(PurchaseOrder po, List<PurchaseOrderDetail> details) {
        String sqlUpdatePO = "UPDATE \"PurchaseOrder\" SET supplierid = ?, expecteddeliverydate = ?, totalamount = ? WHERE purchaseorderid = ?";
        String sqlDeleteDetails = "DELETE FROM \"PurchaseOrderDetail\" WHERE purchaseorderid = ?";
        String sqlInsertDetail = "INSERT INTO \"PurchaseOrderDetail\" (purchaseorderid, ingredientid, quantity, priceperunit) VALUES (?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = JDBCUtils.getConnection();
            // Bắt đầu transaction
            conn.setAutoCommit(false);

            // ---Cập nhật thông tin chung của PurchaseOrder ---
            try (PreparedStatement psUpdatePO = conn.prepareStatement(sqlUpdatePO)) {
                psUpdatePO.setInt(1, po.getSupplierID());
//                psUpdatePO.setDate(2, po.getExpectedDeliveryDate());
                psUpdatePO.setDate(2, new java.sql.Date(po.getExpectedDeliveryDate().getTime()));
                psUpdatePO.setBigDecimal(3, po.getTotalAmount());
                psUpdatePO.setInt(4, po.getPurchaseOrderID());
                psUpdatePO.executeUpdate();
            }

            // --- Xóa tất cả các chi tiết cũ của đơn hàng này ---
            try (PreparedStatement psDelete = conn.prepareStatement(sqlDeleteDetails)) {
                psDelete.setInt(1, po.getPurchaseOrderID());
                psDelete.executeUpdate();
            }

            // --- Thêm lại danh sách chi tiết mới ---
            try (PreparedStatement psInsertDetail = conn.prepareStatement(sqlInsertDetail)) {
                for (PurchaseOrderDetail detail : details) {
                    psInsertDetail.setInt(1, po.getPurchaseOrderID());
                    psInsertDetail.setInt(2, detail.getIngredientID());
                    psInsertDetail.setBigDecimal(3, detail.getQuantity());
                    psInsertDetail.setBigDecimal(4, detail.getPricePerUnit());
                    psInsertDetail.addBatch();
                }
                psInsertDetail.executeBatch();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Lỗi khi cập nhật Purchase Order, đang rollback transaction...");
            JDBCUtils.printSQLException(e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    JDBCUtils.printSQLException(ex);
                }
            }
            return false;
        } finally {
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

    public boolean approvePurchaseOrder(int poId, int approvedBy) {
        String sql = "UPDATE \"PurchaseOrder\" "
                + "SET status = 'Approved', approvedby = ?, approvaldate = NOW() "
                + "WHERE purchaseorderid = ? AND status = 'Pending'";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, approvedBy);
            ps.setInt(2, poId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi khi approve PO:");
            JDBCUtils.printSQLException(e);
            return false;
        }
    }

    /**
     * Reject Purchase Order
     *
     * @param poId ID của PO cần reject
     * @param approvedBy ID của Manager reject
     * @param rejectReason Lý do từ chối
     * @return true nếu thành công
     */
    public boolean rejectPurchaseOrder(int poId, int approvedBy, String rejectReason) {
        String sql = "UPDATE \"PurchaseOrder\" "
                + "SET status = 'Rejected', approvedby = ?, approvaldate = NOW(), rejectreason = ? "
                + "WHERE purchaseorderid = ? AND status = 'Pending'";
        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, approvedBy);
            ps.setString(2, rejectReason);
            ps.setInt(3, poId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi khi reject PO:");
            JDBCUtils.printSQLException(e);
            return false;
        }
    }

    /**
     * Lấy danh sách PO Pending chờ approve (cho Manager)
     */
    public List<PurchaseOrder> getPendingPurchaseOrders(int page, int pageSize) {
        List<PurchaseOrder> poList = new ArrayList<>();

        String sql = "SELECT po.*, s.suppliername, u.fullname AS creatorname "
                + "FROM \"PurchaseOrder\" po "
                + "LEFT JOIN \"Supplier\" s ON po.supplierid = s.supplierid "
                + "LEFT JOIN \"User\" u ON po.createdby = u.userid "
                + "WHERE po.status = 'Pending' "
                + "ORDER BY po.orderdate DESC "
                + "LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    poList.add(mapResultSetToPurchaseOrder(rs));
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return poList;
    }

    /**
     * Đếm số PO Pending
     */
    public int countPendingPurchaseOrders() {
        String sql = "SELECT COUNT(*) FROM \"PurchaseOrder\" WHERE status = 'Pending'";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return 0;
    }

    public boolean cancelPurchaseOrder(int poId, int cancelledBy) {
        String sql = "UPDATE \"PurchaseOrder\" SET status = 'Cancelled' "
                + "WHERE purchaseorderid = ? AND createdby = ? AND status = 'Pending'";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, poId);
            ps.setInt(2, cancelledBy);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0; // Trả về true nếu có 1 dòng được cập nhật

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
            return false;
        }
    }

    public List<POReceiptProgress> getReceiptProgressByPO(int purchaseOrderID) {
        List<POReceiptProgress> list = new ArrayList<>();

    
        String sql = "SELECT "
                + "    pod.ingredientid, "
                + "    i.ingredientname, "
                + "    s.settingvalue AS unit_name, "
                + "    pod.quantity AS ordered_quantity, "
                + "    COALESCE(SUM(ird.receivedquantity), 0) AS received_quantity, "
                + "    MAX(ir.receiveddate) AS last_received_date "
                + "FROM \"PurchaseOrderDetail\" pod "
                + "JOIN \"Ingredient\" i ON pod.ingredientid = i.ingredientid "
                + "LEFT JOIN \"Setting\" s ON i.unitsettingid = s.settingid "
                + "LEFT JOIN \"ImportReceipt\" ir ON ir.purchaseorderid = pod.purchaseorderid AND ir.status IN ('Approved', 'Completed') "
                + "LEFT JOIN \"ImportReceiptDetail\" ird ON ir.receiptid = ird.receiptid AND ird.ingredientid = pod.ingredientid "
                + "WHERE pod.purchaseorderid = ? "
                + "GROUP BY pod.ingredientid, i.ingredientname, s.settingvalue, pod.quantity "
                + "ORDER BY i.ingredientname";

        // Query riêng để lấy tên người xác nhận gần nhất cho mỗi ingredient
        String sqlLastApprover = "SELECT DISTINCT ON (ird.ingredientid) "
                + "    ird.ingredientid, "
                + "    u.fullname AS last_received_by "
                + "FROM \"ImportReceipt\" ir "
                + "JOIN \"ImportReceiptDetail\" ird ON ir.receiptid = ird.receiptid "
                + "LEFT JOIN \"User\" u ON ir.approvedby = u.userid "
                + "WHERE ir.purchaseorderid = ? AND ir.status IN ('Approved', 'Completed') "
                + "ORDER BY ird.ingredientid, ir.receiveddate DESC";

        try (Connection conn = JDBCUtils.getConnection()) {

            List<POReceiptProgress> tempList = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, purchaseOrderID);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    POReceiptProgress progress = new POReceiptProgress();
                    progress.setIngredientID(rs.getInt("ingredientid"));
                    progress.setIngredientName(rs.getString("ingredientname"));
                    progress.setUnitName(rs.getString("unit_name"));
                    progress.setOrderedQuantity(rs.getBigDecimal("ordered_quantity"));
                    progress.setReceivedQuantity(rs.getBigDecimal("received_quantity"));
                    progress.setLastReceivedDate(rs.getTimestamp("last_received_date"));
                    progress.calculateStatus();
                    tempList.add(progress);
                }
            }

            java.util.Map<Integer, String> approverMap = new java.util.HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlLastApprover)) {
                ps.setInt(1, purchaseOrderID);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    int ingredientId = rs.getInt("ingredientid");
                    String approver = rs.getString("last_received_by");
                    approverMap.put(ingredientId, approver);
                }
            }

            for (POReceiptProgress progress : tempList) {
                String approver = approverMap.get(progress.getIngredientID());
                progress.setLastReceivedBy(approver);
                list.add(progress);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Trong file PoDAO.java
    public List<ReceiptDetailHistory> getReceiptDetailHistory(int purchaseOrderID, int ingredientID) {
        List<ReceiptDetailHistory> list = new ArrayList<>();

        // SỬA LẠI: Tên cột viết thường liền mạch, tên bảng PascalCase trong ""
        String sql = "SELECT "
                + "    ir.receiptid, "
                + "    ir.invoicenumber, "
                + "    ir.receiveddate, "
                + "    ird.receivedquantity, "
                + "    ird.batchcode, "
                + "    ird.note, "
                + "    u.fullname AS received_by_name "
                + "FROM \"ImportReceipt\" ir "
                + "JOIN \"ImportReceiptDetail\" ird ON ir.receiptid = ird.receiptid "
                + "LEFT JOIN \"User\" u ON ir.approvedby = u.userid "
                + "WHERE ir.purchaseorderid = ? "
                + "  AND ird.ingredientid = ? "
                + "  AND ir.status IN ('Approved', 'Completed') "
                + "ORDER BY ir.receiveddate DESC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, purchaseOrderID);
            ps.setInt(2, ingredientID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReceiptDetailHistory history = new ReceiptDetailHistory();
                // Code map dữ liệu không cần đổi vì đã dùng alias
                history.setReceiptID(rs.getInt("receiptid"));
                history.setInvoiceNumber(rs.getString("invoicenumber"));
                history.setReceivedDate(rs.getTimestamp("receiveddate"));
                history.setReceivedQuantity(rs.getBigDecimal("receivedquantity"));
                history.setBatchCode(rs.getString("batchcode"));
                history.setNote(rs.getString("note"));
                history.setReceivedByName(rs.getString("received_by_name"));
                list.add(history);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updatePOStatus(int poId, String newStatus, String newReceivedStatus) {
        String sql = "UPDATE \"PurchaseOrder\" SET status = ?, receivedstatus = ? WHERE purchaseorderid = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, newReceivedStatus);
            ps.setInt(3, poId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
            return false;
        }
    }

    public List<ImportReceipt> getReceiptsByPOID(int poId) {
        List<ImportReceipt> list = new ArrayList<>();

        // SQL JOIN với bảng "User" để lấy "fullname" của người tạo (createdby)
        String sql = "SELECT "
                + "  ir.*, "
                + "  u.fullname as creatorname "
                + "FROM \"ImportReceipt\" ir "
                + "LEFT JOIN \"User\" u ON ir.createdby = u.userid "
                + "WHERE ir.purchaseorderid = ? "
                + "ORDER BY ir.receiveddate DESC"; // Sắp xếp phiếu mới nhất lên đầu

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, poId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Dùng hàm helper để code gọn gàng
                    list.add(mapResultSetToReceipt(rs));
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return list;
    }

    /**
     * HÀM HELPER MỚI: Ánh xạ ResultSet sang đối tượng ImportReceipt.
     */
    private ImportReceipt mapResultSetToReceipt(ResultSet rs) throws SQLException {
        ImportReceipt receipt = new ImportReceipt();

        // Lấy các cột từ bảng "ImportReceipt" (dùng tên cột lowercase)
        receipt.setReceiptID(rs.getInt("receiptid"));
        receipt.setPurchaseOrderID(rs.getInt("purchaseorderid"));
        receipt.setReceivedDate(rs.getTimestamp("receiveddate"));
        receipt.setInvoiceNumber(rs.getString("invoicenumber"));
        receipt.setTotalReceivedAmount(rs.getBigDecimal("totalreceivedamount"));
        receipt.setStatus(rs.getString("status"));
        receipt.setNote(rs.getString("note"));
        receipt.setCreatedBy(rs.getInt("createdby"));
        receipt.setApprovedBy(rs.getInt("approvedby"));

        // Lấy cột "creatorname" từ bảng "User" (đã JOIN)
        // (Hãy đảm bảo model ImportReceipt có trường 'creatorName' và hàm setCreatorName)
        receipt.setCreatorName(rs.getString("creatorname"));

        return receipt;
    }

    private BigDecimal getReceivedSumForIngredient(Connection conn, int poId, int ingredientId) throws SQLException {
        String sqlReceived = "SELECT SUM(ird.receivedquantity) "
                + "FROM \"ImportReceiptDetail\" ird "
                + "JOIN \"ImportReceipt\" ir ON ird.receiptid = ir.receiptid "
                + "WHERE ir.purchaseorderid = ? AND ird.ingredientid = ?";

        try (PreparedStatement ps = conn.prepareStatement(sqlReceived)) {
            ps.setInt(1, poId);
            ps.setInt(2, ingredientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal sum = rs.getBigDecimal(1);
                    return (sum == null) ? BigDecimal.ZERO : sum;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * HÀM MỚI (ĐÃ SỬA LỖI LOGIC): Cập nhật trạng thái của PO (cha) sau khi một
     * phiếu nhập kho (con) được tạo. Logic mới: Chỉ "Completed" khi TẤT CẢ các
     * line item đều đã nhập đủ.
     */
    public boolean updatePOStatusAfterReceipt(int poId) {

        String sqlOrderedItems = "SELECT ingredientid, quantity FROM \"PurchaseOrderDetail\" WHERE purchaseorderid = ?";
        String sqlUpdatePO = "UPDATE \"PurchaseOrder\" SET receivedstatus = ?, status = ? WHERE purchaseorderid = ?";

        Connection conn = null;
        try {
            conn = JDBCUtils.getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            boolean allItemsFullyReceived = true; // Giả định là đã đủ
            boolean anyItemReceived = false;     // Giả định là chưa nhập gì

            // === BƯỚC 1: Lấy danh sách tất cả mặt hàng ĐÃ ĐẶT ===
            List<PurchaseOrderDetail> orderedItems = new ArrayList<>();
            try (PreparedStatement psOrdered = conn.prepareStatement(sqlOrderedItems)) {
                psOrdered.setInt(1, poId);
                try (ResultSet rs = psOrdered.executeQuery()) {
                    while (rs.next()) {
                        PurchaseOrderDetail item = new PurchaseOrderDetail();
                        item.setIngredientID(rs.getInt("ingredientid"));
                        item.setQuantity(rs.getBigDecimal("quantity"));
                        orderedItems.add(item);
                    }
                }
            }

            if (orderedItems.isEmpty()) {
                // PO không có mặt hàng nào, coi như "Completed"
                allItemsFullyReceived = true;
                anyItemReceived = true;
            }

            // === BƯỚC 2: Lặp qua TỪNG mặt hàng để kiểm tra tiến độ ===
            for (PurchaseOrderDetail item : orderedItems) {
                // Lấy tổng số lượng ĐÃ NHẬP cho mặt hàng này
                BigDecimal totalReceived = getReceivedSumForIngredient(conn, poId, item.getIngredientID());

                if (totalReceived.compareTo(BigDecimal.ZERO) > 0) {
                    anyItemReceived = true; // Đã có nhập hàng (ít nhất 1 món)
                }

                // So sánh (Đã nhập) < (Đã đặt)
                if (totalReceived.compareTo(item.getQuantity()) < 0) {
                    allItemsFullyReceived = false; 
            }

            // === BƯỚC 3: Quyết định trạng thái mới ===
            String newReceivedStatus;
            String newPOStatus; // Status chung của PO (Pending, Approved, Completed)

            if (allItemsFullyReceived) {
                newReceivedStatus = "Fully Received";
                newPOStatus = "Completed"; 
            } else if (anyItemReceived) {
                newReceivedStatus = "Partially Received"; // Mjmjmjmjm (3/4) sẽ rơi vào đây
                newPOStatus = "Approved"; // Đơn hàng vẫn "Approved" vì chưa xong
            } else {
                newReceivedStatus = "Not Received";
                newPOStatus = "Approved"; // Vẫn "Approved"
            }

            // === BƯỚC 4: Cập nhật PO cha ===
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdatePO)) {
                psUpdate.setString(1, newReceivedStatus);
                psUpdate.setString(2, newPOStatus);
                psUpdate.setInt(3, poId);
                psUpdate.executeUpdate();
            }

            conn.commit(); // Lưu thay đổi
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            JDBCUtils.printSQLException((SQLException) e);
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

}
