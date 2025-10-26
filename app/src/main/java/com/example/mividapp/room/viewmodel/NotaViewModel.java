package com.example.mividapp.room.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.mividapp.room.entity.NotaEntity;
import com.example.mividapp.room.repository.NotaRepository;

import java.util.List;
import java.util.function.Consumer; // Si te da error, ver nota al final.

public class NotaViewModel extends AndroidViewModel {

    private final NotaRepository repository;
    private final LiveData<List<NotaEntity>> allNotas;

    public NotaViewModel(@NonNull Application application) {
        super(application);
        repository = new NotaRepository(application);
        allNotas = repository.getAllNotas();
    }

    public LiveData<List<NotaEntity>> getAllNotas() {
        return allNotas;
    }

    // ------- Inserción -------
    /** Inserta local y respalda en Firestore (sin callbacks). */
    public void insert(NotaEntity nota) {
        repository.insertLocalThenBackup(nota, null, null);
    }

    /** Inserta con callbacks opcionales. */
    public void insert(NotaEntity nota, Runnable onBackupOk, Consumer<String> onBackupFail) {
        repository.insertLocalThenBackup(nota, onBackupOk, onBackupFail);
    }

    // ------- Update -------
    public void update(NotaEntity nota) {
        repository.updateLocalThenBackup(nota, null, null);
    }

    public void update(NotaEntity nota, Runnable onBackupOk, Consumer<String> onBackupFail) {
        repository.updateLocalThenBackup(nota, onBackupOk, onBackupFail);
    }

    // ------- Delete -------
    public void delete(NotaEntity nota) {
        repository.deleteLocalThenBackup(nota, null, null);
    }

    public void delete(NotaEntity nota, Runnable onBackupOk, Consumer<String> onBackupFail) {
        repository.deleteLocalThenBackup(nota, onBackupOk, onBackupFail);
    }
}
