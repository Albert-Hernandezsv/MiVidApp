// com/example/mividapp/services/CloudActivitiesService.java
package com.example.mividapp.services;

import androidx.annotation.NonNull;

import com.example.mividapp.room.entity.ActividadEntity;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class CloudActivitiesService {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private String userPath(@NonNull String email) {
        return "usuarios" + "/" + email + "/" + "actividades";
    }

    public Task<Void> upsertActividad(@NonNull String email, @NonNull ActividadEntity a) {
        // El id local autogenerado es nuestro id de documento en Firestore
        String docId = String.valueOf(a.id);
        Map<String, Object> data = new HashMap<>();
        data.put("id", a.id);
        data.put("titulo", a.titulo);
        data.put("descripcion", a.descripcion);
        data.put("fecha", a.fecha);
        data.put("terminada", a.terminada);
        return db.collection(userPath(email)).document(docId).set(data, SetOptions.merge());
    }

    public Task<Void> deleteActividad(@NonNull String email, int actividadId) {
        String docId = String.valueOf(actividadId);
        return db.collection(userPath(email)).document(docId).delete();
    }
}
