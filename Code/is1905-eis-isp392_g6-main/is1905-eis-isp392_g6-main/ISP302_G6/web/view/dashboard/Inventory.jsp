<%-- 
    Document   : inventory.jsp
    Description: Bảng điều khiển của Kho hàng
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <title>Bảng điều khiển Kho hàng</title>
        <jsp:include page="../common/css.jsp"/>

        <!-- Chart.js CDN -->
        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>

        <style>
            /* Các chỉnh sửa về giao diện nút */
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

            /* ============ THẺ THỐNG KÊ ============ */
            .stat-card {
                border-radius: 12px;
                padding: 24px;
                height: 100%;
                box-shadow: 0 2px 8px rgba(0,0,0,0.08);
                transition: transform 0.2s, box-shadow 0.2s;
                position: relative;
                overflow: hidden;
            }

            .stat-card:hover {
                transform: translateY(-4px);
                box-shadow: 0 4px 16px rgba(0,0,0,0.12);
            }

            .stat-card::before {
                content: '';
                position: absolute;
                top: 0;
                right: 0;
                width: 100px;
                height: 100px;
                background: rgba(255, 255, 255, 0.1);
                border-radius: 50%;
                transform: translate(30%, -30%);
            }

            .stat-number {
                font-size: 2.5rem;
                font-weight: 700;
                margin: 8px 0;
            }

            .stat-label {
                color: #6c757d;
                font-size: 0.9rem;
                text-transform: uppercase;
                letter-spacing: 0.5px;
                font-weight: 600;
            }

            .stat-change {
                font-size: 0.85rem;
                font-weight: 600;
                padding: 4px 8px;
                border-radius: 4px;
                display: inline-block;
            }

            .stat-change.positive {
                background-color: #d4edda;
                color: #155724;
            }

            .stat-change.negative {
                background-color: #f8d7da;
                color: #721c24;
            }

            .card-warning {
                background: linear-gradient(135deg, #fff3cd 0%, #ffe69c 100%);
                border-left: 4px solid #ffc107;
            }

            .card-danger {
                background: linear-gradient(135deg, #f8d7da 0%, #f1aeb5 100%);
                border-left: 4px solid #dc3545;
            }

            .card-success {
                background: linear-gradient(135deg, #d4edda 0%, #a3cfbb 100%);
                border-left: 4px solid #28a745;
            }

            .card-info {
                background: linear-gradient(135deg, #cfe2ff 0%, #9ec5fe 100%);
                border-left: 4px solid #0d6efd;
            }

            .activity-row {
                padding: 12px;
                border-bottom: 1px solid #e9ecef;
                transition: background-color 0.2s;
            }

            .activity-row:last-child {
                border-bottom: none;
            }

            .activity-row:hover {
                background-color: #f8f9fa;
            }

            .chart-container {
                position: relative;
                height: 300px;
                padding: 10px;
            }

            @media (max-width: 768px) {
                .stat-number {
                    font-size: 2rem;
                }
                .chart-container {
                    height: 250px;
                }
            }
        </style>
    </head>

    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">
            <!-- Thanh bên -->
            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="inventory-dashboard"/>
            </c:import>

            <div class="page-container">
                <!-- Thanh tiêu đề -->
                <c:import url="../common/header-bar.jsp"/>

                <div class="page-content">
                    <!-- Breadcrumb -->
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                                <li class="breadcrumb-item active">Bảng điều khiển</li>
                            </ol>
                        </nav>
                    </div>

                    <div class="main-wrapper">
                        <!-- Tiêu đề trang -->
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <h2 class="h3">📊 Bảng điều khiển kho hàng</h2>
                            <button class="btn btn-outline-secondary btn-sm" onclick="location.reload()">
                                <i class="material-icons-outlined">refresh</i> Tải lại
                            </button>
                        </div>

                        <!-- ============ DÒNG THỐNG KÊ ============ -->
                        <div class="row mb-4">
                            <!-- Đơn đặt hàng đang chờ -->
                            <div class="col-lg-3 col-md-6 mb-3">
                                <div class="stat-card card-warning">
                                    <div class="stat-label">Đơn nhập hàng đang chờ</div>
                                    <div class="stat-number">${stats.pendingPOCount}</div>
                                    <c:if test="${stats.pendingPOChange != 0}">
                                        <span class="stat-change ${stats.pendingPOChange > 0 ? 'positive' : 'negative'}">
                                            ${stats.pendingPOChange > 0 ? '+' : ''}${stats.pendingPOChange} trong tuần này
                                        </span>
                                    </c:if>
                                </div>
                            </div>

                            <!-- Nguyên vật liệu sắp hết hàng -->
                            <div class="col-lg-3 col-md-6 mb-3">
                                <div class="stat-card card-danger">
                                    <div class="stat-label">Nguyên vật liệu sắp hết hàng</div>
                                    <div class="stat-number">${stats.lowStockCount}</div>
                                    <c:if test="${stats.lowStockChange != 0}">
                                        <span class="stat-change ${stats.lowStockChange < 0 ? 'positive' : 'negative'}">
                                            ${stats.lowStockChange > 0 ? '+' : ''}${stats.lowStockChange} so với tuần trước
                                        </span>
                                    </c:if>
                                </div>
                            </div>

                            <!-- Đơn nhập đã duyệt hôm nay -->
                            <div class="col-lg-3 col-md-6 mb-3">
                                <div class="stat-card card-success">
                                    <div class="stat-label">Đơn nhập đã duyệt hôm nay</div>
                                    <div class="stat-number">${stats.approvedPOsToday}</div>
                                    <span class="stat-change positive">Hôm nay</span>
                                </div>
                            </div>

                            <!-- Hàng sắp hết hạn -->
                            <div class="col-lg-3 col-md-6 mb-3">
                                <div class="stat-card card-info">
                                    <div class="stat-label">Hàng sắp hết hạn (30 ngày)</div>
                                    <div class="stat-number">${stats.nearExpiryCount}</div>
                                    <a href="<c:url value='/reports/expiry'/>" class="stat-change negative" style="text-decoration: none;">
                                        Cần kiểm tra
                                    </a>
                                </div>
                            </div>
                        </div>

                        <!-- ============ BIỂU ĐỒ & HOẠT ĐỘNG GẦN ĐÂY ============ -->
                        <div class="row">
                            <!-- Biểu đồ tồn kho -->
                            <div class="col-lg-7 mb-4">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title mb-3">📈 Tồn kho theo danh mục</h5>
                                        <div class="chart-container">
                                            <canvas id="inventoryChart"></canvas>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Hoạt động gần đây -->
                            <div class="col-lg-5 mb-4">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title mb-3">🔔 Hoạt động gần đây</h5>
                                        <div style="max-height: 340px; overflow-y: auto;">
                                            <c:forEach var="activity" items="${activities}">
                                                <div class="activity-row">
                                                    <div class="d-flex justify-content-between align-items-start">
                                                        <div class="flex-grow-1">
                                                            <span class="activity-badge badge ${activity.activityType == 'PO Approved' ? 'badge-success' : 'badge-info'}">
                                                                ${activity.activityType}
                                                            </span>
                                                            <div class="mt-1"><strong>${activity.userName}</strong></div>
                                                            <div class="text-muted small">${activity.details}</div>
                                                        </div>
                                                        <div class="text-muted small text-nowrap ml-2">${activity.timeAgo}</div>
                                                    </div>
                                                </div>
                                            </c:forEach>

                                            <c:if test="${empty activities}">
                                                <div class="text-center text-muted py-5">
                                                    <i class="material-icons-outlined" style="font-size: 48px; opacity: 0.3;">inbox</i>
                                                    <p class="mt-2">Chưa có hoạt động nào gần đây</p>
                                                </div>
                                            </c:if>
                                        </div>

                                        <!-- Cảnh báo tồn kho -->
                                        <div class="card mt-4">
                                            <div class="card-body">
                                                <h5 class="card-title mb-3">
                                                    <i class="material-icons-outlined text-danger" style="vertical-align: bottom;">warning</i> 
                                                    Cảnh báo tồn kho
                                                </h5>

                                                <div style="max-height: 280px; overflow-y: auto;">
                                                    <c:if test="${empty lowStockItems}">
                                                        <div class="text-center text-muted py-4">
                                                            <i class="material-icons-outlined" style="font-size: 48px; opacity: 0.3;">thumb_up</i>
                                                            <p class="mt-2">Tuyệt vời! Không có hàng nào sắp hết.</p>
                                                        </div>
                                                    </c:if>

                                                    <c:if test="${not empty lowStockItems}">
                                                        <c:forEach var="item" items="${lowStockItems}">
                                                            <div class="activity-row">
                                                                <div class="d-flex justify-content-between align-items-center">
                                                                    <div class="flex-grow-1">
                                                                        <div class="mt-1">
                                                                            <a href="<c:url value='/ingredients/detail?id=${item.ingredientID}'/>">
                                                                                <strong>${item.ingredientName}</strong>
                                                                            </a>
                                                                        </div>
                                                                        <div class="text-muted small">
                                                                            Tồn kho: 
                                                                            <span class="text-danger font-weight-bold">
                                                                                <fmt:formatNumber value="${item.currentStock}" maxFractionDigits="2"/>
                                                                            </span> / 
                                                                            <fmt:formatNumber value="${item.minStock}" maxFractionDigits="2"/> 
                                                                            ${item.unitName}
                                                                        </div>
                                                                    </div>
                                                                    <a href="<%= request.getContextPath() %>/purchase-orders/create?ingredientId=${item.ingredientID}" 
                                                                       class="btn btn-sm btn-outline-primary ml-2" title="Tạo đơn nhập hàng">
                                                                        <i class="material-icons-outlined" style="font-size: 18px;">add_shopping_cart</i>
                                                                    </a>
                                                                </div>
                                                            </div>
                                                        </c:forEach>
                                                    </c:if>
                                                </div>

                                                <c:if test="${not empty lowStockItems}">
                                                    <div class="text-right mt-3">
                                                        <a href="<%= request.getContextPath() %>/ingredients/list?lowstock=true" class="btn btn-danger btn-sm">
                                                            Xem tất cả ${stats.lowStockCount} cảnh báo
                                                        </a>
                                                    </div>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- ============ HÀNH ĐỘNG NHANH ============ -->
                        <div class="row">
                            <div class="col-12">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title mb-3">⚡ Thao tác nhanh</h5>
                                        <div class="d-flex flex-wrap">
                                            <a href="<%= request.getContextPath() %>/purchase-orders/create" 
                                               class="btn btn-primary mr-2 mb-2">
                                                <i class="material-icons-outlined">add_shopping_cart</i> Tạo đơn nhập hàng
                                            </a>
                                            <a href="<%= request.getContextPath() %>/ingredients/list" 
                                               class="btn btn-outline-primary mr-2 mb-2">
                                                <i class="material-icons-outlined">inventory_2</i> Xem nguyên vật liệu
                                            </a>
                                            <a href="<%= request.getContextPath() %>/import-receipts/list" 
                                               class="btn btn-outline-primary mr-2 mb-2">
                                                <i class="material-icons-outlined">list_alt</i> Xem tất cả đơn nhập
                                            </a>
                                            <a href="<%= request.getContextPath() %>/ingredients/list?lowstock=true" 
                                               class="btn btn-outline-danger mr-2 mb-2">
                                                <i class="material-icons-outlined">warning</i> Cảnh báo tồn kho thấp
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </div>

        <!-- Scripts -->
        <script src="<%= request.getContextPath() %>/assets/plugins/jquery/jquery-3.4.1.min.js"></script>
        <script src="<%= request.getContextPath() %>/assets/plugins/bootstrap/js/bootstrap.bundle.min.js"></script>

        <!-- Khởi tạo Chart.js -->
        <script>
                                $(document).ready(function () {
                                var chartData = [
            <c:forEach var="data" items="${chartData}" varStatus="status">
                                {
                                category: '${data.categoryName}',
                                        stock: ${data.totalStock != null ? data.totalStock : 0},
                                        count: ${data.ingredientCount}
                                }<c:if test="${!status.last}">,</c:if>
            </c:forEach>
                                ];
                                        if (chartData.length > 0) {
                                var ctx = document.getElementById('inventoryChart').getContext('2d');
                                        var inventoryChart = new Chart(ctx, {
                                        type: 'bar',
                                                data: {
                                                labels: chartData.map(item => item.category),
                                                        datasets: [{
                                                        label: 'Tổng tồn kho',
                                                                data: chartData.map(item => item.stock),
                                                                backgroundColor: [
                                                                        'rgba(255, 99, 132, 0.7)',
                                                                        'rgba(54, 162, 235, 0.7)',
                                                                        'rgba(255, 206, 86, 0.7)',
                                                                        'rgba(75, 192, 192, 0.7)',
                                                                        'rgba(153, 102, 255, 0.7)'
                                                                ],
                                                                borderWidth: 2,
                                                                borderRadius: 4
                                                        }]
                                                },
                                                options: {
                                                responsive: true,
                                                        maintainAspectRatio: false,
                                                        plugins: { legend: { display: false } },
                                                        scales: {
                                                        y: { beginAtZero: true },
                                                                x: { grid: { display: false } }
                                                        }
                                                }
                                        });
                                } else {
                                $('#inventoryChart').parent().html('<div class="text-center text-muted py-5"><i class="material-icons-outlined" style="font-size: 48px; opacity: 0.3;">bar_chart</i><p class="mt-2">Chưa có dữ liệu</p></div>');
                                }

                                $('.stat-card').each(function (index) {
                                $(this).css('opacity', '0').delay(index * 100).animate({ opacity: 1 }, 500);
                                });
                                });
        </script>

        <jsp:include page="../common/js.jsp"/>
    </body>
</html>
