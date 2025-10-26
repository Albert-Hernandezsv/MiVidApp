package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.CuentaDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.CuentaEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CuentaRepository {

    private CuentaDao cuentaDao;
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    public CuentaRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        cuentaDao = db.cuentaDao();
    }

    public LiveData<List<CuentaEntity>> obtenerCuentas() {
        return cuentaDao.obtenerCuentasLive();  // si aún no tienes el liveData me avisas y te lo cambio.
    }

    public void insertar(CuentaEntity cuenta) {
        executorService.execute(() -> cuentaDao.insertar(cuenta));
    }

    public void actualizar(CuentaEntity cuenta) {
        executorService.execute(() -> cuentaDao.actualizar(cuenta));
    }

    public void eliminar(CuentaEntity cuenta) {
        executorService.execute(() -> cuentaDao.eliminar(cuenta));
    }

    public void insertarEfectivoSiNoExiste() {
        executorService.execute(() -> {
            if (cuentaDao.existeCuenta("Efectivo") == 0) {
                cuentaDao.insertar(new CuentaEntity("Efectivo", 0.0));
            }
        });
    }

}
