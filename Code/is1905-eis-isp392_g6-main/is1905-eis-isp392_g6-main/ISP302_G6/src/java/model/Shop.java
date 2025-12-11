package model;

/**
 * Shop model representing a coffee shop/branch
 */
public class Shop {
    private int shopID;
    private String shopName;
    private String address;
    private String apiEndpoint;
    private String apiKey;
    private String description;
    private String status;

    // Default constructor
    public Shop() {
    }

    // Constructor with all fields
    public Shop(int shopID, String shopName, String address, String apiEndpoint, String apiKey, String description, String status) {
        this.shopID = shopID;
        this.shopName = shopName;
        this.address = address;
        this.apiEndpoint = apiEndpoint;
        this.apiKey = apiKey;
        this.description = description;
        this.status = status;
    }

    // Constructor without shopID (for new shops)
    public Shop(String shopName, String address, String apiEndpoint, String apiKey, String description, String status) {
        this.shopName = shopName;
        this.address = address;
        this.apiEndpoint = apiEndpoint;
        this.apiKey = apiKey;
        this.description = description;
        this.status = status;
    }

    // Getters and Setters
    public int getShopID() {
        return shopID;
    }

    public void setShopID(int shopID) {
        this.shopID = shopID;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getApiEndpoint() {
        return apiEndpoint;
    }

    public void setApiEndpoint(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Utility methods
    public boolean isActive() {
        return "Active".equals(this.status);
    }

    @Override
    public String toString() {
        return "Shop{" +
                "shopID=" + shopID +
                ", shopName='" + shopName + '\'' +
                ", address='" + address + '\'' +
                ", apiEndpoint='" + apiEndpoint + '\'' +
                ", apiKey='" + apiKey + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}