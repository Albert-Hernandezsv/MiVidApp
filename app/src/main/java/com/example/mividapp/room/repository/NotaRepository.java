package com.example.mividapp.room.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.mividapp.room.dao.NotaDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.NotaEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudNotesService;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class NotaRepository {

    private final NotaDao notaDao;
    private final UsuarioDao usuarioDao;
    private final CloudNotesService cloud;
    private final LiveData<List<NotaEntity>> allNotas;

    public NotaRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        notaDao = db.notaDao();
        usuarioDao = db.usuarioDao();
        allNotas = notaDao.getAllNotas();
        cloud = new CloudNotesService();
    }

    public LiveData<List<NotaEntity>> getAllNotas() {
        return allNotas;
    }

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null && u.email != null) ? u.email : "";
    }

    // Guardar primero en local, luego respaldo
    public void insertLocalThenBackup(NotaEntity n, Runnable onBackupOk, Consumer<String> onBackupFail) {
        Executors.newSingleThreadExecutor().execute(() -> {
            long newId = notaDao.insert(n);
            n.id = (int) newId; // MUY IMPORTANTE: ahora el doc en Firestore usará el mismo id

            String email = currentEmailOrEmpty();
            if (!email.isEmpty()) {
                cloud.upsertNota(email, n)
                        .addOnSuccessListener(v -> { if (onBackupOk != null) onBackupOk.run(); })
                        .addOnFailureListener(e -> { if (onBackupFail != null) onBackupFail.accept(e.getMessage()); });
            }
        });
    }

    public void updateLocalThenBackup(NotaEntity n, Runnable onBackupOk, Consumer<String> onBackupFail) {
        Executors.newSingleThreadExecutor().execute(() -> {
            // n.id DEBE venir con el id existente (¡no recrees el objeto sin id!)
            int rows = notaDao.update(n);
            if (rows > 0) {
                String email = currentEmailOrEmpty();
                if (!email.isEmpty()) {
                    cloud.upsertNota(email, n)
                            .addOnSuccessListener(v -> { if (onBackupOk != null) onBackupOk.run(); })
                            .addOnFailureListener(e -> { if (onBackupFail != null) onBackupFail.accept(e.getMessage()); });
                }
            }
        });
    }


    public void deleteLocalThenBackup(NotaEntity n, Runnable onBackupOk, Consumer<String> onBackupFail) {
        Executors.newSingleThreadExecutor().execute(() -> {
            notaDao.delete(n);
            String email = currentEmailOrEmpty();
            if (!email.isEmpty()) {
                cloud.deleteNota(email, n.id)
                        .addOnSuccessListener(v -> { if (onBackupOk != null) onBackupOk.run(); })
                        .addOnFailureListener(e -> { if (onBackupFail != null) onBackupFail.accept(e.getMessage()); });
            }
        });
    }
}
