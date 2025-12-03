package com.example.mividapp.room.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.UsuarioEntity;

@Dao
public interface UsuarioDao {

    @Query("SELECT * FROM `user` LIMIT 1")
    UsuarioEntity getSingleUser();

    @Query("SELECT COUNT(*) FROM `user`")
    int countUsers();
    @Query("UPDATE `user` SET username = :newName WHERE email = :email")
    int updateNameByEmail(String email, String newName);


    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(UsuarioEntity usuario);

    @Update
    void update(UsuarioEntity usuario);

    @Query("SELECT * FROM `user` WHERE email = :email LIMIT 1")
    UsuarioEntity findByEmail(String email);

    @androidx.room.Dao
    public interface PendingSyncDao {
        @androidx.room.Insert
        long enqueue(com.example.mividapp.room.entity.PendingSyncEntity e);
    }

}
