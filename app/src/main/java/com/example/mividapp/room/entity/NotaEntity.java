package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "notas")
public class NotaEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String titulo;
    public String contenido;
    public long fecha;      // epoch millis
    public int categoriaId;

    // ✅ Requerido por Room y para usar new NotaEntity() en SyncWorker
    public NotaEntity() {}

    // Opcional: ctor conveniente con fecha long
    @Ignore
    public NotaEntity(String titulo, String contenido, long fecha, int categoriaId) {
        this.titulo = titulo;
        this.contenido = contenido;
        this.fecha = fecha;
        this.categoriaId = categoriaId;
    }

    // Opcional: ctor que acepta String y convierte a long (para llamadas antiguas)
    @Ignore
    public NotaEntity(String titulo, String contenido, String fechaStr, int categoriaId) {
        this.titulo = titulo;
        this.contenido = contenido;
        try {
            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault());
            sdf.setLenient(false);
            this.fecha = sdf.parse(fechaStr).getTime();
        } catch (Exception e) {
            this.fecha = System.currentTimeMillis();
        }
        this.categoriaId = categoriaId;
    }
}
