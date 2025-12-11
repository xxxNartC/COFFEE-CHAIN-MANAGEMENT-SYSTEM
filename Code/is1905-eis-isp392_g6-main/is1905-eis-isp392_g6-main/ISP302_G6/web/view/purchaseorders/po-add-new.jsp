<%--
    Document   : po-add-new.jsp
    Description: Trang tạo mới Đơn nhập hàng (Purchase Order)
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>


<!DOCTYPE html>
<html lang="vi"> 
    <head>
        <jsp:include page="../common/css.jsp"/>
        <style>
            /* (Style của bạn giữ nguyên) */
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
        </style>
    </head>
    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">

            <%-- Sidebar --%>
            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="purchase-order"/>
            </c:import>

            <div class="page-container">
                <%-- Header --%>
                <c:import url="../common/header-bar.jsp"/>

                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                                <li class="breadcrumb-item"><a href="<c:url value='/purchase-orders/list'/>">Danh sách Đơn nhập hàng</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Thêm mới</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <c:if test="${param.status == 'failed'}">
                            <div class="alert alert-danger alert-dismissible fade show">
                                <strong>Lỗi!</strong> Tạo Đơn nhập hàng thất bại.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>
                        <c:if test="${param.status == 'no_items'}">
                            <div class="alert alert-warning alert-dismissible fade show">
                                <strong>Cảnh báo!</strong> Vui lòng thêm ít nhất một sản phẩm.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>

                        <div class="card">
                            <div class="card-body">
                                <h3 class="card-title mb-4">TẠO ĐƠN NHẬP HÀNG MỚI</h3>

                                <form action="<c:url value='/purchase-orders/create'/>" method="POST" id="poForm">

                                    <div class="row">
                                        
                                        <div class="col-md-6">
                                            <div class="form-group">
                                                <label for="supplier">Nhà cung cấp (*)</label>
                                                <div class="input-group"> <%-- Phải bọc cả select và button --%>
                                                    <select id="supplier" name="supplierId" class="form-control" required>
                                                        <option value="">Chọn nhà cung cấp...</option>
                                                        <c:forEach var="supplier" items="${supplierList}">
                                                            <option value="${supplier.supplierID}">${supplier.supplierName}</option>
                                                        </c:forEach>
                                                    </select>
                                                    <div class="input-group-append">
                                                        <button class="btn btn-outline-success" type="button" 
                                                                data-toggle="modal" data-target="#addSupplierModal">
                                                            <i class="material-icons-outlined">add</i>
                                                        </button>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="form-group">
                                                <label for="expectedDate">Ngày giao hàng dự kiến</label>
                                                <input type="date" class="form-control" id="expectedDate" name="expectedDate" required>
                                            </div>
                                        </div>
                                    </div>

                                    <hr>

                                    <h5 class="mb-3">Sản phẩm đặt hàng</h5>
                                    <div class="table-responsive">
                                        <table class="table table-hover">
                                            <thead class="thead-light">
                                                <tr>
                                                    <th style="width: 50%;">NGUYÊN VẬT LIỆU/SẢN PHẨM</th>
                                                    <th class="text-right" style="width: 20%;">SỐ LƯỢNG</th>
                                                    <th class="text-right" style="width: 20%;">ĐƠN GIÁ</th>
                                                    <th class="text-center" style="width: 10%;"></th>
                                                </tr>
                                            </thead>
                                            <tbody id="po-items-table">
                                                <%-- Các dòng item sẽ được thêm vào đây bằng JavaScript --%>
                                            </tbody>
                                        </table>
                                    </div>

                                    <button type="button" class="btn btn-light" id="addItemBtn">
                                        <i class="material-icons-outlined">add</i> Thêm sản phẩm
                                    </button>

                                    <hr>

                                    <div class="text-right">
                                        <a href="<c:url value='/purchase-orders/list'/>" class="btn btn-secondary">Hủy</a>
                                        <button type="submit" class="btn btn-success">Lưu dưới dạng Chờ duyệt</button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="addSupplierModal" tabindex="-1" role="dialog">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Thêm Nhà Cung Cấp Mới</h5>
                        <button type="button" class="close" data-dismiss="modal">&times;</button>
                    </div>
                    <div class="modal-body">
                        <div id="supplierErrorAlert" class="alert alert-danger" style="display: none;"></div>

                        <div class="form-group">
                            <label for="newSupplierName">Tên Nhà Cung Cấp (*)</label>
                            <input type="text" id="newSupplierName" class="form-control" required>
                        </div>
                        <div class="form-group">
                            <label for="newSupplierEmail">Email</label>
                            <input type="email" id="newSupplierEmail" class="form-control">
                        </div>
                        <div class="form-group">
                            <label for="newSupplierPhone">Số điện thoại</label>
                            <input type="tel" id="newSupplierPhone" class="form-control">
                        </div>
                        <div class="form-group">
                            <label for="newSupplierAddress">Địa chỉ</label>
                            <textarea id="newSupplierAddress" class="form-control" rows="2"></textarea>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-dismiss="modal">Hủy</button>
                        <button type="button" class="btn btn-primary" id="saveSupplierBtn">Lưu Nhà Cung Cấp</button>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="../common/js.jsp"/>

        <script>
            // Parse JSON data từ servlet (an toàn)
            var ingredientList = ${ingredientsJson};

            $(document).ready(function () {
                // Set min date cho Expected Delivery Date (không được chọn ngày quá khứ)
                var today = new Date().toISOString().split('T')[0];
                $('#expectedDate').attr('min', today);

                var rowIndex = 0; 

                function createIngredientOptions() {
                    var options = '<option value="">-- Chọn Nguyên vật liệu --</option>';
                    ingredientList.forEach(function (ing) {
                        options += '<option value="' + ing.ingredientID + '">' + ing.ingredientName + '</option>';
                    });
                    return options;
                }

                function createNewRow() {
                    rowIndex++;
                    var html = '<tr class="item-row" data-row-id="' + rowIndex + '">';
                    html += '<td>';
                    html += '<select name="ingredient_' + rowIndex + '" class="form-control ingredient-select" required>';
                    html += createIngredientOptions();
                    html += '</select>';
                    html += '</td>';
                    html += '<td>';
                    html += '<input type="number" name="quantity_' + rowIndex + '" class="form-control text-right quantity-input" value="1" step="0.01" min="0.01" max="1000" required>';
                    html += '</td>';
                    html += '<td>';
                    html += '<input type="number" name="price_' + rowIndex + '" class="form-control text-right price-input" value="0" step="0.01" min="0.01" max="1000000" required>';
                    html += '</td>';
                    html += '<td class="text-center">';
                    html += '<button type="button" class="btn btn-sm btn-danger remove-item-btn">';
                    html += '<i class="material-icons-outlined">close</i>';
                    html += '</button>';
                    html += '</td>';
                    html += '</tr>';
                    return html;
                }

                $('#addItemBtn').on('click', function () {
                    var currentRowCount = $('#po-items-table .item-row').length;
                                        if (currentRowCount >= 10) {
                                            alert('Một đơn hàng chỉ có thể thêm tối đa 10 loại nguyên vật liệu.');
                                            return; 
                                        }
                    $('#po-items-table').append(createNewRow());
                });

                $(document).on('click', '.remove-item-btn', function () {
                    if ($('.item-row').length > 1) {
                        $(this).closest('tr').remove();
                    } else {
                        alert('Không thể xóa sản phẩm cuối cùng. Một Đơn nhập hàng phải có ít nhất một sản phẩm.');
                    }
                });

                $('#poForm').on('submit', function (e) {
                    var itemCount = $('.item-row').length;
                    if (itemCount === 0) {
                        e.preventDefault();
                        alert('Vui lòng thêm ít nhất một sản phẩm vào Đơn nhập hàng.');
                        return false;
                    }
                    
                    // (Logic check trùng của bạn)
                    var ingredients = [];
                    var hasDuplicate = false;
                    
                    $('#itemsBody').find('input.quantity-input').each(function () {
                        // ... (logic check trùng cũ) ...
                    });
                    
                    if (!hasDuplicate) { 
                        $('.ingredient-select').each(function () {
                            // ... (logic check trùng mới) ...
                        });
                    }
                    
                    if (hasDuplicate) {
                        e.preventDefault(); 
                        alert('Không thể thêm cùng một nguyên vật liệu nhiều lần. Vui lòng xóa các mục trùng lặp.');
                        return false; 
                    }

                    $('.item-row').each(function () {
                        var row = $(this);
                        var ingredientId = row.find('.ingredient-select').val();
                        if (ingredientId) {
                            row.find('.quantity-input').attr('name', 'quantity_' + ingredientId);
                            row.find('.price-input').attr('name', 'price_' + ingredientId);
                        }
                    });

                    return true;
                });

                // Tự động add 1 row khi load trang
                $('#addItemBtn').click();


                // --- ✅ BỔ SUNG: LOGIC JAVASCRIPT CHO SUPPLIER MODAL ---
                
                $('#saveSupplierBtn').on('click', function() {
                    var button = $(this); // Lưu lại nút bấm
                    var name = $('#newSupplierName').val().trim();
                    var email = $('#newSupplierEmail').val().trim();
                    var phone = $('#newSupplierPhone').val().trim();
                    var address = $('#newSupplierAddress').val().trim();

                    if (name === "") {
                        $('#supplierErrorAlert').text('Tên nhà cung cấp không được để trống.').show();
                        return;
                    }

                    button.prop('disabled', true).text('Đang lưu...');

                    $.ajax({
                        url: '<c:url value="/api/suppliers/create"/>', // Gọi API đã tạo ở Bước 2
                        method: 'POST',
                        data: {
                            name: name,
                            email: email,
                            phone: phone,
                            address: address
                        },
                        success: function(newSupplier) { 
                            // 1. Tạo <option> mới
                            var newOption = new Option(newSupplier.supplierName, newSupplier.supplierID, true, true);
                            
                            // 2. Thêm vào dropdown chính (có id="supplier")
                            $('#supplier').append(newOption);
                            
                            // 3. Tự động chọn NCC vừa thêm
                            $('#supplier').val(newSupplier.supplierID).trigger('change');
                            
                            // 4. Đóng modal và reset
                            $('#addSupplierModal').modal('hide'); 
                            $('#newSupplierName, #newSupplierEmail, #newSupplierPhone, #newSupplierAddress').val('');
                            $('#supplierErrorAlert').hide();
                        },
                        error: function(xhr) { 
                            var errorMsg = "Lỗi không xác định.";
                            if (xhr.responseJSON && xhr.responseJSON.message) {
                                errorMsg = xhr.responseJSON.message;
                            }
                            $('#supplierErrorAlert').text(errorMsg).show();
                        },
                        complete: function() {
                            // Luôn bật lại nút bấm sau khi xong
                            button.prop('disabled', false).text('Lưu Nhà Cung Cấp');
                        }
                    });
                });

                // Reset thông báo lỗi khi modal bị đóng
                $('#addSupplierModal').on('hidden.bs.modal', function () {
                     $('#supplierErrorAlert').hide();
                     $('#saveSupplierBtn').prop('disabled', false).text('Lưu Nhà Cung Cấp');
                });
                
                // --- ✅ KẾT THÚC BỔ SUNG ---
                
            }); // <-- Đóng $(document).ready
        </script>

    </body>
</html>