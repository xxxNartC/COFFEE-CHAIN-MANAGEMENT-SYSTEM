<%-- 
    Document   : userlist
    Created on : Oct 8, 2025, 1:11:11 AM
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
                <!-- Header -->
                <c:import url="../common/header-bar.jsp"/>

                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">  
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Danh sách người dùng</li>
                            </ol>
                        </nav>
                    </div>
                    <div class="main-wrapper">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h3">Danh sách người dùng</h2>
                            <a href="<c:url value='/hr/users/create'/>" class="btn btn-success ms-2 d-flex align-items-center">
                                <i class="material-icons-outlined me-1">add</i> Thêm người dùng mới
                            </a>
                        </div>
                        
                        <!-- Success Message -->
                        <c:if test="${not empty sessionScope.successMessage}">
                            <div class="alert alert-success alert-dismissible fade show" role="alert">
                                ${sessionScope.successMessage}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                            <c:remove var="successMessage" scope="session"/>
                        </c:if>
                        
                        <!-- Error Message -->
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                ${error}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>
                        <div class="row">
                            <div class="col-lg-12">
                                <div class="card">
                                    <div class="card-body">

                                        <!-- Search -->
                                        <form class="mb-3" method="get" action="${pageContext.request.contextPath}/hr/users">
                                            <div class="input-group">
                                                <input type="text" name="searchName" value="${param.searchName}" class="form-control" placeholder="Tìm kiếm theo tên"onchange="this.form.submit()">
                                                <button type="submit" class="btn btn-outline-primary">Tìm kiếm</button>
                                            </div>
                                            <div class="row g-2 align-items-center">
                                                <div class="col-auto">
                                                    <label class="col-form-label">Loại cài đặt:</label>
                                                </div>
                                                <div class="col-auto">
                                                    <select name="roleId" class="form-select" onchange="this.form.submit()">
                                                        <option value="">Tất cả</option>
                                                        <c:forEach var="role" items="${roles}">
                                                            <option value="${role.settingID}" ${param.roleId == role.settingID ? 'selected' : ''}>
                                                                ${role.settingValue}
                                                            </option>
                                                        </c:forEach>
                                                    </select>
                                                </div>
                                            </div>
                                        </form>

                                        <!-- Table -->
                                        <div class="table-responsive">
                                            <table class="table table-bordered table-hover">
                                                <thead class="table-light">
                                                    <tr>
                                                        <th>Tên</th>
                                                        <th>Email</th>
                                                        <th>Vai trò</th>
                                                        <th>Trạng thái</th>
                                                        <th></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="user" items="${users}">
                                                        <tr>
                                                            <td>${user.fullName}</td>
                                                            <td>${user.email}</td>
                                                            <td>${user.roleSettingName}</td>
                                                            <td>${user.status}</td>
                                                            <td>
                                                                <div class="btn-group btn-group-sm" role="group">
                                                                    <c:if test="${user.roleSettingID == 13}">
                                                                        <a href="${pageContext.request.contextPath}/hr/users/edit?id=${user.userID}" class="btn btn-outline-primary" title="Xem chi tiết">
                                                                            <i class="material-icons-outlined">edit</i>
                                                                        </a>

                                                                        <!--toggle-->
                                                                        <button type="button" class="btn ${user.status == 'Active' ? 'btn-outline-warning' : 'btn-outline-success'}" title="${user.status == 'Active' ? 'Vô hiệu hóa' : 'Kích hoạt'}" onclick="confirmToggle(${user.userID}, '${user.status}', '${param.page}', '${param.searchName}', '${param.roleId}')">
                                                                            <i class="material-icons-outlined">${user.status == 'Active' ? 'lock' : 'lock_open'}</i>
                                                                        </button>
                                                                    </c:if>
                                                                    <form id="toggleForm${user.userID}" method="post" action="${pageContext.request.contextPath}/hr/users/toggle" style="display:none;">
                                                                        <input type="hidden" name="id" value="${user.userID}" />
                                                                        <input type="hidden" name="page" value="${param.page}" />
                                                                        <input type="hidden" name="searchName" value="${param.searchName}" />
                                                                        <input type="hidden" name="roleId" value="${param.roleId}" />
                                                                    </form>
                                                                </div>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>
                                </div> 
                                <c:if test="${totalItems > 0}">
                                    <div class="d-flex justify-content-between align-items-center mt-3">
                                        <div>Hiển thị trang ${currentPage} / ${totalPages} - Tổng ${totalItems} mục</div>
                                        <nav aria-label="Page navigation">
                                            <ul class="pagination mb-0">
                                                <c:if test="${hasPrevious}">
                                                    <li class="page-item">
                                                        <c:url var="prevUrl" value="/hr/users">
                                                            <c:param name="page" value="${currentPage - 1}" />
                                                            <c:if test="${not empty param.searchName}"><c:param name="searchName" value="${param.searchName}" /></c:if>
                                                            <c:if test="${not empty param.roleId}"><c:param name="roleId" value="${param.roleId}" /></c:if>
                                                        </c:url>
                                                        <a class="page-link" href="${prevUrl}" aria-label="Previous">
                                                            <span aria-hidden="true">&laquo;</span>
                                                        </a>
                                                    </li>
                                                </c:if>

                                                <c:forEach begin="1" end="${totalPages}" var="i">
                                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                                        <c:url var="pageUrl" value="/hr/users">
                                                            <c:param name="page" value="${i}" />
                                                            <c:if test="${not empty param.searchName}"><c:param name="searchName" value="${param.searchName}" /></c:if>
                                                            <c:if test="${not empty param.roleId}"><c:param name="roleId" value="${param.roleId}" /></c:if>
                                                        </c:url>
                                                        <a class="page-link" href="${pageUrl}">${i}</a>
                                                    </li>
                                                </c:forEach>

                                                <c:if test="${hasNext}">
                                                    <li class="page-item">
                                                        <c:url var="nextUrl" value="/hr/users">
                                                            <c:param name="page" value="${currentPage + 1}" />
                                                            <c:if test="${not empty param.searchName}"><c:param name="searchName" value="${param.searchName}" /></c:if>
                                                            <c:if test="${not empty param.roleId}"><c:param name="roleId" value="${param.roleId}" /></c:if>
                                                        </c:url>
                                                        <a class="page-link" href="${nextUrl}" aria-label="Next">
                                                            <span aria-hidden="true">&raquo;</span>
                                                        </a>
                                                    </li>
                                                </c:if>
                                            </ul>
                                        </nav>
                                    </div>
                                </c:if>       
                            </div>
                        </div>            
                    </div>
                </div>                                               
            </div>

            <!-- Footer -->
            <div class="page-footer">
                <div class="row">
                    <div class="col-md-12 text-center">
                        <span class="footer-text"></span>
                    </div>
                </div>
            </div>

        </div>
    </div>
</div>

<jsp:include page="../common/js.jsp"/>
<script>
function confirmToggle(userId, currentStatus, page, searchName, roleId) {
    var action = currentStatus === 'Active' ? 'vô hiệu hóa' : 'kích hoạt';
    var confirmMessage = 'Bạn có chắc chắn muốn ' + action + ' người dùng này?';

    if (confirm(confirmMessage)) {
        document.getElementById('toggleForm' + userId).submit();
    }
}
</script>
</body>
</html>
