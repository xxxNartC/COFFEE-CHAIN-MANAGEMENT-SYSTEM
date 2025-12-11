package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Model đại diện cho 1 lần nhập hàng cụ thể của 1 ingredient Dùng cho Pop-up:
 * "Chi tiết nhập kho"
 */
public class ReceiptDetailHistory {

    private int receiptID;
    private String invoiceNumber; // Số hóa đơn/phiếu nhập
    private Timestamp receivedDate;
    private BigDecimal receivedQuantity;
    private String batchCode; // Mã lô hàng
    private String note;
    private String receivedByName; // Tên người xác nhận

    // Constructor
    public ReceiptDetailHistory() {
    }

    // Getters & Setters
    public int getReceiptID() {
        return receiptID;
    }

    public void setReceiptID(int receiptID) {
        this.receiptID = receiptID;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Timestamp getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(Timestamp receivedDate) {
        this.receivedDate = receivedDate;
    }

    public BigDecimal getReceivedQuantity() {
        return receivedQuantity;
    }

    public void setReceivedQuantity(BigDecimal receivedQuantity) {
        this.receivedQuantity = receivedQuantity;
    }

    public String getBatchCode() {
        return batchCode;
    }

    public void setBatchCode(String batchCode) {
        this.batchCode = batchCode;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getReceivedByName() {
        return receivedByName;
    }

    public void setReceivedByName(String receivedByName) {
        this.receivedByName = receivedByName;
    }
}
