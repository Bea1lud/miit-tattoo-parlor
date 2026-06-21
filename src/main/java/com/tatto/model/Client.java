package com.tatto.model;

public class Client {

    private int clientId;
    private String firstName;
    private String lastName;
    private String phoneNumber;

    public Client(int clientId,
                  String firstName,
                  String lastName,
                  String phoneNumber) {
        this.clientId = clientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
    }

    public Client(String firstName,
                  String lastName,
                  String phoneNumber) {
        this(0, firstName, lastName, phoneNumber);
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return String.format(
                "Client{id=%d, firstName='%s', lastName='%s', phone='%s'}",
                clientId,
                firstName,
                lastName,
                phoneNumber
        );
    }
}