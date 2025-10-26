package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mensuales")
public class MensualEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String concepto;
    public double monto;
    public String tipo; // "Ingreso" o "Gasto"

    public MensualEntity(String concepto, double monto, String tipo){
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
    }
}
