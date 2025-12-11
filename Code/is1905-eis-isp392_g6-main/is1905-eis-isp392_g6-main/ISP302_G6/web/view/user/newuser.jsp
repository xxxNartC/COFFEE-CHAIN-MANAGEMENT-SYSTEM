<%-- 
    Document   : newuser
    Created on : Oct 11, 2025, 5:15:25 PM
    Author     : Minh's PC
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <jsp:include page="../common/css.jsp"/>
        <style>
            /* Scoped button radius adjustments for the shop list page */
            #shops-toolbar .btn,
            #shops-toolbar .btn-group .btn,
            #shops-table .btn {
                border-radius: 8px !important;
            }
            /* keep group buttons visually joined */
            #shops-toolbar .btn-group .btn:first-child {
                border-top-right-radius: 0 !important;
                border-bottom-right-radius: 0 !important;
            }
            #shops-toolbar .btn-group .btn:last-child {
                border-top-left-radius: 0 !important;
                border-bottom-left-radius: 0 !important;
            }
        </style>
    </head>
    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">
            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="userlist"/>
            </c:import>
            <div class="page-container">
                <c:import url="../common/header-bar.jsp"/>
                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb"> 
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/hr/users">Danh sách người dùng</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Thêm người dùng mới</li>
                            </ol>
                        </nav>
                    </div>
                    <div class="main-wrapper">
                        <div class="row">
                            <div class="col-lg-8 offset-lg-2">
                                <div class="card">
                                    <div class="card-header">
                                        <h5 class="card-title mb-0">Thêm người dùng mới</h5>
                                    </div>
                                    <div class="card-body">
                                        <form action="${pageContext.request.contextPath}/hr/users/create" method="post">
                                            <div class="mb-3">
                                                <label class="form-label" for="username">Tên đăng nhập:</label>
                                                <input type="text" id="username" name="username" class="form-control" required /><br/>               
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label" for="fullName">Họ tên:</label>
                                                <input type="text" id="fullName" name="fullName" class="form-control" required /><br/>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label" for="email">Email:</label>
                                                <input type="email" id="email" name="email" class="form-control" required /><br/>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label" for="phoneNumber">Số điện thoại:</label>
                                                <input type="text" id="phoneNumber" name="phoneNumber" class="form-control" /><br/>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label" for="password">Mật khẩu:</label>
                                                <input type="password" id="password" name="password" class="form-control" required /><br/>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label" for="status">Trạng thái:</label>
                                                <select id="status" name="status" class="form-select">
                                                    <option value="Active">Hoạt động</option>         
                                                </select><br/>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label" for="roleSettingID">Vai trò:</label>
                                                <select id="roleSettingID" name="roleSettingID" class="form-select" required disabled>
                                                    <c:forEach var="role" items="${roles}">
                                                        <option value="${role.settingID}" ${role.settingID == 13 ? 'selected' : ''}>${role.settingValue}</option>
                                                    </c:forEach>
                                                </select>
                                                <input type="hidden" name="roleSettingID" value="13"/>
                                                <small class="form-text text-muted">Tất cả user mới sẽ có vai trò "User"</small>
                                            </div>
                                            <div class="text-end">
                                                <a href="${pageContext.request.contextPath}/hr/users" class="btn btn-secondary">Quay lại</a>
                                                <button type="submit" class="btn btn-success">Thêm mới</button>
                                            </div>
                                            <c:if test="${not empty error}">
                                                <div class="alert alert-danger mt-3 py-2 mb-0 text-end" style="display:inline-block;">
                                                    ${error}
                                                </div>
                                            </c:if>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="page-footer">
                    <div class="row">
                        <div class="col-md-12 text-center">
                            <span class="footer-text"></span>
                        </div>
                    </div>
                </div>

            </div>
        </div>
        <jsp:include page="../common/message.jsp"/>
        <jsp:include page="../common/js.jsp"/>
    </body>
</html>
