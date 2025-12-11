/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller.inventory;

import com.google.gson.Gson;
import dao.PoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.ReceiptDetailHistory;

@WebServlet("/api/stock-detail")
public class StockDetail extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json"); //dữ liệu trả về là dạng json.
        response.setCharacterEncoding("UTF-8");

        try {
            int poId = Integer.parseInt(request.getParameter("poId"));
            int ingredientId = Integer.parseInt(request.getParameter("ingredientId"));

            PoDAO dao = new PoDAO();
            List<ReceiptDetailHistory> historyList = dao.getReceiptDetailHistory(poId, ingredientId);

            String json = new Gson().toJson(historyList); //chuyển đổi List Java thành chuỗi JSON
            response.getWriter().write(json); //Gửi chuỗi JSON này về cho client

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"Invalid parameters\"}");
        }
    }
}
