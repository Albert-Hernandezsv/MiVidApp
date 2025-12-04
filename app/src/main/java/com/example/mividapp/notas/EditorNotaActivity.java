package com.example.mividapp.notas;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.style.StyleSpan;
import android.text.SpannableStringBuilder;
import android.text.style.AbsoluteSizeSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.NotaEntity;
import com.example.mividapp.room.viewmodel.NotaViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static android.graphics.Typeface.BOLD;
import static android.graphics.Typeface.ITALIC;

public class EditorNotaActivity extends AppCompatActivity {

    private EditText etTitulo, etContenido;
    private int textSize = 16;
    private NotaViewModel notaViewModel;

    private int notaId = -1;
    private int categoriaId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor_nota);

        Toolbar toolbar = findViewById(R.id.toolbarEditor);
        setSupportActionBar(toolbar);
        toolbar.inflateMenu(R.menu.menu_editor_nota);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


        etTitulo = findViewById(R.id.etTituloNota);
        etContenido = findViewById(R.id.etContenidoNota);

        notaViewModel = new ViewModelProvider(this).get(NotaViewModel.class);

        // Recibir desde Intent si venimos a editar
        Intent data = getIntent();
        if (data != null && data.hasExtra("id")) {
            notaId = data.getIntExtra("id", -1);
            etTitulo.setText(data.getStringExtra("titulo"));
            etContenido.setText(data.getStringExtra("contenido"));
            categoriaId = data.getIntExtra("categoriaId", -1);
        }

        ImageButton btnNegrita = findViewById(R.id.btnNegrita);
        ImageButton btnCursiva = findViewById(R.id.btnCursiva);
        ImageButton btnAumentar = findViewById(R.id.btnAumentar);
        ImageButton btnDisminuir = findViewById(R.id.btnDisminuir);
        ImageButton btnCheckbox = findViewById(R.id.btnCheckbox);

        btnNegrita.setOnClickListener(v -> aplicarEstilo(BOLD));
        btnCursiva.setOnClickListener(v -> aplicarEstilo(ITALIC));
        btnAumentar.setOnClickListener(v -> cambiarSize(+2));
        btnDisminuir.setOnClickListener(v -> cambiarSize(-2));
        btnCheckbox.setOnClickListener(v -> insertarCheckbox());
    }

    private void cambiarSize(int delta) {
        textSize += delta;
        etContenido.setTextSize(textSize);
    }

    private void aplicarEstilo(int estilo) {
        int start = etContenido.getSelectionStart();
        int end = etContenido.getSelectionEnd();
        Spannable span = etContenido.getText();
        span.setSpan(new StyleSpan(estilo), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void insertarCheckbox() {
        Editable editable = etContenido.getText();
        int pos = etContenido.getSelectionStart();
        editable.insert(pos, "☐ ");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_editor_nota, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (item.getItemId() == R.id.action_guardar) {
            guardarNota();       // <- este es el que guarda
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void guardarNota() {
        String titulo = etTitulo.getText().toString();
        String contenido = etContenido.getText().toString();
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        // Si es una nota nueva
        if (notaId == -1) {
            notaViewModel.insert(new NotaEntity(titulo, contenido, fecha, categoriaId));
        } else {
            NotaEntity n = new NotaEntity(titulo, contenido, fecha, categoriaId);
            n.id = notaId;
            notaViewModel.update(n);
        }
    }

}
