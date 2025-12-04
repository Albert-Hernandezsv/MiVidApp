package com.example.mividapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;

import com.example.mividapp.repository.UserRepository;
import com.example.mividapp.utils.AuthUtils;

import java.util.concurrent.Executor;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPass;
    private CheckBox cbRecordar;
    private UserRepository repo;
    private FirebaseAuth mAuth;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    private static final String PREFS_NAME = "mividapp_prefs";
    private static final String KEY_ACTIVE_EMAIL = "active_email";
    private static final String KEY_SAVED_EMAIL = "saved_email";
    private static final String KEY_SAVED_PASS = "saved_pass";
    private static final String KEY_REMEMBER = "remember";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        repo = new UserRepository(this);

        etEmail = findViewById(R.id.etEmailLogin);
        etPass = findViewById(R.id.etPassLogin);
        cbRecordar = findViewById(R.id.cbRecordar);

        loadCredentials();
        setupBiometric();

        findViewById(R.id.btnIniciar).setOnClickListener(v -> loginSincronizado());
        findViewById(R.id.btnIrARegistro).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.btnOlvidaste).setOnClickListener(v -> startActivity(new Intent(this, ForgotActivity.class)));
        findViewById(R.id.btnHuella).setOnClickListener(v -> loginBiometrico());
    }

    private void loginSincronizado() {
        // Usamos toLowerCase para evitar problemas de mayúsculas/minúsculas
        String e = etEmail.getText().toString().trim().toLowerCase();
        String p = etPass.getText().toString();

        if (!AuthUtils.isValidEmail(e)) {
            etEmail.setError("Correo inválido");
            return;
        }
        if (!AuthUtils.isValidPassword(p)) {
            etPass.setError("Contraseña inválida");
            return;
        }

        Toast.makeText(this, "Verificando...", Toast.LENGTH_SHORT).show();

        mAuth.signInWithEmailAndPassword(e, p)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        verificarLimpiezaYEntrar(e, p);
                    } else {
                        String error = "Error de autenticación";
                        if (task.getException() instanceof FirebaseAuthInvalidCredentialsException) {
                            error = "Contraseña o correo incorrectos";
                        } else if (task.getException() != null) {
                            error = task.getException().getMessage();
                        }
                        Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void verificarLimpiezaYEntrar(String email, String password) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        // También convertimos a minúsculas el guardado
        String lastUser = prefs.getString(KEY_ACTIVE_EMAIL, "").toLowerCase();

        Log.d("LOGIN_DEBUG", "Ultimo: " + lastUser + " | Nuevo: " + email);

        // Si es un usuario diferente o no había nadie
        if (!lastUser.isEmpty() && !lastUser.equals(email)) {
            Toast.makeText(this, "Usuario nuevo. Limpiando datos...", Toast.LENGTH_SHORT).show();

            // PASO 1: BORRAR TODO (Esperamos callback)
            repo.limpiarDatosLocales(() -> {
                Log.d("LOGIN_DEBUG", "Limpieza terminada.");

                // PASO 2: INSERTAR USUARIO NUEVO (Esperamos callback)
                repo.insertarUsuarioLogin(email, password, () -> {
                    Log.d("LOGIN_DEBUG", "Usuario insertado. Entrando.");

                    // PASO 3: ABRIR APP (En hilo principal)
                    runOnUiThread(() -> finalizarIngreso(email, password));
                });
            });
        } else {
            // Es el mismo usuario, solo actualizamos pass y entramos
            repo.updatePassword(email, password);
            finalizarIngreso(email, password);
        }
    }

    private void finalizarIngreso(String email, String password) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString(KEY_ACTIVE_EMAIL, email);

        if (cbRecordar.isChecked()) {
            editor.putString(KEY_SAVED_EMAIL, email);
            editor.putString(KEY_SAVED_PASS, password);
            editor.putBoolean(KEY_REMEMBER, true);
        } else {
            editor.remove(KEY_SAVED_EMAIL);
            editor.remove(KEY_SAVED_PASS);
            editor.putBoolean(KEY_REMEMBER, false);
        }
        editor.apply();

        Toast.makeText(this, "Bienvenido", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void loginBiometrico() {
        BiometricManager biometricManager = BiometricManager.from(this);
        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            if (prefs.getBoolean(KEY_REMEMBER, false)) {
                biometricPrompt.authenticate(promptInfo);
            } else {
                Toast.makeText(this, "Debes iniciar sesión y marcar 'Recordar' primero", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Huella no disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBiometric() {
        Executor executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        String savedEmail = prefs.getString(KEY_SAVED_EMAIL, null);

                        if (savedEmail != null) {
                            prefs.edit().putString(KEY_ACTIVE_EMAIL, savedEmail).apply();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        }
                    }
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        if(errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                            Toast.makeText(LoginActivity.this, "Error: " + errString, Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Ingreso Biométrico")
                .setSubtitle("Confirma tu identidad")
                .setNegativeButtonText("Cancelar")
                .build();
    }

    private void loadCredentials() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            etEmail.setText(prefs.getString(KEY_SAVED_EMAIL, ""));
            etPass.setText(prefs.getString(KEY_SAVED_PASS, ""));
            cbRecordar.setChecked(true);
        }
    }
}