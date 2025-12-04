package com.example.mividapp.room.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.repository.CuentaRepository;

import java.util.List;

public class CuentaViewModel extends AndroidViewModel {

    private CuentaRepository repository;
    private LiveData<List<CuentaEntity>> cuentas;

    public CuentaViewModel(@NonNull Application application) {
        super(application);
        repository = new CuentaRepository(application);
        cuentas = repository.obtenerCuentas();
    }

    public LiveData<List<CuentaEntity>> getCuentas() {
        return cuentas;
    }

    public void insertar(CuentaEntity c){
        repository.insertar(c);
    }

    public void actualizar(CuentaEntity c){
        repository.actualizar(c);
    }

    public void eliminar(CuentaEntity c){
        repository.eliminar(c);
    }

    public void crearEfectivoInicial(){
        repository.insertarEfectivoSiNoExiste();
    }

}
