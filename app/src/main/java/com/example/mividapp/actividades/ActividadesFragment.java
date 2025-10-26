package com.example.mividapp.actividades;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.viewmodel.ActividadViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ActividadesFragment extends Fragment {

    private ActividadViewModel viewModel;
    private ActividadAdapter adapter;

    @Nullable
    @Override

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        requireActivity().setTitle("Actividades");   // o el nombre que quieras mostrar


        View view = inflater.inflate(R.layout.fragment_actividades, container, false);

        TextView tvTitulo = view.findViewById(R.id.tvTitulo); // Cambia en tu XML si lo nombraste distinto
        RecyclerView recyclerView = view.findViewById(R.id.recyclerActividades);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ActividadAdapter();
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAgregar);
        fab.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle("Nueva Actividad");

            final EditText inputNombre = new EditText(getContext());
            inputNombre.setHint("Nombre de actividad");

            TextView tvTipo = new TextView(getContext());
            tvTipo.setText("Tipo de actividad");

            Spinner spinnerTipo = new Spinner(getContext());
            String[] tipos = {"Trabajo", "Personal", "Compras"};
            ArrayAdapter<String> adaptador = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, tipos);
            spinnerTipo.setAdapter(adaptador);

            final EditText inputFecha = new EditText(getContext());
            inputFecha.setHint("Selecciona fecha");
            inputFecha.setFocusable(false);

            final EditText inputHora = new EditText(getContext());
            inputHora.setHint("Selecciona hora");
            inputHora.setFocusable(false);

            inputFecha.setOnClickListener(view1 -> {
                Calendar calendar = Calendar.getInstance();
                new DatePickerDialog(getContext(), (dp, y, m, d) -> {
                    calendar.set(Calendar.YEAR, y);
                    calendar.set(Calendar.MONTH, m);
                    calendar.set(Calendar.DAY_OF_MONTH, d);
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    inputFecha.setText(sdf.format(calendar.getTime()));
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
            });

            inputHora.setOnClickListener(view12 -> {
                Calendar cal = Calendar.getInstance();
                new TimePickerDialog(getContext(), (tp, hour, minute) -> {
                    cal.set(Calendar.HOUR_OF_DAY, hour);
                    cal.set(Calendar.MINUTE, minute);
                    SimpleDateFormat sdf2 = new SimpleDateFormat("HH:mm", Locale.getDefault());
                    inputHora.setText(sdf2.format(cal.getTime()));
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
            });

            LinearLayout layout = new LinearLayout(getContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(50, 40, 50, 10);
            layout.addView(inputNombre);
            layout.addView(tvTipo);
            layout.addView(spinnerTipo);
            layout.addView(inputFecha);
            layout.addView(inputHora);

            builder.setView(layout);
            builder.setPositiveButton("Guardar", (dialog, which) -> {
                String nombre = inputNombre.getText().toString();

                String tipo = spinnerTipo.getSelectedItem().toString();
                String fecha = inputFecha.getText().toString();
                String hora = inputHora.getText().toString();

                viewModel.insert(new ActividadEntity(nombre, tipo, (fecha + " " + hora).trim()));
            });
            builder.setNegativeButton("Cancelar", null);
            builder.show();
        });

        // CONTENEDOR SUPERIOR donde están los botones
        LinearLayout layoutSup = view.findViewById(R.id.layoutSuperior);
        layoutSup.setOrientation(LinearLayout.HORIZONTAL);

        TextView btnCambiarVista = new TextView(getContext());
        btnCambiarVista.setText("Ver Terminadas");             //
        btnCambiarVista.setTextColor(Color.parseColor("#007AFF"));
        btnCambiarVista.setTextSize(14);
        btnCambiarVista.setPadding(8, 8, 8, 8);

        TextView btnEliminarTerminadas = new TextView(getContext());
        btnEliminarTerminadas.setText("Eliminar Terminadas");  //
        btnEliminarTerminadas.setTextColor(Color.parseColor("#FF3B30"));
        btnEliminarTerminadas.setTextSize(14);
        btnEliminarTerminadas.setPadding(8, 8, 8, 8);
        btnEliminarTerminadas.setVisibility(View.GONE);        // oculto al inicio




        btnCambiarVista.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)); // que ocupen la mitad


        btnEliminarTerminadas.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btnEliminarTerminadas.setVisibility(View.GONE);

        layoutSup.addView(btnCambiarVista);
        layoutSup.addView(btnEliminarTerminadas);


        final boolean[] mostrandoTerminadas = {false};

        viewModel = new ViewModelProvider(this).get(ActividadViewModel.class);
        viewModel.getAllActividades().observe(getViewLifecycleOwner(), actividades -> {

            List<ActividadEntity> filtradas = new ArrayList<>();
            for (ActividadEntity a : actividades) {
                if (mostrandoTerminadas[0] && a.terminada) {
                    filtradas.add(a);
                } else if (!mostrandoTerminadas[0] && !a.terminada) {
                    filtradas.add(a);
                }
            }
            tvTitulo.setText( (mostrandoTerminadas[0] ? "Terminadas (" : "Pendientes (") + filtradas.size() + ")" );
            adapter.setLista(filtradas);
        });

        // Cuando marquen el checkbox
        adapter.setOnCheckListener((actividad, checked) -> {
            actividad.terminada = checked;
            viewModel.update(actividad);
        });

        // Editar al tocar
        adapter.setOnItemClickListener(this::mostrarDialogoEditar);

        btnCambiarVista.setOnClickListener(v -> {
            mostrandoTerminadas[0] = !mostrandoTerminadas[0];
            btnCambiarVista.setText(mostrandoTerminadas[0] ? "Ver Pendientes" : "Ver Terminadas");
            btnEliminarTerminadas.setVisibility(mostrandoTerminadas[0] ? View.VISIBLE : View.GONE);

            // Forzar recarga
            viewModel.getAllActividades().observe(getViewLifecycleOwner(), actividades -> {
                List<ActividadEntity> filtradas = new ArrayList<>();
                for (ActividadEntity a : actividades) {
                    if (mostrandoTerminadas[0] && a.terminada) filtradas.add(a);
                    if (!mostrandoTerminadas[0] && !a.terminada) filtradas.add(a);
                }
                tvTitulo.setText((mostrandoTerminadas[0] ? "Terminadas (" : "Pendientes (") + filtradas.size() + ")");
                adapter.setLista(filtradas);
            });
        });
        btnEliminarTerminadas.setOnClickListener(v -> {
            for (ActividadEntity act : adapter.getLista()) {
                viewModel.delete(act);
            }
        });





        return view;
    }

    private void mostrarDialogoEditar(ActividadEntity actividad){
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Editar Actividad");

        // Campo nombre
        final EditText inputNombre = new EditText(getContext());
        inputNombre.setText(actividad.titulo);

        // Spinner tipo
        Spinner spinnerTipo = new Spinner(getContext());
        String[] tipos = {"Trabajo", "Personal", "Compras"};
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, tipos);
        spinnerTipo.setAdapter(adaptador);
        // seleccionamos el actual
        int posicion = 0;
        for(int i=0; i<tipos.length; i++){
            if(tipos[i].equals(actividad.descripcion)){   // almacenamos el tipo en descripcion ahora
                posicion = i;
                break;
            }
        }
        spinnerTipo.setSelection(posicion);

        // Fecha y hora actual
        final EditText inputFecha = new EditText(getContext());
        final EditText inputHora  = new EditText(getContext());
        inputFecha.setHint("Fecha");
        inputHora.setHint("Hora");
        inputFecha.setFocusable(false);
        inputHora.setFocusable(false);

        // separa fecha y hora
        if(actividad.fecha != null && !actividad.fecha.isEmpty()){
            String[] split = actividad.fecha.split(" ");
            inputFecha.setText(split[0]);
            if(split.length > 1) inputHora.setText(split[1]);
        }

        // DatePicker
        inputFecha.setOnClickListener(view1 -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(getContext(), (dp, y, m, d) -> {
                cal.set(y, m, d);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                inputFecha.setText(sdf.format(cal.getTime()));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // TimePicker
        inputHora.setOnClickListener(view12 -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(getContext(), (tp, hour, minute) -> {
                cal.set(Calendar.HOUR_OF_DAY, hour);
                cal.set(Calendar.MINUTE, minute);
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                inputHora.setText(sdf.format(cal.getTime()));
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50,40,50,10);
        layout.addView(inputNombre);
        layout.addView(spinnerTipo);
        layout.addView(inputFecha);
        layout.addView(inputHora);

        builder.setView(layout);
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            actividad.titulo = inputNombre.getText().toString();
            actividad.descripcion = spinnerTipo.getSelectedItem().toString();
            actividad.fecha = (inputFecha.getText().toString() + " " + inputHora.getText().toString()).trim();
            viewModel.update(actividad);
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }


}
