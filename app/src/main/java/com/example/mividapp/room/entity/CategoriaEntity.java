package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categorias")
public class CategoriaEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombre;
    public String colorHex; // ejemplo: "#FFA500"

    public CategoriaEntity(String nombre, String colorHex) {
        this.nombre = nombre;
        this.colorHex = colorHex;
    }
}
