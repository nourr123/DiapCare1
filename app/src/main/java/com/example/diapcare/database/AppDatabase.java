package com.example.diapcare.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.diapcare.models.Medication;
import com.example.diapcare.models.User;
import com.example.diapcare.models.Appointment; // ← 1. Ajouter cet import

@Database(entities = {User.class, Medication.class, Appointment.class}, version = 4, exportSchema = false) // ← 2. Ajouter Appointment.class et version = 4
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract MedicationDao medicationDao();
    public abstract AppointmentDao appointmentDao(); // ← 3. Ajouter cette ligne

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "diapcare_database"
                    ).fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}