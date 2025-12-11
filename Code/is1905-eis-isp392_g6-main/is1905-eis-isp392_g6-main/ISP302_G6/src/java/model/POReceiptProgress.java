package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Model đại diện cho tiến độ nhập hàng của 1 ingredient trong PO Dùng cho Tab
 * 2: "Lịch sử Nhập kho"
 */
public class POReceiptProgress {

    private int ingredientID;
    private String ingredientName;
    private String unitName;

    // Số lượng đặt (từ purchase_order_detail)
    private BigDecimal orderedQuantity;

    // Tổng số lượng đã nhập (từ import_receipt_detail)
    private BigDecimal receivedQuantity;

    // Ngày nhập gần nhất
    private Timestamp lastReceivedDate;

    // Người xác nhận lần nhập gần nhất
    private String lastReceivedBy;

    // Trạng thái tính toán
    private String status; // "Not Received", "Partial", "Completed"

    // Constructor
    public POReceiptProgress() {
        this.receivedQuantity = BigDecimal.ZERO;
    }

    // Getters & Setters
    public int getIngredientID() {
        return ingredientID;
    }

    public void setIngredientID(int ingredientID) {
        this.ingredientID = ingredientID;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public BigDecimal getOrderedQuantity() {
        return orderedQuantity;
    }

    public void setOrderedQuantity(BigDecimal orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
    }

    public BigDecimal getReceivedQuantity() {
        return receivedQuantity;
    }

    public void setReceivedQuantity(BigDecimal receivedQuantity) {
        this.receivedQuantity = receivedQuantity;
    }

    public Timestamp getLastReceivedDate() {
        return lastReceivedDate;
    }

    public void setLastReceivedDate(Timestamp lastReceivedDate) {
        this.lastReceivedDate = lastReceivedDate;
    }

    public String getLastReceivedBy() {
        return lastReceivedBy;
    }

    public void setLastReceivedBy(String lastReceivedBy) {
        this.lastReceivedBy = lastReceivedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Tự động tính status dựa trên orderedQuantity và receivedQuantity
     */
    public void calculateStatus() {
        if (receivedQuantity == null || receivedQuantity.compareTo(BigDecimal.ZERO) == 0) {
            this.status = "Not Received";
        } else if (receivedQuantity.compareTo(orderedQuantity) >= 0) {
            this.status = "Completed";
        } else {
            this.status = "Partial";
        }
    }

    /**
     * Tính % đã nhập
     */
    public int getCompletionPercentage() {
        if (orderedQuantity == null || orderedQuantity.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return receivedQuantity.multiply(new BigDecimal("100"))
                .divide(orderedQuantity, 0, BigDecimal.ROUND_DOWN)
                .intValue();
    }

}
