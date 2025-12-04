package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.annotation.NonNull;

import com.example.mividapp.room.dao.CategoriaDao;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.CategoriaEntity;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudFinanceService;
import com.example.mividapp.utils.NetworkUtil;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoriaRepository {

    private final Application application;
    private final AppDatabase db;
    private final CategoriaDao categoriaDao;
    private final UsuarioDao usuarioDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final CloudFinanceService cloud = new CloudFinanceService();

    public CategoriaRepository(@NonNull Application app) {
        this.application = app;
        this.db = AppDatabase.getInstance(app);
        this.categoriaDao = db.categoriaDao();
        this.usuarioDao = db.usuarioDao();
    }

    // ================= Utilidades internas =================

    private String currentEmailOrEmpty() {
        UsuarioEntity u = usuarioDao.getSingleUser();
        return (u != null && u.email != null) ? u.email : "";
    }

    private JSONObject toJson(CategoriaEntity c) {
        JSONObject j = new JSONObject();
        try {
            j.put("id", c.id);
            j.put("nombre", c.nombre);
            j.put("tipo", c.tipo); // "INGRESO" / "EGRESO"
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

    /** Inserta si id==0, de lo contrario actualiza. Sincroniza en línea o encola. */
    public void upsert(CategoriaEntity c) {
        executorService.execute(() -> {
            if (c.id == 0) {
                long newId = categoriaDao.insertar(c);
                c.id = (int) newId;
            } else {
                categoriaDao.actualizar(c);
            }

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.upsertCategoria(email, c);
            } else {
                enqueuePending("categoria_upsert", email, toJson(c));
            }
        });
    }

    public void delete(CategoriaEntity c) {
        executorService.execute(() -> {
            categoriaDao.eliminar(c);

            String email = currentEmailOrEmpty();
            boolean online = NetworkUtil.isOnline(application.getApplicationContext());

            if (!email.isEmpty() && online) {
                cloud.deleteCategoria(email, c.id);
            } else if (!email.isEmpty()) {
                JSONObject j = new JSONObject();
                try { j.put("id", c.id); } catch (Exception ignored) {}
                enqueuePending("categoria_delete", email, j);
            }
        });
    }

    // ================= NUEVOS MÉTODOS =================

    public androidx.lifecycle.LiveData<java.util.List<com.example.mividapp.room.entity.CategoriaEntity>> getAllCategorias() {
        return categoriaDao.listarCategoriasLive();
    }

    public void insert(com.example.mividapp.room.entity.CategoriaEntity c) {
        executorService.execute(() -> {
            if (c.id == 0) {
                categoriaDao.insertar(c);
            } else {
                categoriaDao.actualizar(c);
            }
        });
    }


    public void actualizar(com.example.mividapp.room.entity.CategoriaEntity c) {
        executorService.execute(() -> categoriaDao.actualizar(c));
    }

}
