<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta http-equiv="X-UA-Compatible" content="IE=edge">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Danh sách Đơn nhập hàng</title>
        <jsp:include page="../common/css.jsp"/>
        <style>
            .action-icons {
                font-size: 18px;
                vertical-align: middle;
            }
        </style>
    </head>
    <body>x`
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
                                <li class="breadcrumb-item active" aria-current="page">Danh sách Đơn nhập hàng</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <!-- ALERT MESSAGES -->
                        <c:if test="${param.create_status == 'success'}">
                            <div class="alert alert-success alert-dismissible fade show">
                                <strong>Thành công!</strong> Đơn nhập hàng đã được tạo mới.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>
                        <c:if test="${param.update == 'success'}">
                            <div class="alert alert-success alert-dismissible fade show">
                                <strong>Thành công!</strong> Đơn nhập hàng đã được cập nhật.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>
                        <c:if test="${param.confirm == 'success'}">
                            <div class="alert alert-success alert-dismissible fade show">
                                <strong>Đã duyệt!</strong> Đơn nhập hàng đã được phê duyệt thành công.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>
                        <c:if test="${param.confirm == 'rejected'}">
                            <div class="alert alert-warning alert-dismissible fade show">
                                <strong>Đã từ chối!</strong> Đơn nhập hàng đã bị từ chối.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>
                        <c:if test="${param.error != null}">
                            <div class="alert alert-danger alert-dismissible fade show">
                                <strong>Lỗi!</strong> Đã có lỗi xảy ra. Vui lòng thử lại.
                                <button type="button" class="close" data-dismiss="alert">&times;</button>
                            </div>
                        </c:if>

                        <!-- HEADER -->
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h3">Đơn nhập hàng</h2>
                            <a href="<c:url value='/purchase-orders/create'/>" class="btn btn-primary">
                                <i class="material-icons-outlined">add</i> Tạo Đơn nhập hàng
                            </a>
                        </div>

                        <!-- CARD -->
                        <div class="card">
                            <div class="card-body">
                                <!-- SEARCH & FILTER -->
                                <div class="d-flex justify-content-between mb-4">
                                    <div class="w-50">
                                        <form action="<c:url value='/purchase-orders/list'/>" method="GET">
                                            <input type="hidden" name="status" value="${status}">
                                            <div class="input-group">
                                                <input type="text" class="form-control" name="search" 
                                                       placeholder="Tìm theo Nhà cung cấp..." value="${searchTerm}">
                                                <div class="input-group-append">
                                                    <button class="btn btn-outline-secondary" type="submit">
                                                        <i class="material-icons-outlined">search</i> Tìm kiếm
                                                    </button>
                                                </div>
                                            </div>
                                        </form>
                                    </div>

                                    <!-- STATUS FILTER TABS -->
                                    <div>
                                        <ul class="nav nav-pills">
                                            <li class="nav-item">
                                                <a class="nav-link ${empty status ? 'active' : ''}" 
                                                   href="<c:url value='/purchase-orders/list'/>">Tất cả</a>
                                            </li>
                                            <li class="nav-item">
                                                <a class="nav-link ${status == 'Pending' ? 'active' : ''}" 
                                                   href="<c:url value='/purchase-orders/list?status=Pending'/>">Chờ duyệt</a>
                                            </li>
                                            <li class="nav-item">
                                                <a class="nav-link ${status == 'Approved' ? 'active' : ''}" 
                                                   href="<c:url value='/purchase-orders/list?status=Approved'/>">Đã duyệt</a>
                                            </li>
                                            <li class="nav-item">
                                                <a class="nav-link ${status == 'Rejected' ? 'active' : ''}" 
                                                   href="<c:url value='/purchase-orders/list?status=Rejected'/>">Đã từ chối</a>
                                            </li>
                                            <li class="nav-item">
                                                <a class="nav-link ${status == 'Completed' ? 'active' : ''}" 
                                                   href="<c:url value='/purchase-orders/list?status=Completed'/>">Hoàn thành</a>
                                            </li>
                                        </ul>
                                    </div>
                                </div>

                                <!-- TABLE -->
                                <div class="table-responsive">
                                    <table class="table table-hover">
                                        <thead class="thead-light">
                                            <tr>
                                                <th>Mã Đơn hàng</th>
                                                <th>Nhà cung cấp</th>
                                                <th>Ngày tạo</th>
                                                <th>Tổng tiền</th>
                                                <th>Người tạo</th>
                                                <th>Trạng thái</th>
                                                <th class="text-center" style="width: 150px;">Hành động</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="po" items="${poList}">
                                                <tr>
                                                    <td>
                                                        <a href="<c:url value='/purchase-orders/update?id=${po.purchaseOrderID}'/>">
                                                            <strong>PO-${po.purchaseOrderID}</strong>
                                                        </a>
                                                    </td>
                                                    <td>${po.supplierName}</td>
                                                    <td><fmt:formatDate value="${po.orderDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                    <td><fmt:formatNumber value="${po.totalAmount}" pattern="#,##0 ₫"/></td>
                                                    <td>${po.creatorName}</td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${po.status == 'Pending'}">
                                                                <span class="badge badge-warning">Chờ duyệt</span>
                                                            </c:when>
                                                            <c:when test="${po.status == 'Approved'}">
                                                                <span class="badge badge-success">Đã duyệt</span>
                                                            </c:when>
                                                            <c:when test="${po.status == 'Rejected'}">
                                                                <span class="badge badge-danger">Đã từ chối</span>
                                                            </c:when>
                                                            <c:when test="${po.status == 'Completed'}">
                                                                <span class="badge badge-primary">Hoàn thành</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="badge badge-secondary">${po.status}</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="text-center">
                                                        <!-- ACTIONS DROPDOWN -->
                                                        <div class="dropdown">
                                                            <button class="btn btn-sm btn-light dropdown-toggle" type="button" 
                                                                    data-toggle="dropdown" aria-expanded="false">
                                                                <i class="material-icons-outlined">more_vert</i>
                                                            </button>
                                                            <div class="dropdown-menu dropdown-menu-right">

                                                                <!-- XEM CHI TIẾT (Tất cả user) -->
                                                                <a class="dropdown-item" href="<c:url value='/purchase-orders/update?id=${po.purchaseOrderID}'/>">
                                                                    <i class="material-icons-outlined action-icons">visibility</i> Xem/Sửa đơn hàng
                                                                </a>

                                                                <!-- SỬA (Chỉ khi Pending và không phải Admin) <c:if test="${po.status == 'Pending' && sessionScope.role != 'Admin' && sessionScope.role != 'Manager'}">
                                                                    <a class="dropdown-item" href="<c:url value='/purchase-orders/update?id=${po.purchaseOrderID}'/>">
                                                                        <i class="material-icons-outlined action-icons">edit</i> 
                                                                    </a>
                                                                </c:if>  -->


                                                                <!-- DIVIDER -->
                                                                <c:if test="${po.status == 'Pending' && (sessionScope.role == 'Admin' || sessionScope.role == 'Manager')}">
                                                                    <div class="dropdown-divider"></div>
                                                                </c:if>

                                                                <!-- DUYỆT (Chỉ Admin/Manager và PO Pending) -->
                                                                <c:if test="${po.status == 'Pending' && (sessionScope.role == 'Admin' || sessionScope.role == 'Manager')}">
                                                                    <a class="dropdown-item text-success" href="#" 
                                                                       onclick="approvePO(${po.purchaseOrderID}); return false;">
                                                                        <i class="material-icons-outlined action-icons">check_circle</i> Duyệt đơn
                                                                    </a>
                                                                    <a class="dropdown-item text-danger" href="#" 
                                                                       onclick="showRejectModal(${po.purchaseOrderID}); return false;">
                                                                        <i class="material-icons-outlined action-icons">cancel</i> Từ chối
                                                                    </a>
                                                                </c:if>

                                                                <!-- HỦY (Chỉ khi Pending và là người tạo) -->
                                                                <c:if test="${po.status == 'Pending' && sessionScope.role != 'Admin' && sessionScope.role != 'Manager'}">
                                                                    <div class="dropdown-divider"></div>
                                                                    <a class="dropdown-item text-danger" href="#" 
                                                                       onclick="cancelPO(${po.purchaseOrderID}); return false;">
                                                                        <i class="material-icons-outlined action-icons">delete</i> Hủy đơn
                                                                    </a>
                                                                </c:if>

                                                            </div>
                                                        </div>
                                                    </td>
                                                </tr>
                                            </c:forEach>

                                            <!-- EMPTY STATE -->
                                            <c:if test="${empty poList}">
                                                <tr>
                                                    <td colspan="7" class="text-center text-muted py-4">
                                                        <i class="material-icons-outlined" style="font-size: 48px;">inbox</i>
                                                        <p>Không tìm thấy đơn nhập hàng nào.</p>
                                                    </td>
                                                </tr>
                                            </c:if>
                                        </tbody>
                                    </table>
                                </div>
                            </div>

                            <!-- PAGINATION -->
                            <div class="card-footer d-flex justify-content-between align-items-center">
                                <span>Hiển thị ${poList.size()} trên ${totalRecords} kết quả</span>
                                <nav>
                                    <ul class="pagination mb-0">
<!--                                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                            <a class="page-link" href="<c:url value='/purchase-orders/list?page=${currentPage - 1}&search=${searchTerm}&status=${status}'/>">
                                                <i class="material-icons-outlined">chevron_left</i>
                                            </a>
                                        </li>-->
                                        <c:forEach var="i" begin="1" end="${totalPages}">
                                            <li class="page-item ${currentPage == i ? 'active' : ''}">
                                                <a class="page-link" href="<c:url value='/purchase-orders/list?page=${i}&search=${searchTerm}&status=${status}'/>">${i}</a>
                                            </li>
                                        </c:forEach>
<!--                                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                            <a class="page-link" href="<c:url value='/purchase-orders/list?page=${currentPage + 1}&search=${searchTerm}&status=${status}'/>">
                                                <i class="material-icons-outlined">chevron_right</i>
                                            </a>
                                        </li>-->
                                    </ul>
                                </nav>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </div>

        <!-- MODAL TỪ CHỐI -->
        <div class="modal fade" id="rejectModal" tabindex="-1" role="dialog">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <form id="rejectForm" method="POST" action="<c:url value='/purchase-orders/reject'/>">
                        <input type="hidden" name="action" value="reject">
                        <input type="hidden" name="poId" id="rejectPoId">

                        <div class="modal-header bg-danger text-white">
                            <h5 class="modal-title">
                                <i class="material-icons-outlined">cancel</i> Từ chối Đơn nhập hàng
                            </h5>
                            <button type="button" class="close text-white" data-dismiss="modal">&times;</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label for="rejectReason">Lý do từ chối <span class="text-danger">*</span></label>
                                <textarea class="form-control" id="rejectReason" name="rejectReason" 
                                          rows="4" placeholder="Vui lòng nhập lý do từ chối..." required></textarea>
                                <small class="form-text text-muted">Tối thiểu 10 ký tự</small>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-dismiss="modal">Hủy</button>
                            <button type="submit" class="btn btn-danger">
                                <i class="material-icons-outlined">block</i> Xác nhận từ chối
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- ✅ THÊM MODAL TỪ CHỐI (THIẾU ĐOẠN NÀY!) -->
        <div class="modal fade" id="rejectModal" tabindex="-1" role="dialog">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <form id="rejectForm" method="POST">
                        <input type="hidden" name="poId" id="rejectPoId">

                        <div class="modal-header bg-danger text-white">
                            <h5 class="modal-title">
                                <i class="material-icons-outlined">cancel</i> Từ chối Đơn nhập hàng
                            </h5>
                            <button type="button" class="close text-white" data-dismiss="modal">&times;</button>
                        </div>
                        <div class="modal-body">
                            <div class="form-group">
                                <label for="rejectReason">Lý do từ chối <span class="text-danger">*</span></label>
                                <textarea class="form-control" id="rejectReason" name="rejectReason" 
                                          rows="4" placeholder="Vui lòng nhập lý do từ chối..." required></textarea>
                                <small class="form-text text-muted">Tối thiểu 10 ký tự</small>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-dismiss="modal">Hủy</button>
                            <button type="submit" class="btn btn-danger">
                                <i class="material-icons-outlined">block</i> Xác nhận từ chối
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <jsp:include page="../common/js.jsp"/>

        <script>
            // Approve PO trực tiếp
            function approvePO(poId) {
                // Hiển thị hộp thoại xác nhận của trình duyệt
                if (confirm('Bạn có chắc muốn DUYỆT đơn nhập hàng #' + poId + '?')) {
                    // Tạo form ẩn và submit
                    var form = document.createElement('form');
                    //Thiết lập thuộc tính cho form
                    form.method = 'POST';
                    form.action = '${pageContext.request.contextPath}/purchase-orders/approve';

                    var inputPoId = document.createElement('input');
                    inputPoId.type = 'hidden';
                    inputPoId.name = 'poId';
                    inputPoId.value = poId;

                    var inputAction = document.createElement('input');
                    inputAction.type = 'hidden';
                    inputAction.name = 'action';
                    inputAction.value = 'approve';

                    form.appendChild(inputPoId);
                    form.appendChild(inputAction);
                    document.body.appendChild(form);
                    form.submit();
                }
            }

            // Hiển thị modal từ chối
            function showRejectModal(poId) {
                document.getElementById('rejectPoId').value = poId;
                document.getElementById('rejectReason').value = '';
                $('#rejectModal').modal('show');
            }

            // Validate reject form
            $(document).ready(function () {
                $('#rejectForm').on('submit', function (e) {
                    var reason = $('#rejectReason').val().trim();
                    if (reason.length < 10) {
                        e.preventDefault();
                        alert('Vui lòng nhập lý do chi tiết (tối thiểu 10 ký tự)');
                        return false;
                    }
                });
            });

            function cancelPO(poId) {
                if (confirm('Bạn có chắc muốn HỦY vĩnh viễn đơn nhập hàng #' + poId + '?')) {
                    var form = document.createElement('form');
                    form.method = 'POST';
                    form.action = '${pageContext.request.contextPath}/purchase-orders/cancel'; // URL xử lý hủy

                    var inputPoId = document.createElement('input');
                    inputPoId.type = 'hidden';
                    inputPoId.name = 'poId'; // Servlet sẽ đọc tham số này
                    inputPoId.value = poId;

                    form.appendChild(inputPoId);
                    document.body.appendChild(form);
                    form.submit();
                }
            }
        </script>
    </body>
</html>