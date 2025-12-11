package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Order {
    private int orderID;
    private Timestamp orderDate;
    private BigDecimal totalAmount;
    private String status;
    private Integer userID;
    private Integer shopID;
    private String userName; // customer's name for display

    public int getOrderID() { return orderID; }
    public void setOrderID(int orderID) { this.orderID = orderID; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getUserID() { return userID; }
    public void setUserID(Integer userID) { this.userID = userID; }

    public Integer getShopID() { return shopID; }
    public void setShopID(Integer shopID) { this.shopID = shopID; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
