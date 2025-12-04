package com.example.mividapp.services;

import android.util.Log;

import com.example.mividapp.room.entity.CategoriaEntity;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.entity.MensualEntity;
import com.example.mividapp.room.entity.MovimientoEntity;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Servicio centralizado para subir/actualizar/borrar colecciones de FINANZAS en Firestore.
 * Estructura:
 * usuarios/{email}/finanzas_cuentas/{id}
 * usuarios/{email}/finanzas_categorias/{id}
 * usuarios/{email}/finanzas_deudas/{id}
 * usuarios/{email}/finanzas_movimientos/{id}
 * usuarios/{email}/finanzas_mensuales/{id}
 */
public class CloudFinanceService {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // ====== CUENTAS ======
    public Task<Void> upsertCuenta(String email, CuentaEntity c) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", c.id);
        map.put("nombre", c.nombre);
        map.put("saldo", c.saldo);
        return db.collection("usuarios").document(email)
                .collection("finanzas_cuentas").document(String.valueOf(c.id))
                .set(map)
                .addOnSuccessListener(v -> Log.d("CloudFinance", "upsertCuenta OK id=" + c.id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "upsertCuenta FAIL", e));
    }

    public Task<Void> deleteCuenta(String email, int id) {
        return db.collection("usuarios").document(email)
                .collection("finanzas_cuentas").document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(v -> Log.d("CloudFinance", "deleteCuenta OK id=" + id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "deleteCuenta FAIL", e));
    }

    // ====== CATEGORÍAS ======
    public Task<Void> upsertCategoria(String email, CategoriaEntity c) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", c.id);
        map.put("nombre", c.nombre);
        map.put("tipo", c.tipo); // ingreso/egreso
        return db.collection("usuarios").document(email)
                .collection("finanzas_categorias").document(String.valueOf(c.id))
                .set(map)
                .addOnSuccessListener(v -> Log.d("CloudFinance", "upsertCategoria OK id=" + c.id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "upsertCategoria FAIL", e));
    }

    public Task<Void> deleteCategoria(String email, int id) {
        return db.collection("usuarios").document(email)
                .collection("finanzas_categorias").document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(v -> Log.d("CloudFinance", "deleteCategoria OK id=" + id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "deleteCategoria FAIL", e));
    }

    // ====== DEUDAS ======
    public Task<Void> upsertDeuda(String email, DeudaEntity d) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", d.id);
        map.put("acreedor", d.acreedor);
        map.put("monto", d.monto);
        map.put("saldoPendiente", d.saldoPendiente);
        map.put("estado", d.estado); // p.ej. ACTIVA/PAGADA
        return db.collection("usuarios").document(email)
                .collection("finanzas_deudas").document(String.valueOf(d.id))
                .set(map)
                .addOnSuccessListener(v -> Log.d("CloudFinance", "upsertDeuda OK id=" + d.id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "upsertDeuda FAIL", e));
    }

    public Task<Void> deleteDeuda(String email, int id) {
        return db.collection("usuarios").document(email)
                .collection("finanzas_deudas").document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(v -> Log.d("CloudFinance", "deleteDeuda OK id=" + id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "deleteDeuda FAIL", e));
    }

    // ====== MOVIMIENTOS (ingresos/egresos/traspasos) ======
    public Task<Void> upsertMovimiento(String email, MovimientoEntity m) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", m.id);
        map.put("cuentaId", m.cuentaId);
        map.put("cuentaDestinoId", m.cuentaDestinoId); // para traspasos
        map.put("categoriaId", m.categoriaId);
        map.put("tipo", m.tipo); // INGRESO/EGRESO/TRASPASO
        map.put("monto", m.monto);
        map.put("fecha", m.fecha);
        return db.collection("usuarios").document(email)
                .collection("finanzas_movimientos").document(String.valueOf(m.id))
                .set(map)
                .addOnSuccessListener(v -> Log.d("CloudFinance", "upsertMovimiento OK id=" + m.id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "upsertMovimiento FAIL", e));
    }

    public Task<Void> deleteMovimiento(String email, int id) {
        return db.collection("usuarios").document(email)
                .collection("finanzas_movimientos").document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(v -> Log.d("CloudFinance", "deleteMovimiento OK id=" + id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "deleteMovimiento FAIL", e));
    }

    // ====== MENSUALES (gastos mensuales) ======
    public Task<Void> upsertMensual(String email, MensualEntity m) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", m.id);
        map.put("nombre", m.nombre);
        map.put("monto", m.monto);
        map.put("activo", m.activo);
        return db.collection("usuarios").document(email)
                .collection("finanzas_mensuales").document(String.valueOf(m.id))
                .set(map)
                .addOnSuccessListener(v -> Log.d("CloudFinance", "upsertMensual OK id=" + m.id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "upsertMensual FAIL", e));
    }

    public Task<Void> deleteMensual(String email, int id) {
        return db.collection("usuarios").document(email)
                .collection("finanzas_mensuales").document(String.valueOf(id))
                .delete()
                .addOnSuccessListener(v -> Log.d("CloudFinance", "deleteMensual OK id=" + id))
                .addOnFailureListener(e -> Log.e("CloudFinance", "deleteMensual FAIL", e));
    }
}
