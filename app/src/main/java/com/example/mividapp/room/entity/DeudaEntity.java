package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "deudas")
public class DeudaEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombre;
    public double monto;

    public DeudaEntity(String nombre, double monto) {
        this.nombre = nombre;
        this.monto = monto;
    }
}
