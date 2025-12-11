<%--
    Document   : newsetting
    Created on : Oct 18, 2025, 5:51:43 PM
    Author     : Minh's PC
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
    <head>
        <jsp:include page="../common/css.jsp"/>
        <title>Thêm cài đặt mới</title>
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
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/settings">Cài đặt hệ thống</a></li>
                                <li class="breadcrumb-item active">Thêm mới</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <div class="row">
                            <div class="col-lg-8 offset-lg-2">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title">Thêm cài đặt mới</h5>

                                        <c:if test="${not empty error}">
                                            <div class="alert alert-danger">${error}</div>
                                        </c:if>

                                        <form method="post" action="${pageContext.request.contextPath}/admin/settings/create">

                                            <div class="form-group">
                                                <label for="settingTypeSelect">Loại cài đặt (*)</label>
                                                <div class="input-group">
                                                    <select id="settingTypeSelect" name="settingType" class="form-control" required>
                                                        <option value="">-- Chọn loại có sẵn --</option>
                                                        <%-- Lặp qua danh sách 'settingTypes' mà Controller gửi sang --%>
                                                        <c:forEach var="type" items="${settingTypes}">
                                                            <option value="${type}" ${setting.settingType == type ? 'selected' : ''}>${type}</option>
                                                        </c:forEach>
                                                    </select>
                                                    <div class="input-group-append">
                                                        <button class="btn btn-outline-success" type="button" 
                                                                data-toggle="modal" data-target="#addTypeModal">
                                                            <i class="material-icons-outlined">add</i>
                                                        </button>
                                                    </div>
                                                </div>
                                                <small class="form-text text-muted">
                                                    Ví dụ: ROLE, UNIT. Chọn 1 loại có sẵn hoặc bấm (+) để thêm loại mới.
                                                </small>
                                            </div>
                                            <div class="form-group">
                                                <label class="form-label">Giá trị (*)</label>
                                                <input type="text" class="form-control" name="settingValue" 
                                                       value="${setting.settingValue}" required>
                                            </div>

                                            <div class="form-group">
                                                <label class="form-label">Mô tả</label>
                                                <textarea class="form-control" name="description" rows="3">${setting.description}</textarea>
                                            </div>

                                            <%-- Ẩn đi vì mặc định là 'Active' khi tạo mới (trong Controller) --%>
                                            <input type="hidden" name="status" value="Active">

                                            <div class="text-right"> <%-- Sửa class cho Bootstrap 4/5 --%>
                                                <a href="${pageContext.request.contextPath}/admin/settings" class="btn btn-secondary mr-2">Hủy</a>
                                                <button type="submit" class="btn btn-primary">Thêm mới</button>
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

        <div class="modal fade" id="addTypeModal" tabindex="-1" role="dialog">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Thêm Loại Cài Đặt Mới</h5>
                        <button type="button" class="close" data-dismiss="modal">&times;</button>
                    </div>
                    <div class="modal-body">
                        <div id="typeErrorAlert" class="alert alert-danger" style="display: none;"></div>

                        <div class="form-group">
                            <label for="newTypeName">Tên Loại Mới (*)</label>
                            <input type="text" id="newTypeName" class="form-control" placeholder="Ví dụ: PAYMENT_METHOD">
                            <small class="form-text text-muted">Tên phải VIẾT HOA, KHÔNG DẤU, KHÔNG KHOẢNG TRẮNG.</small>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-dismiss="modal">Hủy</button>
                        <button type="button" class="btn btn-primary" id="saveTypeBtn">Thêm và Chọn</button>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="../common/js.jsp"/>

        <script>
            $(document).ready(function () {

                $('#saveTypeBtn').on('click', function () {
                    var newType = $('#newTypeName').val().trim().toUpperCase(); // Tự động viết hoa

                    // Validate tên Type
                    if (newType === "") {
                        $('#typeErrorAlert').text('Tên loại không được để trống.').show();
                        return;
                    }

                    // Kiểm tra xem type này đã có trong dropdown chưa
                    var exists = false;
                    $('#settingTypeSelect option').each(function () {
                        if (this.value === newType) {
                            exists = true;
                            return false; // Dừng vòng lặp
                        }
                    });

                    if (exists) {
                        $('#typeErrorAlert').text('Loại cài đặt này đã tồn tại.').show();
                        return;
                    }

                    // Nếu không trùng, chúng ta KHÔNG CẦN GỌI API
                    // Vì "Loại" (Type) không phải là một bảng riêng, nó chỉ là một chuỗi (string).
                    // Chúng ta chỉ cần thêm nó vào dropdown và chọn.

                    // 1. Tạo <option> mới
                    var newOption = new Option(newType, newType, true, true);

                    // 2. Thêm vào dropdown
                    $('#settingTypeSelect').append(newOption);

                    // 3. Tự động chọn
                    $('#settingTypeSelect').val(newType).trigger('change');

                    // 4. Đóng modal và reset
                    $('#addTypeModal').modal('hide');
                    $('#newTypeName').val('');
                    $('#typeErrorAlert').hide();
                });

                // Reset thông báo lỗi khi modal bị đóng
                $('#addTypeModal').on('hidden.bs.modal', function () {
                    $('#typeErrorAlert').hide();
                });
            });
        </script>

    </body>
</html>