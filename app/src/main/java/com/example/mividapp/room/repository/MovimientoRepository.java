package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.MovimientoDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.MovimientoEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MovimientoRepository {

    private MovimientoDao movimientoDao;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    public MovimientoRepository(Application app) {
        movimientoDao = AppDatabase.getInstance(app).movimientoDao();
    }

    public LiveData<List<MovimientoEntity>> obtenerMovimientos(){
        return movimientoDao.obtenerMovimientos();
    }

    public void insertar(MovimientoEntity m){
        executor.execute(() -> movimientoDao.insertar(m));
    }

    public List<MovimientoEntity> obtenerMovimientosSinLive() {
        return movimientoDao.obtenerMovimientosSinLive();
    }

}
