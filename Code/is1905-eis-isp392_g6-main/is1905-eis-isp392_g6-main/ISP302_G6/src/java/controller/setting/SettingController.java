/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller.setting;

import dao.SettingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import model.Setting;
import model.User;
import service.SettingService;
import service.SettingService.ServiceResult;

@WebServlet(urlPatterns = {
    "/admin/settings",
    "/admin/settings/create",
    "/admin/settings/edit",
    "/admin/settings/toggle"
})
public class SettingController extends HttpServlet {

    private final SettingService settingService = new SettingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        switch (path) {
            case "/admin/settings":
                handleList(request, response);
                break;
            case "/admin/settings/create":
                showCreateForm(request, response);
                break;
            case "/admin/settings/edit":
                showEditForm(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        switch (path) {
            case "/admin/settings/create":
                handleCreate(request, response);
                break;
            case "/admin/settings/edit":
                handleEdit(request, response);
                break;
            case "/admin/settings/toggle":
                handleToggle(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String type = request.getParameter("type");
        String value = request.getParameter("value");

        // pagination params
        int currentPage = 1;
        final int PAGE_SIZE = 5;
        String pageParam = request.getParameter("page");
        try {
            if (pageParam != null) {
                currentPage = Integer.parseInt(pageParam);
                if (currentPage < 1) {
                    currentPage = 1;
                }
            }
        } catch (NumberFormatException ex) {
            currentPage = 1;
        }

        ServiceResult<List<Setting>> result;

        if (value != null && !value.trim().isEmpty()) {
            result = settingService.searchSettingByValue(value);
            request.setAttribute("value", value);
        } else if (type != null && !type.trim().isEmpty()) {
            result = settingService.getSettingsByType(type);
            request.setAttribute("selectedType", type);
        } else {
            result = settingService.getAllSettings();
        }

        List<Setting> all = result.getData() == null ? new java.util.ArrayList<>() : result.getData();
        int totalItems = all.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);
        java.util.List<Setting> pageList = (totalItems == 0) ? java.util.Collections.emptyList() : all.subList(fromIndex, toIndex);

        request.setAttribute("settings", pageList);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.setAttribute("hasPrevious", currentPage > 1);
        request.setAttribute("hasNext", currentPage < totalPages);

        request.setAttribute("settingTypes", settingService.getDistinctTypes().getData());
        request.getRequestDispatcher("/view/setting/settinglist.jsp").forward(request, response);
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> settingTypes = settingService.getDistinctTypes().getData();
        request.setAttribute("settingTypes", settingTypes);
        request.getRequestDispatcher("/view/setting/newsetting.jsp").forward(request, response);
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Setting setting = new Setting();
        setting.setSettingType(request.getParameter("settingType"));
        setting.setSettingValue(request.getParameter("settingValue"));
        setting.setDescription(request.getParameter("description"));
        setting.setStatus("Active");

        ServiceResult<Setting> result = settingService.createSetting(setting);
        if (result.isSuccess()) {
            response.sendRedirect(request.getContextPath() + "/admin/settings?msg=created");
        } else {
            request.setAttribute("error", result.getMessage());
            request.setAttribute("setting", setting);
            request.getRequestDispatcher("/view/setting/newsetting.jsp").forward(request, response);
        }
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        SettingService.ServiceResult<Setting> result = settingService.getSettingById(id);

        if (result.isSuccess()) {
            request.setAttribute("setting", result.getData());
            request.getRequestDispatcher("/view/setting/settingdetail.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/settings?msg=notfound");
        }
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Setting setting = new Setting();
        setting.setSettingID(Integer.parseInt(request.getParameter("settingId")));
        setting.setSettingType(request.getParameter("settingType"));
        setting.setSettingValue(request.getParameter("settingValue"));
        setting.setDescription(request.getParameter("description"));
        setting.setStatus(request.getParameter("status"));

        ServiceResult<Setting> result = settingService.updateSetting(setting);
        if (result.isSuccess()) {
            response.sendRedirect(request.getContextPath() + "/admin/settings?msg=updated");
        } else {
            request.setAttribute("error", result.getMessage());
            request.setAttribute("setting", setting);
            request.getRequestDispatcher("/view/setting/settingdetail.jsp").forward(request, response);
        }
    }

    private void handleToggle(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy các tham số (page, type, value) để giữ state khi redirect
        String idParam = request.getParameter("id");
        String page = request.getParameter("page");
        String type = request.getParameter("type");
        String value = request.getParameter("value");

        HttpSession session = request.getSession(); // Lấy session

        try {
            // --- ✅ BẮT ĐẦU LOGIC KIỂM TRA MỚI ---

            // 1. Lấy User đang đăng nhập từ Session
            User currentUser = (User) session.getAttribute("user");

            // 2. Kiểm tra an toàn (dù đã có Filter nhưng vẫn nên check)
            if (currentUser == null) {
                session.setAttribute("errorMessage", "Bạn không có quyền thực hiện hành động này.");
                response.sendRedirect(request.getContextPath() + "/admin/settings");
                return;
            }

            // 3. Lấy ID của setting sắp bị toggle
            int idToToggle = Integer.parseInt(idParam);

            // 4. Lấy ID vai trò (rolesettingid) của CHÍNH NGƯỜI DÙNG hiện tại
            int currentUserRoleId = currentUser.getRoleSettingID(); // Giả sử hàm là getRolesettingid()

            // 5. KIỂM TRA TỰ HỦY (Self-Deactivation Check)
            // Nếu ID của setting sắp tắt == ID vai trò của người đang bấm
            if (idToToggle == currentUserRoleId) {
                // Đặt thông báo lỗi
                session.setAttribute("errorMessage", "Lỗi: Bạn không thể tự vô hiệu hóa vai trò của chính mình.");
            } else {
                // --- KẾT THÚC LOGIC KIỂM TRA MỚI ---

                // 6. Nếu không phải tự hủy, tiến hành toggle như bình thường
                ServiceResult<Setting> res = settingService.toggleStatus(idToToggle);
                if (res.isSuccess()) {
                    session.setAttribute("successMessage", res.getMessage() == null ? "Thay đổi trạng thái thành công." : res.getMessage());
                } else {
                    session.setAttribute("errorMessage", res.getMessage() == null ? "Không thể thay đổi trạng thái." : res.getMessage());
                }
            }
        } catch (NumberFormatException ex) {
            session.setAttribute("errorMessage", "ID không hợp lệ.");
        } catch (Exception ex) {
            session.setAttribute("errorMessage", "Lỗi khi thay đổi trạng thái.");
        }

        // Code redirect giữ nguyên, nó sẽ tự động lấy lỗi hoặc thành công từ session
        StringBuilder redirect = new StringBuilder(request.getContextPath()).append("/admin/settings");
        boolean first = true;
        try {
            if (page != null && !page.isEmpty()) {
                redirect.append("?page=").append(java.net.URLEncoder.encode(page, "UTF-8"));
                first = false;
            }
            if (type != null && !type.isEmpty()) {
                redirect.append(first ? "?" : "&").append("type=").append(java.net.URLEncoder.encode(type, "UTF-8"));
                first = false;
            }
            if (value != null && !value.isEmpty()) {
                redirect.append(first ? "?" : "&").append("value=").append(java.net.URLEncoder.encode(value, "UTF-8"));
            }
        } catch (Exception e) {
            // ignore encoding issue
        }

        response.sendRedirect(redirect.toString());
    }
}
