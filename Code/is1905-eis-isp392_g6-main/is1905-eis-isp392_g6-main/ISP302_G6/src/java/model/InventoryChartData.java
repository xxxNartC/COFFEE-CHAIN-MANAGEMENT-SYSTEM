/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.math.BigDecimal;

/**
 * Model đại diện cho dữ liệu 1 category trong biểu đồ tồn kho
 */
public class InventoryChartData {

    private String categoryName;
    private BigDecimal totalStock;
    private int ingredientCount; // Số lượng ingredients trong category

    // Constructor
    public InventoryChartData() {
    }

    public InventoryChartData(String categoryName, BigDecimal totalStock, int ingredientCount) {
        this.categoryName = categoryName;
        this.totalStock = totalStock;
        this.ingredientCount = ingredientCount;
    }

    // Getters & Setters
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(BigDecimal totalStock) {
        this.totalStock = totalStock;
    }

    public int getIngredientCount() {
        return ingredientCount;
    }

    public void setIngredientCount(int ingredientCount) {
        this.ingredientCount = ingredientCount;
    }
}
