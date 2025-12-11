<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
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
        <!--        
                 <div class='loader'>
                     <div class='spinner-grow text-primary' role='status'>
                         <span class='sr-only'>Loading...</span>
                     </div>
                 </div>-->
        <div class="connect-container align-content-stretch d-flex flex-wrap">
            <jsp:include page="../common/left-sidebar.jsp"/>
            <div class="page-container">
                <jsp:include page="../common/header-bar.jsp"/>
                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Danh sách cửa hàng</li>
                            </ol>
                        </nav>
                    </div>
                    <div class="main-wrapper">
                        <div class="row">
                            <div class="col-md-12">
                                <div class="page-title">
                                    <h4>${pageTitle != null ? pageTitle : 'Danh sách cửa hàng'}</h4>
                                    <p class="page-desc">Quản lý thông tin các cửa hàng trong hệ thống.</p>
                                </div>
                            </div>
                        </div>

                        <!-- Shop Statistics -->
                        <c:if test="${stats != null}">
                            <div class="row mb-4">
                                <div class="col-md-4">
                                    <div class="card">
                                        <div class="card-body text-center">
                                            <h5 style="font-size: 30px;" class="card-title text-primary">${stats.totalShops}</h5>
                                            <p class="card-text">Tổng số cửa hàng</p>
                                        </div>
                                    </div>
                                </div>
                                <div class="col-md-4">
                                    <div class="card">
                                        <div class="card-body text-center">
                                            <h5 style="font-size: 30px;" class="card-title text-success">${stats.activeShops}</h5>
                                            <p class="card-text">Đang hoạt động</p>
                                        </div>
                                    </div>
                                </div>
                                <div class="col-md-4">
                                    <div class="card">
                                        <div class="card-body text-center">
                                            <h5 style="font-size: 30px;" class="card-title text-warning">${stats.inactiveShops}</h5>
                                            <p class="card-text">Ngưng hoạt động</p>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </c:if>

                        <!-- Search and Filter -->
                        <div class="row mb-3 align-items-center">
                            <div class="col-md-8 d-flex align-items-center">
                                <form method="get" action="${pageContext.request.contextPath}/shops" class="w-100">
                                    <div class="input-group w-100">
                                        <input type="text" name="search" value="${searchTerm}" class="form-control" placeholder="Tìm kiếm theo tên cửa hàng...">
                                        <input type="hidden" name="pageSize" value="${pageSize != null ? pageSize : 10}">
                                        <c:if test="${showingAll}">
                                            <input type="hidden" name="showAll" value="true">
                                        </c:if>
                                        <button style="border-radius: 0px;" type="submit" class="btn btn-outline-primary">
                                            <i class="material-icons-outlined">search</i>
                                        </button>
                                    </div>
                                </form>
                            </div>
                            <div class="col-md-4 d-flex align-items-center justify-content-end">
                                <div style="margin-right: 10px;" class="btn-group" role="group">
                                    <a href="${pageContext.request.contextPath}/shops?pageSize=${pageSize != null ? pageSize : 10}&showInactive=true" class="btn ${showingInactive ? 'btn-primary' : 'btn-outline-primary'}">
                                        Ngưng hoạt động
                                    </a>
                                    <a href="${pageContext.request.contextPath}/shops?pageSize=${pageSize != null ? pageSize : 10}&showAll=true" class="btn ${showingAll ? 'btn-primary' : 'btn-outline-primary'}">
                                        Tất cả
                                    </a>
                                </div>
                                <a href="${pageContext.request.contextPath}/shops/create" class="btn btn-success ms-2 d-flex align-items-center">
                                    <i class="material-icons-outlined me-1">add</i>
                                    <span>Thêm cửa hàng</span>
                                </a>
                            </div>
                        </div>

                        <!-- Messages -->
                        <c:if test="${not empty successMessage}">
                            <div class="alert alert-success alert-dismissible fade show" role="alert">
                                ${successMessage}
                                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                            </div>
                        </c:if>
                        <c:if test="${not empty errorMessage}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                ${errorMessage}
                                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                            </div>
                        </c:if>
                        <c:if test="${not empty searchMessage}">
                            <div class="alert alert-info alert-dismissible fade show" role="alert">
                                ${searchMessage}
                                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                            </div>
                        </c:if>
                        <div class="row">
                            <div class="col">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title">
                                            Danh sách cửa hàng
                                            <span class="badge bg-secondary ms-2">${totalShops != null ? totalShops : 0} cửa hàng</span>
                                        </h5>
                                        <c:choose>
                                            <c:when test="${empty shops}">
                                                <div class="text-center py-4">
                                                    <i class="material-icons-outlined" style="font-size: 48px; color: #ccc;">store</i>
                                                    <h5 class="mt-2 text-muted">Không có cửa hàng nào</h5>
                                                    <p class="text-muted">
                                                        <c:choose>
                                                            <c:when test="${not empty searchTerm}">
                                                                Không tìm thấy cửa hàng nào với từ khóa "${searchTerm}".
                                                            </c:when>
                                                            <c:otherwise>
                                                                Chưa có cửa hàng nào trong hệ thống.
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </p>
                                                    <c:if test="${not empty searchTerm}">
                                                        <a href="${pageContext.request.contextPath}/shops${showingAll ? '?showAll=true' : ''}" class="btn btn-outline-primary">
                                                            Xem tất cả cửa hàng
                                                        </a>
                                                    </c:if>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="table-responsive">
                                                    <table id="shops-table" class="table table-striped table-hover" style="width:100%">
                                                        <thead>
                                                            <tr>
                                                                <th>ID</th>
                                                                <th>Tên cửa hàng</th>
                                                                <th>Địa chỉ</th>
                                                                <th>API Endpoint</th>
                                                                <th>Trạng thái</th>
                                                                <th>Thao tác</th>
                                                            </tr>
                                                        </thead>
                                                        <tbody>
                                                            <c:forEach var="shop" items="${shops}">
                                                                <tr data-shop-id="${shop.shopID}" data-shop-name="${shop.shopName}" data-shop-address="${shop.address}" data-shop-api="${shop.apiEndpoint}" data-shop-status="${shop.status}">
                                                                    <td>${shop.shopID}</td>
                                                                    <td>
                                                                        <strong>${shop.shopName}</strong>
                                                                    </td>
                                                                    <td>
                                                                        <c:choose>
                                                                            <c:when test="${not empty shop.address}">
                                                                                ${shop.address}
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <span class="text-muted">Chưa cập nhật</span>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </td>
                                                                    <td>
                                                                        <c:choose>
                                                                            <c:when test="${not empty shop.apiEndpoint}">
                                                                                <code>${shop.apiEndpoint}</code>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <span class="text-muted">Chưa cấu hình</span>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </td>
                                                                    <td>
                                                                        <c:choose>
                                                                            <c:when test="${shop.status == 'Active'}">
                                                                                <span class="badge bg-success">Hoạt động</span>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <span class="badge bg-secondary">Ngưng hoạt động</span>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </td>
                                                                    <td>
                                                                        <div class="btn-group btn-group-sm" role="group">
                                                                            <!-- View details button -->
                                                                            <a href="<%=request.getContextPath()%>/shops/details?id=${shop.shopID}" class="btn btn-outline-primary btn-view" title="Xem chi tiết">
                                                                                <i class="material-icons-outlined">visibility</i>
                                                                            </a>
                                                                            <!-- Edit button -->
                                                                            <a href="${pageContext.request.contextPath}/shops/edit?id=${shop.shopID}" class="btn btn-outline-secondary btn-edit" title="Chỉnh sửa">
                                                                                <i class="material-icons-outlined">edit</i>
                                                                            </a>
                                                                            <!-- Toggle lock/activate -->
                                                                            <button type="button" class="btn ${shop.status == 'Active' ? 'btn-outline-warning' : 'btn-outline-success'} btn-toggle" title="${shop.status == 'Active' ? 'Vô hiệu hóa' : 'Kích hoạt'}">
                                                                                <i class="material-icons-outlined">${shop.status == 'Active' ? 'lock' : 'lock_open'}</i>
                                                                            </button>
                                                                        </div>
                                                                    </td>
                                                                </tr>
                                                            </c:forEach>
                                                        </tbody>
                                                        <tfoot>
                                                            <tr>
                                                                <th>ID</th>
                                                                <th>Tên cửa hàng</th>
                                                                <th>Địa chỉ</th>
                                                                <th>API Endpoint</th>
                                                                <th>Trạng thái</th>
                                                                <th>Thao tác</th>
                                                            </tr>
                                                        </tfoot>
                                                    </table>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Pagination - Hiển thị điều hướng trang nếu có nhiều hơn 1 trang -->
                        <c:if test="${totalPages > 1}">
                            <div class="row mt-4">
                                <div class="col-12">
                                    <!-- Navigation cho phân trang, căn giữa -->
                                    <nav aria-label="Shop pagination">
                                        <ul class="pagination justify-content-center">
                                            <!-- Nút Previous - Chỉ hiển thị nếu có trang trước -->
                                            <c:if test="${hasPrevious}">
                                                <li class="page-item">
                                                    <!-- Link đến trang trước, giữ nguyên pageSize và search params -->
                                                    <a class="page-link" href="${pageContext.request.contextPath}/shops?page=${previousPage}&pageSize=${pageSize}${not empty searchTerm ? '&search=' : ''}${searchTerm}${showingAll ? '&showAll=true' : ''}" aria-label="Previous">
                                                        <span aria-hidden="true">&laquo;</span>
                                                    </a>
                                                </li>
                                            </c:if>

                                            <!-- Danh sách số trang - Chỉ hiển thị trang xung quanh currentPage (±2) -->
                                            <c:forEach var="i" begin="1" end="${totalPages}">
                                                <c:if test="${i >= currentPage - 2 && i <= currentPage + 2}">
                                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                                        <!-- Link đến trang cụ thể, giữ nguyên params -->
                                                        <a class="page-link" href="${pageContext.request.contextPath}/shops?page=${i}&pageSize=${pageSize}${not empty searchTerm ? '&search=' : ''}${searchTerm}${showingAll ? '&showAll=true' : ''}">${i}</a>
                                                    </li>
                                                </c:if>
                                            </c:forEach>

                                            <!-- Nút Next - Chỉ hiển thị nếu có trang tiếp theo -->
                                            <c:if test="${hasNext}">
                                                <li class="page-item">
                                                    <!-- Link đến trang tiếp theo, giữ nguyên params -->
                                                    <a class="page-link" href="${pageContext.request.contextPath}/shops?page=${nextPage}&pageSize=${pageSize}${not empty searchTerm ? '&search=' : ''}${searchTerm}${showingAll ? '&showAll=true' : ''}" aria-label="Next">
                                                        <span aria-hidden="true">&raquo;</span>
                                                    </a>
                                                </li>
                                            </c:if>
                                        </ul>
                                    </nav>

                                    <!-- Thông tin phân trang - Hiển thị range items đang xem -->
                                    <div class="text-center mt-2 text-muted">
                                        <small>
                                            <!-- Tính toán: item đầu = (currentPage-1)*pageSize + 1, item cuối = min(currentPage*pageSize, totalShops) -->
                                            Hiển thị ${(currentPage - 1) * pageSize + 1} - ${currentPage * pageSize > totalShops ? totalShops : currentPage * pageSize} trong tổng số ${totalShops} cửa hàng
                                            (Trang ${currentPage}/${totalPages})
                                        </small>
                                    </div>
                                </div>
                            </div>
                        </c:if>

                    </div>
                </div>
            </div>
        </div>


        <jsp:include page="../common/js.jsp"/>
        <jsp:include page="../common/message.jsp"/>

        <!-- Hidden form for toggle status with preserved parameters -->
        <form id="toggleForm" method="POST" action="${pageContext.request.contextPath}/shops" style="display: none;">
            <input type="hidden" name="action" value="toggle-status">
            <input type="hidden" name="shopId" id="toggleShopId">
            <input type="hidden" name="pageSize" value="${pageSize != null ? pageSize : 10}">
            <c:if test="${not empty searchTerm}">
                <input type="hidden" name="search" value="${searchTerm}">
            </c:if>
            <c:if test="${showingAll}">
                <input type="hidden" name="showAll" value="true">
            </c:if>
        </form>

        <script>
            // Toggle shop status (Active ⟷ Inactive)
            document.querySelectorAll('.btn-toggle').forEach(button => {
                button.addEventListener('click', function() {
                    const row = this.closest('tr');
                    const shopId = row.dataset.shopId;
                    const shopName = row.dataset.shopName;
                    const currentStatus = row.dataset.shopStatus;

                    const newStatus = currentStatus === 'Active' ? 'Inactive' : 'Active';
                    const actionText = currentStatus === 'Active' ? 'vô hiệu hóa' : 'kích hoạt';

                    if (confirm('Bạn có chắc chắn muốn ' + actionText + ' cửa hàng "' + shopName + '"?')) {
                        // Set shop ID and submit the hidden form
                        document.getElementById('toggleShopId').value = shopId;
                        document.getElementById('toggleForm').submit();
                    }
                });
            });
        </script>

    </body>
</html>