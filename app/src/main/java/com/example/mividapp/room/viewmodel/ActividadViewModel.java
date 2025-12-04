package com.example.mividapp.room.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.repository.ActividadRepository;
import java.util.List;

public class ActividadViewModel extends AndroidViewModel {
    private final ActividadRepository repository;
    private final LiveData<List<ActividadEntity>> allActividades;

    public ActividadViewModel(@NonNull Application application) {
        super(application);
        repository = new ActividadRepository(application);
        allActividades = repository.getAllActividades();
    }

    public LiveData<List<ActividadEntity>> getAllActividades() { return allActividades; }

    public void insert(ActividadEntity a) {
        AppDatabase.databaseWriteExecutor.execute(() -> repository.insertLocalThenBackup(a, null, null));
    }
    public void update(ActividadEntity a) {
        AppDatabase.databaseWriteExecutor.execute(() -> repository.updateLocalThenBackup(a, null, null));
    }
    public void delete(ActividadEntity a) {
        AppDatabase.databaseWriteExecutor.execute(() -> repository.deleteLocalThenBackup(a, null, null));
    }
}