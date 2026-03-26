package com.example.diapcare.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.diapcare.models.Appointment;
import java.util.List;

@Dao
public interface AppointmentDao {

    @Insert
    long insert(Appointment appointment);

    @Update
    void update(Appointment appointment);

    @Delete
    void delete(Appointment appointment);

    @Query("SELECT * FROM appointments ORDER BY date, heure")
    List<Appointment> getAll();

    @Query("SELECT * FROM appointments WHERE id = :id")
    Appointment getById(int id);

    @Query("SELECT COUNT(*) FROM appointments")
    int count();
    @Query("SELECT * FROM appointments WHERE date = :date ORDER BY heure")
    List<Appointment> getByDate(String date);
}
