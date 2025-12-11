<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <jsp:include page="../common/css.jsp"/>
        <style>
            /* Các style cũ của bạn */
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

            /* ✅ CSS MỚI (Copy từ list): Điều chỉnh badge chỉ chứa icon */
            /* Bạn có thể chuyển CSS này vào file css.jsp chung nếu muốn */
            .status-badge {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                padding: 4px 6px;
                line-height: 1;
                border-radius: 0.25rem;
                cursor: help;
            }
            .status-badge i {
                font-size: 18px;
                vertical-align: middle;
            }
        </style>
    </head>
    <body>
        <div class="connect-container align-content-stretch d-flex flex-wrap">

            <c:import url="../common/left-sidebar.jsp">
                <c:param name="currentPage" value="ingredient-list"/>
            </c:import>

            <div class="page-container">
                <c:import url="../common/header-bar.jsp"/>

                <div class="page-content">
                    <div class="page-info">
                        <nav aria-label="breadcrumb">
                            <ol class="breadcrumb">
                                <li class="breadcrumb-item"><a href="#">Kho hàng</a></li>
                                <li class="breadcrumb-item"><a href="<c:url value='/ingredients/list'/>">Danh sách Nguyên vật liệu</a></li>
                                <li class="breadcrumb-item active" aria-current="page">Chi tiết / Cập nhật</li>
                            </ol>
                        </nav>
                    </div>
                    <div class="main-wrapper">
                        <div class="row">
                            <div class="col-lg-8 col-md-12">
                                <div class="card">
                                    <div class="card-body">
                                        <h3 class="card-title">Cập nhật Nguyên vật liệu: ${ingredient.ingredientName}</h3>

                                        <form action="<c:url value='/ingredients/detail'/>" method="POST">      
                                            <input type="hidden" name="ingredientId" value="${ingredient.ingredientID}">

                                            <div class="form-group">
                                                <label for="ingredientName">Tên Nguyên vật liệu</label>
                                                <input type="text" class="form-control" id="ingredientName" name="ingredientName" value="${ingredient.ingredientName}" required>
                                            </div>

                                            <div class="form-row">
                                                <div class="form-group col-md-6">
                                                    <label for="category">Danh mục</label>
                                                    <select id="category" name="categoryId" class="form-control" required>
                                                        <c:forEach var="cat" items="${categoryList}">
                                                            <option value="${cat.categoryID}" ${cat.categoryID == ingredient.categoryID ? 'selected' : ''}>${cat.categoryName}</option>
                                                        </c:forEach>
                                                    </select>
                                                </div>
                                                <div class="form-group col-md-6">
                                                    <label for="unit">Đơn vị</label>
                                                    <select id="unit" name="unitSettingId" class="form-control" required>
                                                        <c:forEach var="unit" items="${unitList}">
                                                            <option value="${unit.settingID}" ${unit.settingID == ingredient.unitSettingID ? 'selected' : ''}>${unit.settingValue}</option>
                                                        </c:forEach>
                                                    </select>
                                                </div>
                                            </div>

                                            <div class="form-group">
                                                <label for="minStock">Mức tồn kho tối thiểu</label>
                                                <input type="number" class="form-control" id="minStock" name="minStock" value="${ingredient.minStock}" step="0.1" min="0" max="1000" required>
                                            </div>

                                            <div class="form-group">
                                                <label for="description">Mô tả</label>
                                                <textarea class="form-control" id="description" name="description" rows="3">${ingredient.description}</textarea>
                                            </div>

                                            <div class="mt-4 text-right">
                                                <a href="<c:url value='/ingredients/list'/>" class="btn btn-secondary">Hủy</a>
                                                <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
                                            </div>
                                        </form>
                                    </div>
                                </div>
                            </div>
                            <div class="col-lg-4 col-md-12">
                                <div class="card">
                                    <div class="card-body">
                                        <h5 class="card-title">Thông tin Tồn kho</h5>
                                        <p>Tồn kho hiện tại: <strong>${ingredient.currentStock} ${ingredient.unitName}</strong></p>

                                        <%-- ✅ PHẦN SỬA ĐỔI: TRẠNG THÁI --%>
                                        <p>Trạng thái:
                                            <%-- Bước 1: Xác định text, class và icon dựa trên điều kiện --%>
                                            <c:set var="statusText" value=""/>
                                            <c:set var="badgeClass" value="badge-secondary"/>
                                            <c:set var="iconName" value="help_outline"/>

                                            <%-- Sử dụng đối tượng 'ingredient' đã có sẵn trên trang này --%>
                                            <c:choose>
                                                <c:when test="${ingredient.status != 'Active'}">
                                                    <c:set var="statusText" value="Ngưng hoạt động"/>
                                                    <c:set var="badgeClass" value="badge-secondary"/>
                                                    <c:set var="iconName" value="pause_circle_outline"/>
                                                </c:when>
                                                <c:when test="${ingredient.currentStock == 0}">
                                                    <c:set var="statusText" value="Hết hàng"/>
                                                    <c:set var="badgeClass" value="badge-danger"/>
                                                    <c:set var="iconName" value="error_outline"/>
                                                </c:when>
                                                <c:when test="${ingredient.currentStock < (ingredient.minStock * 0.5)}">
                                                    <c:set var="statusText" value="Rất thiếu hàng (dưới 50% mức tối thiểu)"/>
                                                    <c:set var="badgeClass" value="badge-danger"/>
                                                    <c:set var="iconName" value="warning_amber"/>
                                                </c:when>
                                                <c:when test="${ingredient.currentStock < ingredient.minStock}">
                                                    <c:set var="statusText" value="Dưới mức tối thiểu"/>
                                                    <c:set var="badgeClass" value="badge-warning"/>
                                                    <c:set var="iconName" value="warning_amber"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:set var="statusText" value="Đủ hàng"/>
                                                    <c:set var="badgeClass" value="badge-success"/>
                                                    <c:set var="iconName" value="check_circle_outline"/>
                                                </c:otherwise>
                                            </c:choose>

                                            <%-- Bước 2: Hiển thị badge chỉ chứa icon và tooltip (title) --%>
                                            <span class="badge ${badgeClass} status-badge" title="${statusText}">
                                                <i class="material-icons-outlined">${iconName}</i>
                                            </span>
                                        </p>
                                        <small class="text-muted">Tồn kho hiện tại được cập nhật tự động qua các giao dịch và không thể chỉnh sửa tại đây.</small>
                                        <hr>
                                        <form action="<c:url value='/ingredients/detail'/>" method="POST" class="mt-3">
                                            <input type="hidden" name="action" value="toggleStatus">
                                            <input type="hidden" name="ingredientId" value="${ingredient.ingredientID}">

                                            <c:if test="${ingredient.status == 'Active'}">
                                                <button type="submit" class="btn btn-warning btn-block">
                                                    <i class="material-icons-outlined">pause_circle_outline</i>
                                                    Ngưng hoạt động
                                                </button>
                                            </c:if>
                                            <c:if test="${ingredient.status != 'Active'}">
                                                <button type="submit" class="btn btn-success btn-block">
                                                    <i class="material-icons-outlined">play_circle_outline</i>
                                                    Kích hoạt
                                                </button>
                                            </c:if>
                                        </form>

                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="../common/js.jsp"/>
    </body>
</html>