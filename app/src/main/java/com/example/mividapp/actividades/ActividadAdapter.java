package com.example.mividapp.actividades;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.ActividadEntity;

import java.util.ArrayList;
import java.util.List;

public class ActividadAdapter extends RecyclerView.Adapter<ActividadAdapter.ActividadViewHolder> {

    private List<ActividadEntity> lista = new ArrayList<>();
    private OnItemClickListener listener;
    private OnCheckListener checkListener;

    @NonNull
    @Override
    public ActividadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_actividad, parent, false);
        return new ActividadViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ActividadViewHolder holder, int position) {
        ActividadEntity act = lista.get(position);
        holder.tvTitulo.setText(act.titulo);
        holder.tvDescripcion.setText(act.descripcion);
        holder.tvFecha.setText(act.fecha);
        holder.checkBox.setChecked(act.terminada);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setLista(List<ActividadEntity> nuevaLista){
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    public List<ActividadEntity> getLista() {
        return lista;
    }

    class ActividadViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvDescripcion, tvFecha;
        CheckBox checkBox;

        public ActividadViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloItem);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionItem);
            tvFecha = itemView.findViewById(R.id.tvFechaItem);
            checkBox = itemView.findViewById(R.id.checkTerminar);

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (checkListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    checkListener.onChecked(lista.get(getAdapterPosition()), isChecked);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onItemClick(lista.get(getAdapterPosition()));
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(ActividadEntity actividad);
    }
    public void setOnItemClickListener(OnItemClickListener l){
        this.listener = l;
    }

    public interface OnCheckListener{
        void onChecked(ActividadEntity actividad, boolean nuevaMarca);
    }
    public void setOnCheckListener(OnCheckListener c){
        this.checkListener = c;
    }
}
