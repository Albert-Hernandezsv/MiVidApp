// com/example/mividapp/room/repository/ActividadRepository.java
package com.example.mividapp.room.repository;

import static android.content.ContentValues.TAG;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.ActividadDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudActivitiesService;

import java.util.List;

public class ActividadRepository {

    private final ActividadDao actividadDao;
    private final UsuarioDao usuarioDao;
    private final CloudActivitiesService cloud;

    // LiveData que el ViewModel observará
    private final LiveData<List<ActividadEntity>> allActividades;

    public ActividadRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        actividadDao = db.actividadDao();
        usuarioDao = db.usuarioDao();
        cloud = new CloudActivitiesService();

        allActividades = actividadDao.getAllActividades();
    }

    /** Getter que tu ViewModel llama */
    public LiveData<List<ActividadEntity>> getAllActividades() {
        return allActividades;
    }

    /** LOCAL primero. Si ok, intenta respaldo. Si falla respaldo, NO revierte local. */
    public long insertLocalThenBackup(ActividadEntity a,
                                      Runnable onBackupOk,
                                      java.util.function.Consumer<String> onBackupFail) {
        long newId = actividadDao.insert(a);   // <-- requiere que @Insert retorne long
        a.id = (int) newId;
        Log.d(TAG, "Insert LOCAL ok. id=" + newId + "  titulo=" + a.titulo);

        String email = currentEmailOrEmpty();
        if (!email.isEmpty()) {
            cloud.upsertActividad(email, a)
                    .addOnSuccessListener(v -> {
                        String path = "usuarios/" + email + "/actividades/" + a.id; // o "users/" si ese usas
                        Log.d("FirestorePATH", "Escribiendo en: " + path);
                        Log.d(TAG, "Firestore upsertActividad OK id=" + a.id);

                        if (onBackupOk != null) onBackupOk.run(); })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Firestore upsertActividad FAIL", e);
                        if (onBackupFail != null) onBackupFail.accept(e.getMessage()); });
        }
        return newId;
    }

    public int updateLocalThenBackup(ActividadEntity a,
                                     Runnable onBackupOk,
                                     java.util.function.Consumer<String> onBackupFail) {
        int rows = actividadDao.update(a);
        if (rows > 0) {
            String email = currentEmailOrEmpty();
            if (!email.isEmpty()) {
                cloud.upsertActividad(email, a)
                        .addOnSuccessListener(v -> { if (onBackupOk != null) onBackupOk.run(); })
                        .addOnFailureListener(e -> { if (onBackupFail != null) onBackupFail.accept(e.getMessage()); });
            }
        }
        return rows;
    }

    public int deleteLocalThenBackup(ActividadEntity a,
                                     Runnable onBackupOk,
                                     java.util.function.Consumer<String> onBackupFail) {
        int rows = actividadDao.delete(a);
        if (rows > 0) {
            String email = currentEmailOrEmpty();
            if (!email.isEmpty()) {
                cloud.deleteActividad(email, a.id)
                        .addOnSuccessListener(v -> { if (onBackupOk != null) onBackupOk.run(); })
                        .addOnFailureListener(e -> { if (onBackupFail != null) onBackupFail.accept(e.getMessage()); });
            }
        }
        return rows;
    }

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        String email = (u != null && u.email != null) ? u.email : "";
        if (email.isEmpty()) {
            Log.w(TAG, "No hay email de usuario => NO se respalda en Firestore");
        } else {
            Log.d(TAG, "Email para backup: " + email);
        }

        return email;
    }

}
