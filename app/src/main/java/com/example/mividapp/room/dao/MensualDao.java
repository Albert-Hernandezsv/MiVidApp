package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.MensualEntity;

import java.util.List;

@Dao
public interface MensualDao {
    @Query("SELECT * FROM mensuales")
    LiveData<List<MensualEntity>> obtenerTodos();

    @Insert
    void insertar(MensualEntity m);

    @Delete
    void eliminar(MensualEntity m);

    @Update
    void actualizar(MensualEntity mensual);

}
