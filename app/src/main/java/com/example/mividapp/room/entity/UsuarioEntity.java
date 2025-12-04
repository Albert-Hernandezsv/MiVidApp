package com.example.mividapp.room.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user")
public class UsuarioEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    @ColumnInfo(name = "username")
    public String username;

    @NonNull
    @ColumnInfo(name = "email")
    public String email;

    @NonNull
    @ColumnInfo(name = "password_hash")
    public String passwordHash;

    public UsuarioEntity(String username, String email, String password_hash) {
        this.username = username;
        this.email = email;
        this.passwordHash = password_hash;
    }
    public UsuarioEntity() {
    }
}
