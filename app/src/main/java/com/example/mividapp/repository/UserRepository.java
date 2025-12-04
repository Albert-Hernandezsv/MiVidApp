package com.example.mividapp.repository;

import android.content.Context;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.dao.PendingSyncDao;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.room.entity.PendingSyncEntity;
import com.example.mividapp.services.CloudService;
import com.example.mividapp.services.SyncWorker;
import com.example.mividapp.utils.AuthUtils;
import org.json.JSONObject;

public class UserRepository {
    private final Context ctx;
    private final UsuarioDao userDao;
    private final PendingSyncDao pendingDao;
    private final CloudService cloud;

    public UserRepository(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(this.ctx);
        this.userDao = db.usuarioDao();
        this.pendingDao = db.pendingSyncDao();
        this.cloud = new CloudService();
    }

    public UsuarioEntity findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    public UsuarioEntity getSingleUser() {
        return userDao.getSingleUser();
    }

    public long registerUser(UsuarioEntity u) {
        if (u.username == null || u.username.length() < 7) throw new IllegalArgumentException("Nombre muy corto");
        long id = userDao.insert(u);
        enqueueUserUpsert(u);
        return id;
    }

    // --- MODIFICADO: AHORA AVISA CUANDO TERMINA (Runnable) ---
    public void insertarUsuarioLogin(String email, String passwordRaw, Runnable alTerminar) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String hash = AuthUtils.hash(passwordRaw);
            UsuarioEntity u = new UsuarioEntity("Usuario", email, hash);

            if (userDao.findByEmail(email) == null) {
                userDao.insert(u);
            } else {
                userDao.updatePassword(email, hash);
            }
            enqueueUserUpsert(u);

            // Avisamos que ya se guardó para poder abrir la App
            if (alTerminar != null) {
                alTerminar.run();
            }
        });
    }
    // ---------------------------------------------------------

    public void updatePassword(String email, String newPasswordRaw) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            String hash = AuthUtils.hash(newPasswordRaw);
            userDao.updatePassword(email, hash);
            UsuarioEntity u = userDao.findByEmail(email);
            if (u != null) enqueueUserUpsert(u);
        });
    }

    public void updateUserFull(UsuarioEntity u) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.update(u);
            enqueueUserUpsert(u);
        });
    }

    public void updateUserName(String email, String newName) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.updateNameByEmail(email, newName);
            UsuarioEntity u = userDao.findByEmail(email);
            if(u != null) enqueueUserUpsert(u);
        });
    }

    public void limpiarDatosLocales(Runnable alTerminar) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(ctx);
                db.clearAllTables(); // Borrado nuclear
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (alTerminar != null) {
                alTerminar.run();
            }
        });
    }

    private void enqueueUserUpsert(UsuarioEntity u) {
        cloud.upsertUser(u).addOnFailureListener(e -> savePending(u));
    }

    private void savePending(UsuarioEntity u) {
        try {
            JSONObject j = new JSONObject();
            j.put("username", u.username);
            j.put("email", u.email);
            j.put("password_hash", u.passwordHash);

            PendingSyncEntity p = new PendingSyncEntity();
            p.type = "USER_UPSERT";
            p.payloadJson = j.toString();
            p.createdAt = System.currentTimeMillis();

            AppDatabase.databaseWriteExecutor.execute(() -> {
                pendingDao.enqueue(p);
                SyncWorker.enqueueNow(ctx);
            });
        } catch(Exception e) { e.printStackTrace(); }
    }
}