<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <jsp:include page="../common/css.jsp"/>
        <style>
            /* Các style cũ của bạn */
            #shops-toolbar .btn,
            #shops-toolbar .btn-group .btn,
            #shops-table .btn {
                border-radius: 8px !important;
            }
            #shops-toolbar .btn-group .btn:first-child {
                border-top-right-radius: 0 !important;
                border-bottom-right-radius: 0 !important;
            }
            #shops-toolbar .btn-group .btn:last-child {
                border-top-left-radius: 0 !important;
                border-bottom-left-radius: 0 !important;
            }

            /* ✅ CSS MỚI: Điều chỉnh badge chỉ chứa icon */
            .table td .status-badge { /* Đổi tên class để tránh xung đột */
                display: inline-flex; /* Giúp căn icon dễ hơn */
                align-items: center; /* Căn icon theo chiều dọc */
                justify-content: center; /* Căn icon theo chiều ngang */
                padding: 4px 6px; /* Giảm padding cho gọn */
                line-height: 1; /* Đảm bảo chiều cao vừa đủ */
                border-radius: 0.25rem; /* Giữ bo góc của badge */
                cursor: help; /* Đổi con trỏ chuột thành dấu hỏi (?) */
            }
            .table td .status-badge i {
                font-size: 18px; /* Kích thước icon */
                vertical-align: middle; /* Căn icon */
            }
        </style>
    </head>
    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">

            <%-- Sidebar --%>
            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="ingredient-list"/>
            </c:import>

            <div class="page-container">
                <%-- Header --%>
                <c:import url="../common/header-bar.jsp"/>

                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Danh sách Nguyên vật liệu</li>
                            </ol>
                        </nav>
                    </div>
                    <div class="main-wrapper">

                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h3">Nguyên vật liệu</h2>
                            <a href="<c:url value='/ingredients/add'/>" class="btn btn-primary">
                                Thêm Nguyên vật liệu
                            </a>
                        </div>

                        <div class="card">
                            <div class="card-body">
                                <form action="<c:url value='/ingredients/list'/>" method="GET">
                                    <div class="row mb-4">
                                        <div class="col-md-8">
                                            <div class="input-group">
                                                <input type="text" class="form-control" name="search" placeholder="Tìm kiếm theo tên..." value="${searchTerm}">
                                                <div class="input-group-append">
                                                    <button class="btn btn-outline-secondary" type="submit">Tìm kiếm</button>   
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-md-4">
                                            <div class="input-group">
                                                <select class="custom-select" name="category" onchange="this.form.submit()">
                                                    <option value="">Tất cả Danh mục</option>
                                                    <c:forEach var="cat" items="${categoryList}">
                                                        <option value="${cat.categoryID}" ${cat.categoryID == categoryId ? 'selected' : ''}>${cat.categoryName}</option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                        </div>
                                    </div>
                                </form>

                                <div class="table-responsive">
                                    <table class="table table-hover">
                                        <thead>
                                            <tr>
                                                <th scope="col">Tên</th>
                                                <th scope="col">Danh mục</th>
                                                <th scope="col">Đơn vị</th>
                                                <th scope="col" class="text-right">Tồn kho</th>
                                                <th scope="col" class="text-right">Tồn kho tối thiểu</th>
                                                <th scope="col">Trạng thái</th>
                                                <th scope="col" class="text-center">Hành động</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="ing" items="${ingredientList}">
                                                <tr>
                                                    <td><strong>${ing.ingredientName}</strong></td>
                                                    <td>${ing.categoryName}</td>
                                                    <td>${ing.unitName}</td>
                                                    <td class="text-right">
                                                        <%-- Logic màu cho số tồn kho --%>
                                                        <c:choose>
                                                            <c:when test="${ing.currentStock == 0}">
                                                                <span class="text-danger font-weight-bold">${ing.currentStock}</span>
                                                            </c:when>
                                                            <c:when test="${ing.currentStock < ing.minStock}">
                                                                <span class="text-warning font-weight-bold">${ing.currentStock}</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="text-success">${ing.currentStock}</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="text-right">${ing.minStock}</td>

                                                    <td>
                                                        <%-- ✅ PHẦN SỬA ĐỔI: TRẠNG THÁI --%>
                                                        <%-- Bước 1: Xác định text, class và icon dựa trên điều kiện --%>
                                                        <c:set var="statusText" value=""/>
                                                        <c:set var="badgeClass" value="badge-secondary"/>
                                                        <c:set var="iconName" value="help_outline"/>

                                                        <c:choose>
                                                            <c:when test="${ing.status != 'Active'}">
                                                                <c:set var="statusText" value="Ngưng hoạt động"/>
                                                                <c:set var="badgeClass" value="badge-secondary"/>
                                                                <c:set var="iconName" value="pause_circle_outline"/>
                                                            </c:when>
                                                            <c:when test="${ing.currentStock == 0}">
                                                                <c:set var="statusText" value="Hết hàng"/>
                                                                <c:set var="badgeClass" value="badge-danger"/>
                                                                <c:set var="iconName" value="error_outline"/>
                                                            </c:when>
                                                            <c:when test="${ing.currentStock < (ing.minStock * 0.5)}">
                                                                <c:set var="statusText" value="Rất thiếu hàng (dưới 50% mức tối thiểu)"/>
                                                                <c:set var="badgeClass" value="badge-danger"/>
                                                                <c:set var="iconName" value="warning_amber"/> <%-- Icon cảnh báo mạnh hơn --%>
                                                            </c:when>
                                                            <c:when test="${ing.currentStock < ing.minStock}">
                                                                <c:set var="statusText" value="Dưới mức tối thiểu"/>
                                                                <c:set var="badgeClass" value="badge-warning"/>
                                                                <c:set var="iconName" value="warning_amber"/>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <c:set var="statusText" value="Đủ hàng"/>
                                                                <c:set var="badgeClass" value="badge-success"/>
                                                                <c:set var="iconName" value="check_circle_outline"/>
                                                            </c:otherwise>
                                                        </c:choose>

                                                        <%-- Bước 2: Hiển thị badge chỉ chứa icon và tooltip (title) --%>
                                                        <span class="badge ${badgeClass} status-badge" title="${statusText}">
                                                            <i class="material-icons-outlined">${iconName}</i>
                                                            <%-- Không còn chữ ở đây --%>
                                                        </span>
                                                    </td>

                                                    <td class="text-center">
                                                        <a href="<c:url value='/ingredients/detail?id=${ing.ingredientID}'/>" class="btn btn-sm btn-light">
                                                            <i class="material-icons-outlined">edit</i>
                                                        </a>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                            <c:if test="${empty ingredientList}">
                                                <tr>
                                                    <td colspan="7" class="text-center">Không tìm thấy nguyên vật liệu nào.</td>
                                                </tr>
                                            </c:if>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                            <%-- Pagination giữ nguyên --%>
                            <div class="card-footer d-flex justify-content-between align-items-center">
                                <span>Hiển thị ${ingredientList.size()} trên ${totalRecords} kết quả</span>
                                <nav>
                                    <ul class="pagination mb-0">
                                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                            <a class="page-link" href="<c:url value='/ingredients/list?page=${currentPage - 1}&search=${searchTerm}&category=${categoryId}'/>">Trang trước</a>
                                        </li>
                                        <c:forEach var="i" begin="1" end="${totalPages}">
                                            <li class="page-item ${currentPage == i ? 'active' : ''}">
                                                <a class="page-link" href="<c:url value='/ingredients/list?page=${i}&search=${searchTerm}&category=${categoryId}'/>">${i}</a>
                                            </li>
                                        </c:forEach>
                                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                            <a class="page-link" href="<c:url value='/ingredients/list?page=${currentPage + 1}&search=${searchTerm}&category=${categoryId}'/>">Trang sau</a>
                                        </li>
                                    </ul>
                                </nav>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="../common/js.jsp"/>
    </body>
</html>