package com.example.mividapp.room.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.mividapp.room.entity.MensualEntity;
import com.example.mividapp.room.repository.MensualRepository;

import java.util.List;

public class MensualViewModel extends AndroidViewModel {

    private MensualRepository repo;
    private LiveData<List<MensualEntity>> lista;

    public MensualViewModel(@NonNull Application app){
        super(app);
        repo = new MensualRepository(app);
        lista = repo.getMensuales();
    }

    public LiveData<List<MensualEntity>> getMensuales(){ return lista; }
    public void insertar(MensualEntity m){ repo.insertar(m); }
    public void eliminar(MensualEntity m){ repo.eliminar(m); }

    public void actualizar(MensualEntity m){
        repo.actualizar(m);
    }



}

