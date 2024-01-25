package com.example.myapplication.activities.models;

public class VerificationRequest {
    private String name; // Update this field name
    private String citizenshipNumber;
    private String selectedScale;
    private String imageUrlFront;
    private String imageUrlBack;
    private String uid;

    // Default constructor (required by Firebase)
    public VerificationRequest() {
        // Default constructor must be empty
    }

    // Parameterized constructor
    public VerificationRequest(String name, String uid,String citizenshipNumber, String selectedScale, String imageUrlFront, String imageUrlBack) {
        this.name = name;
        this.uid=uid;
        this.citizenshipNumber = citizenshipNumber;
        this.selectedScale = selectedScale;
        this.imageUrlFront = imageUrlFront;
        this.imageUrlBack = imageUrlBack;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    public String getUid(){return uid;}
    public void setUid(String uid){this.uid=uid;}

    public String getCitizenshipNumber() {
        return citizenshipNumber;
    }

    public void setCitizenshipNumber(String citizenshipNumber) {
        this.citizenshipNumber = citizenshipNumber;
    }

    public String getSelectedScale() {
        return selectedScale;
    }

    public void setSelectedScale(String selectedScale) {
        this.selectedScale = selectedScale;
    }

    public String getImageUrlFront() {
        return imageUrlFront;
    }

    public void setImageUrlFront(String imageUrlFront) {
        this.imageUrlFront = imageUrlFront;
    }

    public String getImageUrlBack() {
        return imageUrlBack;
    }

    public void setImageUrlBack(String imageUrlBack) {
        this.imageUrlBack = imageUrlBack;
    }


}