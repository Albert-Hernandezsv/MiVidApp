package com.example.mividapp.room.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.UsuarioEntity;

@Dao
public interface UsuarioDao {

    @Query("SELECT * FROM user LIMIT 1")
    UsuarioEntity getSingleUser();

    @Query("SELECT COUNT(*) FROM user")
    int countUsers();

    @Query("UPDATE user SET username = :newName WHERE email = :email")
    int updateNameByEmail(String email, String newName);

    @Query("UPDATE user SET password_hash = :newHash WHERE email = :email")
    void updatePassword(String email, String newHash);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UsuarioEntity usuario);

    @Update
    void update(UsuarioEntity usuario);

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    UsuarioEntity findByEmail(String email);

    // Limpieza para cambio de usuario ---
    @Query("DELETE FROM user")
    void deleteAll();
}