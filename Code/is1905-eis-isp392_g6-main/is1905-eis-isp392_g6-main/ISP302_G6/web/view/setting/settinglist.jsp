<%--
    Document   : settinglist
    Created on : Oct 18, 2025, 5:50:58 PM
    Author     : Minh's PC
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
    <head>
        <jsp:include page="../common/css.jsp"/>
        <title>Quản lý cài đặt hệ thống</title>
    </head>

    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">
            <jsp:include page="../common/left-sidebar.jsp"/>
            <div class="page-container">
                <jsp:include page="../common/header-bar.jsp"/>

                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Cài đặt hệ thống</li>
                            </ol>
                        </nav>
                    </div>
                    <c:if test="${not empty sessionScope.errorMessage}">

                        <%-- Hiển thị Alert Box màu đỏ của Bootstrap --%>
                        <div class="alert alert-danger alert-dismissible fade show" role="alert">
                            <strong>Lỗi!</strong> ${sessionScope.errorMessage}

                            <%-- Nút (x) để tắt thông báo --%>
                            <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                                <span aria-hidden="true">&times;</span>
                            </button>
                        </div>

                        <%-- ✅ QUAN TRỌNG: Xóa thông báo khỏi Session sau khi đã hiển thị --%>
                        <c:remove var="errorMessage" scope="session" />
                    </c:if>


                    <c:if test="${not empty sessionScope.successMessage}">

                        <%-- Hiển thị Alert Box màu xanh của Bootstrap --%>
                        <div class="alert alert-success alert-dismissible fade show" role="alert">
                            <strong>Thành công!</strong> ${sessionScope.successMessage}

                            <%-- Nút (x) để tắt thông báo --%>
                            <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                                <span aria-hidden="true">&times;</span>
                            </button>
                        </div>

                        <%-- ✅ QUAN TRỌNG: Xóa thông báo khỏi Session sau khi đã hiển thị --%>
                        <c:remove var="successMessage" scope="session" />
                    </c:if>

                    <div class="main-wrapper">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h3">Cài đặt hệ thống</h2>
                            <a href="${pageContext.request.contextPath}/admin/settings/create" 
                               class="btn btn-success">
                                <i class="material-icons-outlined">add</i> Thêm cài đặt mới
                            </a>
                        </div>
                        <div class="card">
                            <div class="card-body">

                                <form class="mb-4" method="get" action="${pageContext.request.contextPath}/admin/settings">
                                    <div class="form-row align-items-center">

                                        <div class="col-auto my-1">
                                            <label class="sr-only" for="typeFilter">Loại</label>
                                            <%-- Giả định Controller gửi 1 List<String> tên là "settingTypes" --%>
                                            <select class="custom-select" id="typeFilter" name="type" onchange="this.form.submit()">
                                                <option value="">Tất cả Loại</option>
                                                <c:forEach var="type" items="${settingTypes}">
                                                    <option value="${type}" ${param.type == type ? 'selected' : ''}>${type}</option>
                                                </c:forEach>
                                            </select>
                                        </div>

                                        <div class="col-auto my-1">
                                            <label class="sr-only" for="statusFilter">Trạng thái</label>
                                            <select class="custom-select" id="statusFilter" name="status" onchange="this.form.submit()">
                                                <option value="">Tất cả Trạng thái</option>
                                                <option value="Active" ${param.status == 'Active' ? 'selected' : ''}>Active</option>
                                                <option value="Inactive" ${param.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                            </select>
                                        </div>

                                        <div class="col-md-4 col-sm-12 my-1">
                                            <label class="sr-only" for="searchKeyword">Tìm kiếm</label>
                                            <input type="text" name="value" value="${param.value}" class="form-control" 
                                                   id="searchKeyword" placeholder="Enter keyword to search">
                                        </div>

                                        <div class="col-auto my-1">
                                            <button type="submit" class="btn btn-primary">Search</button>
                                        </div>
                                    </div>
                                </form>
                                <div class="table-responsive">
                                    <table class="table table-bordered table-hover">
                                        <thead class="table-light">
                                            <tr>
                                                <%-- Giữ nguyên các cột của bạn --%>
                                                <th>Loại</th>
                                                <th>Giá trị</th>
                                                <th>Mô tả</th>
                                                <th>Trạng thái</th>
                                                <th>Hành động</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach items="${settings}" var="setting">
                                                <tr>
                                                    <td>${setting.settingType}</td>
                                                    <td>${setting.settingValue}</td>
                                                    <td>${setting.description}</td>
                                                    <td>
                                                        <%-- Logic hiển thị badge trạng thái đẹp hơn --%>
                                                        <c:choose>
                                                            <c:when test="${setting.status == 'Active'}">
                                                                <span class="badge badge-success">Active</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="badge badge-secondary">Inactive</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td>
                                                        <%-- Giữ nguyên các nút hành động của bạn --%>
                                                        <div class="btn-group btn-group-sm" role="group">
                                                            <a href="${pageContext.request.contextPath}/admin/settings/edit?id=${setting.settingID}" class="btn btn-outline-primary" title="Sửa">
                                                                <i class="material-icons-outlined">edit</i>
                                                            </a>
                                                            <form method="post" action="${pageContext.request.contextPath}/admin/settings/toggle" style="display:inline;">
                                                                <input type="hidden" name="id" value="${setting.settingID}" />
                                                                <input type="hidden" name="page" value="${currentPage}" />
                                                                <c:if test="${not empty param.type}"><input type="hidden" name="type" value="${param.type}" /></c:if>
                                                                <c:if test="${not empty param.value}"><input type="hidden" name="value" value="${param.value}" /></c:if>
                                                                    <button type="submit"
                                                                            class="btn ${setting.status == 'Active' ? 'btn-outline-warning' : 'btn-outline-success'}"
                                                                    title="${setting.status == 'Active' ? 'Vô hiệu hóa' : 'Kích hoạt'}">
                                                                    <i class="material-icons-outlined">${setting.status == 'Active' ? 'lock' : 'lock_open'}</i>
                                                                </button>
                                                            </form>
                                                        </div>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>

                                <%-- Giữ nguyên logic phân trang của bạn --%>
                                <c:if test="${totalItems > 0}">
                                    <div class="d-flex justify-content-between align-items-center mt-3">
                                        <div>Hiển thị trang ${currentPage} / ${totalPages} - Tổng ${totalItems} mục</div>
                                        <nav aria-label="Page navigation">
                                            <ul class="pagination mb-0">
                                                <c:if test="${hasPrevious}">
                                                    <li class="page-item">
                                                        <c:url var="prevUrl" value="/admin/settings">
                                                            <c:param name="page" value="${currentPage - 1}" />
                                                            <c:if test="${not empty param.type}"><c:param name="type" value="${param.type}" /></c:if>
                                                            <c:if test="${not empty param.status}"><c:param name="status" value="${param.status}" /></c:if>
                                                            <c:if test="${not empty param.value}"><c:param name="value" value="${param.value}" /></c:if>
                                                        </c:url>
                                                        <a class="page-link" href="${prevUrl}" aria-label="Previous">
                                                            <span aria-hidden="true">&laquo;</span>
                                                        </a>
                                                    </li>
                                                </c:if>

                                                <c:forEach begin="1" end="${totalPages}" var="i">
                                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                                        <c:url var="pageUrl" value="/admin/settings">
                                                            <c:param name="page" value="${i}" />
                                                            <c:if test="${not empty param.type}"><c:param name="type" value="${param.type}" /></c:if>
                                                            <c:if test="${not empty param.status}"><c:param name="status" value="${param.status}" /></c:if>
                                                            <c:if test="${not empty param.value}"><c:param name="value" value="${param.value}" /></c:if>
                                                        </c:url>
                                                        <a class="page-link" href="${pageUrl}">${i}</a>
                                                    </li>
                                                </c:forEach>

                                                <c:if test="${hasNext}">
                                                    <li class="page-item">
                                                        <c:url var="nextUrl" value="/admin/settings">
                                                            <c:param name="page" value="${currentPage + 1}" />
                                                            <c:if test="${not empty param.type}"><c:param name="type" value="${param.type}" /></c:if>
                                                            <c:if test="${not empty param.status}"><c:param name="status" value="${param.status}" /></c:if>
                                                            <c:if test="${not empty param.value}"><c:param name="value" value="${param.value}" /></c:if>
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
        </div>
        <jsp:include page="../common/js.jsp"/>
        <jsp:include page="../common/message.jsp"/>
    </body>
</html>