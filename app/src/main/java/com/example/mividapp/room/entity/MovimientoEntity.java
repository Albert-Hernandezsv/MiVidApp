package com.example.mividapp.room.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "movimientos")
public class MovimientoEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "concepto")
    public String concepto;            // si aún lo usas; si no, puedes borrarlo y migrar

    @ColumnInfo(name = "monto")
    public double monto;

    @NonNull
    @ColumnInfo(name = "tipo")         // "INGRESO", "EGRESO", "TRANSFERENCIA"
    public String tipo = "EGRESO";

    @ColumnInfo(name = "cuentaId")
    public int cuentaId;

    @ColumnInfo(name = "deudaId")
    public Integer deudaId;            // nullable

    @ColumnInfo(name = "fecha")
    public long fecha;                 // epoch millis (antes parecía String)

    @ColumnInfo(name = "cuentaDestinoId")
    public int cuentaDestinoId;        // 0 si no aplica

    @ColumnInfo(name = "categoriaId")
    public int categoriaId;            // 0 si no aplica

    @ColumnInfo(name = "nota")
    public String nota;                // opcional

    // Constructor vacío requerido por Room
    public MovimientoEntity() {}

    // Si quieres un constructor de conveniencia, márcalo con @Ignore
    @Ignore
    public MovimientoEntity(String concepto, double monto, String tipo, int cuentaId,
                             int cuentaDestinoId, long fecha) {
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
        this.cuentaId = cuentaId;
        this.fecha = fecha;
        this.cuentaDestinoId = cuentaDestinoId;
    }
}
