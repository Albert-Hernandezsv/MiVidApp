package com.example.mividapp.Informacion;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mividapp.R;
import com.example.mividapp.repository.UserRepository;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudService;
import com.example.mividapp.services.SyncManager;

public class PerfilFragment extends Fragment {

    private TextView tvEmail;
    private EditText etNombre;
    private Button btnGuardar;

    private Button btnSync;


    private UserRepository repo;
    private CloudService cloud;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_perfil, container, false);
        tvEmail   = v.findViewById(R.id.tvEmailPerfil);
        etNombre  = v.findViewById(R.id.etNombrePerfil);
        btnGuardar= v.findViewById(R.id.btnGuardarNombre);

        repo  = new UserRepository(requireContext());
        cloud = new CloudService();

        cargarDatos();
        btnGuardar.setOnClickListener(view -> guardarCambios());

        btnSync = v.findViewById(R.id.btnSincronizar);
        btnSync.setOnClickListener(view -> runSync());
        return v;
    }

    private void runSync() {
        SyncManager sm = new SyncManager(requireContext());
        btnSync.setEnabled(false);
        Toast.makeText(requireContext(), "Sincronizando…", Toast.LENGTH_SHORT).show();

        sm.syncAll(new SyncManager.Callback() {
            @Override public void onSuccess(int totalSubidos) {
                btnSync.setEnabled(true);
                Toast.makeText(requireContext(), "Listo. Subidos: " + totalSubidos, Toast.LENGTH_LONG).show();
            }
            @Override public void onError(String msg) {
                btnSync.setEnabled(true);
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
            }
            @Override public void onInfo(String msg) {
                Log.d("SYNC_INFO", msg);
            }
        });
    }

    private void cargarDatos() {
        new Thread(() -> {
            UsuarioEntity u = repo.getSingleUser();
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (u != null) {
                    tvEmail.setText(u.email);
                    etNombre.setText(u.username);
                } else {
                    tvEmail.setText("");
                    etNombre.setText("");
                    toast("No hay usuario local");
                }
            });
        }).start();
    }

    private void guardarCambios() {
        String nuevoNombre = etNombre.getText().toString().trim();
        String email = tvEmail.getText().toString().trim();

        if (email.isEmpty()) { toast("Sin email cargado"); return; }
        if (nuevoNombre.length() < 2) { toast("Nombre demasiado corto"); return; }

        // ✅ 1) Actualiza LOCAL primero
        new Thread(() -> {
            int rows = repo.updateUserName(email, nuevoNombre);

            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (rows <= 0) {
                    toast("No se pudo actualizar localmente");
                    return;
                }

                // Refrescar UI desde local para mostrar el cambio ya aplicado
                etNombre.setText(nuevoNombre);
                toast("Nombre actualizado (local)");

                // 🔁 2) Intentar BACKUP en Firestore (no bloquea ni revierte lo local)
                cloud.updateUserName(email, nuevoNombre)
                        .addOnSuccessListener(unused -> toast("Respaldo en nube ok"))
                        .addOnFailureListener(e -> toast("Respaldo falló (nube): " + e.getMessage()));
            });
        }).start();
    }

    private void toast(String s) {
        if (getActivity() != null) {
            Toast.makeText(getActivity(), s, Toast.LENGTH_SHORT).show();
        }
    }
}
