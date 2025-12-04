package com.example.mividapp.finanzas;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.CuentaEntity;
import com.example.mividapp.room.entity.DeudaEntity;
import com.example.mividapp.room.entity.MovimientoEntity;

import java.util.List;

public class MovimientoAdapter extends RecyclerView.Adapter<MovimientoAdapter.ViewHolder> {

    private List<MovimientoEntity> lista;
    private List<CuentaEntity> cuentas;
    private List<DeudaEntity> deudas;

    public MovimientoAdapter(List<MovimientoEntity> lista,
                             List<CuentaEntity> cuentas,
                             List<DeudaEntity> deudas) {
        this.lista = lista;
        this.cuentas = cuentas;
        this.deudas = deudas;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movimiento, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        MovimientoEntity m = lista.get(pos);
        h.tvConcepto.setText(m.concepto + " (" + m.fecha + ")");

        // Buscar nombres de cuentas
        String origenNombre = "";
        String destinoNombre = "";
        for (CuentaEntity c : cuentas) {
            if (c.id == m.cuentaId) origenNombre = c.nombre;
        }

        // Mostrar detalle según tipo
        if (m.tipo.equals("Traspaso")) {
            // En traspaso colocamos "Origen → Destino"
            // Para ello agregamos el ID destino dentro del campo de "concepto" o lo guardaste?
            // Si no lo guardaste, lo ideal es ponerlo en "deudaId" cuando guardes el traspaso.
            // Por ahora mostramos solo Origen → Destino si lo quieres fijo:
            destinoNombre = "(Destino)";
            h.tvDetalle.setText(origenNombre + " → " + destinoNombre);
        } else {
            // Cuenta y deuda normal
            String deudaNombre = "";
            if (m.deudaId != null) {
                for (DeudaEntity d : deudas) {
                    if (d.id == m.deudaId) {
                        deudaNombre = d.nombre;
                        break;
                    }
                }
            }
            h.tvDetalle.setText("Cuenta: " + origenNombre +
                    (m.deudaId != null ? "  |  Deuda: " + deudaNombre : ""));
        }

        h.tvMonto.setText((m.tipo.equals("Ingreso") ? "+ $" : "- $") + m.monto);

        if (m.tipo.equals("Ingreso")) {
            h.tvMonto.setTextColor(Color.GREEN);
        } else if (m.tipo.equals("Egreso")) {
            h.tvMonto.setTextColor(Color.RED);
        } else if (m.tipo.equals("Traspaso")) {
            // m.cuentaId = origen, m.deudaId = destino
            for (CuentaEntity c : cuentas) {
                if (c.id == m.cuentaId) origenNombre = c.nombre;
                if (m.deudaId != null && c.id == m.deudaId) destinoNombre = c.nombre;
            }
            h.tvDetalle.setText(origenNombre + " → " + destinoNombre);
            h.tvMonto.setTextColor(Color.parseColor("#FF9800")); // 👈 NARANJA
        }

    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setData(List<MovimientoEntity> movs, List<CuentaEntity> cs, List<DeudaEntity> ds) {
        lista = movs;
        cuentas = cs;
        deudas = ds;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvConcepto, tvDetalle, tvMonto;
        ViewHolder(@NonNull View item) {
            super(item);
            tvConcepto = item.findViewById(R.id.tvConcepto);
            tvDetalle = item.findViewById(R.id.tvDetalle);
            tvMonto = item.findViewById(R.id.tvMonto);
        }
    }
}

