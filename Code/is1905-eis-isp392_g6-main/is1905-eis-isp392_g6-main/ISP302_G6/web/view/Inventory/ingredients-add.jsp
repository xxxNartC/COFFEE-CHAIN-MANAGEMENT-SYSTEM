<%-- 
    Document   : ingredient-add.jsp
    Description: Trang tạo mới Đơn nhập hàng.
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi"> <%-- Thay đổi ngôn ngữ sang Tiếng Việt --%>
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
                                <li class="breadcrumb-item"><a href="<c:url value='/ingredients/list'/>">Danh sách Nguyên vật liệu</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Thêm mới</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper ">
                        <div class="row justify-content-center">
                            <div class="col-lg-8 col-md-12">
                                <div class="card ">
                                    <div class="card-body ">
                                        <h3 class="card-title ">Thông tin Nguyên vật liệu mới</h3>

                                        <form action="<c:url value='/ingredients/add'/>" method="POST">

                                            <div class="form-group">
                                                <label for="ingredientName">Tên Nguyên vật liệu</label>
                                                <input type="text" class="form-control" id="ingredientName" name="ingredient_name" placeholder="Ví dụ: Hạt cà phê Robusta" required>
                                            </div>

                                            <div class="form-row">
                                                <div class="form-group col-md-6">
                                                    <label for="category">Danh mục</label>
                                                    <div class="input-group"> <%-- ✅ Bọc lại bằng input-group --%>
                                                        <select id="category" name="category_id" class="form-control" required>
                                                            <option selected disabled value="">Chọn...</option>
                                                            <c:forEach var="cat" items="${categoryList}">
                                                                <option value="${cat.categoryID}">${cat.categoryName}</option>
                                                            </c:forEach>
                                                        </select>
                                                        <%-- ✅ NÚT MỞ MODAL (POPUP) --%>
                                                        <div class="input-group-append">
                                                            <button class="btn btn-outline-success" type="button" 
                                                                    data-toggle="modal" data-target="#addCategoryModal">
                                                                <i class="material-icons-outlined">add</i>
                                                            </button>
                                                        </div>
                                                    </div>
                                                </div>



                                                <div class="form-group col-md-6">
                                                    <label for="unit">Đơn vị</label>
                                                    <select id="unit" name="unit_setting_id" class="form-control" required>
                                                        <option selected disabled value="">Chọn...</option>
                                                        <c:forEach var="unit" items="${unitList}">
                                                            <option value="${unit.settingID}">${unit.settingValue}</option>
                                                        </c:forEach>
                                                    </select>
                                                </div>
                                            </div>

                                            <div class="form-group">
                                                <label for="minStock">Mức tồn kho tối thiểu</label>
                                                <input type="number" class="form-control" id="minStock" name="min_stock" value="0" step="0.1" min="0" max="1000" required>
                                                <div class="invalid-feedback">
                                                    Vui lòng nhập giá trị từ 0 đến 1.000.
                                                </div>
                                                <small class="form-text text-muted">Hệ thống sẽ cảnh báo khi tồn kho xuống dưới mức này.</small>
                                            </div>

                                            <div class="form-group">
                                                <label for="description">Mô tả</label>
                                                <textarea class="form-control" id="description" name="description" rows="3" placeholder="Nhập mô tả ngắn gọn..."></textarea>
                                            </div>

                                            <div class="mt-4 text-right">
                                                <a href="<c:url value='/ingredients/list'/>" class="btn btn-secondary">Hủy</a>
                                                <button type="submit" class="btn btn-primary">Lưu Nguyên vật liệu</button>
                                            </div>
                                        </form>
                                        <div class="modal fade" id="addCategoryModal" tabindex="-1" role="dialog">
                                            <div class="modal-dialog" role="document">
                                                <div class="modal-content">
                                                    <div class="modal-header">
                                                        <h5 class="modal-title">Thêm Danh mục mới</h5>
                                                        <button type="button" class="close" data-dismiss="modal">&times;</button>
                                                    </div>
                                                    <div class="modal-body">
                                                        <div id="categoryErrorAlert" class="alert alert-danger" style="display: none;"></div>

                                                        <div class="form-group">
                                                            <label for="newCategoryName">Tên Danh mục (*)</label>
                                                            <input type="text" id="newCategoryName" class="form-control" required>
                                                        </div>
                                                        <div class="form-group">
                                                            <label for="newCategoryDesc">Mô tả</label>
                                                            <textarea id="newCategoryDesc" class="form-control" rows="2"></textarea>
                                                        </div>
                                                        <!--                                                                <div class="form-check">
                                                                                                                            <input type="checkbox" id="newHasExpiry" class="form-check-input">
                                                                                                                            <label class="form-check-label" for="newHasExpiry">Yêu cầu Hạn sử dụng</label>
                                                                                                                        </div>-->
                                                    </div>
                                                    <div class="modal-footer">
                                                        <button type="button" class="btn btn-secondary" data-dismiss="modal">Hủy</button>
                                                        <button type="button" class="btn btn-primary" id="saveCategoryBtn">Lưu Danh mục</button>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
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
            $(document).ready(function () {

                // Khi bấm nút "Lưu Danh mục" trong modal
                $('#saveCategoryBtn').on('click', function () {
                    var name = $('#newCategoryName').val().trim();
                    var desc = $('#newCategoryDesc').val();
                    var hasExpiry = $('#newHasExpiry').is(':checked');

                    // Validate cơ bản phía client
                    if (name === "") {
                        $('#categoryErrorAlert').text('Tên danh mục không được để trống.').show();
                        return;
                    }

                    $.ajax({
                        url: '<c:url value="/api/categories/create"/>', // Gọi API đã tạo
                        method: 'POST',
                        data: {
                            name: name,
                            desc: desc,
                            hasExpiry: hasExpiry
                        },
                        success: function (newCategory) {
                            // ✅ THÀNH CÔNG: newCategory là JSON server trả về

                            // 1. Tạo một <option> mới
                            var newOption = new Option(newCategory.categoryName, newCategory.categoryID, true, true);

                            // 2. Thêm option này vào dropdown chính
                            $('#category').append(newOption);

                            // 3. Tự động chọn (select) option vừa thêm
                            $('#category').val(newCategory.categoryID).trigger('change');

                            // 4. Đóng modal và reset form
                            $('#addCategoryModal').modal('hide');
                            $('#newCategoryName').val('');
                            $('#newCategoryDesc').val('');
                            $('#newHasExpiry').prop('checked', false);
                            $('#categoryErrorAlert').hide();
                        },
                        error: function (xhr) {
                            // ❌ THẤT BẠI (ví dụ: lỗi 409 - Trùng tên)
                            var errorMsg = "Lỗi không xác định.";
                            if (xhr.responseJSON && xhr.responseJSON.message) {
                                errorMsg = xhr.responseJSON.message;
                            }
                            $('#categoryErrorAlert').text(errorMsg).show();
                        }
                    });
                });

                // Reset thông báo lỗi khi modal bị đóng
                $('#addCategoryModal').on('hidden.bs.modal', function () {
                    $('#categoryErrorAlert').hide();
                });
            });
        </script>
    </body>
</html>