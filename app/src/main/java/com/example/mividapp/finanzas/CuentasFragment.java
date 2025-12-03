package com.example.mividapp.finanzas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.viewmodel.CuentaViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class CuentasFragment extends Fragment {

    private CuentaViewModel cuentaViewModel;
    private RecyclerView rvCuentas;
    private MaterialButton btnNueva;
    private CuentaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_cuentas, container, false);
        // Mostrar flecha de back en la barra de arriba
        requireActivity().setTitle("Cuentas");
        ((AppCompatActivity) requireActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) requireActivity()).getSupportActionBar().setHomeButtonEnabled(true);

        setHasOptionsMenu(true);

        rvCuentas = v.findViewById(R.id.rvCuentas);
        btnNueva  = v.findViewById(R.id.btnNuevaCuenta);

        rvCuentas.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new CuentaAdapter(new ArrayList<>(), new CuentaAdapter.OnItemClick() {
            @Override
            public void onEditar(CuentaEntity cuenta) {
                View form = getLayoutInflater().inflate(R.layout.dialog_nueva_cuenta, null);
                EditText edtNombre = form.findViewById(R.id.edtNombreCuenta);
                EditText edtMonto  = form.findViewById(R.id.edtMontoCuenta);

                edtNombre.setText(cuenta.nombre);
                edtMonto.setText(String.valueOf(cuenta.monto));

                new AlertDialog.Builder(getContext())
                        .setTitle("Editar cuenta")
                        .setView(form)
                        .setPositiveButton("Actualizar", (dialog, which) -> {
                            String nombre = edtNombre.getText().toString().trim();
                            String montoStr = edtMonto.getText().toString().trim();
                            double monto = montoStr.isEmpty() ? 0.0 : Double.parseDouble(montoStr);

                            if (!nombre.isEmpty()) {
                                cuenta.nombre = nombre;
                                cuenta.monto = monto;
                                cuentaViewModel.actualizar(cuenta);
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }

            @Override
            public void onEliminar(CuentaEntity cuenta) {
                new AlertDialog.Builder(getContext())
                        .setTitle("¿Eliminar cuenta?")
                        .setMessage("Esta acción no se puede deshacer.")
                        .setPositiveButton("Sí", (dialog, which) -> cuentaViewModel.eliminar(cuenta))
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        rvCuentas.setAdapter(adapter);

        // ViewModel
        cuentaViewModel = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);

        // esta línea inserta EFECTIVO si aún no existe
        cuentaViewModel.crearEfectivoInicial();

        cuentaViewModel.getCuentas().observe(getViewLifecycleOwner(), cuentas -> {
            if (cuentas != null) {
                adapter.setLista(cuentas);
            }
        });


        btnNueva.setOnClickListener(view -> {
            View form = getLayoutInflater().inflate(R.layout.dialog_nueva_cuenta, null);
            EditText edtNombre = form.findViewById(R.id.edtNombreCuenta);
            EditText edtMonto  = form.findViewById(R.id.edtMontoCuenta);

            new AlertDialog.Builder(getContext())
                    .setTitle("Nueva cuenta")
                    .setView(form)
                    .setPositiveButton("Guardar", (dialog, which) -> {
                        String nombre = edtNombre.getText().toString().trim();
                        String montoStr = edtMonto.getText().toString().trim();
                        double monto = montoStr.isEmpty() ? 0.0 : Double.parseDouble(montoStr);

                        if (!nombre.isEmpty()) {
                            cuentaViewModel.insertar(new CuentaEntity(nombre, monto, monto));
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        MaterialButton btnRegresar = v.findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(view -> requireActivity().onBackPressed());




        return v;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Al presionar la flecha regresa atrás
            requireActivity().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
