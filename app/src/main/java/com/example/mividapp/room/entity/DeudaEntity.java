package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "deudas")
public class DeudaEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombre;
    public String acreedor;
    public double monto;
    public double saldoPendiente;
    public String estado;

    public DeudaEntity(String nombre, double monto) {
        this.nombre = nombre;
        this.monto = monto;
    }

    public DeudaEntity(){

    }
}
