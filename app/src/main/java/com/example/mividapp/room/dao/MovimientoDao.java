package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.mividapp.room.entity.MovimientoEntity;

import java.util.List;

@Dao
public interface MovimientoDao {

    @Query("SELECT * FROM movimientos ORDER BY id DESC")
    LiveData<List<MovimientoEntity>> obtenerMovimientos();

    @Insert
    void insertar(MovimientoEntity mov);

    @Query("SELECT * FROM movimientos ORDER BY id DESC")
    List<MovimientoEntity> obtenerMovimientosSinLive();

}
