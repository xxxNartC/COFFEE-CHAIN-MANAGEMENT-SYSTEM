/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class IngredientBatch {

    // Các cột từ bảng "IngredientBatch"
    private int batchID;
    private int ingredientID;
    private String batchCode;
    private Timestamp receivedDate;
    private Date expiryDate;
    private BigDecimal quantity;
    private BigDecimal remainingQuantity;
    private Integer unitSettingID;
    private Integer purchaseOrderID;
    private Integer receiptID;
    private String note;

    // Các trường bổ sung từ JOIN (dùng cho báo cáo/hiển thị)
    private String ingredientName;
    private String unitName;

    // Constructor rỗng
    public IngredientBatch() {
    }

    // Constructor đầy đủ (tùy chọn, nhưng hữu ích)
    public IngredientBatch(int batchID, int ingredientID, String batchCode, Timestamp receivedDate, Date expiryDate, BigDecimal quantity, BigDecimal remainingQuantity, Integer unitSettingID, Integer purchaseOrderID, Integer receiptID, String note) {
        this.batchID = batchID;
        this.ingredientID = ingredientID;
        this.batchCode = batchCode;
        this.receivedDate = receivedDate;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.remainingQuantity = remainingQuantity;
        this.unitSettingID = unitSettingID;
        this.purchaseOrderID = purchaseOrderID;
        this.receiptID = receiptID;
        this.note = note;
    }

    // Getters and Setters
    public int getBatchID() {
        return batchID;
    }

    public void setBatchID(int batchID) {
        this.batchID = batchID;
    }

    public int getIngredientID() {
        return ingredientID;
    }

    public void setIngredientID(int ingredientID) {
        this.ingredientID = ingredientID;
    }

    public String getBatchCode() {
        return batchCode;
    }

    public void setBatchCode(String batchCode) {
        this.batchCode = batchCode;
    }

    public Timestamp getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(Timestamp receivedDate) {
        this.receivedDate = receivedDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(BigDecimal remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public Integer getUnitSettingID() {
        return unitSettingID;
    }

    public void setUnitSettingID(Integer unitSettingID) {
        this.unitSettingID = unitSettingID;
    }

    public Integer getPurchaseOrderID() {
        return purchaseOrderID;
    }

    public void setPurchaseOrderID(Integer purchaseOrderID) {
        this.purchaseOrderID = purchaseOrderID;
    }

    public Integer getReceiptID() {
        return receiptID;
    }

    public void setReceiptID(Integer receiptID) {
        this.receiptID = receiptID;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    // Getters/Setters cho các trường JOIN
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

    @Override
    public String toString() {
        return "IngredientBatch{" + "batchID=" + batchID + ", ingredientID=" + ingredientID + ", batchCode=" + batchCode + ", expiryDate=" + expiryDate + ", remainingQuantity=" + remainingQuantity + '}';
    }
}
