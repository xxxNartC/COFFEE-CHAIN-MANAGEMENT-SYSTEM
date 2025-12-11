-- ==========================================
-- RESET PERMISSION SYSTEM (V2 - WITH ICON + PATH)
-- ==========================================

DROP TABLE IF EXISTS "RolePermission" CASCADE;
DROP TABLE IF EXISTS "Permission" CASCADE;
DROP TABLE IF EXISTS "Module" CASCADE;

-- ==========================================
-- 1. MODULE TABLE
-- ==========================================
CREATE TABLE "Module" (
    ModuleID SERIAL PRIMARY KEY,
    ModuleName VARCHAR(100) NOT NULL UNIQUE,
    Description TEXT,
    Icon VARCHAR(100),
    Status VARCHAR(20) DEFAULT 'Active'
);

-- ==========================================
-- 2. PERMISSION TABLE
-- ==========================================
CREATE TABLE "Permission" (
    PermissionID SERIAL PRIMARY KEY,
    PermissionName VARCHAR(100) NOT NULL UNIQUE,
    Description TEXT,
    PermissionPath VARCHAR(255),
    Status VARCHAR(20) DEFAULT 'Active',
    ModuleID INT REFERENCES "Module"(ModuleID) ON DELETE SET NULL
);

-- ==========================================
-- 3. ROLE-PERMISSION TABLE
-- ==========================================
CREATE TABLE "RolePermission" (
    RolePermissionID SERIAL PRIMARY KEY,
    RoleSettingID INT NOT NULL REFERENCES "Setting"(SettingID) ON DELETE CASCADE,
    PermissionID INT NOT NULL REFERENCES "Permission"(PermissionID) ON DELETE CASCADE,
    CanView BOOLEAN DEFAULT FALSE,
    CanAdd BOOLEAN DEFAULT FALSE,
    CanEdit BOOLEAN DEFAULT FALSE,
    CanDelete BOOLEAN DEFAULT FALSE
);

-- ==========================================
-- 4. MODULE SEED (WITH ICON)
-- ==========================================
INSERT INTO "Module" (ModuleName, Description, Icon) VALUES
('Authentication', 'Đăng nhập, hồ sơ, đổi mật khẩu', 'fa-user-lock'),
('Shop Management', 'Quản lý cửa hàng', 'fa-store'),
('HR', 'Quản lý nhân sự, người dùng', 'fa-users'),
('Inventory', 'Kho, nguyên liệu', 'fa-boxes-stacked'),
('Purchase Order', 'Đơn mua hàng (PO)', 'fa-file-invoice'),
('Import Receipt', 'Nhập kho', 'fa-truck-loading'),
('Issues', 'Phiếu xuất kho', 'fa-file-export'),
('Orders & Barista', 'Đơn hàng, barista', 'fa-mug-hot'),
('Products', 'Sản phẩm, menu', 'fa-box'),
('Reports', 'Báo cáo, thống kê', 'fa-chart-line'),
('Suppliers', 'Nhà cung cấp', 'fa-industry'),
('Admin/Settings', 'Quản trị hệ thống', 'fa-gear'),
('API', 'Kết nối API bên ngoài', 'fa-network-wired');

-- ==========================================
-- 5. PERMISSIONS SEED (WITH PATHS)
-- ==========================================
INSERT INTO "Permission" (PermissionName, Description, PermissionPath, ModuleID) VALUES
-- Authentication
('AUTH_LOGIN', 'Đăng nhập hệ thống', '/auth/login', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('AUTH_LOGOUT', 'Đăng xuất hệ thống', '/auth/logout', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('AUTH_GOOGLE', 'Đăng nhập bằng Google', '/auth/google', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('AUTH_FORGOT_PASSWORD', 'Quên mật khẩu', '/auth/forgot-password', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('AUTH_FORGOT_PASSWORD_OTP', 'Nhập OTP quên mật khẩu', '/auth/forgot-password/otp', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('AUTH_FORGOT_PASSWORD_RESET', 'Đặt lại mật khẩu', '/auth/forgot-password/reset', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('AUTH_FORGOT_PASSWORD_RESEND', 'Gửi lại OTP', '/auth/forgot-password/resend', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),

-- Dashboard
('DASHBOARD_VIEW', 'Xem dashboard chung', '/dashboard', (SELECT ModuleID FROM "Module" WHERE ModuleName='Shop Management')),
('ADMIN_DASHBOARD_VIEW', 'Xem dashboard quản trị', '/dashboard/admin', (SELECT ModuleID FROM "Module" WHERE ModuleName='Admin/Settings')),
('INVENTORY_DASHBOARD_VIEW', 'Xem dashboard kho', '/dashboard/inventory', (SELECT ModuleID FROM "Module" WHERE ModuleName='Inventory')),

-- Inventory - Ingredients
('INGREDIENT_LIST_VIEW', 'Xem danh sách nguyên liệu', '/ingredients/list', (SELECT ModuleID FROM "Module" WHERE ModuleName='Inventory')),
('INGREDIENT_DETAIL_VIEW', 'Xem chi tiết nguyên liệu', '/ingredients/detail', (SELECT ModuleID FROM "Module" WHERE ModuleName='Inventory')),
('INGREDIENT_CREATE', 'Thêm nguyên liệu', '/ingredients/add', (SELECT ModuleID FROM "Module" WHERE ModuleName='Inventory')),

-- Purchase Orders
('PO_LIST_VIEW', 'Xem danh sách đơn mua hàng', '/purchase-orders/list', (SELECT ModuleID FROM "Module" WHERE ModuleName='Purchase Order')),
('PO_CREATE', 'Tạo đơn mua hàng', '/purchase-orders/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='Purchase Order')),
('PO_UPDATE', 'Cập nhật đơn mua hàng', '/purchase-orders/update', (SELECT ModuleID FROM "Module" WHERE ModuleName='Purchase Order')),

-- Profile (placeholder for future implementation)
('PROFILE_VIEW', 'Xem hồ sơ cá nhân', '/profile/view', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('PROFILE_UPDATE', 'Cập nhật hồ sơ', '/profile/update', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),
('PROFILE_CHANGE_PASSWORD', 'Đổi mật khẩu', '/profile/change-password', (SELECT ModuleID FROM "Module" WHERE ModuleName='Authentication')),

-- Shop Management (placeholder for future implementation)
('SHOP_LIST_VIEW', 'Xem danh sách cửa hàng', '/shops', (SELECT ModuleID FROM "Module" WHERE ModuleName='Shop Management')),
('SHOP_CREATE', 'Tạo cửa hàng', '/shops/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='Shop Management')),
('SHOP_UPDATE', 'Cập nhật cửa hàng', '/shops/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Shop Management')),

-- HR (placeholder for future implementation)
('HR_DASHBOARD_VIEW', 'Xem bảng điều khiển nhân sự', '/hr/dashboard', (SELECT ModuleID FROM "Module" WHERE ModuleName='HR')),
('USER_LIST_VIEW', 'Xem danh sách người dùng', '/hr/users', (SELECT ModuleID FROM "Module" WHERE ModuleName='HR')),
('USER_CREATE', 'Tạo người dùng', '/hr/users/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='HR')),
('USER_UPDATE', 'Cập nhật người dùng', '/hr/users/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='HR')),
('USER_TOGGLE_STATUS', 'Bật/tắt người dùng', '/hr/users/toggle', (SELECT ModuleID FROM "Module" WHERE ModuleName='HR')),

-- Import Receipt (placeholder for future implementation)
('STOCK_RECEIVE', 'Nhập hàng về kho', '/receipt/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='Import Receipt')),

-- Issues (placeholder for future implementation)
('ISSUE_LIST_VIEW', 'Xem danh sách phiếu xuất kho', '/issues', (SELECT ModuleID FROM "Module" WHERE ModuleName='Issues')),
('ISSUE_CREATE', 'Tạo phiếu xuất kho', '/issues/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='Issues')),
('ISSUE_UPDATE', 'Cập nhật phiếu xuất kho', '/issues/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Issues')),
('ISSUE_CONFIRM', 'Xác nhận phiếu xuất kho', '/issues/confirm', (SELECT ModuleID FROM "Module" WHERE ModuleName='Issues')),

-- Orders & Barista (placeholder for future implementation)
('BARISTA_DASHBOARD_VIEW', 'Xem dashboard barista', '/barista/dashboard', (SELECT ModuleID FROM "Module" WHERE ModuleName='Orders & Barista')),
('ORDER_LIST_VIEW', 'Xem danh sách đơn hàng', '/orders', (SELECT ModuleID FROM "Module" WHERE ModuleName='Orders & Barista')),
('ORDER_UPDATE', 'Cập nhật đơn hàng', '/orders/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Orders & Barista')),

-- Products (placeholder for future implementation)
('PRODUCT_LIST_VIEW', 'Xem danh sách sản phẩm', '/products', (SELECT ModuleID FROM "Module" WHERE ModuleName='Products')),
('PRODUCT_UPDATE', 'Cập nhật sản phẩm', '/products/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Products')),
('PRODUCT_IMPORT', 'Nhập sản phẩm từ file', '/products/import', (SELECT ModuleID FROM "Module" WHERE ModuleName='Products')),

-- Admin / Settings (placeholder for future implementation)
('SETTING_LIST_VIEW', 'Xem danh sách cài đặt', '/admin/settings', (SELECT ModuleID FROM "Module" WHERE ModuleName='Admin/Settings')),
('SETTING_CREATE', 'Tạo cài đặt', '/admin/settings/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='Admin/Settings')),
('SETTING_UPDATE', 'Cập nhật cài đặt', '/admin/settings/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Admin/Settings')),
('SETTING_TOGGLE_STATUS', 'Bật/tắt cài đặt', '/admin/settings/toggle', (SELECT ModuleID FROM "Module" WHERE ModuleName='Admin/Settings')),

-- Suppliers (placeholder for future implementation)
('SUPPLIER_LIST_VIEW', 'Xem danh sách nhà cung cấp', '/suppliers', (SELECT ModuleID FROM "Module" WHERE ModuleName='Suppliers')),
('SUPPLIER_CREATE', 'Tạo nhà cung cấp', '/suppliers/create', (SELECT ModuleID FROM "Module" WHERE ModuleName='Suppliers')),
('SUPPLIER_UPDATE', 'Cập nhật nhà cung cấp', '/suppliers/edit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Suppliers')),

-- API (placeholder for future implementation)
('API_RECEIVE_PRODUCT', 'API nhận dữ liệu sản phẩm', '/api/products', (SELECT ModuleID FROM "Module" WHERE ModuleName='API')),
('API_RECEIVE_ORDER', 'API nhận dữ liệu đơn hàng', '/api/orders', (SELECT ModuleID FROM "Module" WHERE ModuleName='API')),

-- Reports (placeholder for future implementation)
('REPORT_VIEW', 'Xem báo cáo', '/reports', (SELECT ModuleID FROM "Module" WHERE ModuleName='Reports')),
('AUDIT_LOG_VIEW', 'Xem nhật ký hệ thống', '/reports/audit', (SELECT ModuleID FROM "Module" WHERE ModuleName='Reports'));

-- ==========================================
-- 6. ROLE-PERMISSION ASSIGNMENT
-- ==========================================

-- USER
INSERT INTO "RolePermission"(RoleSettingID, PermissionID, CanView)
SELECT s.SettingID, p.PermissionID, TRUE
FROM "Setting" s
JOIN "Permission" p ON p.PermissionName IN (
    'AUTH_LOGOUT','PROFILE_VIEW','PROFILE_UPDATE','PROFILE_CHANGE_PASSWORD',
    'DASHBOARD_VIEW'
)
WHERE s.SettingValue='User';

-- HR STAFF
INSERT INTO "RolePermission"(RoleSettingID, PermissionID, CanView, CanAdd, CanEdit)
SELECT s.SettingID, p.PermissionID, TRUE, TRUE, TRUE
FROM "Setting" s
JOIN "Permission" p ON p.PermissionName IN (
    'HR_DASHBOARD_VIEW','USER_LIST_VIEW','USER_CREATE','USER_UPDATE','USER_TOGGLE_STATUS',
    'PROFILE_VIEW','PROFILE_UPDATE','PROFILE_CHANGE_PASSWORD','DASHBOARD_VIEW'
)
WHERE s.SettingValue='HR Staff';

-- INVENTORY STAFF
INSERT INTO "RolePermission"(RoleSettingID, PermissionID, CanView, CanAdd, CanEdit)
SELECT s.SettingID, p.PermissionID, TRUE, TRUE, TRUE
FROM "Setting" s
JOIN "Permission" p ON p.PermissionName IN (
    'INVENTORY_DASHBOARD_VIEW','INGREDIENT_LIST_VIEW','INGREDIENT_DETAIL_VIEW','INGREDIENT_CREATE',
    'PO_LIST_VIEW','PO_CREATE','PO_UPDATE','STOCK_RECEIVE','ISSUE_LIST_VIEW','ISSUE_CREATE','ISSUE_UPDATE',
    'DASHBOARD_VIEW','PROFILE_VIEW','PROFILE_UPDATE','PROFILE_CHANGE_PASSWORD'
)
WHERE s.SettingValue='Inventory Staff';

-- BARISTA
INSERT INTO "RolePermission"(RoleSettingID, PermissionID, CanView, CanAdd, CanEdit)
SELECT s.SettingID, p.PermissionID, TRUE, TRUE, TRUE
FROM "Setting" s
JOIN "Permission" p ON p.PermissionName IN (
    'BARISTA_DASHBOARD_VIEW','ORDER_LIST_VIEW','ORDER_UPDATE','ISSUE_CONFIRM',
    'DASHBOARD_VIEW','PROFILE_VIEW','PROFILE_UPDATE','PROFILE_CHANGE_PASSWORD'
)
WHERE s.SettingValue='Barista';

-- MANAGER
INSERT INTO "RolePermission"(RoleSettingID, PermissionID, CanView, CanAdd, CanEdit)
SELECT s.SettingID, p.PermissionID, TRUE, TRUE, TRUE
FROM "Setting" s
JOIN "Permission" p ON p.PermissionName IN (
    'INVENTORY_DASHBOARD_VIEW','PO_LIST_VIEW','PO_CREATE','PO_UPDATE',
    'STOCK_RECEIVE','ISSUE_CONFIRM','REPORT_VIEW','AUDIT_LOG_VIEW',
    'DASHBOARD_VIEW','PROFILE_VIEW','PROFILE_UPDATE','PROFILE_CHANGE_PASSWORD'
)
WHERE s.SettingValue='Manager';

-- ADMIN
INSERT INTO "RolePermission"(RoleSettingID, PermissionID, CanView, CanAdd, CanEdit, CanDelete)
SELECT s.SettingID, p.PermissionID, TRUE, TRUE, TRUE, TRUE
FROM "Setting" s, "Permission" p
WHERE s.SettingValue='Admin';
