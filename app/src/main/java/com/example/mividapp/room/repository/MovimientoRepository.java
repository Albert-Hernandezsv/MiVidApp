package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.annotation.NonNull;

import com.example.mividapp.room.dao.MovimientoDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.MovimientoEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudFinanceService;
import com.example.mividapp.utils.NetworkUtil;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MovimientoRepository {

    private final Application application;
    private final AppDatabase db;
    private final MovimientoDao movimientoDao;
    private final UsuarioDao usuarioDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final CloudFinanceService cloud = new CloudFinanceService();

    public MovimientoRepository(@NonNull Application app) {
        this.application = app;
        this.db = AppDatabase.getInstance(app);
        this.movimientoDao = db.movimientoDao();
        this.usuarioDao = db.usuarioDao();
    }

    // ================= Utilidades internas =================

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null && u.email != null) ? u.email : "";
    }

    private JSONObject toJson(MovimientoEntity m) {
        JSONObject j = new JSONObject();
        try {
            j.put("id", m.id);
            j.put("cuentaId", m.cuentaId);
            j.put("cuentaDestinoId", m.cuentaDestinoId);
            j.put("categoriaId", m.categoriaId);
            j.put("tipo", m.tipo);      // "INGRESO", "EGRESO", "TRANSFERENCIA"
            j.put("monto", m.monto);
            j.put("fecha", m.fecha);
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
    public void upsert(MovimientoEntity m) {
        executorService.execute(() -> {
            if (m.id == 0) {
                long newId = movimientoDao.insertar(m);
                m.id = (int) newId;
            } else {
                movimientoDao.actualizar(m);
            }

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.upsertMovimiento(email, m);
            } else {
                enqueuePending("movimiento_upsert", email, toJson(m));
                }
        });
    }

    /** Elimina local y sincroniza (o encola) el borrado. */
    public void eliminar(MovimientoEntity m) {
        executorService.execute(() -> {
            movimientoDao.eliminar(m);

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.deleteMovimiento(email, m.id);
            } else if (!email.isEmpty()) {
                JSONObject j = new JSONObject();
                try { j.put("id", m.id); } catch (Exception ignored) {}
                enqueuePending("movimiento_delete", email, j);
            }
        });
    }

    // dentro de MovimientoRepository

    // Exponer los movimientos como LiveData (lectura directa del DAO)
    public androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.MovimientoEntity>> obtenerMovimientos() {
        return movimientoDao.obtenerMovimientos();
    }

    // Alias para insertar: si id==0 insertará dentro de upsert
    public void insertar(com.example.mividapp.room.entity.MovimientoEntity m) {
        upsert(m);
    }



}
