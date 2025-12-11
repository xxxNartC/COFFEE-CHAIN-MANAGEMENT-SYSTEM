package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Order;
import service.JDBCUtils;

public class OrderDAO {

    /**
     * Get recent orders for a shop ordered by date desc
     */
    public List<Order> getRecentOrdersByShop(int shopId, int limit) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.orderid, o.orderdate, o.totalamount, o.status, o.userid, o.shopid, u.fullname "
                   + "FROM \"Orders\" o LEFT JOIN \"User\" u ON u.userid = o.userid "
                   + "WHERE o.shopid = ? ORDER BY o.orderdate DESC LIMIT ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shopId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setOrderID(rs.getInt("orderid"));
                    o.setOrderDate(rs.getTimestamp("orderdate"));
                    o.setTotalAmount(rs.getBigDecimal("totalamount"));
                    o.setStatus(rs.getString("status"));
                    int uid = rs.getInt("userid");
                    if (!rs.wasNull()) o.setUserID(uid);
                    int sid = rs.getInt("shopid");
                    if (!rs.wasNull()) o.setShopID(sid);
                    o.setUserName(rs.getString("fullname"));
                    orders.add(o);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
}
