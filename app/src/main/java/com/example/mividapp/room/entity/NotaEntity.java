package com.example.mividapp.room.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notas")
public class NotaEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String titulo;
    public String contenido;
    public String fecha;    // fecha automática como texto
    public int categoriaId; // relación hacia CategoriaEntity

    public NotaEntity(String titulo, String contenido, String fecha, int categoriaId) {
        this.titulo = titulo;
        this.contenido = contenido;
        this.fecha = fecha;
        this.categoriaId = categoriaId;
    }
}
