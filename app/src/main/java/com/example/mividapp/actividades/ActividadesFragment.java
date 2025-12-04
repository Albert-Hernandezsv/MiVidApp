package com.example.mividapp.actividades;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mividapp.R; // Asegúrate de que este import sea correcto
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.viewmodel.ActividadViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.button.MaterialButton; // Importante para el botón nuevo

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ActividadesFragment extends Fragment {

    private ActividadViewModel viewModel;
    private ActividadAdapter adapter;
    private TextView tvTitulo;
    private LinearLayout layoutVacio;
    private MaterialButton btnToggle; // Referencia al botón del XML
    private boolean mostrandoTerminadas = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle s) {
        View view = inflater.inflate(R.layout.fragment_actividades, container, false);

        // 1. Inicialización de vistas (ahora incluyendo btnToggle desde XML)
        tvTitulo = view.findViewById(R.id.tvTitulo);
        layoutVacio = view.findViewById(R.id.layoutVacio);
        btnToggle = view.findViewById(R.id.btnToggle); // <-- Enlazamos el botón del XML
        RecyclerView recyclerView = view.findViewById(R.id.recyclerActividades);
        FloatingActionButton fab = view.findViewById(R.id.fabAgregar);

        // 2. Configuración del Recycler
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ActividadAdapter();
        recyclerView.setAdapter(adapter);

        // 3. ViewModel
        viewModel = new ViewModelProvider(this).get(ActividadViewModel.class);

        // 4. Observador
        viewModel.getAllActividades().observe(getViewLifecycleOwner(), this::filtrarYMostrar);

        // 5. Listeners
        adapter.setOnCheckListener((act, checked) -> {
            act.terminada = checked;
            viewModel.update(act);
        });

        adapter.setOnItemClickListener(this::mostrarDialogoEditar);

        // Lógica del botón de cambiar vista
        if (btnToggle != null) {
            btnToggle.setOnClickListener(v -> {
                mostrandoTerminadas = !mostrandoTerminadas;
                btnToggle.setText(mostrandoTerminadas ? "Ver Pendientes" : "Ver Terminadas");

                // Cambiar el ícono del botón (opcional pero se ve bien)
                // btnToggle.setIconResource(mostrandoTerminadas ? R.drawable.ic_list : R.drawable.ic_check);

                // Actualizar la lista
                filtrarYMostrar(viewModel.getAllActividades().getValue());
            });
        }

        fab.setOnClickListener(v -> mostrarDialogoCrear());

        return view;
    }

    private void filtrarYMostrar(List<ActividadEntity> lista) {
        if (lista == null) return;

        List<ActividadEntity> filtradas = new ArrayList<>();
        for (ActividadEntity a : lista) {
            if (a.terminada == mostrandoTerminadas) filtradas.add(a);
        }

        if (tvTitulo != null) {
            tvTitulo.setText(mostrandoTerminadas ? "Terminadas (" + filtradas.size() + ")" : "Pendientes (" + filtradas.size() + ")");
        }

        adapter.setLista(filtradas);

        // Lógica Visual de lista vacía
        if (layoutVacio != null) {
            layoutVacio.setVisibility(filtradas.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void mostrarDialogoCrear() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Nueva Actividad");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText inputNombre = new EditText(getContext());
        inputNombre.setHint("Nombre");

        final Spinner spinnerTipo = new Spinner(getContext());
        String[] tipos = {"Trabajo", "Personal", "Compras", "Estudio"};
        ArrayAdapter<String> adap = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, tipos);
        spinnerTipo.setAdapter(adap);

        final EditText inputFecha = new EditText(getContext());
        inputFecha.setHint("Fecha");
        inputFecha.setFocusable(false);
        inputFecha.setOnClickListener(v -> mostrarDatePicker(inputFecha));

        final EditText inputHora = new EditText(getContext());
        inputHora.setHint("Hora");
        inputHora.setFocusable(false);
        inputHora.setOnClickListener(v -> mostrarTimePicker(inputHora));

        layout.addView(inputNombre);
        layout.addView(spinnerTipo);
        layout.addView(inputFecha);
        layout.addView(inputHora);
        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = inputNombre.getText().toString();
            String tipo = spinnerTipo.getSelectedItem().toString();
            String fecha = inputFecha.getText().toString() + " " + inputHora.getText().toString();
            if(!nombre.isEmpty()) viewModel.insert(new ActividadEntity(nombre, tipo, fecha.trim()));
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarDialogoEditar(ActividadEntity act) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Editar Actividad");

        final EditText input = new EditText(getContext());
        // Usamos .titulo porque así está en tu Entidad original
        input.setText(act.titulo);
        builder.setView(input);

        builder.setPositiveButton("Actualizar", (dialog, which) -> {
            act.titulo = input.getText().toString();
            viewModel.update(act);
        });
        builder.setNeutralButton("Eliminar", (dialog, which) -> viewModel.delete(act));
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarDatePicker(EditText et) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(getContext(), (view, y, m, d) ->
                et.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", d, m+1, y)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void mostrarTimePicker(EditText et) {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(getContext(), (view, h, m) ->
                et.setText(String.format(Locale.getDefault(), "%02d:%02d", h, m)),
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }
}