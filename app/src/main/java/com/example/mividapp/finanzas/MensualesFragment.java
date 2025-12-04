package com.example.mividapp.finanzas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.MensualEntity;
import com.example.mividapp.room.viewmodel.MensualViewModel;
import com.google.android.material.button.MaterialButton;

public class MensualesFragment extends Fragment {

    private MensualViewModel mensualVM;
    private LinearLayout layoutLista;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {



        View v = inflater.inflate(R.layout.fragment_mensuales, container, false);
        MaterialButton btnRegresar = v.findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(view -> requireActivity().onBackPressed());
        layoutLista = v.findViewById(R.id.layoutMensuales);

        mensualVM = new ViewModelProvider(requireActivity()).get(MensualViewModel.class);

        mensualVM.getMensuales().observe(getViewLifecycleOwner(), mensuales -> {
            layoutLista.removeAllViews();
            for(MensualEntity m: mensuales){
                LinearLayout fila = new LinearLayout(getContext());
                fila.setOrientation(LinearLayout.HORIZONTAL);

                // TextView del concepto + monto
                TextView tv = new TextView(getContext());
                tv.setText("• "+ m.concepto +" — $" + m.monto + (m.tipo.equals("Gasto")?" (g":" (i") +")");
                tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

                // Lápiz
                ImageView ivEditar = new ImageView(getContext());
                ivEditar.setImageResource(R.drawable.ic_edit); // usa tu icono de editar
                ivEditar.setPadding(16,0,16,0);
                ivEditar.setOnClickListener(v1 -> mostrarDialogoEditarMensual(m));

                // Basura
                ImageView ivEliminar = new ImageView(getContext());
                ivEliminar.setImageResource(R.drawable.ic_delete); // usa tu icono de bote
                ivEliminar.setPadding(16,0,16,0);
                ivEliminar.setOnClickListener(v2 -> {
                    new AlertDialog.Builder(getContext())
                            .setTitle("¿Eliminar?")
                            .setPositiveButton("Sí", (d,w)-> mensualVM.eliminar(m))
                            .setNegativeButton("No",null).show();
                });

                fila.addView(tv);
                fila.addView(ivEditar);
                fila.addView(ivEliminar);

                layoutLista.addView(fila);
            }
        });


        v.findViewById(R.id.btnAgregarMensual).setOnClickListener(v1 -> mostrarDialogo());

        return v;
    }

    private void mostrarDialogo(){
        View f = getLayoutInflater().inflate(R.layout.dialog_mensual,null);
        EditText edtConcepto = f.findViewById(R.id.edtConceptoMensual);
        EditText edtMonto    = f.findViewById(R.id.edtMontoMensual);
        Spinner spTipo       = f.findViewById(R.id.spTipoMensual);

        ArrayAdapter<String> a = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Ingreso","Gasto"});
        spTipo.setAdapter(a);

        new AlertDialog.Builder(getContext())
                .setTitle("Nuevo mensual")
                .setView(f)
                .setPositiveButton("Guardar",(di,w)->{
                    String concepto = edtConcepto.getText().toString().trim();
                    double monto = edtMonto.getText().toString().trim().isEmpty()?0:
                            Double.parseDouble(edtMonto.getText().toString());
                    String tipo = (String) spTipo.getSelectedItem();
                    if(concepto.isEmpty()) return;

                    mensualVM.insertar(new MensualEntity(concepto,monto,tipo));
                })
                .setNegativeButton("Cancelar",null)
                .show();
    }

    private void mostrarDialogoEditarMensual(MensualEntity m){
        View f = getLayoutInflater().inflate(R.layout.dialog_mensual,null);
        EditText edtConcepto = f.findViewById(R.id.edtConceptoMensual);
        EditText edtMonto    = f.findViewById(R.id.edtMontoMensual);
        Spinner spTipo       = f.findViewById(R.id.spTipoMensual);

        // Rellenar datos actuales
        edtConcepto.setText(m.concepto);
        edtMonto.setText(String.valueOf(m.monto));

        ArrayAdapter<String> a = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Ingreso","Gasto"});
        spTipo.setAdapter(a);
        spTipo.setSelection(m.tipo.equals("Ingreso")?0:1);

        new AlertDialog.Builder(getContext())
                .setTitle("Editar mensual")
                .setView(f)
                .setPositiveButton("Actualizar",(d,w)->{
                    String concepto = edtConcepto.getText().toString().trim();
                    double monto = edtMonto.getText().toString().trim().isEmpty()?0:
                            Double.parseDouble(edtMonto.getText().toString());
                    String tipo = (String) spTipo.getSelectedItem();

                    m.concepto = concepto;
                    m.monto = monto;
                    m.tipo = tipo;
                    mensualVM.actualizar(m);
                })
                .setNegativeButton("Cancelar",null)
                .show();
    }

}
