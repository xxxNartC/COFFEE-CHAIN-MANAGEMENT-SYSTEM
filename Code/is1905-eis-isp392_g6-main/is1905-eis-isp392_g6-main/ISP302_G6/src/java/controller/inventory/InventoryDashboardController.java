/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller.inventory;

import com.google.gson.Gson;
import dao.InventoryDashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.Ingredient;
import model.InventoryDashboardStats;
import model.InventoryChartData;
import model.RecentActivity;

/**
 *
 * @author DELL
 */
@WebServlet(name = "InventoryDashboardController", urlPatterns = {
    "/dashboard/inventory",
    "/api/inventory/chart-data" // API để lấy JSON cho chart
})
public class InventoryDashboardController extends HttpServlet {

    private InventoryDashboardDAO dashboardDAO = new InventoryDashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/api/inventory/chart-data".equals(path)) {
            getChartDataAPI(request, response);
        } else {
            showDashboard(request, response);
        }
    }

    /**
     * Hiển thị trang Dashboard
     */
    private void showDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Lấy thống kê
        InventoryDashboardStats stats = dashboardDAO.getDashboardStats();

        // 2. Lấy recent activities
        List<RecentActivity> activities = dashboardDAO.getRecentActivities(10);

        // 3. Lấy dữ liệu chart
        List<InventoryChartData> chartData = dashboardDAO.getInventoryChartData();

        // ✅ 4. BỔ SUNG: Lấy 5 mặt hàng sắp hết hàng
        List<Ingredient> lowStockItems = dashboardDAO.getLowStockItems(5);

        // 4. Set attributes
        request.setAttribute("stats", stats);
        request.setAttribute("activities", activities);
        request.setAttribute("chartData", chartData);
        request.setAttribute("lowStockItems", lowStockItems);

        // 5. Forward tới JSP
        request.getRequestDispatcher("/view/dashboard/Inventory.jsp")
                .forward(request, response);
    }

    /**
     * API trả JSON cho biểu đồ (nếu cần load động)
     */
    private void getChartDataAPI(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<InventoryChartData> chartData = dashboardDAO.getInventoryChartData();

        Gson gson = new Gson();
        response.getWriter().print(gson.toJson(chartData));
        response.getWriter().flush();
    }
}
