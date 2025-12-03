package com.example.mividapp.services;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.dao.PendingSyncDao;
import com.example.mividapp.room.entity.PendingSyncEntity;

import java.util.List;

public class SyncWorker extends Worker {

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(ctx);
        PendingSyncDao pdao = db.pendingSyncDao();

        // Traer todos los pendientes
        List<PendingSyncEntity> list = pdao.listAll();

        for (PendingSyncEntity e : list) {
            try {
                org.json.JSONObject obj = new org.json.JSONObject(e.payloadJson);
                String email = obj.optString("email", "");

                // 🔧 Intentar completar email desde DB si viene vacío
                if (email.isEmpty()) {
                    try {
                        AppDatabase db2 = AppDatabase.getInstance(getApplicationContext());
                        com.example.mividapp.room.entity.UsuarioEntity u = db2.usuarioDao().getSingleUser();
                        if (u != null && u.email != null && !u.email.isEmpty()) {
                            email = u.email;
                            obj.put("email", email); // reinyecta en payload
                        }
                    } catch (Exception ignored) {}
                }

                // ❗ Si sigue vacío, NO borrar. Se reintentará en la próxima ejecución.
                if (email.isEmpty()) {
                    android.util.Log.w("SyncWorker", "Pendiente sin email, reintento luego. id=" + e.id);
                    continue;
                }

                boolean ok = dispatchFinanceOrNotes(e.type, obj);
                if (ok) {
                    pdao.deleteById(e.id);
                }
            } catch (Exception ex) {
                // si hay error de parseo, lo quitamos para no atascar la cola
                pdao.deleteById(e.id);
            }
        }

        return Result.success();
    }

    private boolean dispatchFinanceOrNotes(String type, org.json.JSONObject obj) {
        CloudFinanceService finance = new CloudFinanceService();
        CloudNotesService notes = new CloudNotesService();

        String email = obj.optString("email", "");

        try {
            switch (type) {
                // ====== NOTAS ======
                case "nota_upsert": {
                    org.json.JSONObject j = obj.getJSONObject("data");
                    com.example.mividapp.room.entity.NotaEntity n = new com.example.mividapp.room.entity.NotaEntity();
                    n.id = j.getInt("id");
                    n.titulo = j.optString("titulo", "");
                    n.contenido = j.optString("contenido", "");
                    n.fecha = j.optLong("fecha", System.currentTimeMillis());
                    notes.upsertNota(email, n);
                    return true;
                }
                case "nota_delete": {
                    int id = obj.getInt("id");
                    notes.deleteNota(email, id);
                    return true;
                }

                // ====== FINANZAS: CUENTAS ======
                case "cuenta_upsert": {
                    org.json.JSONObject j = obj.getJSONObject("data");
                    com.example.mividapp.room.entity.CuentaEntity c = new com.example.mividapp.room.entity.CuentaEntity();
                    c.id = j.getInt("id");
                    c.nombre = j.optString("nombre", "");
                    c.saldo = j.optDouble("saldo", 0.0);
                    finance.upsertCuenta(email, c);
                    return true;
                }
                case "cuenta_delete": {
                    int id = obj.getInt("id");
                    finance.deleteCuenta(email, id);
                    return true;
                }

                // ====== FINANZAS: CATEGORÍAS ======
                case "categoria_upsert": {
                    org.json.JSONObject j = obj.getJSONObject("data");
                    com.example.mividapp.room.entity.CategoriaEntity c = new com.example.mividapp.room.entity.CategoriaEntity();
                    c.id = j.getInt("id");
                    c.nombre = j.optString("nombre", "");
                    c.tipo = j.optString("tipo", "EGRESO");
                    finance.upsertCategoria(email, c);
                    return true;
                }
                case "categoria_delete": {
                    int id = obj.getInt("id");
                    finance.deleteCategoria(email, id);
                    return true;
                }

                // ====== FINANZAS: DEUDAS ======
                case "deuda_upsert": {
                    org.json.JSONObject j = obj.getJSONObject("data");
                    com.example.mividapp.room.entity.DeudaEntity d = new com.example.mividapp.room.entity.DeudaEntity();
                    d.id = j.getInt("id");
                    d.acreedor = j.optString("acreedor", "");
                    d.monto = j.optDouble("monto", 0.0);
                    d.saldoPendiente = j.optDouble("saldoPendiente", 0.0);
                    d.estado = j.optString("estado", "ACTIVA");
                    finance.upsertDeuda(email, d);
                    return true;
                }
                case "deuda_delete": {
                    int id = obj.getInt("id");
                    finance.deleteDeuda(email, id);
                    return true;
                }

                // ====== FINANZAS: MOVIMIENTOS ======
                case "movimiento_upsert": {
                    org.json.JSONObject j = obj.getJSONObject("data");
                    com.example.mividapp.room.entity.MovimientoEntity m = new com.example.mividapp.room.entity.MovimientoEntity();
                    m.id = j.getInt("id");
                    m.cuentaId = j.optInt("cuentaId", 0);
                    m.cuentaDestinoId = j.optInt("cuentaDestinoId", 0);
                    m.categoriaId = j.optInt("categoriaId", 0);
                    m.tipo = j.optString("tipo", "EGRESO");
                    m.monto = j.optDouble("monto", 0.0);
                    m.fecha = j.optLong("fecha", System.currentTimeMillis());
                    finance.upsertMovimiento(email, m);
                    return true;
                }
                case "movimiento_delete": {
                    int id = obj.getInt("id");
                    finance.deleteMovimiento(email, id);
                    return true;
                }

                // ====== FINANZAS: MENSUALES ======
                case "mensual_upsert": {
                    org.json.JSONObject j = obj.getJSONObject("data");
                    com.example.mividapp.room.entity.MensualEntity m = new com.example.mividapp.room.entity.MensualEntity();
                    m.id = j.getInt("id");
                    m.nombre = j.optString("nombre", "");
                    m.monto = j.optDouble("monto", 0.0);
                    m.activo = j.optBoolean("activo", true);
                    finance.upsertMensual(email, m);
                    return true;
                }

                case "user_upsert": { // también acepta legacy en mayúsculas
                    // soporta payload nuevo y legacy
                    org.json.JSONObject j = obj.optJSONObject("data");
                    if (j == null) j = obj; // por si encolarón plano antes

                    String username = j.optString("username", "");
                    String passwordHash = j.optString("password_hash", "");


                    com.example.mividapp.room.entity.UsuarioEntity u = new com.example.mividapp.room.entity.UsuarioEntity();
                    u.username = username;
                    u.email = email;
                    u.passwordHash = passwordHash;

                    // Sube/mergea a Firestore
                    new com.example.mividapp.services.CloudService()
                            .upsertUser(u) // ver punto 3
                            .addOnFailureListener(e -> android.util.Log.e("SyncWorker", "user_upsert fail", e));
                    return true;
                }

                case "mensual_delete": {
                    int id = obj.getInt("id");
                    finance.deleteMensual(email, id);
                    return true;
                }
            }
        } catch (Exception e) {
            android.util.Log.e("SyncWorker", "dispatch error", e);
        }
        return false;
    }

    public static void enqueueNow(Context ctx) {
        WorkRequest req = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build())
                .build();
        WorkManager.getInstance(ctx.getApplicationContext()).enqueue(req);
    }
}
