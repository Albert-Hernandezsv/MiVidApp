package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.MensualDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.MensualEntity;

import java.util.List;
import java.util.concurrent.Executors;

public class MensualRepository {
    private MensualDao mensualDao;
    private LiveData<List<MensualEntity>> lista;

    public MensualRepository(Application app){
        AppDatabase db = AppDatabase.getInstance(app);
        mensualDao = db.mensualDao();
        lista = mensualDao.obtenerTodos();
    }

    public LiveData<List<MensualEntity>> getMensuales(){ return lista; }

    public void insertar(MensualEntity m){
        Executors.newSingleThreadExecutor().execute(() -> mensualDao.insertar(m));
    }

    public void eliminar(MensualEntity m){
        Executors.newSingleThreadExecutor().execute(() -> mensualDao.eliminar(m));
    }

    public void actualizar(MensualEntity m){
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mensualDao.actualizar(m);
        });
    }

}
