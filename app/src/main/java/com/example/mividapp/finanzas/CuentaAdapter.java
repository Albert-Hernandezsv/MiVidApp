package com.example.mividapp.finanzas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.CuentaEntity;

import java.util.List;

public class CuentaAdapter extends RecyclerView.Adapter<CuentaAdapter.ViewHolder> {

    public interface OnItemClick {
        void onEditar(CuentaEntity cuenta);
        void onEliminar(CuentaEntity cuenta);
    }

    private List<CuentaEntity> lista;
    private OnItemClick listener;

    public CuentaAdapter(List<CuentaEntity> lista, OnItemClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cuenta, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CuentaEntity c = lista.get(position);
        holder.tvNombre.setText(c.nombre);
        holder.tvMonto.setText("$" + c.monto);

        // Deshabilitar eliminar si es Efectivo
        if (c.nombre.equalsIgnoreCase("Efectivo")) {
            holder.btnEliminar.setEnabled(false);
        } else {
            holder.btnEliminar.setEnabled(true);
        }

        holder.btnEditar.setOnClickListener(v -> listener.onEditar(c));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(c));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setLista(List<CuentaEntity> nuevaLista){
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvMonto;
        ImageButton btnEditar, btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreCuenta);
            tvMonto  = itemView.findViewById(R.id.tvMontoCuenta);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
