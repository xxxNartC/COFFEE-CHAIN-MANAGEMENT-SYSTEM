package dao;

import java.math.BigDecimal;
import model.Ingredient;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.IngredientCategory;
import model.Setting;
import service.JDBCUtils;

public class IngredientDAO {

    // Lấy danh sách tất cả các nguyên vật liệu
    public List<Ingredient> getAllIngredients() {
        List<Ingredient> ingredientList = new ArrayList<>();
        String sql = "SELECT * FROM \"Ingredient\" ORDER BY \"ingredientname\" ASC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ingredient ingredient = new Ingredient();
                ingredient.setIngredientID(rs.getInt("ingredientid"));
                ingredient.setIngredientName(rs.getString("ingredientname"));
                ingredient.setDescription(rs.getString("description"));
                ingredient.setCurrentStock(rs.getBigDecimal("currentstock"));
                ingredient.setMinStock(rs.getBigDecimal("minstock"));
                ingredient.setUnitSettingID(rs.getInt("unitsettingid"));
                ingredient.setCategoryID(rs.getInt("categoryid"));
                ingredientList.add(ingredient);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return ingredientList;
    }

    public List<Ingredient> searchAndFilterIngredients(String searchTerm, Integer categoryId, int page, int pageSize) {
        List<Ingredient> ingredientList = new ArrayList<>();

        // SỬA: Tất cả tên cột viết thường
        String baseSql = "SELECT i.*, c.categoryname, c.status, s.settingvalue AS unitname "
                + "FROM \"Ingredient\" i "
                + "LEFT JOIN \"IngredientCategory\" c ON i.categoryid = c.categoryid "
                + "LEFT JOIN \"Setting\" s ON i.unitsettingid = s.settingid";

        StringBuilder sqlBuilder = new StringBuilder(baseSql);
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;

        // Filter by category
        if (categoryId != null && categoryId > 0) {
            sqlBuilder.append(" WHERE i.categoryid = ?");
            params.add(categoryId);
            hasWhere = true;
        }

        // Search by name
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            if (hasWhere) {
                sqlBuilder.append(" AND (");
            } else {
                sqlBuilder.append(" WHERE (");
                hasWhere = true;
            }

            sqlBuilder.append("i.ingredientname ILIKE ? OR c.categoryname ILIKE ?");
            sqlBuilder.append(")");

            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
        }

        //Pagination
        sqlBuilder.append(" ORDER BY i.ingredientname ASC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ingredientList.add(mapResultSetToIngredient(rs));
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return ingredientList;
    }

    public int getIngredientCount(String searchTerm, Integer categoryId) {
        int count = 0;
        String baseSql = "SELECT COUNT(*) FROM \"Ingredient\" i "
                + "LEFT JOIN \"IngredientCategory\" c ON i.\"categoryid\" = c.\"categoryid\"";

        StringBuilder sqlBuilder = new StringBuilder(baseSql);
        List<Object> params = new ArrayList<>();
        boolean hasWhere = false;

        if (categoryId != null && categoryId > 0) {
            sqlBuilder.append(" WHERE i.\"categoryid\" = ?");
            params.add(categoryId);
            hasWhere = true;
        }

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sqlBuilder.append(hasWhere ? " AND (" : " WHERE (");
            sqlBuilder.append("i.\"ingredientname\" ILIKE ? OR c.\"categoryname\" ILIKE ?)");
            String likeTerm = "%" + searchTerm + "%";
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

    private Ingredient mapResultSetToIngredient(ResultSet rs) throws SQLException {
        Ingredient ingredient = new Ingredient();
        ingredient.setIngredientID(rs.getInt("ingredientid"));
        ingredient.setIngredientName(rs.getString("ingredientname"));
        ingredient.setDescription(rs.getString("description"));
        ingredient.setCurrentStock(rs.getBigDecimal("currentstock"));
        ingredient.setMinStock(rs.getBigDecimal("minstock"));
        ingredient.setUnitSettingID(rs.getInt("unitsettingid"));
        ingredient.setCategoryID(rs.getInt("categoryid"));
        ingredient.setStatus(rs.getString("status"));
        ingredient.setCategoryName(rs.getString("categoryname"));
        ingredient.setUnitName(rs.getString("unitname"));
        return ingredient;
    }

    public List<IngredientCategory> getAllCategories() {
        List<IngredientCategory> categoryList = new ArrayList<>();
        String sql = "SELECT * FROM \"IngredientCategory\" WHERE \"status\" = 'Active' ORDER BY \"categoryname\" ASC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                IngredientCategory category = new IngredientCategory();
                category.setCategoryID(rs.getInt("CategoryID"));
                category.setCategoryName(rs.getString("CategoryName"));
                category.setDescription(rs.getString("Description"));
                category.setHasExpiry(rs.getBoolean("HasExpiry"));
                category.setStatus(rs.getString("Status"));
                categoryList.add(category);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return categoryList;
    }

    public boolean addIngredient(Ingredient ingredient) {
        String sql = "INSERT INTO \"Ingredient\" (\"ingredientname\", \"description\", \"currentstock\", \"minstock\", \"unitsettingid\", \"categoryid\") VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ingredient.getIngredientName());
            ps.setString(2, ingredient.getDescription());
            ps.setBigDecimal(3, ingredient.getCurrentStock() != null ? ingredient.getCurrentStock() : java.math.BigDecimal.ZERO);
            ps.setBigDecimal(4, ingredient.getMinStock() != null ? ingredient.getMinStock() : java.math.BigDecimal.ZERO);

            if (ingredient.getUnitSettingID() != null) {
                ps.setInt(5, ingredient.getUnitSettingID());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }

            if (ingredient.getCategoryID() != null) {
                ps.setInt(6, ingredient.getCategoryID());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
            return false;
        }
    }

    public Ingredient findIngredientById(int ingredientId) {
        Ingredient ingredient = null;
        // Câu lệnh SQL với JOIN để lấy đầy đủ thông tin
        String sql = "SELECT i.*, c.categoryname, c.status, s.settingvalue AS unitname "
                + "FROM \"Ingredient\" i "
                + "LEFT JOIN \"IngredientCategory\" c ON i.categoryid = c.categoryid "
                + "LEFT JOIN \"Setting\" s ON i.unitsettingid = s.settingid "
                + "WHERE i.ingredientid = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ingredientId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Sử dụng lại hàm mapResultSetToIngredient đã có để tránh lặp code
                    ingredient = mapResultSetToIngredient(rs);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return ingredient;
    }

    public boolean updateIngredient(Ingredient ingredient) {
        String sql = "UPDATE \"Ingredient\" "
                + "SET ingredientname = ?, "
                + "    description = ?, "
                + "    minstock = ?, "
                + "    unitsettingid = ?, "
                + "    categoryid = ? "
                + "WHERE ingredientid = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            System.out.println("=== DEBUG UPDATE INGREDIENT ===");
            System.out.println("ID: " + ingredient.getIngredientID());
            System.out.println("Name: " + ingredient.getIngredientName());
            System.out.println("Description: " + ingredient.getDescription());
            System.out.println("MinStock: " + ingredient.getMinStock());
            System.out.println("UnitSettingID: " + ingredient.getUnitSettingID());
            System.out.println("CategoryID: " + ingredient.getCategoryID());
            System.out.println("SQL: " + sql);

            ps.setString(1, ingredient.getIngredientName());
            ps.setString(2, ingredient.getDescription());
            ps.setBigDecimal(3, ingredient.getMinStock());
            ps.setInt(4, ingredient.getUnitSettingID());
            ps.setInt(5, ingredient.getCategoryID());
            ps.setInt(6, ingredient.getIngredientID());

            int rowsAffected = ps.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);
            System.out.println("================================");

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("❌ LỖI UPDATE INGREDIENT:");
            JDBCUtils.printSQLException(e);
            return false;
        }
    }

    public static List<Ingredient> getAllActiveIngredients() {
        List<Ingredient> ingredients = new ArrayList<>();

        // Câu lệnh SQL đã được sửa lỗi
        String sql = "SELECT "
                + "    i.ingredientid, i.ingredientname, i.description, "
                + "    i.currentstock, i.minstock, "
                + "    i.unitsettingid, i.categoryid, "
                + "    i.status, " // 
                + "    ic.categoryname, "
                + "    s.settingvalue AS unitname "
                + "FROM "
                + "    \"Ingredient\" i "
                + "LEFT JOIN \"IngredientCategory\" ic ON i.categoryid = ic.categoryid "
                + "LEFT JOIN \"Setting\" s ON i.unitsettingid = s.settingid "
                + "WHERE "
                + "    ic.status = 'Active' " // Lọc theo status của category (ic)
                + "    AND i.status = 'Active' " // 
                + "    AND (s.settingtype = 'UNIT' OR s.settingtype IS NULL) "
                + "ORDER BY "
                + "    i.ingredientname ASC";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ingredient ingredient = new Ingredient();

                ingredient.setIngredientID(rs.getInt("ingredientid"));
                ingredient.setIngredientName(rs.getString("ingredientname"));
                ingredient.setDescription(rs.getString("description"));
                ingredient.setCurrentStock(rs.getBigDecimal("currentstock"));
                ingredient.setMinStock(rs.getBigDecimal("minstock"));
                ingredient.setUnitSettingID(rs.getInt("unitsettingid"));
                ingredient.setCategoryID(rs.getInt("categoryid"));

                // Lấy dữ liệu từ các bảng đã JOIN, bao gồm cả status đúng
                ingredient.setStatus(rs.getString("status")); // Giờ đã có thể lấy status
                ingredient.setCategoryName(rs.getString("categoryname"));
                ingredient.setUnitName(rs.getString("unitname"));

                ingredients.add(ingredient);
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return ingredients;
    }

    public static void main(String[] args) {
        //  Tạo đối tượng DAO
        IngredientDAO dao = new IngredientDAO();

        // Tạo một đối tượng Ingredient giả lập để test
        Ingredient ing = new Ingredient();
        ing.setIngredientID(1); // ⚠️ ID này phải tồn tại trong DB nếu bạn muốn test thật
        ing.setIngredientName("Cà phê hạt Arabi");
        ing.setDescription("Cập nhật thử nghiệm cho sản phẩm cà phê");
        ing.setMinStock(new BigDecimal("5.0"));
        ing.setUnitSettingID(2); // ID này nên trỏ đến một bản ghi có trong bảng Setting
        ing.setCategoryID(1);    // ID này nên trỏ đến một bản ghi có trong bảng IngredientCategory

        // Gọi hàm updateIngredient và in kết quả
        boolean success = dao.updateIngredient(ing);

        if (success) {
            System.out.println("✅ Cập nhật Ingredient thành công!");
        } else {
            System.out.println("❌ Cập nhật Ingredient thất bại!");
        }
    }

    private IngredientCategory mapResultSetToCategory(ResultSet rs) throws SQLException {
        IngredientCategory category = new IngredientCategory();

        // SỬA LỖI: Đảm bảo dùng đúng tên cột chữ thường
        category.setCategoryID(rs.getInt("categoryid"));
        category.setCategoryName(rs.getString("categoryname"));
        category.setDescription(rs.getString("description"));
        category.setHasExpiry(rs.getBoolean("hasexpiry"));
        category.setStatus(rs.getString("status"));

        return category;
    }

    public IngredientCategory findCategoryByName(String name) {
        // SQL dùng đúng tên bảng "IngredientCategory" và cột "categoryname"
        String sql = "SELECT * FROM \"IngredientCategory\" WHERE categoryname = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Dùng hàm helper để tạo đối tượng
                    return mapResultSetToCategory(rs);
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return null; // Không tìm thấy
    }

    /**
     * HÀM MỚI (Cho yêu cầu check trùng): Thêm một danh mục mới vào CSDL. Trả về
     * đối tượng Category đã được gán ID mới.
     */
    public IngredientCategory addCategory(IngredientCategory category) {
        // SQL dùng đúng tên bảng và các cột chữ thường
        // Dùng "RETURNING categoryid" của PostgreSQL để lấy ID vừa được tạo
        String sql = "INSERT INTO \"IngredientCategory\" (categoryname, description, hasexpiry, status) "
                + "VALUES (?, ?, ?, ?) RETURNING categoryid";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setBoolean(3, category.isHasExpiry()); // SỬA THÀNH "isHasExpiry"
            ps.setString(4, "Active"); // Mặc định là Active khi tạo mới

            // Dùng executeQuery() vì chúng ta có mệnh đề "RETURNING"
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Lấy ID mới (từ cột "categoryid" được trả về)
                    int newId = rs.getInt("categoryid");

                    // Gán ID này ngược lại vào đối tượng category
                    category.setCategoryID(newId);

                    // Trả về đối tượng category đã có ID
                    return category;
                }
            }
        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
        return null; // Trả về null nếu thất bại
    }

    public boolean toggleIngredientStatus(int ingredientId) {
        // Câu lệnh CASE WHEN tự động đảo ngược trạng thái
        String sql = "UPDATE \"Ingredient\" "
                + "SET status = CASE "
                + "    WHEN status = 'Active' THEN 'Inactive' "
                + "    ELSE 'Active' "
                + "END "
                + "WHERE ingredientid = ?";

        try (Connection conn = JDBCUtils.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ingredientId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
            return false;
        }
    }
}
