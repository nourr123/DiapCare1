package com.example.diapcare.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "medications")
public class Medication {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId;
    private String name;
    private String dosage;
    private int frequencyPerDay;
    private int intervalHours;  // NOUVEAU : espacement en heures
    private String times;
    private boolean isActive;
    private String startDate;
    private String notes;

    // Constructeur vide
    public Medication() {
    }

    // Constructeur avec paramètres
    public Medication(int userId, String name, String dosage, int frequencyPerDay, String times) {
        this.userId = userId;
        this.name = name;
        this.dosage = dosage;
        this.frequencyPerDay = frequencyPerDay;
        this.times = times;
        this.isActive = true;
        this.intervalHours = 4; // Valeur par défaut
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public int getFrequencyPerDay() { return frequencyPerDay; }
    public void setFrequencyPerDay(int frequencyPerDay) { this.frequencyPerDay = frequencyPerDay; }

    public int getIntervalHours() { return intervalHours; }
    public void setIntervalHours(int intervalHours) { this.intervalHours = intervalHours; }

    public String getTimes() { return times; }
    public void setTimes(String times) { this.times = times; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}