trr<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <jsp:include page="../common/css.jsp"/>
    <title>Chỉnh sửa cửa hàng</title>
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
                            <li class="breadcrumb-item active" aria-current="page">Chỉnh sửa cửa hàng</li>
                        </ol>
                    </nav>
                </div>

                <div class="main-wrapper">
                    <div class="row">
                        <div class="col-md-8 offset-md-2">
                            <div class="card">
                                <div class="card-body">
                                    <h4 class="card-title">Chỉnh sửa cửa hàng</h4>
                                    <div class="alert alert-info" role="alert">
                                        <i class="material-icons-outlined me-2">info</i>
                                        Bạn đang chỉnh sửa thông tin cửa hàng. Hãy đảm bảo các thay đổi là chính xác.
                                    </div>

                                    <c:if test="${empty shop}">
                                        <div class="alert alert-warning" role="alert">
                                            Không tìm thấy thông tin cửa hàng để chỉnh sửa.
                                        </div>
                                        <a href="${pageContext.request.contextPath}/shops" class="btn btn-secondary">Quay lại danh sách</a>
                                    </c:if>

                                    <c:if test="${not empty shop}">
                                        <form method="post" action="${pageContext.request.contextPath}/shops/edit" id="editShopForm">
                                            <input type="hidden" name="shopId" value="${shop.shopID}" />

                                            <div class="mb-3">
                                                <label class="form-label">Tên cửa hàng <span class="text-danger">*</span></label>
                                                <input type="text" name="shopName" class="form-control" value="${shop.shopName}" required maxlength="100" />
                                                <div class="form-text">Tên cửa hàng không được vượt quá 100 ký tự</div>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Địa chỉ <span class="text-danger">*</span></label>
                                                <textarea name="address" class="form-control" rows="3" required maxlength="255">${shop.address}</textarea>
                                                <div class="form-text">Địa chỉ không được vượt quá 255 ký tự</div>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">API Endpoint <span class="text-danger">*</span></label>
                                                <div class="input-group">
                                                    <input type="text" name="apiEndpoint" id="apiEndpoint" class="form-control" value="${shop.apiEndpoint}" required />
                                                    <button type="button" id="btnGenApi" class="btn btn-outline-secondary">Random</button>
                                                </div>
                                                <div class="form-text">Có thể chỉnh sửa API Endpoint. Nhấn 'Random' để tạo endpoint mới dựa trên tên cửa hàng.</div>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Mô tả</label>
                                                <textarea name="description" class="form-control" rows="2" maxlength="500" placeholder="Nhập mô tả về cửa hàng...">${shop.description != null ? shop.description : ''}</textarea>
                                                <div class="form-text">Mô tả không được vượt quá 500 ký tự</div>
                                            </div>

                                            <div class="mb-3">
                                                <label class="form-label">Trạng thái</label>
                                                <select style="border-radius: 10px; padding: 10px; border: none;" name="status" class="form-select">
                                                    <option value="Active" ${shop.status == 'Active' ? 'selected' : ''}>Active</option>
                                                    <option value="Inactive" ${shop.status == 'Inactive' ? 'selected' : ''}>Inactive</option>
                                                </select>
                                            </div>

                                            <div class="d-flex justify-content-between">
                                                <a href="${pageContext.request.contextPath}/shops" class="btn btn-secondary">Hủy</a>
                                                <button type="submit" class="btn btn-success">Cập nhật cửa hàng</button>
                                            </div>
                                        </form>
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
        document.addEventListener('DOMContentLoaded', function () {
            const form = document.getElementById('editShopForm');
            const shopNameInput = document.querySelector('input[name="shopName"]');
            const addressTextarea = document.querySelector('textarea[name="address"]');
            const descriptionTextarea = document.querySelector('textarea[name="description"]');
            const apiEndpointInput = document.getElementById('apiEndpoint');
            const btnGenApi = document.getElementById('btnGenApi');

            // Form submit validation
            form.addEventListener('submit', function(e) {
                const shopName = shopNameInput.value.trim();
                const address = addressTextarea.value.trim();
                const apiEndpoint = apiEndpointInput.value.trim();

                if (!shopName || !address || !apiEndpoint) {
                    e.preventDefault();
                    alert('Vui lòng điền đầy đủ thông tin bắt buộc (*) trước khi cập nhật cửa hàng.');
                    return false;
                }

                // Validate shop name length
                if (shopName.length < 2) {
                    e.preventDefault();
                    alert('Tên cửa hàng phải có ít nhất 2 ký tự.');
                    shopNameInput.focus();
                    return false;
                }

                if (shopName.length > 100) {
                    e.preventDefault();
                    alert('Tên cửa hàng không được vượt quá 100 ký tự.');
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

                if (address.length > 255) {
                    e.preventDefault();
                    alert('Địa chỉ không được vượt quá 255 ký tự.');
                    addressTextarea.focus();
                    return false;
                }

                // Validate description length
                if (descriptionTextarea && descriptionTextarea.value.length > 500) {
                    e.preventDefault();
                    alert('Mô tả không được vượt quá 500 ký tự.');
                    descriptionTextarea.focus();
                    return false;
                }

                return true;
            });

            // API Generation button logic
            if (btnGenApi && shopNameInput) {
                btnGenApi.addEventListener('click', function () {
                    var shopName = shopNameInput.value || '';
                    if (shopName.trim() === '') {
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
