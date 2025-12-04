package com.example.mividapp.room.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.mividapp.room.entity.MovimientoEntity;
import com.example.mividapp.room.repository.MovimientoRepository;

import java.util.List;

public class MovimientoViewModel extends AndroidViewModel {

    private MovimientoRepository repo;
    private LiveData<List<MovimientoEntity>> movimientos;

    public MovimientoViewModel(@NonNull Application application) {
        super(application);
        repo = new MovimientoRepository(application);
        movimientos = repo.obtenerMovimientos();
    }

    public LiveData<List<MovimientoEntity>> getMovimientos(){
        return movimientos;
    }

    public void insertar(MovimientoEntity m){
        repo.insertar(m);
    }
}
