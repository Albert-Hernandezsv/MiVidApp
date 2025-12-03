package com.example.mividapp.services;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.mividapp.room.dao.ActividadDao;
import com.example.mividapp.room.dao.NotaDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.entity.NotaEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.utils.NetworkUtil;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import com.example.mividapp.room.dao.CuentaDao;
import com.example.mividapp.room.dao.DeudaDao;
import com.example.mividapp.room.dao.MovimientoDao;
import com.example.mividapp.room.dao.MensualDao;
import com.example.mividapp.room.dao.CategoriaDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class SyncManager {

    private final Context appCtx;
    private final AppDatabase db;
    private final UsuarioDao usuarioDao;
    private final ActividadDao actividadDao;
    private final NotaDao notaDao;

    private final CloudActivitiesService cloudActivities;
    private final CloudNotesService cloudNotes;
    private final CuentaDao cuentaDao;
    private final DeudaDao deudaDao;
    private final MovimientoDao movimientoDao;
    private final MensualDao mensualDao;
    private final CategoriaDao categoriaDao;

    private final CloudFinanceService cloudFinance;


    public SyncManager(Context context) {
        this.appCtx = context.getApplicationContext();
        this.db = AppDatabase.getInstance(appCtx);
        this.usuarioDao = db.usuarioDao();
        this.actividadDao = db.actividadDao();
        this.notaDao = db.notaDao();
        this.cloudActivities = new CloudActivitiesService();
        this.cloudNotes = new CloudNotesService();

        AppDatabase db = AppDatabase.getInstance(appCtx);
        this.cuentaDao = db.cuentaDao();
        this.deudaDao = db.deudaDao();
        this.movimientoDao = db.movimientoDao();
        this.mensualDao = db.mensualDao();
        this.categoriaDao = db.categoriaDao();

        this.cloudFinance = new CloudFinanceService();

    }

    public interface Callback {

        void onSuccess(int totalSubidos);
        void onError(String msg);
        void onInfo(String msg); // opcional para logs/avance
    }

    /** Sube TODO lo local (actividades + notas) al Firestore del usuario actual. */
    public void syncAll(Callback cb) {

        Executors.newSingleThreadExecutor().execute(() -> {
            if (!NetworkUtil.isOnline(appCtx)) {
                postMain(() -> cb.onError("Sin conexión. Conéctate a internet e inténtalo de nuevo."));
                return;
            }

            UsuarioEntity u = usuarioDao.getSingleUser();
            if (u == null || u.email == null || u.email.isEmpty()) {
                postMain(() -> cb.onError("No hay usuario local registrado."));
                return;
            }
            String email = u.email;

            try {
                List<Task<?>> tasks = new ArrayList<>();
                int[] contador = new int[]{0};

                // ACTIVIDADES
                List<ActividadEntity> acts = actividadDao.getAllForSync();
                postMain(() -> cb.onInfo("Subiendo " + acts.size() + " actividades..."));
                for (ActividadEntity a : acts) {
                    Task<Void> t = cloudActivities.upsertActividad(email, a)
                            .addOnSuccessListener(v -> { contador[0]++; Log.d("SYNC", "Actividad subida id=" + a.id); })
                            .addOnFailureListener(e -> Log.e("SYNC", "Fallo actividad id=" + a.id, e));
                    tasks.add(t);
                }

                // NOTAS
                List<NotaEntity> notas = notaDao.getAllForSync();
                postMain(() -> cb.onInfo("Subiendo " + notas.size() + " notas..."));
                for (NotaEntity n : notas) {
                    Task<Void> t = cloudNotes.upsertNota(email, n)
                            .addOnSuccessListener(v -> { contador[0]++; Log.d("SYNC", "Nota subida id=" + n.id); })
                            .addOnFailureListener(e -> Log.e("SYNC", "Fallo nota id=" + n.id, e));
                    tasks.add(t);
                }

                // Esperar a que terminen todas (no bloquea UI)
                Tasks.whenAllComplete(tasks)
                        .addOnSuccessListener(results ->
                                postMain(() -> cb.onSuccess(contador[0])))
                        .addOnFailureListener(e ->
                                postMain(() -> cb.onError("Fallo sincronizando: " + e.getMessage())));
            } catch (Exception e) {
                postMain(() -> cb.onError("Error inesperado: " + e.getMessage()));
            }
        });
    }

    private void postMain(Runnable r) {
        new Handler(Looper.getMainLooper()).post(r);
    }
}
