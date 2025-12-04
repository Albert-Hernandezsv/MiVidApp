package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.NotaEntity;
import java.util.List;

@Dao
public interface NotaDao {
    @Insert
    long insert(NotaEntity nota);

    @Update
    int update(NotaEntity nota);

    @Delete
    int delete(NotaEntity nota);

    @Query("SELECT * FROM notas ORDER BY id DESC")
    LiveData<List<NotaEntity>> getAllNotas();

    @Query("SELECT * FROM notas ORDER BY id ASC")
    List<NotaEntity> getAllForSync();

    // Limpieza para cambio de usuario ---
    @Query("DELETE FROM notas")
    void deleteAll();
}