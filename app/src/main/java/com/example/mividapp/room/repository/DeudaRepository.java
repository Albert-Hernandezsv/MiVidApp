package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.annotation.NonNull;

import com.example.mividapp.room.dao.DeudaDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudFinanceService;
import com.example.mividapp.utils.NetworkUtil;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DeudaRepository {

    private final Application application;
    private final AppDatabase db;
    private final DeudaDao deudaDao;
    private final UsuarioDao usuarioDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final CloudFinanceService cloud = new CloudFinanceService();

    public DeudaRepository(@NonNull Application app) {
        this.application = app;
        this.db = AppDatabase.getInstance(app);
        this.deudaDao = db.deudaDao();
        this.usuarioDao = db.usuarioDao();
    }

    // ================= Utilidades internas =================

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null && u.email != null) ? u.email : "";
    }

    private JSONObject toJson(DeudaEntity d) {
        JSONObject j = new JSONObject();
        try {
            j.put("id", d.id);
            j.put("acreedor", d.acreedor);
            j.put("monto", d.monto);
            j.put("saldoPendiente", d.saldoPendiente);
            j.put("estado", d.estado); // "ACTIVA", "PAGADA", etc.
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

    /** Inserta si id==0, si no, actualiza. Sincroniza en línea o encola. */
    public void upsert(DeudaEntity d) {
        executorService.execute(() -> {
            if (d.id == 0) {
                long newId = deudaDao.insertar(d);
                d.id = (int) newId;
            } else {
                deudaDao.actualizar(d);
            }

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.upsertDeuda(email, d);
            } else {
                enqueuePending("deuda_upsert", email, toJson(d));
            }
        });
    }

    /** Elimina localmente y sincroniza (o encola) el borrado. */
    public void eliminar(DeudaEntity d) {
        executorService.execute(() -> {
            deudaDao.eliminar(d);

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.deleteDeuda(email, d.id);
            } else if (!email.isEmpty()) {
                JSONObject j = new JSONObject();
                try { j.put("id", d.id); } catch (Exception ignored) {}
                enqueuePending("deuda_delete", email, j);
            }
        });
    }

    // === NUEVOS: para alinear con DeudaViewModel ===
    public androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.DeudaEntity>> obtenerDeudas() {
        return deudaDao.listarDeudasLive();
    }

    public void insertar(com.example.mividapp.room.entity.DeudaEntity d) {
        upsert(d); // inserta si id==0
    }

    public void actualizar(com.example.mividapp.room.entity.DeudaEntity d) {
        upsert(d); // actualiza si id!=0
    }

}
