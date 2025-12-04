package com.example.mividapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

import com.example.mividapp.repository.UserRepository;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.utils.AuthUtils;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNombre, etEmail, etPass, etPassConfirm;
    private UserRepository repo;
    private FirebaseAuth mAuth;

    private static final String PREFS_NAME = "mividapp_prefs";
    private static final String KEY_ACTIVE_EMAIL = "active_email";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        repo = new UserRepository(this);

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPass = findViewById(R.id.etPass);
        etPassConfirm = findViewById(R.id.etPassConfirm);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String n = etNombre.getText().toString().trim();
            String e = etEmail.getText().toString().trim();
            String p = etPass.getText().toString().trim();
            String pConfirm = etPassConfirm.getText().toString().trim();

            if(!AuthUtils.isValidName(n)) { etNombre.setError("Mínimo 7 caracteres"); return; }
            if(!AuthUtils.isValidEmail(e)) { etEmail.setError("Email inválido"); return; }
            if(!AuthUtils.isValidPassword(p)) { etPass.setError("Mínimo 8 caracteres, letras y números"); return; }

            if (!p.equals(pConfirm)) {
                etPassConfirm.setError("Las contraseñas no coinciden");
                return;
            }

            registrarEnNube(n, e, p);
        });
    }

    private void registrarEnNube(String nombre, String email, String password) {
        Toast.makeText(this, "Registrando en la nube...", Toast.LENGTH_SHORT).show();

        // 1. Crear en Firebase
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // 2. Si Firebase dice SI, iniciamos el proceso de limpieza y guardado local
                        limpiarYGuardarLocal(nombre, email, password);
                    } else {
                        String errorMsg;
                        if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                            errorMsg = "Este correo ya está registrado.";
                        } else {
                            errorMsg = "Error: " + task.getException().getMessage();
                        }
                        Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void limpiarYGuardarLocal(String nombre, String email, String password) {
        // 3. LIMPIEZA TOTAL: Borramos cualquier rastro de usuario anterior (Vásquez)
        repo.limpiarDatosLocales(() -> {

            // ESTO SE EJECUTA DESPUÉS DE QUE LA DB ESTÁ 100% VACÍA

            // 4. Creamos el nuevo usuario (Campos)
            // Al ser la DB vacía, este será el ID #1
            UsuarioEntity nuevoUsuario = new UsuarioEntity(nombre, email, AuthUtils.hash(password));
            repo.registerUser(nuevoUsuario);

            runOnUiThread(() -> {
                // 5. Guardamos la sesión
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                prefs.edit().putString(KEY_ACTIVE_EMAIL, email).apply();

                Toast.makeText(this, "¡Bienvenido " + nombre + "!", Toast.LENGTH_SHORT).show();

                // 6. Entramos a la App (Borramos historial para no volver atrás)
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        });
    }
}