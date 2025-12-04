package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.annotation.NonNull;

import com.example.mividapp.room.dao.MensualDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.MensualEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudFinanceService;
import com.example.mividapp.utils.NetworkUtil;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MensualRepository {

    private final Application application;
    private final AppDatabase db;
    private final MensualDao mensualDao;
    private final UsuarioDao usuarioDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final CloudFinanceService cloud = new CloudFinanceService();

    public MensualRepository(@NonNull Application app) {
        this.application = app;
        this.db = AppDatabase.getInstance(app);
        this.mensualDao = db.mensualDao();
        this.usuarioDao = db.usuarioDao();
    }

    // ================= Utilidades internas =================

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null && u.email != null) ? u.email : "";
    }

    private JSONObject toJson(MensualEntity m) {
        JSONObject j = new JSONObject();
        try {
            j.put("id", m.id);
            j.put("nombre", m.nombre);
            j.put("monto", m.monto);
            j.put("activo", m.activo);
        } catch (Exception ignored) {}
        return j;
    }

    private void enqueuePending(String type, String email, JSONObject obj) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("email", email);
            if (type.endsWith("_delete")) {
                payload.put("id", obj.getInt("id"));
            } else {
                payload.put("data", obj);
            }
            com.example.mividapp.room.entity.PendingSyncEntity e =
                    new com.example.mividapp.room.entity.PendingSyncEntity();
            e.type = type;
            e.payloadJson = payload.toString();
            e.createdAt = System.currentTimeMillis();
            db.pendingSyncDao().enqueue(e);
        } catch (Exception ignored) {}
    }

    // ================= Operaciones públicas =================

    /** Inserta si id==0, si no actualiza. Luego sincroniza (o encola). */
    public void upsert(MensualEntity m) {
        executorService.execute(() -> {
            if (m.id == 0) {
                long newId = mensualDao.insertar(m);
                m.id = (int) newId;
            } else {
                mensualDao.actualizar(m);
            }

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.upsertMensual(email, m);
            } else {
                enqueuePending("mensual_upsert", email, toJson(m));
            }
        });
    }

    /** Elimina local y sincroniza (o encola) el borrado. */
    public void eliminar(MensualEntity m) {
        executorService.execute(() -> {
            mensualDao.eliminar(m);

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.deleteMensual(email, m.id);
            } else if (!email.isEmpty()) {
                JSONObject j = new JSONObject();
                try { j.put("id", m.id); } catch (Exception ignored) {}
                enqueuePending("mensual_delete", email, j);
            }
        });
    }

    // ==== NUEVOS MÉTODOS PARA ALINEAR CON EL VIEWMODEL ====
    public androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.MensualEntity>> getMensuales() {
        return mensualDao.listarMensualesLive();
    }

    public void insertar(com.example.mividapp.room.entity.MensualEntity m) {
        upsert(m); // llama al método que ya tienes para insertar o actualizar
    }

    public void actualizar(com.example.mividapp.room.entity.MensualEntity m) {
        upsert(m);
    }

}
