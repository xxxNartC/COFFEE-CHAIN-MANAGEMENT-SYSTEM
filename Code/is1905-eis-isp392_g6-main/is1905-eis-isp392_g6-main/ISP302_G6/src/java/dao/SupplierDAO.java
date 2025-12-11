/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author DELL
 */
import model.Supplier;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import service.JDBCUtils;

/**
 *
 * @author DELL
 */
public class SupplierDAO {

    /**
     * Lấy danh sách tất cả các nhà cung cấp đang ở trạng thái 'Active'.
     *
     * @return một List các đối tượng Supplier.
     */
    public List<Supplier> getAllSuppliers() {
        List<Supplier> supplierList = new ArrayList<>();
        // Lấy các nhà cung cấp đang hoạt động và sắp xếp theo tên
        String sql = "SELECT * FROM \"Supplier\" WHERE \"status\" = 'Active' ORDER BY \"suppliername\" ASC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Supplier supplier = new Supplier();
                supplier.setSupplierID(rs.getInt("SupplierID"));
                supplier.setSupplierName(rs.getString("SupplierName"));
                supplier.setContactEmail(rs.getString("ContactEmail"));
                supplier.setPhone(rs.getString("Phone"));
                supplier.setAddress(rs.getString("Address"));
                supplier.setStatus(rs.getString("Status"));
                supplierList.add(supplier);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return supplierList;
    }

    private Supplier mapResultSetToSupplier(ResultSet rs) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setSupplierID(rs.getInt("supplierid"));
        supplier.setSupplierName(rs.getString("suppliername"));
        supplier.setContactEmail(rs.getString("contactemail"));
        supplier.setPhone(rs.getString("phone"));
        supplier.setAddress(rs.getString("address"));
        supplier.setStatus(rs.getString("status"));
        return supplier;
    }

    /**
     * Tìm nhà cung cấp theo TÊN (check trùng) (Dùng ILIKE
     * để không phân biệt hoa/thường)
     */
    public Supplier findSupplierByName(String name) {
        String sql = "SELECT * FROM \"Supplier\" WHERE suppliername ILIKE ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSupplier(rs);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return null; // Không tìm thấy
    }

    /**
     * Thêm nhà cung cấp mới và trả về đối tượng đã có ID
     */
    public Supplier addSupplier(Supplier supplier) {
        // Dùng RETURNING supplierid để lấy ID vừa tạo
        String sql = "INSERT INTO \"Supplier\" (suppliername, contactemail, phone, address, status) "
                + "VALUES (?, ?, ?, ?, 'Active') RETURNING supplierid";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, supplier.getSupplierName());
            ps.setString(2, supplier.getContactEmail());
            ps.setString(3, supplier.getPhone());
            ps.setString(4, supplier.getAddress());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    supplier.setSupplierID(rs.getInt("supplierid"));
                    supplier.setStatus("Active"); // Gán luôn status
                    return supplier; // Trả về đối tượng đã có ID
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return null;
    }

}
