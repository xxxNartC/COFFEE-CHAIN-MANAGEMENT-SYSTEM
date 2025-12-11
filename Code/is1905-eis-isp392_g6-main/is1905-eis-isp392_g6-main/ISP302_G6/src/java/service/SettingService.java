/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.SettingDAO;
import model.Setting;
import java.util.List;

public class SettingService {

    private final SettingDAO settingDAO = new SettingDAO();

    public static class ServiceResult<T> {

        private final boolean success;
        private final String message;
        private final T data;

        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ServiceResult<T> ok(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }

        public static <T> ServiceResult<T> ok(T data) {
            return new ServiceResult<>(true, null, data);
        }

        public static <T> ServiceResult<T> fail(String message) {
            return new ServiceResult<>(false, message, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public T getData() {
            return data;
        }
    }

    public ServiceResult<List<Setting>> getAllSettings() {
        try {
            List<Setting> settings = settingDAO.getAllSettings();
            return ServiceResult.ok(settings);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lấy danh sách cài đặt: " + ex.getMessage());
        }
    }

    public ServiceResult<List<Setting>> searchSettingByValue(String value) {
        try {
            List<Setting> list = settingDAO.searchSettingsByValue(value == null ? "" : value);
            return ServiceResult.ok(list);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi tìm kiếm theo giá trị: " + ex.getMessage());
        }
    }

    public ServiceResult<List<Setting>> getSettingsByType(String type) {
        if (StringUtils.isNullOrEmpty(type)) {
            return ServiceResult.fail("Loại cài đặt không được để trống");
        }
        try {
            List<Setting> settings = settingDAO.getSettingsByType(type);
            return ServiceResult.ok(settings);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lấy cài đặt theo loại: " + ex.getMessage());
        }
    }

    public ServiceResult<Setting> getSettingById(int id) {
        try {
            Setting setting = settingDAO.getSettingById(id);
            if (setting == null) {
                return ServiceResult.fail("Không tìm thấy cài đặt");
            }
            return ServiceResult.ok(setting);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lấy cài đặt: " + ex.getMessage());
        }
    }

    public ServiceResult<Setting> createSetting(Setting setting) {
        if (setting == null) {
            return ServiceResult.fail("Dữ liệu rỗng");
        }
        if (StringUtils.isNullOrEmpty(setting.getSettingType())) {
            return ServiceResult.fail("Loại cài đặt là bắt buộc");
        }
        if (StringUtils.isNullOrEmpty(setting.getSettingValue())) {
            return ServiceResult.fail("Giá trị cài đặt là bắt buộc");
        }

        // Check if setting value already exists for this type
        if (settingDAO.existsByValueAndType(setting.getSettingValue(), setting.getSettingType(), null)) {
            return ServiceResult.fail("Giá trị cài đặt này đã tồn tại cho loại cài đặt đã chọn");
        }

        try {
            boolean created = settingDAO.createSetting(setting);
            if (!created) {
                return ServiceResult.fail("Tạo cài đặt thất bại");
            }
            return ServiceResult.ok(setting, "Tạo cài đặt thành công");
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi tạo cài đặt: " + ex.getMessage());
        }
    }

    public ServiceResult<Setting> updateSetting(Setting setting) {
        if (setting == null) {
            return ServiceResult.fail("Dữ liệu rỗng");
        }
        if (setting.getSettingID() <= 0) {
            return ServiceResult.fail("ID cài đặt không hợp lệ");
        }
        if (StringUtils.isNullOrEmpty(setting.getSettingValue())) {
            return ServiceResult.fail("Giá trị cài đặt là bắt buộc");
        }

        // Check if setting value already exists for this type (excluding current setting)
        if (settingDAO.existsByValueAndType(setting.getSettingValue(), setting.getSettingType(), setting.getSettingID())) {
            return ServiceResult.fail("Giá trị cài đặt này đã tồn tại cho loại cài đặt đã chọn");
        }

        try {
            boolean updated = settingDAO.updateSetting(setting);
            if (!updated) {
                return ServiceResult.fail("Cập nhật cài đặt thất bại");
            }
            return ServiceResult.ok(setting, "Cập nhật cài đặt thành công");
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi cập nhật cài đặt: " + ex.getMessage());
        }
    }

    public ServiceResult<List<String>> getDistinctTypes() {
        try {
            List<String> types = settingDAO.getDistinctTypes();
            return ServiceResult.ok(types);
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi lấy danh sách loại cài đặt: " + ex.getMessage());
        }
    }

    public ServiceResult<Setting> toggleStatus(int id) {
        try {
            boolean ok = settingDAO.toggleSettingStatus(id);
            if (!ok) {
                return ServiceResult.fail("Không thể thay đổi trạng thái (không tìm thấy hoặc cập nhật thất bại).");
            }
            Setting updated = settingDAO.getSettingById(id);
            if (updated == null) {
                return ServiceResult.fail("Cập nhật xong nhưng không thể tải lại dữ liệu.");
            }
            return ServiceResult.ok(updated, "Thay đổi trạng thái thành công.");
        } catch (Exception ex) {
            return ServiceResult.fail("Lỗi khi thay đổi trạng thái: " + ex.getMessage());
        }
    }

}
