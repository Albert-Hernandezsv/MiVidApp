package com.example.mividapp.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.mividapp.room.entity.CategoriaEntity;

import java.util.List;


@androidx.room.Dao
public interface CategoriaDao {

    @androidx.room.Insert
    long insertar(com.example.mividapp.room.entity.CategoriaEntity c);

    @androidx.room.Update
    void actualizar(com.example.mividapp.room.entity.CategoriaEntity c);

    @androidx.room.Delete
    void eliminar(com.example.mividapp.room.entity.CategoriaEntity c);

    @androidx.room.Query("SELECT * FROM categorias ORDER BY id DESC")
    androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.CategoriaEntity>> listarCategoriasLive();
}

