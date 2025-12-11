<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <jsp:include page="../common/css.jsp"/>
    <title>${pageTitle}</title>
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
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/shops">Danh sách cửa hàng</a></li>
                            <li class="breadcrumb-item active" aria-current="page">Chi tiết</li>
                        </ol>
                    </nav>
                </div>

                <div class="main-wrapper">
                    <div class="row">
                        <div class="col-md-8">
                            <div class="card mb-3">
                                <div class="card-body">
                                    <div class="d-flex justify-content-between align-items-start">
                                        <h4 class="card-title mb-0" id="dispShopName">${shop.shopName}</h4>
                                        <div>
                                            <button id="editBtn" type="button" class="btn btn-sm btn-outline-primary">Edit</button>
                                            <button id="saveBtn" type="button" class="btn btn-sm btn-primary" style="display:none;">Save changes</button>
                                            <button id="cancelBtn" type="button" class="btn btn-sm btn-secondary" style="display:none;">Cancel</button>
                                        </div>
                                    </div>

                                    <!-- Static display -->
                                    <div id="staticFields">
                                        <p><strong>Địa chỉ:</strong> <span id="dispAddress">${shop.address != null ? shop.address : 'Chưa cập nhật'}</span></p>
                                        <p><strong>API Endpoint:</strong> <span id="dispApiEndpoint"><c:choose><c:when test="${not empty shop.apiEndpoint}"><code>${shop.apiEndpoint}</code></c:when><c:otherwise>Chưa cấu hình</c:otherwise></c:choose></span></p>
                                        <p><strong>Trạng thái:</strong> <span id="dispStatus">${shop.status}</span></p>
                                    </div>

                                    <!-- Editable form (hidden by default) -->
                                    <form id="editForm" method="post" action="${pageContext.request.contextPath}/shops" style="display:none;">
                                        <input type="hidden" name="action" value="update" />
                                        <input type="hidden" name="shopId" value="${shop.shopID}" />
                                        <div class="mb-2">
                                            <label class="form-label">Tên cửa hàng</label>
                                            <input type="text" id="inputShopName" name="shopName" class="form-control" value="${shop.shopName}" required />
                                        </div>
                                        <div class="mb-2">
                                            <label class="form-label">Địa chỉ</label>
                                            <textarea id="inputAddress" name="address" class="form-control" rows="3">${shop.address}</textarea>
                                        </div>
                                        <div class="mb-2">
                                            <label class="form-label">API Endpoint</label>
                                            <input type="text" readonly id="inputApiEndpoint" name="apiEndpoint" class="form-control" value="${shop.apiEndpoint}" />
                                        </div>
                                        <div class="mb-2">
                                            <label class="form-label">Trạng thái</label>
                                            <select id="inputStatus" name="status" class="form-select">
                                                <option value="Active" ${shop.status == 'Active' ? 'selected' : ''}>Active</option>
                                                <option value="Inactive" ${shop.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                            </select>
                                        </div>
                                    </form>
                                </div>
                            </div>

                            <div class="card">
                                <div class="card-body">
                                    <h5 class="card-title">Đơn hàng gần đây</h5>
                                    <c:if test="${empty recentOrders}">
                                        <p class="text-muted">Không có đơn hàng nào cho cửa hàng này.</p>
                                    </c:if>
                                    <c:if test="${not empty recentOrders}">
                                        <table class="table table-sm">
                                            <thead>
                                                <tr><th>Mã</th><th>Ngày</th><th>Khách</th><th>Tổng</th><th>Trạng thái</th></tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="o" items="${recentOrders}">
                                                    <tr>
                                                        <td><a href="${pageContext.request.contextPath}/orders/details?id=${o.orderID}">#${o.orderID}</a></td>
                                                        <td><fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                        <td>${o.userName != null ? o.userName : 'Khách vãng lai'}</td>
                                                        <td>${o.totalAmount}</td>
                                                        <td>${o.status}</td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </c:if>
                                </div>
                            </div>
                        </div>

                        <div class="col-md-4">
                            <div class="card">
                                <div class="card-body">
                                    <h5 class="card-title">Nhân viên / Chủ cửa hàng</h5>
                                    <c:if test="${empty shopUsers}">
                                        <p class="text-muted">Chưa có người dùng gán cho cửa hàng này.</p>
                                    </c:if>
                                    <c:if test="${not empty shopUsers}">
                                        <ul class="list-group list-group-flush">
                                            <c:forEach var="u" items="${shopUsers}">
                                                <li class="list-group-item">
                                                    <strong>${u.fullName != null ? u.fullName : u.userName}</strong>
                                                    <div class="small text-muted">${u.email} - ${u.phoneNumber}</div>
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </div>

    <jsp:include page="../common/js.jsp"/>
    <script>
        (function () {
            var editBtn = document.getElementById('editBtn');
            var saveBtn = document.getElementById('saveBtn');
            var cancelBtn = document.getElementById('cancelBtn');
            var staticFields = document.getElementById('staticFields');
            var editForm = document.getElementById('editForm');

            if (!editBtn) return;

            editBtn.addEventListener('click', function () {
                staticFields.style.display = 'none';
                editForm.style.display = '';
                editBtn.style.display = 'none';
                saveBtn.style.display = '';
                cancelBtn.style.display = '';
            });

            cancelBtn.addEventListener('click', function () {
                // hide form, show static
                editForm.style.display = 'none';
                staticFields.style.display = '';
                editBtn.style.display = '';
                saveBtn.style.display = 'none';
                cancelBtn.style.display = 'none';
            });

            saveBtn.addEventListener('click', function () {
                // submit the form (will post to /shops?action=update)
                editForm.submit();
            });
        })();
    </script>
    <jsp:include page="../common/message.jsp"/>
</body>
</html>
