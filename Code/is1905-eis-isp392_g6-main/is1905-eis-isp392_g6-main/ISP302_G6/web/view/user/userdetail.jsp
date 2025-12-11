<%-- 
    Document   : userdetail
    Created on : Oct 8, 2025, 1:14:06 AM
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
                                <li class="breadcrumb-item active" aria-current="page">Chi tiết</li>
                            </ol>
                        </nav>
                    </div>
                    <div class="main-wrapper">
                        <div class="row">
                            <div class="col-lg-8 offset-lg-2">
                                <div class="card">
                                    <div class="card-header">
                                        <h5 class="card-title mb-0">Chi tiết</h5>
                                    </div>
                                    <div class="card-body">
                                        <form action="${pageContext.request.contextPath}/hr/users/edit" method="post">
                                            <input type="hidden" name="userId" value="${user.userId}"/>

                                            <div class="mb-3">
                                                <label class="form-label">Họ và tên</label>
                                                <input type="text" name="fullName" class="form-control" value="${user.fullName}" required/>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Email</label>
                                                <input type="email" name="email" class="form-control" value="${user.email}" readonly/>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Số điện thoại</label>
                                                <input type="text" name="phoneNumber" class="form-control" value="${user.phoneNumber}"/>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Trạng thái</label>
                                                <select name="status" class="form-select">
                                                    <option value="Active" ${user.status == 'Active' ? 'selected' : ''}>Active</option>
                                                    <option value="Inactive" ${user.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                                </select>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Vai trò</label>
                                                <select name="roleSettingID" class="form-select">
                                                    <c:forEach var="r" items="${roles}">
                                                        <option value="${r.settingID}" ${r.settingID == user.roleSettingID ? 'selected' : ''}>
                                                            ${r.settingValue}
                                                        </option>
                                                    </c:forEach>
                                                </select>
                                            </div>

                                            <div class="text-end">
                                                <a href="${pageContext.request.contextPath}/hr/users" class="btn btn-secondary">Quay lại</a>
                                                <button type="submit" class="btn btn-primary">Cập nhật</button>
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
        <jsp:include page="../common/js.jsp"/>
    </body>
</html>

