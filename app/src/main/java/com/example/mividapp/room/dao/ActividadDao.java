package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.ActividadEntity;

import java.util.List;

@Dao
public interface ActividadDao {

    @Insert
    long insert(ActividadEntity actividad);

    @Update
    int update(ActividadEntity actividad);

    @Delete
    int delete(ActividadEntity actividad);

    @Query("SELECT * FROM actividades ORDER BY id DESC")
    LiveData<List<ActividadEntity>> getAllActividades();

    @Query("SELECT * FROM actividades ORDER BY id ASC")
    List<ActividadEntity> getAllForSync();

    // Esto es necesario para borrar las actividades cuando cambia el usuario
    @Query("DELETE FROM actividades")
    void deleteAll();
}