package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movimientos")
public class MovimientoEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String concepto;
    public double monto;
    public String tipo;       // "Ingreso" o "Egreso"
    public int cuentaId;
    public Integer deudaId;   // nullable
    public String fecha;      // formato "yyyy-MM-dd"

    public MovimientoEntity(String concepto, double monto, String tipo, int cuentaId, Integer deudaId, String fecha) {
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
        this.cuentaId = cuentaId;
        this.deudaId = deudaId;
        this.fecha = fecha;
    }
}
