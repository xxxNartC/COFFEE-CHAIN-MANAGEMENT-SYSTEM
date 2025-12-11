<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <title>Báo cáo Hàng sắp hết hạn</title>
        <jsp:include page="../common/css.jsp"/>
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
                                <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/dashboard/inventory">Dashboard</a></li>
                                <li class="breadcrumb-item active">Báo cáo Hàng sắp hết hạn</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <div class="card">
                            <div class="card-body">
                                <h3 class="card-title">Chi tiết các mặt hàng sắp hết hạn (30 ngày tới)</h3>
                                
                                <div id="report-alert-placeholder"></div> <%-- Để hiển thị thông báo --%>
                                
                                <div class="table-responsive">
                                    <table class="table table-hover">
                                        <thead class="thead-light">
                                            <tr>
                                                <th>Nguyên vật liệu</th>
                                                <th>Mã Lô</th>
                                                <th class="text-right">Số lượng còn lại</th>
                                                <th>Đơn vị</th>
                                                <th>Ngày hết hạn</th>
                                                <th class="text-center">Hành động</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="item" items="${expiringItems}">
                                                <%-- Dùng class "table-danger" nếu đã HẾT HẠN --%>
                                                <tr class="item-row-${item.batchID} ${ (not empty item.expiryDate && not empty today && item.expiryDate.before(today)) ? 'table-danger' : '' }">
                                                    <td><strong>${item.ingredientName}</strong></td>
                                                    <td>${item.batchCode}</td>
                                                    <td class="text-right">${item.remainingQuantity}</td>
                                                    <td>${item.unitName}</td>
                                                    <td>
                                                        <fmt:formatDate value="${item.expiryDate}" pattern="dd/MM/yyyy"/>
                                                    </td>
                                                    <td class="text-center">
                                                        <%-- ✅ NÚT XỬ LÝ MỚI --%>
                                                        <button class="btn btn-sm btn-danger dispose-btn"
                                                                data-batch-id="${item.batchID}"
                                                                data-name="${item.ingredientName} (Lô: ${item.batchCode})"
                                                                data-qty="${item.remainingQuantity}">
                                                            Xử lý
                                                        </button>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                            <c:if test="${empty expiringItems}">
                                                <tr><td colspan="6" class="text-center">Không có mặt hàng nào sắp hết hạn.</td></tr>
                                            </c:if>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="../common/js.jsp"/>
        
        <script>
            $(document).ready(function() {
                $('.dispose-btn').on('click', function() {
                    var batchId = $(this).data('batch-id');
                    var name = $(this).data('name');
                    var qty = $(this).data('qty');
                    
                    var confirmation = confirm("Bạn có chắc muốn XỬ LÝ (XÓA SỔ)\n"
                                             + "Nguyên vật liệu: " + name + "\n"
                                             + "Số lượng: " + qty + "\n\n"
                                             + "Hành động này sẽ TRỪ tồn kho và không thể hoàn tác!");
                    
                    if (confirmation) {
                        // Vô hiệu hóa nút
                        $(this).prop('disabled', true).text('Đang xử lý...');
                        
                        $.ajax({
                            url: '<c:url value="/api/inventory/dispose-batch"/>',
                            method: 'POST',
                            data: { batchId: batchId },
                            success: function(response) {
                                // Ẩn dòng đã xử lý
                                $('.item-row-' + batchId).fadeOut(500, function() {
                                    $(this).remove();
                                });
                                
                                // Hiển thị thông báo thành công
                                $('#report-alert-placeholder').html(
                                    '<div class="alert alert-success alert-dismissible fade show">' +
                                    'Đã xử lý thành công lô hàng #' + batchId + '.' +
                                    '<button type="button" class="close" data-dismiss="alert">&times;</button>' +
                                    '</div>'
                                );
                            },
                            error: function(xhr) {
                                var errorMsg = xhr.responseJSON ? xhr.responseJSON.message : "Lỗi không xác định.";
                                $('#report-alert-placeholder').html(
                                    '<div class="alert alert-danger alert-dismissible fade show">' +
                                    'Lỗi khi xử lý lô hàng #' + batchId + ': ' + errorMsg +
                                    '<button type="button" class="close" data-dismiss="alert">&times;</button>' +
                                    '</div>'
                                );
                                // Bật lại nút nếu lỗi
                                $('.dispose-btn[data-batch-id="' + batchId + '"]').prop('disabled', false).text('Xử lý');
                            }
                        });
                    }
                });
            });
        </script>
        
    </body>
</html>