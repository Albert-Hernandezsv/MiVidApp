package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.annotation.NonNull;
// Quita este import si no devuelves LiveData desde aquí
// import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.CuentaDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudFinanceService;
import com.example.mividapp.utils.NetworkUtil;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CuentaRepository {

    private final Application application;
    private final AppDatabase db;
    private final CuentaDao cuentaDao;
    private final UsuarioDao usuarioDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final CloudFinanceService cloud = new CloudFinanceService();

    public CuentaRepository(@NonNull Application application) {
        this.application = application;
        this.db = AppDatabase.getInstance(application);
        this.cuentaDao = db.cuentaDao();
        this.usuarioDao = db.usuarioDao();
    }

    // ================= Utilidades internas =================

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null && u.email != null) ? u.email : "";
    }

    private JSONObject toJson(CuentaEntity c) {
        JSONObject j = new JSONObject();
        try {
            j.put("id", c.id);
            j.put("nombre", c.nombre);
            j.put("saldo", c.saldo);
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

    public void insertarOActualizar(CuentaEntity cuenta) {
        executorService.execute(() -> {
            // Local primero
            if (cuenta.id == 0) {
                long newId = cuentaDao.insertar(cuenta);
                cuenta.id = (int) newId;
            } else {
                cuentaDao.actualizar(cuenta);
            }

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.upsertCuenta(email, cuenta);
            } else {
                enqueuePending("cuenta_upsert", email, toJson(cuenta));
            }
        });
    }

    /** Elimina local y sincroniza (borra remoto o encola). */
    public void eliminar(CuentaEntity cuenta) {
        executorService.execute(() -> {
            // Local primero
            cuentaDao.eliminar(cuenta);

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.deleteCuenta(email, cuenta.id);
            } else if (!email.isEmpty()) {
                JSONObject j = new JSONObject();
                try { j.put("id", cuenta.id); } catch (Exception ignored) {}
                enqueuePending("cuenta_delete", email, j);
            }
        });
    }


    // === NUEVOS métodos públicos para alinear con tu ViewModel ===
    public androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.CuentaEntity>> obtenerCuentas() {
        return cuentaDao.listarCuentasLive();
    }

    public void insertar(com.example.mividapp.room.entity.CuentaEntity cuenta) {
        // alias cómodo: inserta si id==0, sino actualiza
        insertarOActualizar(cuenta);
    }

    public void actualizar(com.example.mividapp.room.entity.CuentaEntity cuenta) {
        insertarOActualizar(cuenta);
    }

    // === CORRECCIÓN: realmente insertar la cuenta “Efectivo” ===
    public void insertarEfectivoSiNoExiste() {
        executorService.execute(() -> {
            if (cuentaDao.existeCuenta("Efectivo") == 0) {
                com.example.mividapp.room.entity.CuentaEntity c = new com.example.mividapp.room.entity.CuentaEntity();
                c.nombre = "Efectivo";
                c.saldo = 0.0;
                // Inserción que faltaba:
                long id = cuentaDao.insertar(c);
                c.id = (int) id;

                // Opcional: también sincronizar/encolar si tienes usuario y red
                String email = currentEmailOrEmpty();
                boolean online = com.example.mividapp.utils.NetworkUtil.isOnline(application.getApplicationContext());
                if (!email.isEmpty() && online) {
                    cloud.upsertCuenta(email, c);
                } else if (!email.isEmpty()) {
                    enqueuePending("cuenta_upsert", email, toJson(c));
                }
            }
        });
    }
}
