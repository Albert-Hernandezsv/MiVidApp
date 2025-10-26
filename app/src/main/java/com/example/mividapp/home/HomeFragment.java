package com.example.mividapp.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mividapp.R;
import com.example.mividapp.actividades.ActividadesFragment;
import com.example.mividapp.finanzas.FinanzasFragment;
import com.example.mividapp.notas.NotasFragment;
import com.example.mividapp.room.entity.ActividadEntity;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.viewmodel.ActividadViewModel;
import com.example.mividapp.room.viewmodel.CuentaViewModel;
import com.example.mividapp.room.viewmodel.DeudaViewModel;
import com.example.mividapp.room.viewmodel.NotaViewModel;

public class HomeFragment extends Fragment {

    private ActividadViewModel actividadVM;
    private CuentaViewModel cuentaVM;
    private DeudaViewModel deudaVM;
    private NotaViewModel notaVM;

    private CardView sectionActividades, sectionFinanzas, sectionNotas;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home_resumen, container, false);

        //---------------------------------------------------------
        // 1. ACTIVIDADES PENDIENTES
        //---------------------------------------------------------
        sectionActividades = v.findViewById(R.id.sectionActividades);
        TextView tvActResumen = v.findViewById(R.id.tvResumenActividades);

        actividadVM = new ViewModelProvider(this).get(ActividadViewModel.class);
        actividadVM.getAllActividades().observe(getViewLifecycleOwner(), acts -> {
            int pendientes = 0;
            for(ActividadEntity a : acts){
                if(!a.terminada) pendientes++;
            }
            tvActResumen.setText("Pendientes: " + pendientes);
        });

        sectionActividades.setOnClickListener(view -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, new ActividadesFragment())
                    .addToBackStack(null)
                    .commit();
        });

        //---------------------------------------------------------
        // 2. FINANZAS
        //---------------------------------------------------------
        sectionFinanzas = v.findViewById(R.id.sectionFinanzas);
        TextView tvBalance = v.findViewById(R.id.tvResumenBalance);

        cuentaVM = new ViewModelProvider(this).get(CuentaViewModel.class);
        deudaVM  = new ViewModelProvider(this).get(DeudaViewModel.class);

        deudaVM.getDeudas().observe(getViewLifecycleOwner(), deudas -> {
            cuentaVM.getCuentas().observe(getViewLifecycleOwner(), cuentas ->{
                double totalDeuda=0,totalCuentas=0;
                for(DeudaEntity d:deudas) totalDeuda+=d.monto;
                for(CuentaEntity c:cuentas)totalCuentas+=c.monto;
                double bal = totalCuentas-totalDeuda;
                tvBalance.setText("Balance: $" + bal);
            });
        });

        sectionFinanzas.setOnClickListener(vw -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main,new FinanzasFragment())
                    .addToBackStack(null).commit();
        });

        //---------------------------------------------------------
        // 3. NOTAS
        //---------------------------------------------------------
        sectionNotas = v.findViewById(R.id.sectionNotas);
        TextView tvNotas = v.findViewById(R.id.tvResumenNotas);

        notaVM = new ViewModelProvider(this).get(NotaViewModel.class);
        notaVM.getAllNotas().observe(getViewLifecycleOwner(), notas -> {
            tvNotas.setText("Notas guardadas: "+notas.size());
        });

        sectionNotas.setOnClickListener(vw -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main,new NotasFragment())
                    .addToBackStack(null).commit();
        });

        return v;
    }
}
