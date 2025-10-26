package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.CategoriaEntity;

import java.util.List;

@Dao
public interface CategoriaDao {

    @Insert
    void insert(CategoriaEntity categoria);

    @Update
    void update(CategoriaEntity categoria);

    @Delete
    void delete(CategoriaEntity categoria);

    @Query("SELECT * FROM categorias")
    LiveData<List<CategoriaEntity>> getAllCategorias();
}
