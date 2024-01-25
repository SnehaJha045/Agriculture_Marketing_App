package com.example.myapplication.activities.models;


import java.io.Serializable;

public class User implements Serializable {
    private String name;
    private String citizenshipNumber;
    private String imageUrlBack;
    private String imageUrlFront;
    private String selectedScale;
    private String profileType;
    private String uid;

    public User(String name,String uid, String citizenshipNumber, String imageUrlBack, String imageUrlFront, String selectedScale) {
        this.name = name;
        this.uid=uid;
        this.citizenshipNumber = citizenshipNumber;
        this.imageUrlBack = imageUrlBack;
        this.imageUrlFront = imageUrlFront;
        this.selectedScale = selectedScale;

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCitizenshipNumber() {
        return citizenshipNumber;
    }

    public void setCitizenshipNumber(String citizenshipNumber) {
        this.citizenshipNumber = citizenshipNumber;
    }

    public String getImageUrlBack() {
        return imageUrlBack;
    }

    public void setImageUrlBack(String imageUrlBack) {
        this.imageUrlBack = imageUrlBack;
    }

    public String getImageUrlFront() {
        return imageUrlFront;
    }

    public void setImageUrlFront(String imageUrlFront) {
        this.imageUrlFront = imageUrlFront;
    }

    public String getSelectedScale() {
        return selectedScale;
    }

    public void setSelectedScale(String selectedScale) {
        this.selectedScale = selectedScale;
    }
    public String getProfileType() {
        return profileType;
    }


    public void setProfileType(String profileType) {
        this.profileType = profileType;
    }
    public String getUid() {
        return uid;
    }

}