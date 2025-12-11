package model;

import java.time.LocalDateTime;

/**
 * Model class cho OTP (One-Time Password)
 */
public class Otp {
    private int otpId;
    private int userId;
    private String otpCode;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean isUsed;
    private LocalDateTime usedAt;

    // Constructors
    public Otp() {}

    public Otp(int userId, String otpCode, LocalDateTime expiresAt) {
        this.userId = userId;
        this.otpCode = otpCode;
        this.expiresAt = expiresAt;
        this.isUsed = false;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getOtpId() {
        return otpId;
    }

    public void setOtpId(int otpId) {
        this.otpId = otpId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getOtpCode() {
        return otpCode;
    }

    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    /**
     * Kiểm tra OTP có còn hợp lệ không (chưa sử dụng và chưa hết hạn)
     */
    public boolean isValid() {
        return !isUsed && expiresAt != null && LocalDateTime.now().isBefore(expiresAt);
    }

    @Override
    public String toString() {
        return "Otp{" +
                "otpId=" + otpId +
                ", userId=" + userId +
                ", otpCode='" + otpCode + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", isUsed=" + isUsed +
                ", usedAt=" + usedAt +
                '}';
    }
}