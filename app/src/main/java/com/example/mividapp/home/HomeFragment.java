package com.example.mividapp.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView; // Se eliminó ImageButton de los imports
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

    // Variables temporales para evitar anidamiento de observers
    private double tempTotalCuentas = 0;
    private double tempTotalDeudas = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Asegúrate de que este ID (R.layout.fragment_home) coincida con el nombre de tu archivo XML nuevo
        View v = inflater.inflate(R.layout.fragment_home_resumen, container, false);

        // --- SE ELIMINÓ EL BLOQUE DEL MENÚ LATERAL QUE CAUSABA ERROR ---

        // 1. ACTIVIDADES (CRUD 1)
        sectionActividades = v.findViewById(R.id.sectionActividades);
        TextView tvActResumen = v.findViewById(R.id.tvResumenActividades);

        actividadVM = new ViewModelProvider(this).get(ActividadViewModel.class);
        actividadVM.getAllActividades().observe(getViewLifecycleOwner(), acts -> {
            int pendientes = 0;
            if(acts != null) {
                for(ActividadEntity a : acts){
                    if(!a.terminada) pendientes++;
                }
            }
            tvActResumen.setText("Pendientes: " + pendientes);
        });

        sectionActividades.setOnClickListener(view -> navegar(new ActividadesFragment()));

        // 2. FINANZAS (CRUD 2)
        sectionFinanzas = v.findViewById(R.id.sectionFinanzas);
        TextView tvBalance = v.findViewById(R.id.tvResumenBalance);

        cuentaVM = new ViewModelProvider(this).get(CuentaViewModel.class);
        deudaVM  = new ViewModelProvider(this).get(DeudaViewModel.class);

        // Observadores separados para evitar ciclo infinito
        deudaVM.getDeudas().observe(getViewLifecycleOwner(), deudas -> {
            double total = 0;
            if(deudas != null) for(DeudaEntity d : deudas) total += d.monto;
            tempTotalDeudas = total;
            actualizarTextoBalance(tvBalance);
        });

        cuentaVM.getCuentas().observe(getViewLifecycleOwner(), cuentas ->{
            double total = 0;
            if(cuentas != null) for(CuentaEntity c : cuentas) total += c.monto;
            tempTotalCuentas = total;
            actualizarTextoBalance(tvBalance);
        });

        sectionFinanzas.setOnClickListener(vw -> navegar(new FinanzasFragment()));

        // 3. NOTAS
        sectionNotas = v.findViewById(R.id.sectionNotas);
        TextView tvNotas = v.findViewById(R.id.tvResumenNotas);

        notaVM = new ViewModelProvider(this).get(NotaViewModel.class);
        notaVM.getAllNotas().observe(getViewLifecycleOwner(), notas -> {
            if(notas != null) tvNotas.setText("Notas guardadas: "+notas.size());
        });

        sectionNotas.setOnClickListener(vw -> navegar(new NotasFragment()));

        return v;
    }

    private void actualizarTextoBalance(TextView tv) {
        double bal = tempTotalCuentas - tempTotalDeudas;
        tv.setText("Balance: $" + String.format("%.2f", bal));
    }

    // METODO CON ANIMACIONES PERSONALIZADAS
    private void navegar(Fragment f) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left,
                            android.R.anim.slide_in_left, android.R.anim.slide_out_right) // Animación
                    .replace(R.id.nav_host_fragment_content_main, f)
                    .addToBackStack(null)
                    .commit();
        }
    }
}