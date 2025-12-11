package controller.inventory;

import dao.IngredientDAO;
import dao.SettingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import model.Ingredient;
import model.IngredientCategory;
import model.Setting;

/**
 * Servlet này là Front Controller cho TẤT CẢ các hành động của Ingredient. Nó
 * lắng nghe nhiều URL và phân luồng dựa trên đường dẫn truy cập, tương thích
 * với hệ thống phân quyền trong DB.
 */
// QUAN TRỌNG: Đăng ký tất cả các URL mà servlet này sẽ xử lý
@WebServlet(name = "IngredientController", urlPatterns = {
    "/ingredients/list",
    "/ingredients/add",
    "/ingredients/detail",
    "/ingredients/update" // URL để xử lý form update
})
public class IngredientController extends HttpServlet {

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
            case "/ingredients/add":
                showAddForm(request, response);
                break;
            case "/ingredients/detail":
                showDetailForm(request, response);
                break;
            case "/ingredients/list":
            default:
                listIngredients(request, response);
                break;
        }
    }

    //================================================================================
    // PHƯƠNG THỨC POST: Dùng để XỬ LÝ DỮ LIỆU TỪ FORM
    //================================================================================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

// Thêm một param (ví dụ: action=toggle) để phân biệt
        String action = request.getParameter("action");

        if (path.equals("/ingredients/detail") && "toggleStatus".equals(action)) {
            toggleStatus(request, response);
            return;
        }
        switch (path) {
            case "/ingredients/add": // Form "add" sẽ post đến đây
                saveNewIngredient(request, response);
                break;
            case "/ingredients/detail": // Form "detail/update" sẽ post đến đây
                updateExistingIngredient(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/ingredients/list");
                break;
        }
    }

    //================================================================================
    // CÁC HÀNH ĐỘNG RIÊNG LẺ (Private Methods) - Gộp từ các controller cũ
    //================================================================================
    /**
     * TOÀN BỘ LOGIC TỪ: IngredientListController.doGet
     */
    private void toggleStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Integer.parseInt(request.getParameter("ingredientId"));
        IngredientDAO dao = new IngredientDAO();
        dao.toggleIngredientStatus(id);

        // Chuyển hướng người dùng quay lại đúng trang detail họ vừa bấm
        response.sendRedirect(request.getContextPath() + "/ingredients/detail?id=" + id + "&toggle=success");
    }

    private void listIngredients(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        IngredientDAO ingredientDAO = new IngredientDAO();

        String searchTerm = request.getParameter("search");
        Integer categoryId = null;
        try {
            String catParam = request.getParameter("category");
            if (catParam != null && !catParam.trim().isEmpty()) {
                categoryId = Integer.parseInt(catParam);
            }
        } catch (NumberFormatException e) {
            /* Bỏ qua nếu tham số không hợp lệ */ }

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

        List<Ingredient> ingredientList = ingredientDAO.searchAndFilterIngredients(searchTerm, categoryId, currentPage, PAGE_SIZE);
        int totalRecords = ingredientDAO.getIngredientCount(searchTerm, categoryId);
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
        if (totalPages == 0) {
            totalPages = 1;
        }

        List<IngredientCategory> categoryList = ingredientDAO.getAllCategories();

        request.setAttribute("ingredientList", ingredientList);
        request.setAttribute("categoryList", categoryList);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("searchTerm", searchTerm != null ? searchTerm : "");
        request.setAttribute("categoryId", categoryId != null ? categoryId : 0);

        request.getRequestDispatcher("/view/Inventory/ingredient-list.jsp").forward(request, response);
    }

    /**
     * TOÀN BỘ LOGIC TỪ: IngredientAddController.doGet
     */
    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        IngredientDAO categoryDAO = new IngredientDAO();
        SettingDAO settingDAO = new SettingDAO();
        List<IngredientCategory> categoryList = categoryDAO.getAllCategories();
        List<Setting> unitList = settingDAO.getSettingsByType("UNIT");
        request.setAttribute("categoryList", categoryList);
        request.setAttribute("unitList", unitList);
        request.getRequestDispatcher("/view/Inventory/ingredients-add.jsp").forward(request, response);
    }

    /**
     * TOÀN BỘ LOGIC TỪ: IngredientDetailController.doGet
     */
    private void showDetailForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int ingredientId = Integer.parseInt(request.getParameter("id"));
            IngredientDAO ingredientDAO = new IngredientDAO();
            SettingDAO settingDAO = new SettingDAO();
            Ingredient ingredient = ingredientDAO.findIngredientById(ingredientId);

            if (ingredient != null) {
                List<IngredientCategory> categoryList = ingredientDAO.getAllCategories();
                List<Setting> unitList = settingDAO.getSettingsByType("UNIT");
                request.setAttribute("ingredient", ingredient);
                request.setAttribute("categoryList", categoryList);
                request.setAttribute("unitList", unitList);
                request.getRequestDispatcher("/view/Inventory/ingredient-detail.jsp").forward(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Ingredient not found.");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Ingredient ID.");
        }
    }

    /**
     * TOÀN BỘ LOGIC TỪ: IngredientAddController.doPost
     */
    private void saveNewIngredient(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String name = request.getParameter("ingredient_name");
            int categoryId = Integer.parseInt(request.getParameter("category_id"));
            int unitId = Integer.parseInt(request.getParameter("unit_setting_id"));
            BigDecimal minStock = new BigDecimal(request.getParameter("min_stock"));
            String description = request.getParameter("description");

            Ingredient newIngredient = new Ingredient();
            newIngredient.setIngredientName(name);
            newIngredient.setCategoryID(categoryId);
            newIngredient.setUnitSettingID(unitId);
            newIngredient.setMinStock(minStock);
            newIngredient.setDescription(description);
            newIngredient.setCurrentStock(BigDecimal.ZERO);

            IngredientDAO ingredientDAO = new IngredientDAO();
            boolean success = ingredientDAO.addIngredient(newIngredient);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/ingredients/list?add=success");
            } else {
                request.setAttribute("error", "Failed to add new ingredient. Please try again.");
                showAddForm(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred: " + e.getMessage());
            showAddForm(request, response);
        }
    }

    /**
     * TOÀN BỘ LOGIC TỪ: IngredientDetailController.doPost
     */
    private void updateExistingIngredient(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        try {
            // ✅ THÊM: Debug log các parameter nhận được từ form
            System.out.println("=== DEBUG CONTROLLER UPDATE ===");
            System.out.println("ingredientId: " + request.getParameter("ingredientId"));
            System.out.println("ingredientName: " + request.getParameter("ingredientName"));
            System.out.println("categoryId: " + request.getParameter("categoryId"));
            System.out.println("unitSettingId: " + request.getParameter("unitSettingId"));
            System.out.println("minStock: " + request.getParameter("minStock"));
            System.out.println("description: " + request.getParameter("description"));

            int id = Integer.parseInt(request.getParameter("ingredientId"));
            String name = request.getParameter("ingredientName");
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));
            int unitId = Integer.parseInt(request.getParameter("unitSettingId"));
            BigDecimal minStock = new BigDecimal(request.getParameter("minStock"));

            String description = request.getParameter("description");

            Ingredient ingredientToUpdate = new Ingredient();
            ingredientToUpdate.setIngredientID(id);
            ingredientToUpdate.setIngredientName(name);
            ingredientToUpdate.setCategoryID(categoryId);
            ingredientToUpdate.setUnitSettingID(unitId);
            ingredientToUpdate.setMinStock(minStock);
            ingredientToUpdate.setDescription(description);

            IngredientDAO ingredientDAO = new IngredientDAO();
            boolean success = ingredientDAO.updateIngredient(ingredientToUpdate);

            System.out.println("Update result: " + success);
            System.out.println("================================");

            if (success) {
                response.sendRedirect(request.getContextPath() + "/ingredients/list?update=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/ingredients/detail?id=" + id + "&update=failed");
            }
        } catch (Exception e) {
            System.err.println("❌ LỖI CONTROLLER:");
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/ingredients/list?update=error");
        }
    }

}
