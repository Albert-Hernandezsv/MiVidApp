package com.example.mividapp.finanzas;


import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.entity.MensualEntity;
import com.example.mividapp.room.entity.MovimientoEntity;
import com.example.mividapp.room.repository.MovimientoRepository;
import com.example.mividapp.room.viewmodel.CuentaViewModel;
import com.example.mividapp.room.viewmodel.DeudaViewModel;
import com.example.mividapp.room.viewmodel.MensualViewModel;
import com.example.mividapp.room.viewmodel.MovimientoViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FinanzasFragment extends Fragment {
    private MovimientoAdapter movimientoAdapter;

    // Views del layout
    private TextView tvBalanceGeneral, tvTotalCuentas, tvTotalDeudas, tvResultadoMensual;
    private RecyclerView rvHistorico;
    private CardView cardCuentas, cardDeudas, cardMensual;

    private boolean menuAbierto = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_finanzas, container, false); // <-- PRIMERO

        // luego ya puedes hacer findViewById sobre view
        LinearLayout layoutCuentas  = view.findViewById(R.id.layoutCuentas);
        LinearLayout layoutDeudas   = view.findViewById(R.id.layoutDeudas);

        CuentaViewModel cuentaViewModel = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);
        DeudaViewModel deudaViewModel = new ViewModelProvider(requireActivity()).get(DeudaViewModel.class);
        MovimientoViewModel movVM = new ViewModelProvider(requireActivity()).get(MovimientoViewModel.class);

        tvTotalCuentas = view.findViewById(R.id.tvTotalCuentas);
        tvTotalDeudas  = view.findViewById(R.id.tvTotalDeudas);

        // Cuentas
        cuentaViewModel.getCuentas().observe(getViewLifecycleOwner(), cuentas -> {
            layoutCuentas.removeAllViews();
            double total = 0;
            for (CuentaEntity c : cuentas) {
                total += c.monto;
                TextView tv = new TextView(getContext());
                tv.setText("• " + c.nombre + " — $" + c.monto);
                layoutCuentas.addView(tv);
            }
            tvTotalCuentas.setText("Total cuentas + efectivo: $" + total);
        });

        // Deudas
        deudaViewModel.getDeudas().observe(getViewLifecycleOwner(), deudas -> {
            layoutDeudas.removeAllViews();
            double total = 0;
            for (DeudaEntity d : deudas) {
                total += d.monto;
                TextView tv = new TextView(getContext());
                tv.setText("• " + d.nombre + " — $" + d.monto);
                layoutDeudas.addView(tv);
            }
            tvTotalDeudas.setText("Total deudas: $" + total);
        });






        // Referencias de las vistas
        tvBalanceGeneral = view.findViewById(R.id.tvBalanceGeneral);
        tvTotalCuentas = view.findViewById(R.id.tvTotalCuentas);
        tvTotalDeudas = view.findViewById(R.id.tvTotalDeudas);
        tvResultadoMensual = view.findViewById(R.id.tvResultadoMensual);
        rvHistorico = view.findViewById(R.id.rvHistorico);

        movimientoAdapter = new MovimientoAdapter(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        rvHistorico.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHistorico.setAdapter(movimientoAdapter);

        // carga sincrónica directa SOLO al iniciar
        MovimientoRepository movRepo = new MovimientoRepository(requireActivity().getApplication());




        deudaViewModel.getDeudas().observe(getViewLifecycleOwner(), deudas -> {

            cuentaViewModel.getCuentas().observe(getViewLifecycleOwner(), cuentas -> {

                double totalDeudas = 0;
                for (DeudaEntity d : deudas) totalDeudas += d.monto;

                double totalCuentas = 0;
                for (CuentaEntity c : cuentas) totalCuentas += c.monto;

                double balance = totalCuentas - totalDeudas;
                tvBalanceGeneral.setText("Balance: $" + balance);
                tvBalanceGeneral.setTextColor(balance >= 0 ? Color.GREEN : Color.RED);
                tvTotalDeudas.setText("Total deudas: $" + totalDeudas);
                tvTotalCuentas.setText("Total cuentas + efectivo: $" + totalCuentas);
            });
        });


        movVM.getMovimientos().observe(getViewLifecycleOwner(), movimientos -> {
            List<CuentaEntity> cuentasAct = cuentaViewModel.getCuentas().getValue();
            List<DeudaEntity> deudasAct   = deudaViewModel.getDeudas().getValue();

            if(cuentasAct == null) cuentasAct = new ArrayList<>();
            if(deudasAct == null)  deudasAct  = new ArrayList<>();

            movimientoAdapter.setData(movimientos, cuentasAct, deudasAct);
        });



        // Botones de acciones
        MaterialButton btnAcciones, btnCuentas, btnDeudas, btnIngreso, btnEgreso, btnTraspaso;
        // Ya NO usar btnAcciones / btnIngreso / btnEgreso / etc…

        MaterialCardView cardCuentas = view.findViewById(R.id.cardCuentas);
        MaterialCardView cardDeudas = view.findViewById(R.id.cardDeudas);
        MaterialCardView cardIngreso = view.findViewById(R.id.cardIngreso);
        MaterialCardView cardEgreso = view.findViewById(R.id.cardEgreso);
        MaterialCardView cardTraspaso = view.findViewById(R.id.cardTraspaso);

        MaterialCardView cardMensuales = view.findViewById(R.id.cardMensuales);
        // 1. findViewById de las vistas del consolidado:
        LinearLayout layoutIngFijos  = view.findViewById(R.id.layoutIngresosFijos);
        LinearLayout layoutEgrFijos  = view.findViewById(R.id.layoutEgresosFijos);
        TextView tvResultadoMensual  = view.findViewById(R.id.tvResultadoMensual);

        // ViewModel de mensuales
        MensualViewModel mensualVM = new ViewModelProvider(requireActivity()).get(MensualViewModel.class);

        // Escuchar cambios y mostrar
        mensualVM.getMensuales().observe(getViewLifecycleOwner(), mensuales -> {
            layoutIngFijos.removeAllViews();
            layoutEgrFijos.removeAllViews();

            double totalIng = 0, totalEgr = 0;

            for(MensualEntity m : mensuales){
                TextView tv = new TextView(getContext());
                tv.setText("• "+ m.concepto +" — $" + m.monto);

                if(m.tipo.equals("Ingreso")){
                    totalIng += m.monto;
                    layoutIngFijos.addView(tv);
                } else {
                    totalEgr += m.monto;
                    layoutEgrFijos.addView(tv);
                }
            }

            double resultado = totalIng - totalEgr;
            tvResultadoMensual.setText("Resultado mensual: $" + resultado);
            tvResultadoMensual.setTextColor(resultado >= 0 ? Color.GREEN : Color.RED);
        });

        cardMensuales.setOnClickListener(v -> {
            Fragment f = new MensualesFragment();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, f)
                    .addToBackStack(null)
                    .commit();
        });


        cardCuentas.setOnClickListener(v -> {
            Fragment f = new CuentasFragment();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, f)
                    .addToBackStack(null).commit();
        });

        cardDeudas.setOnClickListener(v -> {
            Fragment f = new DeudasFragment();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, f)
                    .addToBackStack(null).commit();
        });

        cardEgreso.setOnClickListener(v -> {
            if (cuentaViewModel.getCuentas().getValue() == null || cuentaViewModel.getCuentas().getValue().isEmpty()) {
                Toast.makeText(getContext(), "Primero crea una cuenta", Toast.LENGTH_SHORT).show();
            } else {
                mostrarDialogoMovimiento("Egreso");
            }
        });

        cardTraspaso.setOnClickListener(v -> {
            List<CuentaEntity> cuentas = cuentaViewModel.getCuentas().getValue();
            if (cuentas == null || cuentas.size() < 2) {
                Toast.makeText(getContext(), "Necesitas al menos DOS cuentas para hacer un traspaso", Toast.LENGTH_SHORT).show();
            } else {
                mostrarDialogoTraspaso();
            }
        });

        cardIngreso.setOnClickListener(v -> {
            if (cuentaViewModel.getCuentas().getValue() == null || cuentaViewModel.getCuentas().getValue().isEmpty()) {
                Toast.makeText(getContext(), "Primero crea una cuenta", Toast.LENGTH_SHORT).show();
            } else {
                mostrarDialogoMovimiento("Ingreso");
            }
        });



        // Recycler histórico
        rvHistorico.setLayoutManager(new LinearLayoutManager(getContext()));
        // TODO: setAdapter() con tu adaptador

        // TODO: cargar datos iniciales desde Room

        return view;
    }

    private void mostrarDialogoMovimiento(String tipo){
        View form = getLayoutInflater().inflate(R.layout.dialog_movimiento, null);
        EditText edtConcepto = form.findViewById(R.id.edtConcepto);
        EditText edtMonto    = form.findViewById(R.id.edtMonto);
        EditText edtFecha    = form.findViewById(R.id.edtFecha);
        Spinner spCuenta     = form.findViewById(R.id.spCuenta);

        // FECHA auto por defecto
        edtFecha.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        // ViewModels
        CuentaViewModel cuentaVM = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);
        DeudaViewModel deudaVM   = new ViewModelProvider(requireActivity()).get(DeudaViewModel.class);
        MovimientoViewModel movVM= new ViewModelProvider(requireActivity()).get(MovimientoViewModel.class);

        // Poblar spinner cuentas
        cuentaVM.getCuentas().observe(getViewLifecycleOwner(), cuentas -> {
            ArrayAdapter<String> adapterC = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item);
            for(CuentaEntity c: cuentas) adapterC.add(c.id + " - " + c.nombre);
            adapterC.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spCuenta.setAdapter(adapterC);
        });

        // Poblar spinner deudas
        deudaVM.getDeudas().observe(getViewLifecycleOwner(), deudas -> {
            ArrayAdapter<String> adapterD = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item);
            adapterD.add("0 - Ninguna");
            for(DeudaEntity d: deudas) adapterD.add(d.id + " - " + d.nombre);
            adapterD.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        });

        new AlertDialog.Builder(getContext())
                .setTitle(tipo)
                .setView(form)
                .setPositiveButton("Guardar", (d, w) -> {
                    String concepto = edtConcepto.getText().toString().trim();
                    double monto = edtMonto.getText().toString().trim().isEmpty() ? 0.0
                            : Double.parseDouble(edtMonto.getText().toString());
                    String fecha = edtFecha.getText().toString().trim();

                    // cuenta seleccionada
                    String cuentaTxt = (String) spCuenta.getSelectedItem();
                    int cuentaId = Integer.parseInt(cuentaTxt.split(" - ")[0]);


                    // Insertar movimiento
                    MovimientoEntity mov = new MovimientoEntity();
                    mov.concepto = concepto;
                    mov.monto = monto;
                    mov.tipo = tipo;              // "Ingreso" o "Egreso"
                    mov.cuentaId = cuentaId;
                    mov.cuentaDestinoId = 0;      // aquí no hay destino
                    mov.deudaId = null;
                    mov.categoriaId = 0;          // si aplica
                    mov.fecha = parseFechaToMillis(fecha);
                    movVM.insertar(mov);



                    // SUMAR o RESTAR a la cuenta
                    CuentaEntity c = cuentaVM.getCuentas().getValue().stream()
                            .filter(x -> x.id == cuentaId).findFirst().get();
                    if(tipo.equals("Ingreso")){
                        c.monto += monto;
                    } else {
                        c.monto -= monto;
                    }
                    cuentaVM.actualizar(c);

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoTraspaso(){

        View f = getLayoutInflater().inflate(R.layout.dialog_traspaso,null);
        Spinner spOrigen  = f.findViewById(R.id.spOrigen);
        Spinner spDestino = f.findViewById(R.id.spDestino);
        EditText edtMonto = f.findViewById(R.id.edtMontoTraspaso);
        EditText edtFecha = f.findViewById(R.id.edtFechaTraspaso);

        edtFecha.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        CuentaViewModel cuentaVM = new ViewModelProvider(requireActivity()).get(CuentaViewModel.class);
        MovimientoViewModel movVM= new ViewModelProvider(requireActivity()).get(MovimientoViewModel.class);

        cuentaVM.getCuentas().observe(getViewLifecycleOwner(), cuentas -> {
            ArrayAdapter<String> adp = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item);
            for(CuentaEntity c: cuentas) adp.add(c.id + " - " + c.nombre);
            adp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spOrigen.setAdapter(adp);
            spDestino.setAdapter(adp);
        });

        new AlertDialog.Builder(getContext())
                .setTitle("Traspaso")
                .setView(f)
                .setPositiveButton("Guardar", (d, w) -> {
                    String oTxt = (String) spOrigen.getSelectedItem();
                    String dTxt = (String) spDestino.getSelectedItem();
                    if(oTxt == null || dTxt == null){ return; }

                    int idOr   = Integer.parseInt(oTxt.split(" - ")[0]);
                    int idDest = Integer.parseInt(dTxt.split(" - ")[0]);
                    if(idOr == idDest) return;

                    double monto = edtMonto.getText().toString().trim().isEmpty()?0.0:
                            Double.parseDouble(edtMonto.getText().toString());

                    String fecha = edtFecha.getText().toString().trim();

                    // Insertar movimiento como traspaso (registramos la cuenta origen)
                    MovimientoEntity mov = new MovimientoEntity();
                    mov.concepto = "Traspaso";
                    mov.monto = monto;
                    mov.tipo = "Traspaso";        // o "TRANSFERENCIA" si ese es tu estándar
                    mov.cuentaId = idOr;          // origen
                    mov.cuentaDestinoId = idDest; // destino
                    mov.deudaId = null;
                    mov.categoriaId = 0;          // si aplica
                    mov.fecha = parseFechaToMillis(fecha);
                    movVM.insertar(mov);


                    // RESTAR en origen
                    CuentaEntity origen = cuentaVM.getCuentas().getValue().stream()
                            .filter(x -> x.id == idOr).findFirst().get();
                    origen.monto -= monto;
                    cuentaVM.actualizar(origen);


                    // SUMAR en destino
                    CuentaEntity destino = cuentaVM.getCuentas().getValue().stream()
                            .filter(x -> x.id == idDest).findFirst().get();
                    destino.monto += monto;
                    cuentaVM.actualizar(destino);

                })
                .setNegativeButton("Cancelar",null)
                .show();
    }
    private long parseFechaToMillis(String yyyyMMdd) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            sdf.setLenient(false);
            return sdf.parse(yyyyMMdd).getTime();
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }


}
