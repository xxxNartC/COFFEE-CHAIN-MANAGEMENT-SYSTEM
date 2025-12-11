<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <jsp:include page="../common/css.jsp"/>
    </head>
    <body class="app-profile">

        <div class="connect-container align-content-stretch d-flex flex-wrap">
            <jsp:include page="../common/left-sidebar.jsp"/>
            <div class="page-container">
                <jsp:include page="../common/header-bar.jsp"/>
                <div class="page-content">
                    <div class="main-wrapper">
                        <div class="profile-header">
                            <div class="row">
                                <div class="col">
                                    <div class="profile-img">
                                        <img src="${pageContext.request.contextPath}/assets/images/avatars/profile-image-1.png">
                                    </div>
                                    <div class="profile-name">
                                        <h3>${user.fullName}</h3>
                                        <span>Role: ${currentRole}</span>
                                    </div>
                                    <div class="profile-menu">
                                        <ul>
                                            <li>
                                                <a href="#profile-info" onclick="showTab('profile-info')">Thông tin</a>
                                            </li>
                                            <li>
                                                <a href="#edit-profile" onclick="showTab('edit-profile')">Chỉnh sửa</a>
                                            </li>
                                            <li>
                                                <a href="#change-password" onclick="showTab('change-password')">Đổi mật khẩu</a>
                                            </li>
                                        </ul>
                                        <div class="profile-status">
                                            <i class="active-now"></i> Đang hoạt động
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="profile-content">
                            <div class="row">
                                <div class="col-md-8">

                                    <!-- Tab Thông tin Profile -->
                                    <div id="profile-info" class="tab-content">
                                        <div class="card">
                                            <div class="card-body">
                                                <h5 class="card-title">Thông tin cá nhân</h5>
                                                <div class="row">
                                                    
                                                    <div class="col-md-6">
                                                        <p><strong>Họ và tên:</strong> ${user.fullName}</p>
                                                        <p><strong>Email:</strong> ${user.email}</p>
                                                        <p><strong>Số điện thoại:</strong> ${user.phoneNumber}</p>
                                                    </div>
                                                    <div class="col-md-6">
                                                        <p><strong>Địa chỉ:</strong> ${user.address}</p>
                                                        <p><strong>Trạng thái:</strong> ${user.status}</p>
                                                        <p><strong>Vai trò:</strong> ${currentRole}</p>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- Tab Chỉnh sửa Profile -->
                                    <div id="edit-profile" class="tab-content" style="display: none;">
                                        <div class="card">
                                            <div class="card-body">
                                                <h5 class="card-title">Chỉnh sửa thông tin</h5>
                                                <form method="post" action="${pageContext.request.contextPath}/profile/view">
                                                    <div class="form-group">
                                                        <label for="fullName">Họ và tên <span class="text-danger">*</span></label>
                                                        <input type="text" class="form-control" id="fullName" name="fullName"
                                                               value="${user.fullName}" required maxlength="30">
                                                        <small class="form-text text-muted">Tên đầy đủ không được vượt quá 30 ký tự</small>
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="email">Email <span class="text-danger">*</span></label>
                                                        <input type="email" class="form-control" id="email" name="email" readonly 
                                                               value="${user.email}" required>
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="phoneNumber">Số điện thoại</label>
                                                        <input type="text" class="form-control" id="phoneNumber" name="phoneNumber" 
                                                               value="${user.phoneNumber}">
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="address">Địa chỉ</label>
                                                        <textarea class="form-control" id="address" name="address" rows="3">${user.address}</textarea>
                                                    </div>
                                                    <button type="submit" class="btn btn-primary">Cập nhật thông tin</button>
                                                    <button type="button" class="btn btn-secondary" onclick="showTab('profile-info')">Hủy</button>
                                                </form>
                                            </div>
                                        </div>
                                    </div>

                                    <!-- Tab Đổi mật khẩu -->
                                    <div id="change-password" class="tab-content" style="display: none;">
                                        <div class="card">
                                            <div class="card-body">
                                                <h5 class="card-title">Đổi mật khẩu</h5>
                                                <form method="post" action="${pageContext.request.contextPath}/profile/change-password">
                                                    <div class="form-group">
                                                        <label for="currentPassword">Mật khẩu hiện tại <span class="text-danger">*</span></label>
                                                        <input type="password" class="form-control" id="currentPassword" name="currentPassword" required>
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="newPassword">Mật khẩu mới <span class="text-danger">*</span></label>
                                                        <input type="password" class="form-control" id="newPassword" name="newPassword" required>
                                                    </div>
                                                    <div class="form-group">
                                                        <label for="confirmPassword">Xác nhận mật khẩu mới <span class="text-danger">*</span></label>
                                                        <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
                                                    </div>
                                                    <button type="submit" class="btn btn-primary">Đổi mật khẩu</button>
                                                    <button type="button" class="btn btn-secondary" onclick="showTab('profile-info')">Hủy</button>
                                                </form>
                                            </div>
                                        </div>
                                    </div>

                                </div>
                                <div class="col-md-4">
                                    <div class="card">
                                        <div class="card-body">
                                            <h5 class="card-title">Thông tin liên hệ</h5>
                                            <ul class="list-unstyled profile-about-list">
                                                <li><i class="material-icons">mail_outline</i><span>${user.email}</span></li>
                                                <li><i class="material-icons">home</i><span>${user.address}</span></li>
                                                <li><i class="material-icons">local_phone</i><span>${user.phoneNumber}</span></li>
                                                <li><i class="material-icons">person</i><span>Tài khoản: ${currentUsername}</span></li>
                                            </ul>
                                        </div>
                                    </div>
                                    <div class="card">
                                        <div class="card-body">
                                            <h5 class="card-title">Hành động</h5>
                                            <button class="btn btn-block btn-primary m-t-lg" onclick="showTab('edit-profile')">Chỉnh sửa thông tin</button>
                                            <button class="btn btn-block btn-secondary m-t-lg" onclick="showTab('change-password')">Đổi mật khẩu</button>
                                            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-block btn-outline-primary m-t-lg">Quay về Dashboard</a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="page-footer">
                    <div class="row">
                        <div class="col-md-12">
                            <span class="footer-text">2019 © stacks</span>
                        </div>
                    </div>
                </div>
            </div>

            <jsp:include page="../common/js.jsp"/>
            <jsp:include page="../common/message.jsp"/>

            <script>
                function showTab(tabId) {
                    // Ẩn tất cả tab content
                    var tabs = document.querySelectorAll('.tab-content');
                    tabs.forEach(function (tab) {
                        tab.style.display = 'none';
                    });

                    // Hiển thị tab được chọn
                    document.getElementById(tabId).style.display = 'block';

                    // Cập nhật active class cho menu items
                    var menuItems = document.querySelectorAll('.profile-tab');
                    menuItems.forEach(function (item) {
                        item.classList.remove('active');
                    });

                    // Đánh dấu menu item tương ứng
                    if (tabId === 'profile-info') {
                        var profileInfoLink = document.querySelector('[onclick="showTab(\'profile-info\')"]');
                        if (profileInfoLink && profileInfoLink.parentElement) {
                            profileInfoLink.parentElement.classList.add('active');
                        }
                    } else if (tabId === 'edit-profile') {
                        var editProfileLink = document.querySelector('[onclick="showTab(\'edit-profile\')"]');
                        if (editProfileLink && editProfileLink.parentElement) {
                            editProfileLink.parentElement.classList.add('active');
                        }
                    } else if (tabId === 'change-password') {
                        var changePasswordLink = document.querySelector('[onclick="showTab(\'change-password\')"]');
                        if (changePasswordLink && changePasswordLink.parentElement) {
                            changePasswordLink.parentElement.classList.add('active');
                        }
                    }
                }

                // Mặc định hiển thị tab thông tin profile
                document.addEventListener('DOMContentLoaded', function () {
                    showTab('profile-info');
                });
            </script>
    </body>
</html>