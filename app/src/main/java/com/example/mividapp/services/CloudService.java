package com.example.mividapp.services;

import com.example.mividapp.room.entity.UsuarioEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class CloudService {
    private final FirebaseFirestore db;

    public CloudService() {
        db = FirebaseFirestore.getInstance();
    }

    public com.google.android.gms.tasks.Task<Void> upsertUser(UsuarioEntity u) {
        Map<String, Object> map = new HashMap<>();
        map.put("username", u.username);
        map.put("email", u.email);
        map.put("password_hash", u.passwordHash);
        // Usa SIEMPRE el path centralizado
        return db.collection("usuarios").document(u.email).set(map);
    }

    public com.google.android.gms.tasks.Task<Void> updateUserName(String email, String newName) {
        Map<String, Object> upd = new HashMap<>();
        upd.put("username", newName);
        // Compatibilidad si hay docs antiguos con "nombre"
        return db.collection("usuarios")
                .document(email)
                .set(upd, SetOptions.merge()); // merge evita pisar otros campos
    }
}
