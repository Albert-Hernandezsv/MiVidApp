package com.example.mividapp.finanzas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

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
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.entity.MovimientoEntity;
import com.example.mividapp.room.viewmodel.CuentaViewModel;
import com.example.mividapp.room.viewmodel.DeudaViewModel;
import com.example.mividapp.room.viewmodel.MovimientoViewModel;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DeudasFragment extends Fragment {

    private DeudaViewModel deudaViewModel;
    private DeudaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_deudas, container, false);

        requireActivity().setTitle("Deudas");
        ((AppCompatActivity) requireActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        RecyclerView rv = v.findViewById(R.id.rvDeudas);
        MaterialButton btn = v.findViewById(R.id.btnNuevaDeuda);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DeudaAdapter(new ArrayList<>(), new DeudaAdapter.OnItemClick() {
            @Override
            public void onEditar(DeudaEntity d) {
                mostrarDialogo(d);
            }
            @Override
            public void onEliminar(DeudaEntity d) {
                new AlertDialog.Builder(getContext())
                        .setTitle("¿Eliminar deuda?")
                        .setPositiveButton("Sí", (di,w)-> deudaViewModel.eliminar(d))
                        .setNegativeButton("No",null)
                        .show();
            }
            @Override public void onAbonar(DeudaEntity d) { mostrarDialogoAbono(d); }
        });
        rv.setAdapter(adapter);

        deudaViewModel = new ViewModelProvider(this).get(DeudaViewModel.class);

        deudaViewModel.getDeudas().observe(getViewLifecycleOwner(), deudas -> {
            android.util.Log.d("TEST_DEUDAS", "Tamaño que llega a fragment = " + deudas.size());
            adapter.setLista(deudas);
        });


        btn.setOnClickListener(v1 -> mostrarDialogo(null));
        MaterialButton btnRegresar = v.findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(view -> requireActivity().onBackPressed());

        return v;
    }

    private void mostrarDialogo(@Nullable DeudaEntity deuda){
        View form = getLayoutInflater().inflate(R.layout.dialog_nueva_cuenta,null);
        EditText edtNombre = form.findViewById(R.id.edtNombreCuenta);
        EditText edtMonto= form.findViewById(R.id.edtMontoCuenta);

        if(deuda!=null){
            edtNombre.setText(deuda.nombre);
            edtMonto.setText(String.valueOf(deuda.monto));
        }

        new AlertDialog.Builder(getContext())
                .setTitle(deuda==null?"Nueva deuda":"Editar deuda")
                .setView(form)
                .setPositiveButton("Guardar",(di,w)->{
                    String n = edtNombre.getText().toString().trim();
                    double m = edtMonto.getText().toString().trim().isEmpty()?0.0: Double.parseDouble(edtMonto.getText().toString());
                    if(n.isEmpty()) return;

                    if(deuda==null){
                        deudaViewModel.insertar(new DeudaEntity(n,m));
                    }else{
                        deuda.nombre=n; deuda.monto=m;
                        deudaViewModel.actualizar(deuda);
                    }
                })
                .setNegativeButton("Cancelar",null)
                .show();
    }

    private void mostrarDialogoAbono(DeudaEntity deuda){
        View form = getLayoutInflater().inflate(R.layout.dialog_abono_deuda, null);
        EditText edtMonto = form.findViewById(R.id.edtMontoAbono);
        Spinner spCuenta  = form.findViewById(R.id.spCuentaAbono);

        // Poblar spinner con cuentas disponibles
        CuentaViewModel cuentaVM = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);
        cuentaVM.getCuentas().observe(getViewLifecycleOwner(), cuentas -> {
            ArrayAdapter<String> adapterC = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item);
            for(CuentaEntity c : cuentas){
                adapterC.add(c.id + " - " + c.nombre);
            }
            adapterC.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spCuenta.setAdapter(adapterC);
        });

        new AlertDialog.Builder(getContext())
                .setTitle("Abonar a "+deuda.nombre)
                .setView(form)
                .setPositiveButton("Abonar", (di,w) -> {
                    double monto = edtMonto.getText().toString().trim().isEmpty()?0.0 : Double.parseDouble(edtMonto.getText().toString());
                    String cuentaTxt = (String) spCuenta.getSelectedItem();
                    int cuentaId = Integer.parseInt(cuentaTxt.split(" - ")[0]);

                    // actualizar cuenta
                    CuentaEntity c = cuentaVM.getCuentas().getValue().stream()
                            .filter(x -> x.id == cuentaId).findFirst().get();
                    c.monto -= monto;
                    cuentaVM.actualizar(c);

                    // actualizar deuda
                    deuda.monto -= monto;
                    deudaViewModel.actualizar(deuda);

                    // registrar en histórico
                    MovimientoViewModel movVM = new ViewModelProvider(requireActivity()).get(MovimientoViewModel.class);
                    MovimientoEntity mov = new MovimientoEntity();
                    mov.concepto = "Abono deuda " + deuda.nombre; // si aún usas 'concepto'
                    mov.monto = monto;
                    mov.tipo = "EGRESO"; // o "Abono" si así lo manejas
                    mov.cuentaId = cuentaId;
                    mov.deudaId = deuda.id;
                    mov.fecha =  System.currentTimeMillis(); // en vez de Strin
                    movVM.insertar(mov);

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private String obtenerFechaHoy(){
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }


}
