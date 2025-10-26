package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.DeudaDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.DeudaEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DeudaRepository {

    private DeudaDao deudaDao;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    public DeudaRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        deudaDao = db.deudaDao();
    }

    public LiveData<List<DeudaEntity>> obtenerDeudas(){
        return deudaDao.obtenerDeudas();
    }

    public void insertar(DeudaEntity deuda){
        executorService.execute(() -> deudaDao.insertar(deuda));
    }

    public void actualizar(DeudaEntity deuda){
        executorService.execute(() -> deudaDao.actualizar(deuda));
    }

    public void eliminar(DeudaEntity deuda){
        executorService.execute(() -> deudaDao.eliminar(deuda));
    }
}
