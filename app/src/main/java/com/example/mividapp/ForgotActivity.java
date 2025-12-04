package com.example.mividapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText; // Importante para el nuevo XML
import com.google.firebase.auth.FirebaseAuth;

public class ForgotActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnReset, btnBack;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Vincular vistas (Asegúrate de que los IDs coincidan con el XML)
        etEmail = findViewById(R.id.etUser);
        btnReset = findViewById(R.id.btnCambiar);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Ingresa tu correo registrado");
                etEmail.requestFocus();
                return;
            }

            enviarCorreoRecuperacion(email);
        });
    }

    private void enviarCorreoRecuperacion(String email) {
        btnReset.setEnabled(false);
        btnReset.setText("Enviando...");

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    btnReset.setEnabled(true);
                    btnReset.setText("ENVIAR CORREO");

                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotActivity.this,
                                "¡Listo! Revisa tu correo para cambiar la contraseña.",
                                Toast.LENGTH_LONG).show();
                        finish(); // Cierra la actividad y regresa al Login
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                        Toast.makeText(ForgotActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}