package com.example.myapplication.activities.models;

public class Product {
    private String productId;
    private String categoryId;
    private String productName;
    private String categoryname;

    // Default constructor required for Firebase
    public Product() {
    }

    public Product(String productName) {
        this.productName = productName;
        this.productId=productId;
    }

    public String getCategoryname() {
        return categoryname;
    }

    public void setCategoryname(String productId) {
        this.categoryname = productId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
    public String getProductId(){return productId;}
    public void  setProductId(String productId){this.productId=productId;}
}