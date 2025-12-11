/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;


/**
 * Model chứa các thống kê cho Inventory Dashboard
 */
public class InventoryDashboardStats {
    // Widget 1: Pending POs
    private int pendingPOCount;
    private int pendingPOChange; // So với tuần trước (+1, -3...)
    
    // Widget 2: Items Low on Stock
    private int lowStockCount;
    private int lowStockChange;
    
    // Widget 3: Approved POs Today
    private int approvedPOsToday;
    
    // Widget 4: Near Expiry Items (Bonus)
    private int nearExpiryCount;
    
    // Constructor
    public InventoryDashboardStats() {
    }

    // Getters & Setters
    public int getPendingPOCount() {
        return pendingPOCount;
    }

    public void setPendingPOCount(int pendingPOCount) {
        this.pendingPOCount = pendingPOCount;
    }

    public int getPendingPOChange() {
        return pendingPOChange;
    }

    public void setPendingPOChange(int pendingPOChange) {
        this.pendingPOChange = pendingPOChange;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(int lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public int getLowStockChange() {
        return lowStockChange;
    }

    public void setLowStockChange(int lowStockChange) {
        this.lowStockChange = lowStockChange;
    }

    public int getApprovedPOsToday() {
        return approvedPOsToday;
    }

    public void setApprovedPOsToday(int approvedPOsToday) {
        this.approvedPOsToday = approvedPOsToday;
    }

    public int getNearExpiryCount() {
        return nearExpiryCount;
    }

    public void setNearExpiryCount(int nearExpiryCount) {
        this.nearExpiryCount = nearExpiryCount;
    }
}
