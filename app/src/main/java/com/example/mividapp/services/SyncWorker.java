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
import com.example.mividapp.room.entity.UsuarioEntity;
import com.google.android.gms.tasks.Tasks;

import org.json.JSONObject;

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
        CloudService cloud = new CloudService(); // si la clase está en otro paquete, impórtala

        List<PendingSyncEntity> list = pdao.listAll();
        for (PendingSyncEntity e : list) {
            try {
                JSONObject j = new JSONObject(e.payloadJson);

                if ("USER_UPSERT".equals(e.type)) {
                    UsuarioEntity u = new UsuarioEntity();
                    u.username = j.getString("username");
                    u.email = j.getString("email");
                    u.passwordHash = j.getString("password_hash");
                    Tasks.await(cloud.upsertUser(u)); // sube a Firebase
                    pdao.delete(e);                   // borra de la cola si OK
                }

            } catch (Exception ex) {
                // Problema de red/parseo → que WorkManager reintente luego
                return Result.retry();
            }
        }
        return Result.success();
    }

    // ✅ Método estático que recibe Context
    public static void enqueueNow(Context ctx) {
        WorkRequest req = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(new Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build())
                .build();
        WorkManager.getInstance(ctx.getApplicationContext()).enqueue(req);
    }
}
