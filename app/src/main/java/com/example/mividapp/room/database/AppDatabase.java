package com.example.mividapp.room.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.mividapp.room.dao.ActividadDao;
import com.example.mividapp.room.dao.CategoriaDao;
import com.example.mividapp.room.dao.CuentaDao;
import com.example.mividapp.room.dao.DeudaDao;
import com.example.mividapp.room.dao.MensualDao;
import com.example.mividapp.room.dao.MovimientoDao;
import com.example.mividapp.room.dao.NotaDao;
import com.example.mividapp.room.dao.PendingSyncDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.entity.CategoriaEntity;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.entity.MensualEntity;
import com.example.mividapp.room.entity.MovimientoEntity;
import com.example.mividapp.room.entity.NotaEntity;
import com.example.mividapp.room.entity.PendingSyncEntity;
import com.example.mividapp.room.entity.UsuarioEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {ActividadEntity.class, CategoriaEntity.class, NotaEntity.class, CuentaEntity.class, DeudaEntity.class, MovimientoEntity.class, MensualEntity.class, UsuarioEntity.class, PendingSyncEntity.class }, version =2, exportSchema = false)

public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase INSTANCE;
    public abstract ActividadDao actividadDao();
    public abstract CategoriaDao categoriaDao();
    public abstract NotaDao notaDao();
    public abstract CuentaDao cuentaDao();
    public abstract DeudaDao deudaDao();
    public abstract MovimientoDao movimientoDao();
    public abstract MensualDao mensualDao();
    public abstract UsuarioDao usuarioDao();
    public abstract PendingSyncDao pendingSyncDao();



    public static AppDatabase getInstance(Context ctx) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(ctx.getApplicationContext(),
                                    AppDatabase.class, "mividapp.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

}
