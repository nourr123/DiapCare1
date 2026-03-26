package com.example.diapcare.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.diapcare.models.Medication;
import java.util.List;

@Dao
public interface MedicationDao {

    @Insert
    long insert(Medication medication);

    @Update
    void update(Medication medication);

    @Delete
    void delete(Medication medication);

    // Médicaments actifs
    @Query("SELECT * FROM medications WHERE userId = :userId AND isActive = 1 ORDER BY name")
    List<Medication> getActiveMedications(int userId);

    // ✅ NOUVEAU - Médicaments désactivés (historique)
    @Query("SELECT * FROM medications WHERE userId = :userId AND isActive = 0 ORDER BY name")
    List<Medication> getInactiveMedications(int userId);

    // ✅ NOUVEAU - Tous les médicaments
    @Query("SELECT * FROM medications WHERE userId = :userId ORDER BY name")
    List<Medication> getAllMedications(int userId);

    @Query("SELECT * FROM medications WHERE id = :id")
    Medication getMedicationById(int id);

    @Query("UPDATE medications SET isActive = 0 WHERE id = :id")
    void deactivateMedication(int id);

    // ✅ NOUVEAU - Réactiver un médicament
    @Query("UPDATE medications SET isActive = 1 WHERE id = :id")
    void reactivateMedication(int id);
    @Query("SELECT * FROM medications WHERE isActive = 1")
    List<Medication> getAllActiveMedications();
}