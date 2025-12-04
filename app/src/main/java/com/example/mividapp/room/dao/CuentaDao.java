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

@androidx.room.Dao
public interface CuentaDao {
    @androidx.room.Insert
    long insertar(com.example.mividapp.room.entity.CuentaEntity c);

    @androidx.room.Update
    void actualizar(com.example.mividapp.room.entity.CuentaEntity c);

    @androidx.room.Delete
    void eliminar(com.example.mividapp.room.entity.CuentaEntity c);

    @androidx.room.Query("SELECT COUNT(*) FROM cuentas WHERE nombre = :nombre")
    int existeCuenta(String nombre);

    @androidx.room.Query("SELECT * FROM cuentas ORDER BY id DESC")
    androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.CuentaEntity>> listarCuentasLive();
}
