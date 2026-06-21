package com.tatto.model;

public class Master {

    private int masterId;
    private String firstName;
    private String lastName;
    private String masterPhoto;


    public Master(int masterId,
                  String firstName,
                  String lastName,
                  String masterPhoto) {
        this.masterId = masterId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.masterPhoto = masterPhoto;
    }

    public Master(String firstName,
                  String lastName,
                  String masterPhoto) {
        this(0, firstName, lastName, masterPhoto);
    }

    public int getMasterId() {
        return masterId;
    }

    public void setMasterId(int masterId) {
        this.masterId = masterId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMasterPhoto() {
        return masterPhoto;
    }

    public void setMasterPhoto(String masterPhoto) {
        this.masterPhoto = masterPhoto;
    }

    @Override
    public String toString() {
        return String.format(
                "Master{id=%d, firstName='%s', lastName='%s', photo='%s'}",
                masterId,
                firstName,
                lastName,
                masterPhoto
        );
    }
}