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

    public com.google.android.gms.tasks.Task<Void> upsertUser(com.example.mividapp.room.entity.UsuarioEntity u) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("username", u.username);
        map.put("email", u.email);
        map.put("password_hash", u.passwordHash);
        return db.collection("usuarios")
                .document(u.email)
                .set(map, SetOptions.merge()); // merge para no pisar campos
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
