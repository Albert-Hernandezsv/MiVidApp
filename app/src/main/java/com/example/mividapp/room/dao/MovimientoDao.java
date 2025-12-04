package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.MovimientoEntity;

import java.util.List;

@Dao
public interface MovimientoDao {

    @Insert
    long insertar(MovimientoEntity m);

    @Update
    void actualizar(MovimientoEntity m);

    @Delete
    void eliminar(MovimientoEntity m);

    @Query("SELECT * FROM movimientos ORDER BY id DESC")
    LiveData<List<MovimientoEntity>> obtenerMovimientos();

    @Query("SELECT * FROM movimientos ORDER BY id DESC")
    List<MovimientoEntity> obtenerMovimientosSinLive();
}
