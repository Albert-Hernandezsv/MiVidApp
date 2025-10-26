package com.example.mividapp.room.dao;


import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.viewmodel.CuentaViewModel;

import java.util.List;

@Dao
public interface CuentaDao {

    @Query("SELECT COUNT(*) FROM cuentas WHERE nombre = :nombreCuenta")
    int existeCuenta(String nombreCuenta);

    @Query("SELECT * FROM cuentas")
    LiveData<List<CuentaEntity>> obtenerCuentasLive();

    @Insert
    void insertar(CuentaEntity cuenta);

    @Update
    void actualizar(CuentaEntity cuenta);

    @Delete
    void eliminar(CuentaEntity cuenta);
}

