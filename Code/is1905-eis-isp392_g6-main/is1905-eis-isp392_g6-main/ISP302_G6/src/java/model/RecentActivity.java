/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Timestamp;

/**
 * Model đại diện cho 1 hoạt động gần đây trong hệ thống
 */
public class RecentActivity {

    private String activityType; // "PO Approved", "Stock Released", "PO Created"...
    private String userName;     // Người thực hiện
    private String details;      // Chi tiết (VD: "PO #0776 for $18,560")
    private Timestamp timestamp; // Thời gian

    // Constructor
    public RecentActivity() {
    }

    public RecentActivity(String activityType, String userName, String details, Timestamp timestamp) {
        this.activityType = activityType;
        this.userName = userName;
        this.details = details;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Tính thời gian trôi qua (VD: "10 mins ago", "2 hours ago")
     */
    public String getTimeAgo() {
        if (timestamp == null) {
            return "";
        }

        long diff = System.currentTimeMillis() - timestamp.getTime();
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return days + " ngày trước";
        }
        if (hours > 0) {
            return hours + " giờ trước";
        }
        if (minutes > 0) {
            return minutes + " phút trước";
        }
        return "Vừa xong";
    }
}
