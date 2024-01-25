package com.example.myapplication.activities.models;
import java.util.Date;
public class SaleItem {
    private String productName;
    private String price;
    private String quantity;
    private String description;
    private String location;
    private String imageUrl;
    private String farmerName;
    private String farmerPhoneNumber;
    private Date addedTime;

    // Default constructor required for Firebase
    public SaleItem() {
        this.addedTime = new Date();
    }

    public SaleItem(String productName, String price, String quantity, String description, String location,String imageUrl,String farmerName, String farmerPhoneNumber) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
        this.location = location;
        this.imageUrl=imageUrl;
        this.farmerName = farmerName;
        this.farmerPhoneNumber = farmerPhoneNumber;
        this.addedTime = new Date();

    }
    public String getFarmerName(){return farmerName;}
    public void setFarmerName(String farmerName){this.farmerName=farmerName;}
    public String getFarmerPhoneNumber(){return farmerPhoneNumber;}
    public void setFarmerPhoneNumber(String farmerPhoneNumber){this.farmerPhoneNumber=farmerPhoneNumber;}

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public Date getAddedTime() {
        return addedTime;
    }

    public void setAddedTime(Date addedTime) {
        this.addedTime = addedTime;
    }
}