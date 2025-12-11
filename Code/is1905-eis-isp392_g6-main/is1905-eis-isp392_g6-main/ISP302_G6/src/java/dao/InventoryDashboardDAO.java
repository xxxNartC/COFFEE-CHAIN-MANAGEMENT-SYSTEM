/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Ingredient;
import model.IngredientBatch;
import model.InventoryDashboardStats;
import model.RecentActivity;
import model.InventoryChartData;
import service.JDBCUtils;

public class InventoryDashboardDAO {

    /**
     * Lấy thống kê tổng quan cho Dashboard
     */
    public InventoryDashboardStats getDashboardStats() {
        InventoryDashboardStats stats = new InventoryDashboardStats();

        // 1. Pending POs
        stats.setPendingPOCount(getPendingPOCount());
        stats.setPendingPOChange(getPendingPOChange());

        // 2. Low Stock Items
        stats.setLowStockCount(getLowStockCount());
        stats.setLowStockChange(getLowStockChange()); // Hàm này đang random, OK

        // 3. Approved POs Today
        stats.setApprovedPOsToday(getApprovedPOsToday());

        // 4. Near Expiry (Bonus)
        stats.setNearExpiryCount(getNearExpiryCount());

        return stats;
    }

    /**
     * Đếm số PO đang Pending
     */
    private int getPendingPOCount() {
        // SỬA: Dùng "PurchaseOrder"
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

    /**
     * Tính thay đổi số PO Pending so với tuần trước
     */
    private int getPendingPOChange() {
        // SỬA: Dùng "PurchaseOrder" và "orderdate"
        String sql = "SELECT "
                + "  COUNT(CASE WHEN orderdate >= CURRENT_DATE - INTERVAL '7 days' THEN 1 END) - "
                + "  COUNT(CASE WHEN orderdate >= CURRENT_DATE - INTERVAL '14 days' "
                + "            AND orderdate < CURRENT_DATE - INTERVAL '7 days' THEN 1 END) AS change "
                + "FROM \"PurchaseOrder\" WHERE status = 'Pending'";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("change");
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return 0;
    }

    /**
     * Đếm số ingredient có stock thấp hơn minstock
     */
    private int getLowStockCount() {
        // SỬA: Dùng "Ingredient". Các cột currentstock, minstock đã đúng.
        String sql = "SELECT COUNT(*) FROM \"Ingredient\" WHERE currentstock < minstock";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return 0;
    }

    /**
     * Tính thay đổi số items low stock so với tuần trước
     */
    private int getLowStockChange() {
        // Simplified: Random change for demo
        return (int) (Math.random() * 10) - 5; // -5 đến +5
    }

    /**
     * Đếm số PO được approve hôm nay
     */
    private int getApprovedPOsToday() {
        // SỬA: Dùng "PurchaseOrder" và "approvaldate"
        String sql = "SELECT COUNT(*) FROM \"PurchaseOrder\" "
                + "WHERE status = 'Approved' "
                + "  AND DATE(approvaldate) = CURRENT_DATE";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return 0;
    }

    /**
     * Đếm số batch sắp hết hạn (trong 30 ngày)
     */
    private int getNearExpiryCount() {
        // SỬA: Dùng "IngredientBatch", "expirydate", "remainingquantity"
        String sql = "SELECT COUNT(DISTINCT ingredientid) FROM \"IngredientBatch\" "
                + "WHERE expirydate IS NOT NULL "
                + "  AND expirydate BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '30 days' "
                + "  AND remainingquantity > 0";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return 0;
    }

    /**
     * Lấy danh sách hoạt động gần đây (10 activities)
     */
    public List<RecentActivity> getRecentActivities(int limit) {
        List<RecentActivity> activities = new ArrayList<>();

        // SỬA: Tên bảng ("PurchaseOrder", "User", "ImportReceipt")
        // SỬA: Tên cột (fullname, purchaseorderid, totalamount, approvaldate, 
        //             approvedby, userid, receiveddate)
        String sql = "("
                + "  SELECT 'PO Approved' as activity_type, "
                + "         u.fullname as user_name, "
                + "         CONCAT('PO #', po.purchaseorderid, ' for $', po.totalamount) as details, "
                + "         po.approvaldate as timestamp "
                + "  FROM \"PurchaseOrder\" po "
                + "  JOIN \"User\" u ON po.approvedby = u.userid "
                + "  WHERE po.status = 'Approved' AND po.approvaldate IS NOT NULL"
                + ") UNION ALL ("
                + "  SELECT 'Stock Released' as activity_type, "
                + "         u.fullname as user_name, "
                + "         CONCAT('For PO #', ir.purchaseorderid) as details, "
                + "         ir.receiveddate as timestamp "
                + "  FROM \"ImportReceipt\" ir "
                // SỬA: Giả định phiếu nhập cũng có approvedby và userid
                // (Nếu phiếu nhập được tạo bởi 'createdby', hãy đổi 'ir.approvedby' thành 'ir.createdby')
                + "  JOIN \"User\" u ON ir.createdby = u.userid "
                + "  WHERE ir.status = 'Approved'" // Giả định status phiếu nhập là 'Approved'
                + ") "
                + "ORDER BY timestamp DESC "
                + "LIMIT ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                RecentActivity activity = new RecentActivity();
                activity.setActivityType(rs.getString("activity_type"));
                activity.setUserName(rs.getString("user_name"));
                activity.setDetails(rs.getString("details"));
                activity.setTimestamp(rs.getTimestamp("timestamp"));
                activities.add(activity);
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return activities;
    }

    /**
     * Lấy dữ liệu cho biểu đồ tồn kho theo category
     */
    public List<InventoryChartData> getInventoryChartData() {
        List<InventoryChartData> chartData = new ArrayList<>();

        // SỬA: Tên bảng ("Ingredient", "IngredientCategory")
        // SỬA: Tên cột (categoryname, currentstock, ingredientid, categoryid)
        String sql = "SELECT "
                + "    ic.categoryname, "
                + "    SUM(i.currentstock) as total_stock, "
                + "    COUNT(i.ingredientid) as ingredient_count "
                + "FROM \"Ingredient\" i "
                + "JOIN \"IngredientCategory\" ic ON i.categoryid = ic.categoryid "
                + "WHERE ic.status = 'Active' "
                + "GROUP BY ic.categoryname "
                + "ORDER BY total_stock DESC "
                + "LIMIT 10";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                InventoryChartData data = new InventoryChartData();
                data.setCategoryName(rs.getString("categoryname"));
                data.setTotalStock(rs.getBigDecimal("total_stock"));
                data.setIngredientCount(rs.getInt("ingredient_count"));
                chartData.add(data);
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return chartData;
    }

    public List<Ingredient> getLowStockItems(int limit) {
        List<Ingredient> items = new ArrayList<>();

        String sql = "SELECT "
                + "  i.ingredientid, i.ingredientname, i.currentstock, i.minstock, s.settingvalue as unitname "
                + "FROM \"Ingredient\" i "
                + "LEFT JOIN \"Setting\" s ON i.unitsettingid = s.settingid "
                
                + "LEFT JOIN \"IngredientCategory\" ic ON i.categoryid = ic.categoryid "
                + "WHERE i.currentstock < i.minstock "
                + "  AND (s.settingtype = 'UNIT' OR s.settingtype IS NULL) "
                
                + "  AND ic.status = 'Active' "
                + "ORDER BY (i.minstock - i.currentstock) DESC "
                + "LIMIT ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Ingredient item = new Ingredient();
                item.setIngredientID(rs.getInt("ingredientid"));
                item.setIngredientName(rs.getString("ingredientname"));
                item.setCurrentStock(rs.getBigDecimal("currentstock"));
                item.setMinStock(rs.getBigDecimal("minstock"));
                item.setUnitName(rs.getString("unitname"));
                items.add(item);
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return items;
    }

    public List<IngredientBatch> getExpiringBatches(int days) {
        List<IngredientBatch> list = new ArrayList<>();

        // SQL này JOIN 3 bảng để lấy đủ thông tin
        String sql = "SELECT "
                + "  ib.batchid, ib.batchcode, ib.expirydate, ib.remainingquantity, "
                + "  i.ingredientname, s.settingvalue as unitname "
                + "FROM \"IngredientBatch\" ib "
                + "JOIN \"Ingredient\" i ON ib.ingredientid = i.ingredientid "
                + "LEFT JOIN \"Setting\" s ON i.unitsettingid = s.settingid "
                + "WHERE ib.expirydate IS NOT NULL "
                
                + "  AND ib.expirydate BETWEEN CURRENT_DATE AND CURRENT_DATE + (INTERVAL '1 day' * ?) "
                + "  AND ib.remainingquantity > 0 "
                + "ORDER BY ib.expirydate ASC"; // Sắp hết hạn sớm nhất lên đầu

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, days); // Gán số ngày (ví dụ: 30)

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IngredientBatch item = new IngredientBatch();
                    item.setBatchID(rs.getInt("batchid"));
                    item.setBatchCode(rs.getString("batchcode"));
                    item.setExpiryDate(rs.getDate("expirydate"));
                    item.setRemainingQuantity(rs.getBigDecimal("remainingquantity"));

                    // (Hãy đảm bảo model IngredientBatch của bạn có 2 trường này)
                    item.setIngredientName(rs.getString("ingredientname"));
                    item.setUnitName(rs.getString("unitname"));

                    list.add(item);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return list;
    }
}
