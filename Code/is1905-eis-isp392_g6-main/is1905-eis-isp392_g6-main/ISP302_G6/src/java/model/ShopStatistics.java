/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class ShopStatistics {

    private int totalShops;
    private int activeShops;
    private int inactiveShops;

    public ShopStatistics(int totalShops, int activeShops, int inactiveShops) {
        this.totalShops = totalShops;
        this.activeShops = activeShops;
        this.inactiveShops = inactiveShops;
    }

    // Getters
    public int getTotalShops() {
        return totalShops;
    }

    public int getActiveShops() {
        return activeShops;
    }

    public int getInactiveShops() {
        return inactiveShops;
    }
}
