package com.example.mividapp.notas;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.R;
import com.example.mividapp.room.entity.CategoriaEntity;
import com.example.mividapp.room.entity.NotaEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class NotaAdapter extends RecyclerView.Adapter<NotaAdapter.NotaViewHolder> {

    private List<NotaEntity> listaNotas = new ArrayList<>();
    private HashMap<Integer, CategoriaEntity> categorias = new HashMap<>();
    private OnItemClickListener listener;

    @NonNull
    @Override
    public NotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nota, parent, false);
        return new NotaViewHolder(v);


    }

    @Override
    public void onBindViewHolder(@NonNull NotaViewHolder holder, int position) {
        NotaEntity nota = listaNotas.get(position);
        holder.tvTitulo.setText(nota.titulo);
        holder.tvContenido.setText(nota.contenido);
        holder.btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Eliminar nota")
                    .setMessage("¿Estás seguro de eliminar esta nota?")
                    .setPositiveButton("Sí", (d, w) -> {
                        if(listenerDelete != null){
                            listenerDelete.onDelete(listaNotas.get(position));
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Convertir long -> String con formato legible
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault());
        String fechaStr = sdf.format(new java.util.Date(nota.fecha));
        holder.tvFecha.setText(fechaStr);



        CategoriaEntity cat = categorias.get(nota.categoriaId);
        if (cat != null) {
            holder.colorView.setBackgroundColor(Color.parseColor(cat.colorHex));
        }
    }

    @Override
    public int getItemCount() {
        return listaNotas.size();
    }

    public void setNotas(List<NotaEntity> notas){
        this.listaNotas = notas;
        notifyDataSetChanged();
    }

    public void setCategorias(List<CategoriaEntity> categoriasList){
        categorias.clear();
        for (CategoriaEntity c : categoriasList) {
            categorias.put(c.id, c);
        }
        notifyDataSetChanged();
    }

    class NotaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvContenido, tvFecha;
        View colorView;
        ImageButton btnEliminar;

        public NotaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloNotaItem);
            tvContenido = itemView.findViewById(R.id.tvContenidoNotaItem);
            tvFecha = itemView.findViewById(R.id.tvFechaNotaItem);
            colorView = itemView.findViewById(R.id.viewCategoriaColor);
            btnEliminar = itemView.findViewById(R.id.btnEliminarNota);




            itemView.setOnClickListener(v -> {
                if(listener != null && getAdapterPosition() != RecyclerView.NO_POSITION){
                    listener.onItemClick(listaNotas.get(getAdapterPosition()));
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(NotaEntity nota);
    }

    public void setOnItemClickListener(OnItemClickListener l){
        this.listener = l;
    }

    public interface OnDeleteClickListener {
        void onDelete(NotaEntity nota);
    }
    private OnDeleteClickListener listenerDelete;
    public void setOnDeleteClickListener(OnDeleteClickListener l){
        this.listenerDelete = l;
    }

}
