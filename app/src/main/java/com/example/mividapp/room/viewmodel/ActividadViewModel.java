package com.example.mividapp.room.viewmodel;


import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.repository.ActividadRepository;

import java.util.List;

public class ActividadViewModel extends AndroidViewModel {

    private final ActividadRepository repository;
    private final LiveData<List<ActividadEntity>> allActividades;
    private final MutableLiveData<String> _messages = new MutableLiveData<>();
    public LiveData<String> messages = _messages;

    public ActividadViewModel(@NonNull Application application) {
        super(application);
        repository = new ActividadRepository(application);
        // Requiere que el repo exponga este método como passthrough al DAO:
        // public LiveData<List<ActividadEntity>> getAllActividades()
            allActividades = repository.getAllActividades();
    }

    public LiveData<List<ActividadEntity>> getAllActividades() {
        return allActividades;
    }

    public void insert(ActividadEntity a) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = repository.insertLocalThenBackup(
                    a,
                    () -> post("Respaldo en nube OK"),
                    err -> post("Respaldo falló: " + err)
            );
            post("Guardado local (id=" + id + ")");
        });
    }

    public void update(ActividadEntity a) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rows = repository.updateLocalThenBackup(
                    a,
                    () -> post("Respaldo en nube OK"),
                    err -> post("Respaldo falló: " + err)
            );
            if (rows > 0) post("Actualizado local");
            else post("No se pudo actualizar local");
        });
    }

    public void delete(ActividadEntity a) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rows = repository.deleteLocalThenBackup(
                    a,
                    () -> post("Respaldo borrado en nube"),
                    err -> post("Respaldo no se borró en nube: " + err)
            );
            if (rows > 0) post("Eliminado local");
            else post("No se pudo eliminar local");
        });
    }

    private void post(String msg) {
        _messages.postValue(msg);
    }
}
