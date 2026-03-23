package com.example.diapcare.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String fullName;
    private String email;
    private String password;
    private String diabetesType;
    private String phoneNumber;

    // Constructeur vide (obligatoire pour Room)
    public User() {
    }

    // Constructeur avec paramètres
    public User(String fullName, String email, String password, String diabetesType, String phoneNumber) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.diabetesType = diabetesType;
        this.phoneNumber = phoneNumber;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDiabetesType() {
        return diabetesType;
    }

    public void setDiabetesType(String diabetesType) {
        this.diabetesType = diabetesType;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}