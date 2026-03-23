package com.example.diapcare.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.diapcare.models.User;
import java.util.List;

@Dao
public interface UserDao {

    // Insérer un nouvel utilisateur
    @Insert
    long insert(User user);

    // ✅ AJOUTER CETTE MÉTHODE - Mettre à jour un utilisateur existant
    @Update
    void update(User user);

    // Vérifier si un email existe déjà
    @Query("SELECT * FROM users WHERE email = :email")
    User getUserByEmail(String email);

    // Vérifier les identifiants de connexion
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    User login(String email, String password);

    // Récupérer un utilisateur par son ID
    @Query("SELECT * FROM users WHERE id = :userId")
    User getUserById(int userId);

    // Récupérer tous les utilisateurs (pour debug)
    @Query("SELECT * FROM users")
    List<User> getAllUsers();
}