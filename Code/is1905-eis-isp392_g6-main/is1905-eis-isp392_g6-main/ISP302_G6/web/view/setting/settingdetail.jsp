<%-- 
    Document   : settingdetails
    Created on : Oct 18, 2025, 5:51:23 PM
    Author     : Minh's PC
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <jsp:include page="../common/css.jsp"/>
    <title>Chi tiết cài đặt</title>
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
                            <li class="breadcrumb-item active">Chi tiết cài đặt</li>
                        </ol>
                    </nav>
                </div>
                
                <div class="main-wrapper">
                    <div class="row">
                        <div class="col-lg-8 offset-lg-2">
                            <div class="card">
                                <div class="card-body">
                                    <h5 class="card-title">Chỉnh sửa cài đặt</h5>
                                    
                                    <c:if test="${not empty error}">
                                        <div class="alert alert-danger">${error}</div>
                                    </c:if>
                                    
                                    <form method="post" action="${pageContext.request.contextPath}/admin/settings/edit">
                                        <input type="hidden" name="settingId" value="${setting.settingID}">
                                        
                                        <div class="mb-3">
                                            <label class="form-label">Loại cài đặt</label>
                                            <input type="text" class="form-control" value="${setting.settingType}" readonly>
                                            <input type="hidden" name="settingType" value="${setting.settingType}" readonly>
                                        </div>
                                        
                                        <div class="mb-3">
                                            <label class="form-label">Giá trị</label>
                                            <input type="text" class="form-control" name="settingValue" 
                                                   value="${setting.settingValue}" required>
                                        </div>
                                        
                                        <div class="mb-3">
                                            <label class="form-label">Mô tả</label>
                                            <textarea class="form-control" name="description" rows="3">${setting.description}</textarea>
                                        </div>
                                        
                                        <div class="mb-3">
                                            <label class="form-label">Trạng thái</label>
                                            <select name="status" class="form-select">
                                                <option value="Active" ${setting.status eq 'Active' ? 'selected' : ''}>Active</option>
                                                <option value="Inactive" ${setting.status eq 'Inactive' ? 'selected' : ''}>Inactive</option>
                                            </select>
                                        </div>
                                        
                                        <div class="text-end">
                                            <a href="${pageContext.request.contextPath}/admin/settings" class="btn btn-secondary me-2">Hủy</a>
                                            <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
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
    <jsp:include page="../common/js.jsp"/>
</body>
</html>
