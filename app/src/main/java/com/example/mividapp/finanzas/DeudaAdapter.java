package com.example.mividapp.finanzas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.DeudaEntity;

import java.util.List;

public class DeudaAdapter extends RecyclerView.Adapter<DeudaAdapter.ViewHolder> {

    public interface OnItemClick{
        void onEditar(DeudaEntity deuda);
        void onEliminar(DeudaEntity deuda);
        void onAbonar(DeudaEntity deuda);   // <--- NUEVA ACCIÓN
    }


    private List<DeudaEntity> lista;
    private OnItemClick listener;

    public DeudaAdapter(List<DeudaEntity> lista, OnItemClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_deuda,parent,false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        DeudaEntity d = lista.get(pos);
        h.tvNombre.setText(d.nombre);
        h.tvMonto.setText("$"+d.monto);

        h.btnEditar.setOnClickListener(v-> listener.onEditar(d));
        h.btnEliminar.setOnClickListener(v-> listener.onEliminar(d));
        h.btnAbonar.setOnClickListener(v-> listener.onAbonar(d));
    }

    @Override public int getItemCount(){ return lista.size();}

    public void setLista(List<DeudaEntity> n){ this.lista=n; notifyDataSetChanged();}

    static class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvNombre, tvMonto;
        ImageButton btnEditar, btnEliminar, btnAbonar;

        public ViewHolder(@NonNull View item){
            super(item);
            tvNombre = item.findViewById(R.id.tvNombreDeuda);
            tvMonto  = item.findViewById(R.id.tvMontoDeuda);
            btnEditar = item.findViewById(R.id.btnEditarDeuda);
            btnEliminar = item.findViewById(R.id.btnEliminarDeuda);
            btnAbonar = item.findViewById(R.id.btnAbonarDeuda);
        }
    }

}
