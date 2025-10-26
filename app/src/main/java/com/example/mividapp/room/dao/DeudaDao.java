package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.DeudaEntity;

import java.util.List;

@Dao
public interface DeudaDao {

    @Query("SELECT * FROM deudas")
    LiveData<List<DeudaEntity>> obtenerDeudas();


    @Insert
    void insertar(DeudaEntity deuda);

    @Update
    void actualizar(DeudaEntity deuda);

    @Delete
    void eliminar(DeudaEntity deuda);
}
