package com.example.mividapp.repository;

import android.content.Context;
import android.util.Patterns;

import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.dao.PendingSyncDao;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.room.entity.PendingSyncEntity;
import com.example.mividapp.services.CloudService;
import com.example.mividapp.services.SyncWorker;

import org.json.JSONObject;

public class UserRepository {

    private final Context appContext;
    private final AppDatabase db;
    private final UsuarioDao userDao;
    private final PendingSyncDao pendingDao;
    private final CloudService cloud;

    public UserRepository(Context ctx) {
        this.appContext = ctx.getApplicationContext();
        this.db = AppDatabase.getInstance(appContext);
        this.userDao = db.usuarioDao();
        this.pendingDao = db.pendingSyncDao();
        this.cloud = new CloudService();
    }

    public UsuarioEntity getSingleUser() { return userDao.getSingleUser(); }

    public long registerUser(UsuarioEntity u) {
        if (u.username == null || u.username.trim().length() < 7)
            throw new IllegalArgumentException("Nombre mínimo 7 caracteres");
        if (u.email == null || !Patterns.EMAIL_ADDRESS.matcher(u.email).matches())
            throw new IllegalArgumentException("Email inválido");
        if (u.passwordHash == null || u.passwordHash.length() < 8)
            throw new IllegalArgumentException("Password mínima 8");

        long id = userDao.insert(u);
        enqueueUserUpsert(u);
        return id;
    }

    public int updateUserName(String email, String newName) {
        return db.usuarioDao().updateNameByEmail(email, newName);
    }

    private void enqueueUserUpsert(UsuarioEntity u) {
        try {
            JSONObject j = new JSONObject();
            j.put("username", u.username);
            j.put("email", u.email);
            j.put("password_hash", u.passwordHash);

            PendingSyncEntity e = new PendingSyncEntity();
            e.type = "USER_UPSERT";
            e.payloadJson = j.toString();
            e.createdAt = System.currentTimeMillis();
            pendingDao.enqueue(e);


            SyncWorker.enqueueNow(appContext);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
