
# Tóm tắt controllers — xác thực / hồ sơ / cửa hàng

Tài liệu này mô tả các controller nằm trong `controller.auth`, `controller.profile` và `controller.shop`.
Với mỗi lớp: route(s), luồng xử lý chính, JSP(s) liên quan, các kiểm tra đầu vào, và ghi chú triển khai.

---

## package: controller.auth

### LoginController (/auth/login)
- Routes: GET `/auth/login` hiển thị trang đăng nhập, POST `/auth/login` xử lý gửi form.
- JSP: `/view/auth/sign-in.jsp` (hiển thị form và lỗi)
- Luồng (POST):
  1. Đọc `email`, `password`, và tùy chọn `remember` từ form.
  2. Kiểm tra không rỗng (server-side). Nếu thiếu -> đặt thuộc tính `error` và hiển thị lại form.
  3. Gọi `LoginServices.login(email, password)` trả về `List<String>`; định dạng mong đợi `['success'|'fail', message, token, userId, role]`.
  4. Nếu thành công, xác thực token bằng `loginServices.validateToken(token)`; nếu hợp lệ, thiết lập các thuộc tính session:
     - `userId`, `username`, `role`, `token`, `isLoggedIn` (true), và lưu đối tượng `User` đầy đủ vào session bằng `UserDAO.findByUserId(userId)` (đặt `user`).
     - Tải `permissions`/`modules` qua `AuthServices` và lưu vào session để hiển thị sidebar/kiểm tra quyền.
     - Nếu `remember` được chọn, tạo cookie `rememberMe` (lưu token) để đăng nhập tự động.
     - Chuyển hướng đến `returnUrl` nếu có hoặc `/dashboard`.
  5. Nếu thất bại, đặt `error` và hiển thị lại.
- Kiểm tra (Validation):
  - Server đảm bảo `email` và `password` không rỗng.
  - `LoginServices` chịu trách nhiệm xác thực thông tin đăng nhập và quản lý token (dịch vụ bên ngoài).
- Ghi chú:
  - Controller lưu `User` đầy đủ vào session cho mục đích hiển thị (header, profile, ...). Nếu tải `User` thất bại, `user` có thể là null.
  - Controller giả định định dạng token do `LoginServices` trả về; token được coi là mảng byte/chuỗi đục (opaque).

### LogoutController (/auth/logout)
- Routes: GET/POST `/auth/logout` — huỷ session và xoá cookie `rememberMe`; chuyển hướng về `/auth/login`.
- Luồng: lấy session, invalidate, xoá cookie, chuyển hướng về login.
- Kiểm tra: không có.

### GoogleAuthController (/auth/google, /auth/google/callback)
- Routes: GET `/auth/google` (bắt đầu OAuth) và GET `/auth/google/callback` (xử lý callback từ Google).
- Luồng:
  - `/auth/google` xây dựng URL OAuth của Google (client_id, redirect_uri, scope) và chuyển hướng người dùng đến Google.
  - Callback nhận `code`, đổi `code` lấy access token (`getToken`), sau đó lấy thông tin user (`getUserInfo`).
  - Tìm `User` cục bộ theo email (`UserDAO.findByEmail`). Nếu không có, từ chối đăng nhập và yêu cầu admin đăng ký tài khoản Google đó.
  - Nếu tìm thấy: tạo JWT token qua `JWTUtils.createToken(...)`, thiết lập session như `LoginController`, nạp permissions/modules và chuyển hướng tới dashboard.
- Kiểm tra:
  - Đảm bảo tham số `code` tồn tại; kiểm tra thông tin user trả về từ Google có email.
- Ghi chú:
  - Hiện tại ứng dụng chỉ cho phép đăng nhập Google nếu đã tồn tại tài khoản cục bộ (không tự động tạo tài khoản mới).
  - Thực hiện trao đổi token bằng Apache HttpClient và parse JSON bằng Gson.

### AuthorizationFilter (đoạn mã comment)
- Có một lọc (filter) được viết trong comment.
- Hành vi dự kiến (bình luận): bảo vệ các endpoint, cho phép public assets/login/forgot password, kiểm tra `isLoggedIn`, kiểm tra danh sách quyền trong session để cấp quyền truy cập, chuyển hướng tới login hoặc trang access-denied.
- Ghi chú: filter hiện bị chú thích (comment); ứng dụng hiện tại dùng `permissions` lưu trong session để kiểm tra per-path ở các controller hoặc chỗ khác.

### Các controller quên mật khẩu (folder `forget_passsword/`)
- Files: `ForgotPasswordEmailController`, `ForgotPasswordOtpController`, `ForgotPasswordResetController`, `ResendOtpController`.
- Hành vi (điển hình):
  - Gửi email đặt lại mật khẩu (tạo OTP hoặc token).
  - Xác thực OTP.
  - Đặt lại mật khẩu.
  - Gửi lại OTP.
- Kiểm tra: kiểm tra email tồn tại, định dạng/expiry của OTP, độ mạnh của mật khẩu mới. (Chi tiết có trong file nếu cần.)

---

## package: controller.profile

### ProfileController (/profile/view, /profile)
- Routes: GET `/profile/view` (hoặc `/profile`) hiển thị trang hồ sơ; POST `/profile` cập nhật hồ sơ.
- JSP: `/view/profile/user-profile.jsp` (hiển thị profile và form chỉnh sửa)
- Luồng (GET):
  1. Kiểm tra session `isLoggedIn` là true; nếu không thì chuyển hướng tới `/auth/login`.
  2. Lấy `userId` từ session, tải `User` đầy đủ bằng `UserDAO.findByUserId(userId)`.
  3. Đặt `user` và một vài thuộc tính tiện lợi (userFullName, userEmailValue, ...) vào request cho JSP.
  4. Forward tới `user-profile.jsp`.
- Luồng (POST - cập nhật):
  1. Kiểm tra đã đăng nhập và `userId` tồn tại.
  2. Đọc `fullName`, `email`, `phoneNumber`, `address` từ form.
  3. Kiểm tra các trường bắt buộc: `fullName` và `email` không rỗng.
  4. Tải `User` từ DB, cập nhật các trường và gọi `userDAO.updateUser(user)`.
  5. Nếu thành công, cập nhật username trong session (nếu cần) và đặt thông báo thành công; ngược lại đặt lỗi.
  6. Forward lại về GET để hiển thị kết quả.
- Kiểm tra:
  - `fullName` và `email` bắt buộc, kiểm tra ở server.
  - Không có kiểm tra duy nhất cho email ở đây — có thể cải thiện.
- Ghi chú:
  - Dùng `UserDAO` để ánh xạ cột DB vào model `User`. Có thể cần refresh `user` trong session sau khi cập nhật.

### ChangePasswordController (/profile/change-password)
- Route: POST `/profile/change-password` (GET chuyển hướng về profile view)
- Luồng:
  1. Kiểm tra đã đăng nhập.
  2. Đọc `currentPassword`, `newPassword`, `confirmPassword`.
  3. Kiểm tra không rỗng; `newPassword` khớp `confirmPassword`; `StringUtils.isValidPassword(newPassword)` (quy tắc mật khẩu: tối thiểu 8 ký tự, chữ hoa, chữ thường, số).
  4. Tải `User` hiện tại từ DB; xác thực `currentPassword` với mật khẩu lưu (via `StringUtils.verifyPassword`).
  5. Hash mật khẩu mới và lưu qua `userDAO.changePassword(userId, newHashed)`.
  6. Chuyển hướng về profile với thông báo.
- Kiểm tra: xác thực mật khẩu hiện tại và chính sách mật khẩu.

---

## package: controller.shop

> Ghi chú: các controller cửa hàng tương tác với `service.ShopService` và `dao.ShopDAO`. Hệ thống đã chuyển sang quan hệ nhiều-nhiều (`UserShop`); các controller lấy danh sách cửa hàng theo user đăng nhập khi thích hợp.

### ShopList (/shops)
- Routes: GET `/shops` hiển thị danh sách; POST `/shops` xử lý các hành động (create/update/toggle-status/delete).
- JSP: `/view/shop/shop-list.jsp` (bảng, tìm kiếm, thống kê, hành động)
- Luồng (GET):
  1. Đọc query params `search` và `showAll`.
  2. Nếu có `search`: gọi `shopService.searchShops(search)` và hiển thị kết quả.
  3. Nếu `showAll=true`: gọi `shopService.getAllShops()`.
  4. Ngược lại: nếu session có `user`, gọi `shopService.getShopsForUser(userId)` để lấy các cửa hàng user được cấp quyền (dựa trên mapping `UserShop`). Đồng thời gọi `shopService.getShopStatistics(userId)` để tính thống kê cho các cửa hàng của user.
  5. Đặt `shops`, `shopCount`, `stats` vào request và forward tới `shop-list.jsp`.
- Luồng (POST): xử lý `action`:
  - `update`: được `handleUpdateShop` xử lý — phân tích các trường form (`shopId`,`shopName`,`address`,`apiEndpoint`,`apiKey`,`status`), xây dựng đối tượng `Shop`, gọi `shopService.updateShop(shop)`, đặt thông báo thành công/lỗi và chuyển hướng về `/shops`.
  - `toggle-status`: đổi Active/Inactive qua service.
  - mặc định: chuyển hướng về GET.
- Kiểm tra:
  - `shopId` được parse sang integer; server xử lý NumberFormatException.
  - `shopService.updateShop` kiểm tra model (tên không rỗng, id>0, tồn tại).
- Ghi chú:
  - Việc tạo cửa hàng ban đầu nằm ở `ShopAdd`; `ShopList.doPost` có thể hỗ trợ các hành động khác.

### ShopAdd (/shops/create)
- Routes: GET `/shops/create` hiển thị `shop-add.jsp`; POST xử lý tạo cửa hàng.
- JSP: `/view/shop/shop-add.jsp` — form gồm shopName, address, apiEndpoint, apiKey, status; có nút Random API endpoint gọi `/shops/api/generate`.
- Luồng (POST):
  1. Đọc các trường từ form, tạo `Shop` object; mặc định `status` = `Active` nếu không chọn.
  2. Lấy session `user` (phải đăng nhập), gọi `shopService.createShop(shop, userId)` để tạo cửa hàng và tự động gán quyền cho người tạo (thực hiện insert vào `Shop` và `UserShop` trong cùng giao dịch).
  3. Nếu thành công đặt message trong session và chuyển hướng về `/shops`.
- Kiểm tra:
  - `ShopService.createShop` kiểm tra `shopName` không rỗng và độ dài hợp lý.
  - `ShopDAO.addShop` xử lý chèn DB; thao tác là giao dịch và sẽ rollback khi lỗi.
- Ghi chú:
  - Frontend có nút JS để tạo `apiEndpoint` độc nhất gọi `/shops/api/generate`.

### ShopDetails (/shops/details?id=...)
- Route: GET `/shops/details?id={shopId}`
- JSP: `/view/shop/shop-details.jsp`
- Luồng (GET):
  1. Parse tham số `id`, tải `Shop` bằng `shopService.getShopById(id)`.
  2. Tải các đơn hàng gần đây bằng `OrderDAO.getRecentOrdersByShop(shopId, 10)`.
  3. Tải danh sách user của cửa hàng bằng `UserDAO.getUsersByShopId(shopId)` (lưu ý: nếu hệ thống dùng `UserShop` nhiều-nhiều, nên điều chỉnh để lấy từ bảng mapping khi cần).
  4. Forward tới `shop-details.jsp` nơi hiển thị chi tiết và chức năng sửa inline (nếu bật).
- Sửa inline: `shop-details.jsp` có form chỉnh sửa inline điều khiển bởi JS, gửi POST tới `/shops` với `action=update` (được `ShopList.handleUpdateShop` xử lý).

### ShopApiGenerate (/shops/api/generate)
- Route: POST `/shops/api/generate` (AJAX), trả về JSON `{ "apiEndpoint": "..." }`.
- Luồng:
  1. Yêu cầu phải có session user; nếu không trả về 401 JSON `{"error":"unauthenticated"}`.
  2. Đọc tham số `shopName`, sinh candidate endpoint bằng cách kết hợp username, shopName (slug), hậu tố random, và userId; kiểm tra tính duy nhất bằng `ShopDAO.apiEndpointExists`. Service thử nhiều candidate rồi fallback về timestamp nếu hết lần thử.
  3. Trả về endpoint dưới dạng JSON.
- Kiểm tra:
  - Đảm bảo `shopName` được nhập trên client trước khi gọi (nút Random trên client bị disable nếu chưa nhập).
  - Server kiểm tra session user.

---

## Ghi chú về bảo mật và kiểm tra (chung)
- Tất cả controllers thực hiện kiểm tra server-side cho các trường bắt buộc (ví dụ: đăng nhập, profile, shopName khi tạo).
- Xác thực sử dụng session, kết hợp cookie `rememberMe` lưu token được `LoginServices` xác thực.
- Phân quyền dùng `permissions` lưu trong session (danh sách `Permission`) và có một `AuthorizationFilter` đang bị comment gợi ý nên dùng filter tập trung.
- Truy cập DB qua DAO sử dụng `JDBCUtils.getConnection()`; nhiều truy vấn dùng identifier PostgreSQL có dấu ngoặc kép (ví dụ `"User"`) và thỉnh thoảng cột viết hoa/mixed-case.
- Cẩn thận về việc bắt/nuốt exception: một số logic `mapResultSetToUser` trước đây bắt và supress exception; chúng ta đã thay bằng đọc trường nullable (`rolesettingid`, `shopid`) an toàn để tránh null bất ngờ.

---

## Gợi ý nhanh / TODOs (khuyến nghị cải tiến)
- Trung tâm hoá phân quyền: bật và test `AuthorizationFilter` để bảo vệ route thay vì kiểm tra rời rạc trong controller.
- Đảm bảo mọi liên hệ user-shop dùng mapping `UserShop` mới (một số chỗ vẫn đọc `User.shopid`).
- Thêm kiểm tra duy nhất server-side khi user nhập `apiEndpoint` thủ công.
- Cứng hoá xử lý lỗi: ưu tiên ghi log thay vì in stack trace; trả về thông điệp thân thiện cho người dùng.
- Thêm unit/integration tests cho các luồng quan trọng: login/remember-me, tạo shop + UserShop transaction, cập nhật profile.

---

Nếu bạn muốn, tôi có thể:
- Sinh sơ đồ trình tự chi tiết cho từng luồng (login, tạo cửa hàng, lưu chỉnh sửa inline).
- Tạo bản đồ lời gọi per-file thể hiện controller gọi service/dao nào.
- Lưu bản tóm tắt này vào repo (file `docs/controllers-summary.md`).

