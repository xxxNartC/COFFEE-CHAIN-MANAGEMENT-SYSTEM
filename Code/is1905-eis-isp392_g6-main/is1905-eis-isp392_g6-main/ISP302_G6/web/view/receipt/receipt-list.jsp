<%-- 
    Document   : receipt-list
    Created on : 8 thg 11, 2025, 21:57:05
    Author     : DELL
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <title>Lịch sử Nhập hàng</title>
        <jsp:include page="../common/css.jsp"/>
    </head>
    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">

            <%-- Sidebar (Set 'currentPage' thành "import-receipts" hoặc tên bạn đặt) --%>
            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="import-receipt"/> 
            </c:import>

            <div class="page-container">
                <c:import url="../common/header-bar.jsp"/>
                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                                <li class="breadcrumb-item active">Lịch sử Nhập hàng</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <div class="card">
                            <div class="card-body">
                                <h3 class="card-title mb-4">Lịch sử Nhập hàng</h3>

                                <form action="<c:url value='/import-receipts/list'/>" method="GET" class="mb-4">
                                    <div class="input-group" style="max-width: 400px;">
                                        <input type="text" class="form-control" name="search" 
                                               placeholder="Tìm theo số HĐ, người tạo..." value="${searchTerm}">
                                        <div class="input-group-append">
                                            <button class="btn btn-outline-secondary" type="submit">Tìm kiếm</button>
                                        </div>
                                    </div>
                                </form>

                                <div class="table-responsive">
                                    <table class="table table-hover">
                                        <thead class="thead-light">
                                            <tr>
                                                <th>Mã Phiếu</th>
                                                <th>Đơn hàng Gốc</th>
                                                <th>Ngày nhập</th>
                                                <th>Người tạo</th>
                                                <th>Số Hóa đơn</th>
                                                <th>Ghi chú</th>
                                                <th class="text-center">Hành động</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                        <c:forEach var="receipt" items="${receiptList}">
                                            <tr>
                                                <td><strong>RN-${receipt.receiptID}</strong></td>
                                                <td>
                                                    <a href="<c:url value='/purchase-orders/update?id=${receipt.purchaseOrderID}&tab=stock'/>">
                                                        PO-${receipt.purchaseOrderID}
                                                    </a>
                                                </td>
                                                <td><fmt:formatDate value="${receipt.receivedDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                            <td>${receipt.creatorName}</td>
                                            <td>${receipt.invoiceNumber}</td>
                                            <td>${receipt.note}</td>
                                            <td class="text-center">
                                                <%-- ✅ NÚT BẤM TÁI SỬ DỤNG LOGIC --%>
                                                <button type="button" class="btn btn-sm btn-info view-receipt-detail-btn" 
                                                        data-receipt-id="${receipt.receiptID}"
                                                        data-receipt-note="${receipt.note}"
                                                        data-receipt-creator="${receipt.creatorName}"
                                                        data-receipt-date="<fmt:formatDate value="${receipt.receivedDate}" pattern="dd/MM/yyyy HH:mm"/>">
                                                Chi tiết
                                                </button>
                                            </td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty receiptList}">
                                            <tr><td colspan="7" class="text-center text-muted py-4">Không tìm thấy phiếu nhập nào.</td></tr>
                                        </c:if>
                                        </tbody>
                                    </table>
                                </div>

                                <c:if test="${totalItems > 0}">
                                    <div class="d-flex justify-content-between align-items-center mt-3">
                                        <div>Hiển thị trang ${currentPage} / ${totalPages} - Tổng ${totalItems} mục</div>
                                        <nav aria-label="Page navigation">
                                            <ul class="pagination mb-0">
                                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                                    <a class="page-link" href="<c:url value='/import-receipts/list?page=${currentPage - 1}&search=${searchTerm}'/>">&laquo;</a>
                                                </li>
                                                <c:forEach begin="1" end="${totalPages}" var="i">
                                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                                        <a class="page-link" href="<c:url value='/import-receipts/list?page=${i}&search=${searchTerm}'/>">${i}</a>
                                                    </li>
                                                </c:forEach>
                                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                                    <a class="page-link" href="<c:url value='/import-receipts/list?page=${currentPage + 1}&search=${searchTerm}'/>">&raquo;</a>
                                                </li>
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

        <div class="modal fade" id="receiptDetailModal" tabindex="-1" role="dialog" aria-labelledby="receiptDetailModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg" role="document">
                <div class="modal-content">
                    <div class="modal-header bg-info text-white">
                        <h5 class="modal-title" id="receiptDetailModalLabel">
                            🧾 Chi tiết Phiếu nhập #<span id="modalReceiptId"></span>
                        </h5>
                        <button type="button" class="close text-white" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body">
                        <div class="row mb-3">
                            <div class="col-md-6"><strong>Ngày nhập:</strong> <span id="modalReceiptDate"></span></div>
                            <div class="col-md-6"><strong>Người tạo:</strong> <span id="modalReceiptCreator"></span></div>
                            <div class="col-12 mt-2"><strong>Ghi chú:</strong> <span id="modalReceiptNote" class="text-muted"></span></div>
                        </div>
                        <h6 class="mt-3">Chi tiết hàng đã nhận:</h6>
                        <div class="table-responsive">
                            <table class="table table-sm table-bordered">
                                <thead class="thead-light">
                                    <tr>
                                        <th>Nguyên vật liệu</th>
                                        <th class="text-right">Số lượng nhận</th>
                                        <th>Mã lô</th>
                                        <th>Hạn sử dụng</th>
                                    </tr>
                                </thead>
                                <tbody id="receiptModalTableBody">
                                    <%-- JavaScript sẽ điền dữ liệu vào đây --%>
                                </tbody>
                            </table>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-dismiss="modal">Đóng</button>
                    </div>
                </div>
            </div>
        </div>

        <jsp:include page="../common/js.jsp"/>

        <script>
            $(document).ready(function () {

                // Hàm helper để đổi "YYYY-MM-DD" thành "DD/MM/YYYY"
                function formatDisplayDate(isoDate) {
                    if (!isoDate)
                        return '—';
                    try {
                        const parts = isoDate.split('-');
                        return parts[2] + '/' + parts[1] + '/' + parts[0];
                    } catch (e) {
                        return isoDate;
                    }
                }

                // Gắn sự kiện click cho nút "Chi tiết"
                $(document).on('click', '.view-receipt-detail-btn', function () {
                    const receiptId = $(this).data('receipt-id');
                    const receiptNote = $(this).data('receipt-note');
                    const receiptCreator = $(this).data('receipt-creator');
                    const receiptDate = $(this).data('receipt-date');

                    $('#modalReceiptId').text(receiptId);
                    $('#modalReceiptCreator').text(receiptCreator || '—');
                    $('#modalReceiptDate').text(receiptDate || '—');
                    $('#modalReceiptNote').text(receiptNote || '—');

                    var loadingHtml = '<tr><td colspan="4" class="text-center py-4"><div class="spinner-border spinner-border-sm text-primary" role="status"></div></td></tr>';
                    $('#receiptModalTableBody').html(loadingHtml);

                    $('#receiptDetailModal').modal('show');

                    $.ajax({
                        url: '<c:url value="/api/receipt-detail"/>', // Gọi API Servlet đã có
                        method: 'GET',
                        data: {receiptId: receiptId},

                        success: function (detailsList) {
                            let html = '';
                            if (!detailsList || detailsList.length === 0) {
                                html = '<tr><td colspan="4" class="text-center text-muted py-4">Không có mặt hàng.</td></tr>';
                            } else {
                                detailsList.forEach(function (item) {
                                    html += '<tr>';
                                    html += '<td><strong>' + (item.ingredientName || 'N/A') + '</strong></td>';
                                    html += '<td class="text-right">' + (item.receivedQuantity || 0) + '</td>';
                                    html += '<td>' + (item.batchCode || '—') + '</td>';
                                    html += '<td>' + (item.expiryDate ? formatDisplayDate(item.expiryDate) : '—') + '</td>';
                                    html += '</tr>';
                                });
                            }
                            $('#receiptModalTableBody').html(html);
                        },
                        error: function () {
                            var errorHtml = '<tr><td colspan="4" class="text-center text-danger py-4">Lỗi khi tải dữ liệu.</td></tr>';
                            $('#receiptModalTableBody').html(errorHtml);
                        }
                    });
                });
            });
        </script>
    </body>
</html>
