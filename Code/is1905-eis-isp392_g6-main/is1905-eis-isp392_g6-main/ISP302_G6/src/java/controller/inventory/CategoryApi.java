/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller.inventory;

import com.google.gson.Gson;
import dao.IngredientDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.IngredientCategory;

/**
 *
 * @author DELL
 */
@WebServlet(name = "CategoryApi", urlPatterns = {"/api/categories/create"})
public class CategoryApi extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet CategoryApi</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet CategoryApi at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String desc = request.getParameter("desc");
        boolean hasExpiry = Boolean.parseBoolean(request.getParameter("hasExpiry"));

        IngredientDAO categoryDAO = new IngredientDAO();
        Gson gson = new Gson();

        // ✅ VALIDATE (Check trùng tên - Yêu cầu của thầy bạn)
        IngredientCategory existing = categoryDAO.findCategoryByName(name);
        if (existing != null) {
            response.setStatus(HttpServletResponse.SC_CONFLICT); // Lỗi 409 Conflict
            response.getWriter().write("{\"success\": false, \"message\": \"Tên danh mục đã tồn tại.\"}");
            return;
        }

        // Tạo mới
        IngredientCategory newCategory = new IngredientCategory();
        newCategory.setCategoryName(name);
        newCategory.setDescription(desc);
        newCategory.setHasExpiry(hasExpiry);
        newCategory.setStatus("Active");

        IngredientCategory savedCategory = categoryDAO.addCategory(newCategory); // Giả sử hàm này trả về category đã lưu (có ID)

        if (savedCategory != null) {
            response.setStatus(HttpServletResponse.SC_CREATED); // 201 Created
            response.getWriter().write(gson.toJson(savedCategory)); // Trả về đối tượng JSON
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"message\": \"Lỗi máy chủ khi lưu.\"}");
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
