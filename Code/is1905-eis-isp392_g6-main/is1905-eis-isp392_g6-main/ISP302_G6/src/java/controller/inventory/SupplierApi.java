/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller.inventory;

import com.google.gson.Gson;
import dao.SupplierDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Supplier;

/**
 *
 * @author DELL
 */
@WebServlet(name = "SupplierApi", urlPatterns = {"/api/suppliers/create"})
public class SupplierApi extends HttpServlet {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");

            // Validate (Check trùng)
            if (supplierDAO.findSupplierByName(name) != null) {
                response.setStatus(HttpServletResponse.SC_CONFLICT); // Lỗi 409 Conflict
                response.getWriter().write("{\"message\": \"Tên nhà cung cấp đã tồn tại.\"}");
                return;
            }

            // Tạo mới
            Supplier newSupplier = new Supplier();
            newSupplier.setSupplierName(name);
            newSupplier.setContactEmail(email);
            newSupplier.setPhone(phone);
            newSupplier.setAddress(address);

            Supplier savedSupplier = supplierDAO.addSupplier(newSupplier);

            if (savedSupplier != null) {
                response.setStatus(HttpServletResponse.SC_CREATED); // 201 Created
                response.getWriter().write(gson.toJson(savedSupplier)); // Trả về JSON của NCC mới
            } else {
                throw new Exception("Không thể lưu nhà cung cấp.");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\": \"Lỗi server: " + e.getMessage() + "\"}");
        }
    }
}
