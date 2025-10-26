package com.example.mividapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.UsuarioEntity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUser, etPass;
    private Button btnSave, btnBack;
    private UsuarioDao usuarioDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        usuarioDao = AppDatabase.getInstance(this).usuarioDao();

        btnSave.setOnClickListener(v -> {
            String u = etUser.getText().toString().trim();
            String p = etPass.getText().toString().trim();

            if(u.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "No debe dejar campos vacíos", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                int total = usuarioDao.countUsers();
                runOnUiThread(() -> {
                    if(total > 0){
                        Toast.makeText(this, "Ya existe un usuario registrado", Toast.LENGTH_SHORT).show();
                    } else {
                        AppDatabase.databaseWriteExecutor.execute(() -> {
                            usuarioDao.insert(new UsuarioEntity(u, u, p)); // usando u como email provisional
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Registrado correctamente", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                        });
                    }
                });
            });
        });

        btnBack.setOnClickListener(v -> finish());
    }
}

