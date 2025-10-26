package com.example.mividapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.example.mividapp.repository.UserRepository;
import com.example.mividapp.room.entity.UsuarioEntity;
import com.example.mividapp.services.CloudService;
import com.example.mividapp.utils.AuthUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    // Vistas (XML clásico)
    private View layoutLogin, layoutRegister;
    private EditText etEmailLogin, etPassLogin;
    private CheckBox cbRecordar;
    private Button btnIniciar, btnRegistrar, btnCrearUsuario, btnHuella;

    private EditText etNombreReg, etEmailReg, etPassReg;

    // Datos
    private UserRepository repo;

    // Biometría
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Bind
        layoutLogin     = findViewById(R.id.layoutLogin);
        layoutRegister  = findViewById(R.id.layoutRegister);
        etEmailLogin    = findViewById(R.id.etEmailLogin);
        etPassLogin     = findViewById(R.id.etPassLogin);
        cbRecordar      = findViewById(R.id.cbRecordar);
        btnIniciar      = findViewById(R.id.btnIniciar);
        btnRegistrar    = findViewById(R.id.btnRegistrar);
        btnCrearUsuario = findViewById(R.id.btnCrearUsuario);
        btnHuella       = findViewById(R.id.btnHuella);

        etNombreReg     = findViewById(R.id.etNombreReg);
        etEmailReg      = findViewById(R.id.etEmailReg);
        etPassReg       = findViewById(R.id.etPassReg);

        repo = new UserRepository(this);

        // Config biometría (no dispara sola)
        setupBiometric();

        // Estado inicial según exista o no el único usuario
        new Thread(() -> {
            UsuarioEntity unico = repo.getSingleUser(); // debe devolver null si no hay
            runOnUiThread(() -> applyInitialUiState(unico != null));
        }).start();

        // Navegar a registro desde login (pero lo ocultamos si ya hay usuario)
        btnRegistrar.setOnClickListener(v -> showRegister());

        // Crear usuario
        btnCrearUsuario.setOnClickListener(v -> crearUsuario());

        // Iniciar sesión
        btnIniciar.setOnClickListener(v -> loginEmailPassword());

        // Biometría a demanda
        btnHuella.setOnClickListener(v -> {
            if (puedeUsarBiometria()) biometricPrompt.authenticate(promptInfo);
            else toast("Biometría no disponible");
        });
    }

    /** Aplica el estado correcto:
     *  existsUser = true  -> mostrar Login, ocultar Registro, ocultar botón Registrar, habilitar huella.
     *  existsUser = false -> mostrar Registro, ocultar Login, ocultar botón Registrar, deshabilitar huella.
     */
    private void applyInitialUiState(boolean existsUser) {
        if (existsUser) {
            showLogin();
            btnRegistrar.setVisibility(View.GONE);   // impedir más altas
            btnHuella.setEnabled(true);
            loadSavedCredentials();
        } else {
            showRegister();
            btnRegistrar.setVisibility(View.GONE);   // no tiene sentido mostrarlo
            btnHuella.setEnabled(false);             // aún no hay usuario
        }
    }

    private void showRegister() {
        layoutRegister.setVisibility(View.VISIBLE);
        layoutLogin.setVisibility(View.GONE);
    }

    private void showLogin() {
        layoutLogin.setVisibility(View.VISIBLE);
        layoutRegister.setVisibility(View.GONE);
    }

    private void crearUsuario() {
        String nombre = etNombreReg.getText().toString().trim();
        String email  = etEmailReg.getText().toString().trim();
        String pass   = etPassReg.getText().toString();

        if (!AuthUtils.isValidName(nombre))     { toast("Nombre mínimo 7 caracteres"); return; }
        if (!AuthUtils.isValidEmail(email))     { toast("Email inválido"); return; }
        if (!AuthUtils.isValidPassword(pass))   { toast("Contraseña alfanumérica de mínimo 8"); return; }

        // Construye entidad
        UsuarioEntity u = new UsuarioEntity(nombre, email, pass);
        u.username     = nombre;
        u.email        = email;
        u.passwordHash = AuthUtils.hash(pass);

        CloudService cloud = new CloudService();
        cloud.upsertUser(u)
                .addOnSuccessListener(v -> toast("Usuario guardado en Firestore"))
                .addOnFailureListener(e -> toast("Error Firebase: " + e.getMessage()));

        new Thread(() -> {
            try {
                // Registrar único usuario
                repo.registerUser(u);

                runOnUiThread(() -> {
                    toast("Usuario creado");

                    showLogin();
                    btnRegistrar.setVisibility(View.GONE);
                    btnHuella.setEnabled(true);

                    // (opcional) autocompletar email para primer login
                    etEmailLogin.setText(email);

                    // (opcional) disparar biometría justo después de crear
                    if (puedeUsarBiometria()) biometricPrompt.authenticate(promptInfo);
                });
            } catch (Exception e) {
                runOnUiThread(() -> toast(e.getMessage()));
            }
        }).start();
    }

    private void loginEmailPassword() {
        String email = etEmailLogin.getText().toString().trim();
        String pass  = etPassLogin.getText().toString();

        if (!AuthUtils.isValidEmail(email) || pass.isEmpty()) {
            toast("Ingrese email y contraseña válidos");
            return;
        }

        new Thread(() -> {
            UsuarioEntity u = repo.getSingleUser();
            runOnUiThread(() -> {
                if (u != null && u.email.equalsIgnoreCase(email)
                        && u.passwordHash.equals(AuthUtils.hash(pass))) {

                    if (cbRecordar.isChecked()) saveCredentials(email, pass);
                    acceder();
                } else {
                    toast("Credenciales incorrectas");
                }
            });
        }).start();
    }

    private void acceder() {
        getSharedPreferences("mividapp_prefs", MODE_PRIVATE)
                .edit().putBoolean("is_logged_in", true).apply();

        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    // ---------------- Biometría ----------------

    private void setupBiometric() {
        biometricPrompt = new BiometricPrompt(
                this,
                ContextCompat.getMainExecutor(this),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        acceder();
                    }
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        // no-op
                    }
                });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Autenticación")
                .setSubtitle("Huella o credencial del dispositivo")
                .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
                .build();
    }

    private boolean puedeUsarBiometria() {
        BiometricManager bm = BiometricManager.from(this);
        int res = bm.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL
        );
        return res == BiometricManager.BIOMETRIC_SUCCESS;
    }

    // --------------- Credenciales guardadas ----------------

    private void saveCredentials(String email, String pass) {
        getSharedPreferences("mividapp_prefs", MODE_PRIVATE).edit()
                .putString("saved_email", email)
                .putString("saved_pass", pass) // considera cifrar con EncryptedSharedPreferences si lo deseas
                .apply();
    }

    private void loadSavedCredentials() {
        SharedPreferences sp = getSharedPreferences("mividapp_prefs", MODE_PRIVATE);
        String e = sp.getString("saved_email", "");
        String p = sp.getString("saved_pass", "");
        etEmailLogin.setText(e);
        etPassLogin.setText(p);
        cbRecordar.setChecked(!e.isEmpty());
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
