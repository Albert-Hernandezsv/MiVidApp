package com.example.mividapp.room.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.repository.DeudaRepository;
import java.util.List;

public class DeudaViewModel extends AndroidViewModel {

    private DeudaRepository repository;
    private LiveData<List<DeudaEntity>> deudas;

    public DeudaViewModel(@NonNull Application application) {
        super(application);
        repository = new DeudaRepository(application);
        deudas = repository.obtenerDeudas();
    }

    public LiveData<List<DeudaEntity>> getDeudas(){
        return deudas;
    }

    public void insertar(DeudaEntity d){
        repository.insertar(d);
    }

    public void actualizar(DeudaEntity d){
        repository.actualizar(d);
    }

    public void eliminar(DeudaEntity d){
        repository.eliminar(d);
    }
}
