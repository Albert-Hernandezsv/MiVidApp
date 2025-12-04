package com.example.mividapp.room.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.example.mividapp.room.dao.ActividadDao;
import com.example.mividapp.room.dao.PendingSyncDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.entity.PendingSyncEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudActivitiesService;
import com.example.mividapp.services.SyncWorker;
import org.json.JSONObject;
import java.util.List;
import java.util.function.Consumer;

public class ActividadRepository {
    private final ActividadDao actividadDao;
    private final UsuarioDao usuarioDao;
    private final PendingSyncDao pendingDao;
    private final CloudActivitiesService cloud;
    private final LiveData<List<ActividadEntity>> allActividades;
    private final Application app;

    public ActividadRepository(Application application) {
        this.app = application;
        AppDatabase db = AppDatabase.getInstance(application);
        actividadDao = db.actividadDao();
        usuarioDao = db.usuarioDao();
        pendingDao = db.pendingSyncDao();
        cloud = new CloudActivitiesService();
        allActividades = actividadDao.getAllActividades();
    }

    public LiveData<List<ActividadEntity>> getAllActividades() { return allActividades; }

    public long insertLocalThenBackup(ActividadEntity a, Runnable ok, Consumer<String> fail) {
        long id = actividadDao.insert(a);
        a.id = (int) id;
        syncOrEnqueue(a);
        return id;
    }

    public int updateLocalThenBackup(ActividadEntity a, Runnable ok, Consumer<String> fail) {
        int rows = actividadDao.update(a);
        if(rows > 0) syncOrEnqueue(a);
        return rows;
    }

    public int deleteLocalThenBackup(ActividadEntity a, Runnable ok, Consumer<String> fail) {
        int rows = actividadDao.delete(a);
        if(rows > 0) {
            String email = currentEmailOrEmpty();
            if(!email.isEmpty()) cloud.deleteActividad(email, a.id);
        }
        return rows;
    }

    private void syncOrEnqueue(ActividadEntity a) {
        String email = currentEmailOrEmpty();
        if(email.isEmpty()) return;
        cloud.upsertActividad(email, a).addOnFailureListener(e -> enqueueActividadUpsert(email, a));
    }

    private void enqueueActividadUpsert(String email, ActividadEntity a) {
        try {
            JSONObject j = new JSONObject();
            j.put("email", email); j.put("id", a.id); j.put("titulo", a.titulo);
            j.put("descripcion", a.descripcion); j.put("fecha", a.fecha); j.put("terminada", a.terminada);

            PendingSyncEntity p = new PendingSyncEntity();
            p.type = "ACTIVIDAD_UPSERT"; p.payloadJson = j.toString(); p.createdAt = System.currentTimeMillis();

            AppDatabase.databaseWriteExecutor.execute(() -> {
                pendingDao.enqueue(p);
                SyncWorker.enqueueNow(app);
            });
        } catch (Exception e) {}
    }

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null) ? u.email : "";
    }
}