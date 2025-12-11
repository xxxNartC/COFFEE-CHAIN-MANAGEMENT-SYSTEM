-- Thêm cột Description vào bảng Shop (PostgreSQL syntax)
-- ALTER TABLE "Shop" ADD COLUMN IF NOT EXISTS "Description" TEXT;
ALTER TABLE "Shop" ADD COLUMN "Description" TEXT;

-- Cập nhật dữ liệu mẫu (nếu cần)
UPDATE "Shop" SET "Description" = 'Cửa hàng chính tại trung tâm thành phố' WHERE "ShopName" = 'Coffee Shop - Chi nhánh 1';
UPDATE "Shop" SET "Description" = 'Cửa hàng thứ hai tại khu vực đông đúc' WHERE "ShopName" = 'Coffee Shop - Chi nhánh 2';