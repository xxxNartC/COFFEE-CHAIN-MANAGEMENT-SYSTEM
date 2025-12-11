<%--
    Document   : po-details-update.jsp
    Description: Trang chi tiết/cập nhật PO với 2 Tab
                 (Tab 2: Lịch sử nhập kho & Modal tạo phiếu nhập)
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <title>Chi tiết ĐNH - PO-${po.purchaseOrderID}</title>
        <jsp:include page="../common/css.jsp"/> 
        <style>
            #createReceiptModal .table input.form-control {
                display: inline-block !important; /* Ép nó phải hiện ra */
                width: 100% !important;           /* Ép nó rộng 100% ô chứa */
                height: auto !important;          /* Chiều cao tự động */
                opacity: 1 !important;            /* Ép nó MỞ, không bị trong suốt */
                pointer-events: auto !important;  /* Ép nó có thể click vào */
                border-radius: 4px !important;    /* HỦY BỎ hình tròn */
                background-color: #fff !important; /* HỦY BỎ nền xám */

                /* ✅ KHÔI PHỤC LẠI STYLE CHO GIỐNG form-control-sm */
                padding: 0.25rem 0.5rem !important;
                font-size: 0.875rem !important;
                line-height: 1.5 !important;
            }

            /* ✅ TÙY CHỈNH CHIỀU RỘNG TỐI THIỂU CHO TỪNG CỘT */

            /* Ô SL Nhận (number) & Đơn Giá (number) */
            #createReceiptModal .table input[type="number"] {
                min-width: 100px !important; /* Tăng lên 100px */
            }

            /* Ô Mã Lô (text) */
            #createReceiptModal .table input[type="text"] {
                min-width: 100px !important; /* Tăng lên 100px */
            }

            /* Ô Hạn sử dụng (date) */
            #createReceiptModal .table input[type="date"] {
                min-width: 140px !important; /* Rộng hơn cho ngày tháng */
            }
            /* (CSS cũ của bạn giữ nguyên) */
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
            .nav-tabs .nav-link {
                font-weight: 500;
                font-size: 15px;
                padding: 12px 24px;
            }
            .nav-tabs .nav-link.active {
                background-color: #fff;
                border-color: #dee2e6 #dee2e6 #fff;
            }

            /* ✅ CSS MỚI: Style cho modal nhập hàng */
            #createReceiptModal .modal-lg {
                max-width: 800px; /* Tăng chiều rộng modal */
            }
            input[readonly] {
                background-color: #e9ecef; /* Nền xám cho ô readonly */
                cursor: not-allowed;
            }
        </style>
    </head>
    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">

            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="po-list"/>
            </c:import>

            <div class="page-container">
                <c:import url="../common/header-bar.jsp"/>
                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                                <li class="breadcrumb-item"><a href="<c:url value='/purchase-orders/list'/>">Danh sách Đơn nhập hàng</a></li>
                                <li class="breadcrumb-item active" aria-current="page">${po.status == 'Pending' ? 'Cập nhật' : 'Chi tiết'}</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <%-- Thông báo (Alerts) --%>
                        <c:if test="${param.receipt == 'success'}">
                            <div class="alert alert-success alert-dismissible fade show">
                                <strong>Thành công!</strong> Đã tạo phiếu nhập và cập nhật tồn kho.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>
                        <c:if test="${param.error == 'duplicate_item'}">
                            <div class="alert alert-warning">
                                🔸 Nguyên vật liệu này đã có trong đơn. Vui lòng chỉnh sửa số lượng thay vì thêm mới.
                            </div>
                        </c:if>
                        <c:if test="${param.error == 'receipt_failed'}">
                            <div class="alert alert-danger alert-dismissible fade show">
                                <strong>Lỗi nhập kho!</strong> ${param.msg} <%-- Hiển thị thông báo lỗi (VD: Số lượng vượt quá) --%>
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>

                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h3">${po.status == 'Pending' ? 'Cập nhật' : 'Chi tiết'} cho ĐNH #${po.purchaseOrderID}</h2>
                            <a href="<c:url value='/purchase-orders/list'/>" class="btn btn-sm btn-secondary">Quay lại danh sách</a>
                        </div>


                        <ul class="nav nav-tabs" id="poTabs" role="tablist">
                            <li class="nav-item">
                                <%-- Dùng data-toggle="tab" và href="#id" để kích hoạt tab JS của Bootstrap --%>
                                <a class="nav-link ${empty param.tab || param.tab == 'detail' ? 'active' : ''}" 
                                   id="detail-tab" data-toggle="tab" href="#detail-content" role="tab">
                                    Thông tin đơn hàng
                                </a>
                            </li>
                            <%-- TAB2 --%>
                            <li class="nav-item">
                                <a class="nav-link ${param.tab == 'stock' ? 'active' : ''}" 
                                   id="stock-tab" data-toggle="tab" href="#stock-content" role="tab">
                                    Lịch sử nhập kho
                                </a>
                            </li>
                        </ul>

                        <div class="tab-content mt-3" id="poTabContent">

                            <div class="tab-pane fade ${empty param.tab || param.tab == 'detail' ? 'show active' : ''}" 
                                 id="detail-content" role="tabpanel">

                                <form action="<c:url value='/purchase-orders/update'/>" method="POST" id="poForm">
                                    <input type="hidden" name="poId" value="${po.purchaseOrderID}">

                                    <%-- Card thông tin chung (Nhà CC, Ngày giao, Trạng thái...) --%>
                                    <div class="card">
                                        <div class="card-body">

                                            <div class="row">
                                                <div class="col-md-8">
                                                    <div class="form-row">
                                                        <div class="form-group col-md-6">
                                                            <label>Nhà cung cấp</label>
                                                            <c:choose>
                                                                <c:when test="${po.status == 'Pending'}">
                                                                    <select name="supplierId" class="form-control">
                                                                        <c:forEach var="supplier" items="${supplierList}">
                                                                            <option value="${supplier.supplierID}" ${po.supplierID == supplier.supplierID ? 'selected' : ''}>${supplier.supplierName}</option>
                                                                        </c:forEach>
                                                                    </select>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <p class="form-control-plaintext"><strong>${po.supplierName}</strong></p>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                        </div>

                                                        <div class="form-group col-md-6">
                                                            <label>Ngày giao hàng dự kiến</label>
                                                            <c:choose>
                                                                <c:when test="${po.status == 'Pending'}">
                                                                    <c:choose>
                                                                        <c:when test="${not empty po.expectedDeliveryDate}">
                                                                            <input type="date" name="expectedDate" id="expectedDate" class="form-control" 
                                                                                   value="<fmt:formatDate value='${po.expectedDeliveryDate}' pattern='yyyy-MM-dd' />">
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <input type="date" name="expectedDate" id="expectedDate" class="form-control" value="">
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <c:choose>
                                                                        <c:when test="${not empty po.expectedDeliveryDate}">
                                                                            <p class="form-control-plaintext">
                                                                                <fmt:formatDate value="${po.expectedDeliveryDate}" pattern="dd/MM/yyyy" />
                                                                            </p>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <p class="form-control-plaintext text-muted">Chưa xác định</p>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>

                                                    </div>
                                                    <div class="form-row">
                                                        <div class="form-group col-md-6">
                                                            <label>Ngày tạo</label>
                                                            <p class="form-control-plaintext"><fmt:formatDate value="${po.orderDate}" pattern="dd/MM/yyyy HH:mm" /></p>
                                                        </div>
                                                        <div class="form-group col-md-6">
                                                            <label>Người tạo</label>
                                                            <p class="form-control-plaintext">${po.creatorName}</p>
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="col-md-4">
                                                    <div class="form-group">
                                                        <label>Trạng thái</label>
                                                        <p>
                                                            <c:choose>
                                                                <c:when test="${po.status == 'Pending'}"><span class="badge badge-warning">Chờ duyệt</span></c:when>
                                                                <c:when test="${po.status == 'Approved'}"><span class="badge badge-success">Đã duyệt</span></c:when>
                                                                <c:when test="${po.status == 'Completed'}"><span class="badge badge-primary">Hoàn thành</span></c:when>
                                                                <c:otherwise><span class="badge badge-secondary">${po.status}</span></c:otherwise>
                                                            </c:choose>
                                                        </p>
                                                    </div>
                                                    <div class="form-group">
                                                        <label>Tổng tiền</label>
                                                        <h4 class="text-primary">
                                                            <fmt:formatNumber value="${po.totalAmount}" pattern="#,##0 ₫"/>
                                                        </h4>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <%-- Card danh sách sản phẩm --%>
                                    <div class="card mt-4">
                                        <div class="card-body">
                                            <h5 class="card-title">Sản phẩm đặt hàng</h5>
                                            <div class="table-responsive">

                                                <table class="table">
                                                    <thead>
                                                        <tr>
                                                            <th>Nguyên vật liệu / Sản phẩm</th>
                                                            <th class="text-right" style="width: 15%;">Số lượng</th>
                                                            <th class="text-right" style="width: 15%;">Đơn giá</th>
                                                            <th class="text-right" style="width: 15%;">Thành tiền</th>
                                                                <c:if test="${po.status == 'Pending'}">
                                                                <th style="width: 5%;"></th>
                                                                </c:if>
                                                        </tr>
                                                    </thead>
                                                    <tbody id="itemsBody">
                                                        <c:forEach var="item" items="${po.items}">
                                                            <tr class="item-row">
                                                                <td>${item.ingredientName}</td>
                                                                <td class="text-right">
                                                                    <c:if test="${po.status == 'Pending'}">
                                                                        <input type="number" step="1" min="0" max="1000" name="quantity_${item.ingredientID}" class="form-control form-control-sm text-right quantity-input" value="${item.quantity}">
                                                                    </c:if>
                                                                    <c:if test="${po.status != 'Pending'}">
                                                                        <fmt:formatNumber value="${item.quantity}" minFractionDigits="2"/>
                                                                    </c:if>
                                                                </td>
                                                                <td class="text-right">
                                                                    <c:if test="${po.status == 'Pending'}">
                                                                        <input type="number" step="0.01" min="0" max="1000000" name="price_${item.ingredientID}" class="form-control form-control-sm text-right price-input" value="${item.pricePerUnit}">
                                                                    </c:if>
                                                                    <c:if test="${po.status != 'Pending'}">
                                                                        <fmt:formatNumber value="${item.pricePerUnit}" pattern="#,##0 ₫"/>
                                                                    </c:if>
                                                                </td>
                                                                <td class="text-right">
                                                                    <strong class="subtotal-display"><fmt:formatNumber value="${item.quantity * item.pricePerUnit}" pattern="#,##0 ₫"/></strong>
                                                                </td>
                                                                <c:if test="${po.status == 'Pending'}">
                                                                    <td class="text-center">
                                                                        <button type="button" class="btn btn-sm btn-danger remove-item-btn">&times;</button>
                                                                    </td>
                                                                </c:if>
                                                            </tr>
                                                        </c:forEach>
                                                    </tbody>
                                                </table>
                                            </div>
                                            <c:if test="${po.status == 'Pending'}">
                                                <button type="button" class="btn btn-light" id="addItemBtn">
                                                    <i class="material-icons-outlined">add</i> Thêm sản phẩm
                                                </button>
                                            </c:if>
                                        </div>
                                    </div>

                                    <%-- Nút Lưu thay đổi (chỉ cho Tab 1) --%>
                                    <c:if test="${po.status == 'Pending'}">
                                        <div class="mt-4 text-right">
                                            <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
                                        </div>
                                    </c:if>
                                </form>

                            </div>

                            <%-- TAB2 --%>
                            <div class="tab-pane fade ${param.tab == 'stock' ? 'show active' : ''}" 
                                 id="stock-content" role="tabpanel">

                                <div class="d-flex justify-content-between align-items-center mb-3">
                                    <h5 class="card-title">Lịch sử các lần nhập hàng</h5>
                                    <%-- Mở Phiếu nhập hàng. Chỉ hiện khi PO đã duyệt VÀ chưa hoàn thành --%>
                                    <c:if test="${po.status == 'Approved' && po.receivedStatus != 'Fully Received'}">
                                        <button type="button" class="btn btn-success" data-toggle="modal" data-target="#createReceiptModal">
                                            <i class="material-icons-outlined" style="font-size: 18px;">add</i> Thêm Phiếu nhập hàng
                                        </button>
                                    </c:if>
                                </div>

                                <div class="card">
                                    <div class="card-body">
                                        <%-- Thay thế bảng 'progressList' bằng 'receiptList' (danh sách các phiếu nhập) --%>
                                        <div class="table-responsive">
                                            <table class="table table-hover">
                                                <thead class="thead-light">
                                                    <tr>
                                                        <th>Ngày nhập</th>
                                                        <th>Người tạo</th>
                                                        <th>Trạng thái</th>
                                                        <th>Ghi chú</th>
                                                        <th class="text-center">Hành động</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <%-- Dùng JSTL lặp qua receiptList Controller gửi --%>
                                                    <c:forEach var="receipt" items="${receiptList}">
                                                        <tr>
                                                            <td><fmt:formatDate value="${receipt.receivedDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                            <td>${receipt.creatorName}</td>
                                                            <td>
                                                                <c:if test="${receipt.status == 'Approved'}"><span class="badge badge-success">Đã nhập kho</span></c:if>
                                                                <c:if test="${receipt.status != 'Approved'}"><span class="badge badge-secondary">${receipt.status}</span></c:if>
                                                                </td>
                                                                <td>${receipt.note}</td>
                                                            <td class="text-center">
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
                                                        <tr><td colspan="5" class="text-center text-muted py-4">Chưa có phiếu nhập nào.</td></tr>
                                                    </c:if>
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>
                                </div>

                                <%-- GIỮ LẠI: Bảng tiến độ tổng (progressList) vì nó vẫn hữu ích --%>
                                <div class="card mt-4">
                                    <div class="card-body">
                                        <h5 class="card-title">📦 Tiến độ nhập hàng (Tổng hợp)</h5>
                                        <c:if test="${empty progressList}">
                                            <div class="alert alert-info">Chưa có lịch sử nhập hàng nào.</div>
                                        </c:if>
                                        <c:if test="${not empty progressList}">
                                            <div class="table-responsive">

                                                <table class="table table-hover">
                                                    <thead class="thead-light">
                                                        <tr>
                                                            <th>Nguyên vật liệu</th>
                                                            <th class="text-right">Số lượng đặt</th>
                                                            <th class="text-right">Đã nhập</th>
                                                            <th>Trạng thái</th>
                                                            <th>Ngày nhập gần nhất</th>
                                                            <th>Người xác nhận</th>
                                                            <th class="text-center">Hành động</th>
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <c:forEach var="progress" items="${progressList}">
                                                            <tr>
                                                                <td><strong>${progress.ingredientName}</strong></td>
                                                                <td class="text-right">
                                                                    <fmt:formatNumber value="${progress.orderedQuantity}" minFractionDigits="2"/> 
                                                                    ${progress.unitName}
                                                                </td>
                                                                <td class="text-right">
                                                                    <fmt:formatNumber value="${progress.receivedQuantity}" minFractionDigits="2"/> 
                                                                    ${progress.unitName}
                                                                </td>
                                                                <td>
                                                                    <c:choose>
                                                                        <c:when test="${progress.status == 'Chưa nhập'}"><span class="badge badge-secondary">⚪ ${progress.status}</span></c:when>
                                                                        <c:when test="${progress.status == 'Đang giao hàng'}"><span class="badge badge-warning">🔸 ${progress.status}</span></c:when>
                                                                        <c:when test="${progress.status == 'Đã nhập đủ'}"><span class="badge badge-success">✅ ${progress.status}</span></c:when>
                                                                        <c:otherwise><span class="badge badge-info">${progress.status}</span></c:otherwise>
                                                                    </c:choose>
                                                                </td>
                                                                <td>
                                                                    <c:choose>
                                                                        <c:when test="${not empty progress.lastReceivedDate}"><fmt:formatDate value="${progress.lastReceivedDate}" pattern="dd/MM/yyyy HH:mm"/></c:when>
                                                                        <c:otherwise><span class="text-muted">—</span></c:otherwise>
                                                                    </c:choose>
                                                                </td>
                                                                <td>
                                                                    <c:choose>
                                                                        <c:when test="${not empty progress.lastReceivedBy}">${progress.lastReceivedBy}</c:when>
                                                                        <c:otherwise><span class="text-muted">—</span></c:otherwise>
                                                                    </c:choose>
                                                                </td>
                                                                <td class="text-center">
                                                                    <button type="button" 
                                                                            class="btn btn-sm btn-info view-detail-btn"
                                                                            data-po-id="${po.purchaseOrderID}"
                                                                            data-ingredient-id="${progress.ingredientID}"
                                                                            data-ingredient-name="${progress.ingredientName}">
                                                                        🔍 Xem chi tiết
                                                                    </button>
                                                                </td>
                                                            </tr>
                                                        </c:forEach>
                                                    </tbody>
                                                </table>
                                            </div>
                                        </c:if>
                                    </div>
                                </div>

                            </div>
                        </div>


                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="stockDetailModal" tabindex="-1" role="dialog" aria-labelledby="stockDetailModalLabel" aria-hidden="true">

            <div class="modal-dialog modal-lg" role="document">
                <div class="modal-content">
                    <div class="modal-header bg-primary text-white">
                        <h5 class="modal-title" id="stockDetailModalLabel">
                            Chi tiết nhập kho: <span id="modalIngredientName"></span>
                        </h5>
                        <button type="button" class="close text-white" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body">
                        <div id="modalContent">
                            <div class="text-center py-5">
                                <div class="spinner-border text-primary" role="status">
                                    <span class="sr-only">Đang tải...</span>
                                </div>
                                <p class="mt-2 text-muted">Đang tải dữ liệu...</p>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-dismiss="modal">Đóng</button>
                    </div>
                </div>
            </div>
        </div>

        <%-- Phiếu nhập hàng--%>                    
        <div class="modal fade" id="createReceiptModal" tabindex="-1" role="dialog" aria-labelledby="createReceiptModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg" role="document">
                <div class="modal-content">

                    <form action="<c:url value='/receipts/create'/>" method="POST">
                        <input type="hidden" name="poId" value="${po.purchaseOrderID}">

                        <div class="modal-header bg-success text-white">
                            <h5 class="modal-title" id="createReceiptModalLabel">
                                <i class="material-icons-outlined">inventory</i> Thêm Phiếu Nhập Kho (PO #${po.purchaseOrderID})
                            </h5>
                            <button type="button" class="close text-white" data-dismiss="modal" aria-label="Close">
                                <span aria-hidden="true">&times;</span>
                            </button>
                        </div>

                        <div class="modal-body">
                            <div class="row">
                                <div class="form-group col-md-6">
                                    <label for="receivedDate">Ngày nhập (*)</label>
                                    <%-- Thêm ô ngày nhập theo yêu cầu BA --%>
                                    <input type="date" name="receivedDate" id="modalReceivedDate" class="form-control" required>
                                </div>
                                <div class="form-group col-md-6">
                                    <label for="invoiceNumber">Số hóa đơn (Nếu có)</label>
                                    <input type="text" name="invoiceNumber" class="form-control" placeholder="VD: INV-12345">
                                </div>
                            </div>
                            <div class="form-group">
                                <label for="note">Ghi chú</label>
                                <textarea name="note" class="form-control" rows="2" placeholder="Ghi chú thêm..."></textarea>
                            </div>

                            <h6 class="mt-3">Chi tiết hàng nhận:</h6>
                            <div class="table-responsive">
                                <table class="table table-sm">
                                    <thead class="thead-light">
                                        <tr>
                                            <th>Nguyên vật liệu</th>
                                            <th class="text-right" style="width: 15%;">SL Đặt</th>
                                            <th class="text-center" style="width: 15%;">SL Nhận (*)</th>
                                            <th class="text-center" style="width: 15%;">Đơn giá (*)</th>
                                            <th style="width: 15%;">Mã lô</th>
                                            <th style="width: 15%;">Hạn sử dụng</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <%-- Dùng po.items (đã có sẵn) để tạo form --%>
                                        <c:forEach var="item" items="${po.items}">
                                            <tr>
                                                <td>
                                                    <strong>${item.ingredientName}</strong>
                                                    <input type="hidden" name="ingredientId" value="${item.ingredientID}">
                                                </td>
                                                <td class="text-right">${item.quantity}</td>
                                                <td>
                                                    <%-- ✅ BỎ readonly, THÊM min=0. 
                                                         Controller sẽ đọc name="receivedQty_..." --%>
                                                    <input type="number" name="receivedQty_${item.ingredientID}" 
                                                           class="form-control form-control-sm text-right"
                                                           value="0" min="0" max="${item.quantity}" step="1" required> 
                                                    <%-- TODO: max="${item.quantity}" cần logic tính số lượng CÒN LẠI --%>
                                                </td>
                                                <td>
                                                    <%-- Giữ readonly cho đơn giá, nhưng vẫn gửi đi --%>
                                                    <input type="number" name="unitPrice_${item.ingredientID}" 
                                                           class="form-control form-control-sm text-right"
                                                           value="${item.pricePerUnit}" step="1000" required readonly>
                                                </td>
                                                <td>
                                                    <input type="text" name="batchCode_${item.ingredientID}" class="form-control form-control-sm" required>
                                                </td>
                                                <td>
                                                    <input type="date" name="expiryDate_${item.ingredientID}" name="expectedDate" class="form-control form-control-sm expiry-date-input" required>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-dismiss="modal">Hủy</button>
                            <button type="submit" class="btn btn-success">Lưu Phiếu nhập</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
        <%-- Chi tiết Phiếu nhập --%>       
        <div class="modal fade" id="receiptDetailModal" tabindex="-1" role="dialog" aria-labelledby="receiptDetailModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg" role="document">
                <div class="modal-content">
                    <div class="modal-header bg-info text-white">
                        <h5 class="modal-title" id="receiptDetailModalLabel">
                            Chi tiết Phiếu nhập #<span id="modalReceiptId"></span>
                        </h5>
                        <button type="button" class="close text-white" data-dismiss="modal" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <div class="modal-body">
                        <%-- Thông tin chung của phiếu --%>
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <strong>Ngày nhập:</strong> <span id="modalReceiptDate"></span>
                            </div>
                            <div class="col-md-6">
                                <strong>Người tạo:</strong> <span id="modalReceiptCreator"></span>
                            </div>
                            <div class="col-12 mt-2">
                                <strong>Ghi chú:</strong> <span id="modalReceiptNote" class="text-muted"></span>
                            </div>
                        </div>

                        <%-- Bảng chi tiết các mặt hàng đã nhập --%>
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
                                    <tr>
                                        <td colspan="4" class="text-center py-4">
                                            <div class="spinner-border spinner-border-sm text-primary" role="status">
                                                <span class="sr-only">Đang tải...</span>
                                            </div>
                                        </td>
                                    </tr>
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

        <c:if test="${po.status == 'Pending' && (empty param.tab || param.tab == 'detail')}">
            <script>
                $(document).ready(function () {

                function formatCurrency(number) {
                return new Intl.NumberFormat('vi-VN', {style: 'currency', currency: 'VND'}).format(number);
                }

                var newRowTemplate = `
                        <tr class="item-row">
                            <td>
                                <select name="ingredientId" class="form-control form-control-sm ingredient-select" required>
                                    <option value="">-- Chọn Nguyên vật liệu --</option>
                <c:forEach var="ing" items="${ingredientList}">
                                    <option value="${ing.ingredientID}">${ing.ingredientName}</option>
                </c:forEach>
                                </select>
                            </td>
                            <td class="text-right">
                                <input type="number" name="quantity" class="form-control form-control-sm text-right quantity-input" 
                                       value="1" step="0.01" min="0.01" max="1000" required>
                            </td>
                            <td class="text-right">
                                <input type="number" step="100" name="pricePerUnit" 
                                       class="form-control form-control-sm text-right price-input" 
                                       value="0" min="0" max="10000000" required>
                            </td>
                            <td class="text-right">
                                <strong class="subtotal-display">0 ₫</strong>
                            </td>
                            <td class="text-center">
                                <button type="button" class="btn btn-sm btn-danger remove-item-btn">&times;</button>
                            </td>
                        </tr>
                    `;
                $('#addItemBtn').on('click', function () {
                var currentRowCount = $('#itemsBody .item-row').length;
                if (currentRowCount >= 10) {
                alert('Một đơn hàng chỉ có thể thêm tối đa 10 loại nguyên vật liệu.');
                return; // Dừng, không thêm nữa
                }
                $('#itemsBody').append(newRowTemplate);
                });
                $(document).on('click', '.remove-item-btn', function () {
                if ($('.item-row').length > 1) {
                $(this).closest('tr').remove();
                } else {
                alert('Không thể xóa sản phẩm cuối cùng. Một Đơn nhập hàng phải có ít nhất một sản phẩm.');
                }
                });
                $(document).on('input', '.quantity-input, .price-input', function () {
                var row = $(this).closest('tr');
                var qty = parseFloat(row.find('.quantity-input').val()) || 0;
                var price = parseFloat(row.find('.price-input').val()) || 0;
                var subtotal = qty * price;
                row.find('.subtotal-display').text(formatCurrency(subtotal));
                });
                $('#poForm').on('submit', function (e) {
                //KIỂM TRA SỐ LƯỢNG DÒNG:
                var itemCount = $('.item-row').length;
                if (itemCount === 0) {
                e.preventDefault();
                alert('Vui lòng thêm ít nhất một sản phẩm vào Đơn nhập hàng.');
                return false;
                }

                // --- ✅ LOGIC KIỂM TRA TRÙNG LẶP MỚI ---
                var ingredients = [];
                var hasDuplicate = false;
                // Bước 1: Lấy ID từ các dòng CŨ (đã có, render bằng JSTL)
                // Chúng ta tìm các input số lượng có name="quantity_..."
                $('#itemsBody').find('input.quantity-input').each(function () {
                var name = $(this).attr('name'); // Ví dụ: "quantity_5"

                // Chỉ xử lý các input có name theo pattern
                if (name && name.startsWith('quantity_')) {
                var id = name.substring(9); // Lấy "5"

                if (ingredients.includes(id)) { // Kiểm tra xem ID này đã có chưa
                hasDuplicate = true;
                return false; // Dừng vòng lặp .each
                }
                ingredients.push(id); // Thêm ID vào danh sách
                }
                });
                // Bước 2: Lấy ID từ các dòng MỚI (thêm bằng JS, dùng <select>)
                if (!hasDuplicate) { // Chỉ chạy nếu chưa phát hiện trùng
                $('.ingredient-select').each(function () {
                var val = $(this).val(); // Lấy ID từ dropdown
                if (val) {
                if (ingredients.includes(val)) { // So sánh với mảng 'ingredients'
                hasDuplicate = true;
                return false; // Dừng vòng lặp .each
                }
                ingredients.push(val); // Thêm ID vào danh sách
                }
                });
                }

                // Bước 3: Kiểm tra kết quả
                if (hasDuplicate) {
                e.preventDefault(); // Ngăn form gửi đi
                alert('Không thể thêm cùng một nguyên vật liệu nhiều lần. Vui lòng xóa các mục trùng lặp.');
                return false; // Dừng
                }
                // --- ✅ KẾT THÚC LOGIC KIỂM TRA TRÙNG ---

                $('.item-row').each(function () {
                const row = $(this);
                const select = row.find('.ingredient-select'); // Tìm dropdown trong dòng
                const selectedId = select.val(); // Lấy ID

                if (selectedId && select.attr('name') === 'ingredientId') {
                select.attr('name', 'new_ingredient_' + selectedId);
                row.find('.quantity-input').attr('name', 'quantity_' + selectedId);
                row.find('.price-input').attr('name', 'price_' + selectedId);
                }
                });
                return true;
                });
                });
            </script>
        </c:if>

        <c:if test="${param.tab == 'stock' || not empty receiptList}">
            <script>
                $(document).ready(function () {

                // ===================================================================
                // HÀM HELPER CHUNG
                // ===================================================================

                // Hàm helper để đổi "YYYY-MM-DD" thành "DD/MM/YYYY"
                function formatDisplayDate(dateString) {
                                    if (!dateString) return '—';
                                    try {
                                        // Thử chuyển đổi chuỗi (bất kể là "YYYY-MM-DD" hay "thg 10 31, 2025")
                                        // thành một đối tượng Date của JavaScript
                                        var dateObj = new Date(dateString);
                        
                                        // Lấy ngày, tháng, năm
                                        var day = String(dateObj.getDate()).padStart(2, '0');
                                        var month = String(dateObj.getMonth() + 1).padStart(2, '0'); // Tháng (0-11) nên +1
                                        var year = dateObj.getFullYear();
                        
                                        // Kiểm tra xem có hợp lệ không (tránh lỗi "NaN/NaN/NaN")
                                        if (isNaN(day)) {
                return dateString; // Trả về chuỗi gốc nếu không hiểu
                }

                                        return day + '/' + month + '/' + year;
                                    } catch (e) {
                                        return dateString; // Trả về nguyên bản nếu lỗi
                                    }
                                }

                // ===================================================================
                // LOGIC 1: Nút "🔍 Xem chi tiết" (Bảng Tiến độ tổng hợp)
                // ===================================================================

                // Gắn sự kiện click cho nút "🔍 Xem chi tiết" (của bảng Progress)
                $('.view-detail-btn').on('click', function () {
                const poId = $(this).data('po-id');
                const ingredientId = $(this).data('ingredient-id');
                const ingredientName = $(this).data('ingredient-name');
                $('#modalIngredientName').text(ingredientName);
                $('#modalContent').html(`
                            <div class="text-center py-5">
                                <div class="spinner-border text-primary" role="status">
                                    <span class="sr-only">Đang tải...</span>
                                </div>
                                <p class="mt-2 text-muted">Đang tải dữ liệu...</p>
                            </div>
                        `);
                $('#stockDetailModal').modal('show');
                $.ajax({
                url: '<c:url value="/api/stock-detail"/>',
                        method: 'GET',
                        data: {poId: poId, ingredientId: ingredientId},
                        success: function (data) {
                        renderStockDetail(data); // Gọi hàm render 1
                        },
                        error: function (xhr, status, error) {
                        $('#modalContent').html(`
                                    <div class="alert alert-danger">
                                        <i class="material-icons-outlined">error</i>
                                        Không thể tải dữ liệu. Vui lòng thử lại sau.
                                    </div>
                                `);
                        }
                });
                });
                // Hàm render cho Modal 1 (stockDetailModal)
                function renderStockDetail(historyList) {
                if (!historyList || historyList.length === 0) {
                $('#modalContent').html(`
                                <div class="alert alert-info">
                                    <i class="material-icons-outlined">info</i>
                                    Chưa có lịch sử nhập kho cho nguyên vật liệu này.
                                </div>
                            `);
                return;
                }

                let html = '<div class="table-responsive"><table class="table table-sm table-bordered">';
                html += '<thead class="thead-light"><tr>';
                html += '<th>Ngày nhập</th>';
                html += '<th class="text-right">Số lượng</th>';
                html += '<th>Mã lô</th>';
                html += '<th>Người nhập</th>';
                html += '<th>Ghi chú</th>';
                html += '</tr></thead><tbody>';
                historyList.forEach(function (item) {
                html += '<tr>';
                html += '<td>' + (item.receivedDate || '—') + '</td>';
                html += '<td class="text-right text-success"><strong>+' + item.receivedQuantity + '</strong></td>';
                html += '<td>' + (item.batchCode || '—') + '</td>';
                html += '<td>' + (item.receivedByName || '—') + '</td>';
                html += '<td>' + (item.note || '—') + '</td>';
                html += '</tr>';
                });
                html += '</tbody></table></div>';
                $('#modalContent').html(html);
                }


                // ===================================================================
                // LOGIC 2: Nút "Chi tiết" (Bảng Lịch sử phiếu nhập)
                // ===================================================================

                // Gắn sự kiện click cho nút "Chi tiết" (của bảng Receipt)
                $(document).on('click', '.view-receipt-detail-btn', function () {
                // 1. Lấy dữ liệu từ data-* attributes của nút
                const receiptId = $(this).data('receipt-id');
                const receiptNote = $(this).data('receipt-note');
                const receiptCreator = $(this).data('receipt-creator');
                const receiptDate = $(this).data('receipt-date');
                // 2. Điền thông tin cơ bản vào Modal
                $('#modalReceiptId').text(receiptId);
                $('#modalReceiptCreator').text(receiptCreator || '—');
                $('#modalReceiptDate').text(receiptDate || '—');
                $('#modalReceiptNote').text(receiptNote || '—');
                // 3. Hiển thị trạng thái "Loading..." cho bảng
                var loadingHtml = '<tr><td colspan="4" class="text-center py-4"><div class="spinner-border spinner-border-sm text-primary" role="status"></div><span class="ml-2 text-muted">Đang tải chi tiết...</span></td></tr>';
                $('#receiptModalTableBody').html(loadingHtml);
                // 4. Mở Modal
                $('#receiptDetailModal').modal('show');
                // 5. Gọi API (AJAX) để lấy chi tiết mặt hàng
                $.ajax({
                url: '<c:url value="/api/receipt-detail"/>', // Gọi API Servlet mới
                        method: 'GET',
                        data: { receiptId: receiptId }, // Gửi receiptId lên

                        success: function (detailsList) {
                        renderReceiptDetail(detailsList); // Gọi hàm render 2
                        },
                        error: function () {
                        var errorHtml = '<tr><td colspan="4" class="text-center text-danger py-4"><i class="material-icons-outlined">error</i> Lỗi khi tải dữ liệu.</td></tr>';
                        $('#receiptModalTableBody').html(errorHtml);
                        }
                });
                });
                // Hàm render cho Modal 2 (receiptDetailModal)
                function renderReceiptDetail(detailsList) {
                let html = '';
                if (!detailsList || detailsList.length === 0) {
                html = '<tr><td colspan="4" class="text-center text-muted py-4">Không có mặt hàng nào trong phiếu nhập này.</td></tr>';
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
                }

                }); // <-- Đóng $(document).ready
            </script>
        </c:if>

        <script>
            $(document).ready(function () {
            // Set min date cho ô ngày dự kiến (Tab 1)
            var today = new Date().toISOString().split('T')[0];
            var expectedDateInput = $('#expectedDate');
            if (expectedDateInput.length) {
            expectedDateInput.attr('min', today);
            }

            // Set default value và min date cho ô ngày nhập (Modal Tab 2)
            var modalReceivedDateInput = $('#modalReceivedDate');
            if (modalReceivedDateInput.length) {
            modalReceivedDateInput.val(today);
            // Quyết định: Cho phép nhập lùi ngày, không set min. Nếu cần, mở lại dòng dưới.
            modalReceivedDateInput.attr('min', today);
            }

            $('.expiry-date-input').attr('min', today);
            // Kích hoạt tab dựa trên URL (quan trọng)
            var urlParams = new URLSearchParams(window.location.search);
            var tab = urlParams.get('tab');
            // Nếu có param ?receipt=success, tự động nhảy sang tab stock
            if (urlParams.get('receipt') === 'success') {
            tab = 'stock';
            }

            if (tab === 'stock') {
            $('#stock-tab').tab('show');
            } else {
            $('#detail-tab').tab('show');
            }

            // Xóa query param khỏi URL sau khi đã xử lý (để F5 không bị ảnh hưởng)
            // (Chỉ xóa param 'receipt' và 'error' để 'tab' vẫn hoạt động nếu F5)
            if (urlParams.has('receipt') || urlParams.has('error')) {
            var newUrl = window.location.pathname + '?id=${po.purchaseOrderID}';
            if (tab) {
            newUrl += '&tab=' + tab;
            }
            window.history.replaceState({}, document.title, newUrl);
            }
            });
        </script>

        <%-- Bỏ file js.jsp đi vì đã include các script JQuery/Bootstrap ở trên --%>

    </body>
</html>