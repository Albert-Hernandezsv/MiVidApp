package com.example.mividapp.Informacion;

import android.os.Bundle;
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
import com.example.mividapp.utils.AuthUtils; // Asegúrate de importar tu utilidad de Auth

public class PerfilFragment extends Fragment {

    private TextView tvEmail;
    private EditText etNombre;
    private EditText etNuevaPass; // Nueva variable agregada
    private Button btnGuardar;
    private UserRepository repo;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle s) {
        View v = inflater.inflate(R.layout.fragment_perfil, container, false);

        // Vinculación de vistas
        tvEmail = v.findViewById(R.id.tvEmailPerfil);
        etNombre = v.findViewById(R.id.etNombrePerfil);
        etNuevaPass = v.findViewById(R.id.etNuevaPassPerfil); // Inicialización del nuevo campo
        btnGuardar = v.findViewById(R.id.btnGuardarNombre);

        repo = new UserRepository(getContext());

        cargarDatos();

        btnGuardar.setOnClickListener(view -> guardarCambios());

        return v;
    }

    private void cargarDatos() {
        new Thread(() -> {
            UsuarioEntity u = repo.getSingleUser();
            if (getActivity() != null && u != null) {
                getActivity().runOnUiThread(() -> {
                    tvEmail.setText(u.email);
                    etNombre.setText(u.username);
                    // No seteamos la contraseña por seguridad, el campo empieza vacío
                });
            }
        }).start();
    }

    private void guardarCambios() {
        String nuevoNombre = etNombre.getText().toString().trim();
        String nuevaPass = etNuevaPass.getText().toString().trim();
        String email = tvEmail.getText().toString(); // Usamos la variable de clase tvEmail

        // Validación básica del nombre
        if (nuevoNombre.length() < 7) {
            Toast.makeText(getContext(), "Nombre muy corto (mínimo 7 letras)", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            // 1. Actualizar Nombre (siempre se intenta actualizar si pasa la validación)
            repo.updateUserName(email, nuevoNombre);

            // 2. Actualizar Contraseña (Sólo si el usuario escribió algo en el campo)
            if (!nuevaPass.isEmpty()) {
                if(nuevaPass.length() >= 8) {
                    UsuarioEntity u = repo.getSingleUser();
                    if (u != null) {
                        // Hasheamos la nueva contraseña antes de guardarla
                        u.passwordHash = AuthUtils.hash(nuevaPass);

                        // Asumimos que este método actualiza todo el objeto en Room y Firestore
                        repo.updateUserFull(u);
                    }
                } else {
                    // Si la contraseña es inválida, avisamos y detenemos el flujo aquí
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() ->
                                Toast.makeText(getActivity(), "Contraseña debe tener mín 8 caracteres", Toast.LENGTH_SHORT).show()
                        );
                    }
                    return;
                }
            }

            // Si todo salió bien
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getActivity(), "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show();
                    etNuevaPass.setText(""); // Limpiar campo pass por seguridad visual
                });
            }
        }).start();
    }
}