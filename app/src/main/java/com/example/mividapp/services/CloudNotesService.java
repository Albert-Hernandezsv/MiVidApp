package com.example.mividapp.services;

import android.util.Log;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import com.example.mividapp.room.entity.NotaEntity;

public class CloudNotesService {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public Task<Void> upsertNota(String email, NotaEntity n) {
        Map<String, Object> map = new HashMap<>();
        map.put("titulo", n.titulo);
        map.put("contenido", n.contenido);
        map.put("fecha", n.fecha);
        map.put("categoriaId", n.categoriaId);

        String path = "usuarios/" + email + "/notas/" + n.id;
        Log.d("FirestorePATH", "Escribiendo en: " + path);

        return db.collection("usuarios")
                .document(email)
                .collection("notas")
                .document(String.valueOf(n.id))
                .set(map)
                .addOnSuccessListener(v -> Log.d("ContentValues", "Firestore upsertNota OK id=" + n.id))
                .addOnFailureListener(e -> Log.e("ContentValues", "Firestore upsertNota FAIL", e));
    }

    public Task<Void> deleteNota(String email, int id) {
        return db.collection("usuarios")
                .document(email)
                .collection("notas")
                .document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(v -> Log.d("ContentValues", "Firestore deleteNota OK id=" + id))
                .addOnFailureListener(e -> Log.e("ContentValues", "Firestore deleteNota FAIL", e));
    }
}
