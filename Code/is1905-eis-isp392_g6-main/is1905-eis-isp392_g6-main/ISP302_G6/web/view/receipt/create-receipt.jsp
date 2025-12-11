<%--
    Document    : create-receipt.jsp
    Description : Trang tạo Phiếu Nhập Kho (đã khóa các trường không cần thiết).
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <title>Tạo Phiếu Nhập Kho - PO-${po.purchaseOrderID}</title>
        <jsp:include page="../common/css.jsp"/>
        <style>
            /* Thêm style để các ô readonly có nền xám, dễ phân biệt */
            input[readonly] {
                background-color: #e9ecef; /* Màu nền xám nhạt của Bootstrap */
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
                        <%-- Breadcrumb --%>
                        <nav aria-label="breadcrumb">...</nav>
                    </div>

                    <div class="main-wrapper">
                        <form action="<c:url value='/receipts/create'/>" method="POST">
                            <input type="hidden" name="poId" value="${po.purchaseOrderID}">

                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h2 class="h3">Tạo Phiếu Nhập Kho cho Đơn hàng #${po.purchaseOrderID}</h2>
                                <div>
                                    <a href="<c:url value='/purchase-orders/update?id=${po.purchaseOrderID}'/>" class="btn btn-secondary">Hủy</a>
                                    <button type="submit" class="btn btn-success">
                                        <i class="material-icons-outlined" style="font-size: 18px;">check_circle</i> Xác nhận Nhập kho
                                    </button>
                                </div>
                            </div>

                            <div class="card">
                                <div class="card-body">
                                    <div class="row">
                                        <div class="form-group col-md-4">
                                            <label>Nhà cung cấp</label>
                                            <p class="form-control-plaintext"><strong>${po.supplierName}</strong></p>
                                        </div>
                                        <div class="form-group col-md-4">
                                            <!--                                            <label for="invoiceNumber">Số hóa đơn (Nếu có)</label>
                                                                                        <input type="text" class="form-control" id="invoiceNumber" name="invoiceNumber" placeholder="VD: INV-12345">-->
                                        </div>
                                        <div class="form-group col-md-4">
                                            <label for="note">Ghi chú</label>
                                            <input type="text" class="form-control" id="note" name="note" placeholder="Ghi chú thêm...">
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div class="card mt-4">
                                <div class="card-body">
                                    <h5 class="card-title">Chi tiết các mặt hàng nhập kho</h5>
                                    <div class="table-responsive">
                                        <table class="table">
                                            <thead class="thead-light">
                                                <tr>
                                                    <th>Nguyên vật liệu</th>
                                                    <th class="text-right" style="width: 15%;">Số lượng đặt</th>
                                                    <th class="text-center" style="width: 15%;">Số lượng thực nhận</th>
                                                    <th class="text-center" style="width: 15%;">Đơn giá</th>
                                                    <th style="width: 15%;">Mã lô</th>
                                                    <th style="width: 15%;">Hạn sử dụng</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="item" items="${po.items}">
                                                    <%-- Bước 1: Tìm item tiến độ (progress) tương ứng --%>
                                                    <c:set var="progressItem" value="${null}"/>
                                                    <c:forEach var="progress" items="${progressList}">
                                                        <c:if test="${progress.ingredientID == item.ingredientID}">
                                                            <c:set var="progressItem" value="${progress}"/>
                                                        </c:if>
                                                    </c:forEach>

                                                    <%-- Bước 2: Tính toán số lượng đã nhập và số lượng còn lại --%>
                                                    <c:set var="alreadyReceived" value="${not empty progressItem ? progressItem.receivedQuantity : 0}"/>
                                                    <c:set var="remainingToReceive" value="${item.quantity - alreadyReceived}"/>

                                                    <%-- Chỉ hiển thị các dòng CÒN PHẢI NHẬP --%>
                                                    <c:if test="${remainingToReceive > 0}">
                                                        <tr>
                                                            <td>
                                                                <strong>${item.ingredientName}</strong>
                                                                <input type="hidden" name="ingredientId" value="${item.ingredientID}">
                                                            </td>
                                                            <td class="text-right">
                                                                <fmt:formatNumber value="${item.quantity}" minFractionDigits="2"/>
                                                            </td>
                                                            <td>
                                                                <%-- ✅ SỬA LỖI: max="${remainingToReceive}" --%>
                                                                <input type="number" name="receivedQty_${item.ingredientID}" 
                                                                       class="form-control form-control-sm text-right"
                                                                       value="0" min="0" max="${remainingToReceive}" step="0.01" required>
                                                            </td>
                                                            <td>
                                                                <input type="number" name="unitPrice_${item.ingredientID}" 
                                                                       class="form-control form-control-sm text-right"
                                                                       value="${item.pricePerUnit}" step="1000" required readonly>
                                                            </td>
                                                            <td>
                                                                <input type="text" name="batchCode_${item.ingredientID}" class="form-control form-control-sm">
                                                            </td>
                                                            <td>
                                                                <input type="date" name="expiryDate_${item.ingredientID}" class="form-control form-control-sm expiry-date-input">
                                                            </td>
                                                        </tr>
                                                    </c:if>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="../common/js.jsp"/>
    </body>
</html>

