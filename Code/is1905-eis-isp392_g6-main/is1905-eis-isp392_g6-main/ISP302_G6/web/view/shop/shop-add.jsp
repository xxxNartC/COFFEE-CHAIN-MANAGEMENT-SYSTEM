<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <jsp:include page="../common/css.jsp"/>
    <title>Thêm cửa hàng</title>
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
                            <li class="breadcrumb-item active" aria-current="page">Thêm cửa hàng</li>
                        </ol>
                    </nav>
                </div>

                <div class="main-wrapper">
                    <div class="row">
                        <div class="col-md-8 offset-md-2">
                            <div class="card">
                                <div class="card-body">
                                    <h4 class="card-title">Thêm cửa hàng mới</h4>
                                  
                                    <form method="post" action="${pageContext.request.contextPath}/shops/create" id="shopForm">
                                        <!-- Success Message -->
                                        <c:if test="${not empty sessionScope.success}">
                                            <div class="alert alert-success alert-dismissible fade show" role="alert">
                                                ${sessionScope.success}
                                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                                            </div>
                                            <c:remove var="success" scope="session"/>
                                        </c:if>

                                        <!-- Error Message -->
                                        <c:if test="${not empty error}">
                                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                                ${error}
                                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                                            </div>
                                        </c:if>
                                        <div class="mb-3">
                                            <label class="form-label">Tên cửa hàng <span class="text-danger">*</span></label>
                                            <input type="text" name="shopName" class="form-control" value="${shopName}" />
                                        </div>
                                        <div class="mb-3">
                                            <label class="form-label">Địa chỉ <span class="text-danger">*</span></label>
                                            <textarea name="address" class="form-control" rows="3">${address}</textarea>
                                        </div>
                                        <div class="mb-3">
                                            <label class="form-label">API Endpoint <span class="text-danger">*</span></label>
                                            <div class="input-group">
                                                <input readonly type="text" name="apiEndpoint" id="apiEndpoint" class="form-control" value="${apiEndpoint}" />
                                                <button type="button" id="btnGenApi" class="btn btn-outline-secondary">Random</button>
                                            </div>
                                            <div class="form-text">Nhấn 'Random' để tạo endpoint duy nhất dựa trên username, tên cửa hàng và userId.</div>
                                        </div>
                                        <div class="mb-3">
                                            <label class="form-label">Trạng thái</label>
                                            <select style="border-radius: 10px; padding: 10px; border: none;" name="status" class="form-select">
                                                <option value="Active" ${status == 'Active' || empty status ? 'selected' : ''}>Active</option>
                                                <option value="Inactive" ${status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                            </select>
                                        </div>
                                        <div class="d-flex justify-content-between">
                                            <a href="${pageContext.request.contextPath}/shops" class="btn btn-secondary">Hủy</a>
                                            <button type="submit" class="btn btn-primary">Tạo cửa hàng</button>
                                        </div>
                                    </form>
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
        document.addEventListener('DOMContentLoaded', function () {
            const form = document.getElementById('shopForm');
            const shopNameInput = document.querySelector('input[name="shopName"]');
            const addressTextarea = document.querySelector('textarea[name="address"]');
            const apiEndpointInput = document.getElementById('apiEndpoint');
            const btnGenApi = document.getElementById('btnGenApi');

            let formStarted = false; // Flag to track if user has started filling the form

            // Function to add required attributes when user starts filling form
            function enableValidation() {
                if (!formStarted) {
                    formStarted = true;
                    shopNameInput.setAttribute('required', 'required');
                    addressTextarea.setAttribute('required', 'required');
                    apiEndpointInput.setAttribute('required', 'required');
                }
            }

            // Add event listeners to enable validation when user starts typing
            shopNameInput.addEventListener('input', enableValidation);
            addressTextarea.addEventListener('input', enableValidation);

            // Form submit validation
            form.addEventListener('submit', function(e) {
                // Enable validation if not already enabled
                enableValidation();

                // Additional custom validation
                const shopName = shopNameInput.value.trim();
                const address = addressTextarea.value.trim();
                const apiEndpoint = apiEndpointInput.value.trim();

                if (!shopName || !address || !apiEndpoint) {
                    e.preventDefault();
                    alert('Vui lòng điền đầy đủ thông tin bắt buộc (*) trước khi tạo cửa hàng.');
                    return false;
                }

                // Validate shop name length
                if (shopName.length < 2) {
                    e.preventDefault();
                    alert('Tên cửa hàng phải có ít nhất 2 ký tự.');
                    shopNameInput.focus();
                    return false;
                }

                // Validate address length
                if (address.length < 10) {
                    e.preventDefault();
                    alert('Địa chỉ phải có ít nhất 10 ký tự.');
                    addressTextarea.focus();
                    return false;
                }

                return true;
            });

            // API Generation button logic
            if (btnGenApi && shopNameInput) {
                // Disable button until shop name has non-empty value
                btnGenApi.disabled = shopNameInput.value.trim() === '';

                // Toggle enable state when user types
                shopNameInput.addEventListener('input', function () {
                    btnGenApi.disabled = this.value.trim() === '';
                });

                btnGenApi.addEventListener('click', function () {
                    var shopName = shopNameInput.value || '';
                    if (shopName.trim() === '') {
                        // Shouldn't happen because button is disabled, but guard anyway
                        alert('Vui lòng nhập tên cửa hàng trước khi tạo API endpoint');
                        shopNameInput.focus();
                        return;
                    }

                    var xhr = new XMLHttpRequest();
                    xhr.open('POST', '${pageContext.request.contextPath}/shops/api/generate', true);
                    xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
                    xhr.onreadystatechange = function () {
                        if (xhr.readyState === 4) {
                            if (xhr.status === 200) {
                                try {
                                    var data = JSON.parse(xhr.responseText);
                                    if (data && data.apiEndpoint) {
                                        document.getElementById('apiEndpoint').value = data.apiEndpoint;
                                    }
                                } catch (e) { console.error(e); }
                            } else if (xhr.status === 401) {
                                alert('Bạn cần đăng nhập để tạo API endpoint');
                            } else {
                                alert('Không thể tạo API endpoint');
                            }
                        }
                    };
                    xhr.send('shopName=' + encodeURIComponent(shopName));
                });
            }
        });
    </script>
    <jsp:include page="../common/message.jsp"/>
</body>
</html>
