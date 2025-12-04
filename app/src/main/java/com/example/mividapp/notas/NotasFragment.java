package com.example.mividapp.notas;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mividapp.MainActivity;
import com.example.mividapp.R;
import com.example.mividapp.room.entity.CategoriaEntity;
import com.example.mividapp.room.entity.NotaEntity;
import com.example.mividapp.room.viewmodel.CategoriaViewModel;
import com.example.mividapp.room.viewmodel.NotaViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotasFragment extends Fragment {

    private NotaViewModel notaViewModel;
    private CategoriaViewModel categoriaViewModel;
    private NotaAdapter adapter;
    private List<CategoriaEntity> todasCategorias;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notas, container, false);

        // --- SE ELIMINÓ LA LÓGICA DEL MENÚ LATERAL AQUÍ ---

        RecyclerView recyclerView = view.findViewById(R.id.recyclerNotas);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotaAdapter();
        recyclerView.setAdapter(adapter);

        // Listeners del adaptador
        adapter.setOnDeleteClickListener(nota -> notaViewModel.delete(nota));
        adapter.setOnItemClickListener(nota -> mostrarDetalleNota(nota));

        FloatingActionButton fab = view.findViewById(R.id.fabAddNota);
        fab.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), EditorNotaActivity.class));
        });

        notaViewModel = new ViewModelProvider(this).get(NotaViewModel.class);
        categoriaViewModel = new ViewModelProvider(this).get(CategoriaViewModel.class);

        categoriaViewModel.getAllCategorias().observe(getViewLifecycleOwner(), categorias -> {
            todasCategorias = categorias;
            adapter.setCategorias(categorias);
        });

        notaViewModel.getAllNotas().observe(getViewLifecycleOwner(), notas -> {
            adapter.setNotas(notas);
        });

        return view;
    }

    private void mostrarDialogoCrearNota() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Nueva nota");

        EditText inputTitulo = new EditText(getContext());
        inputTitulo.setHint("Título");

        EditText inputContenido = new EditText(getContext());
        inputContenido.setHint("Contenido largo");
        inputContenido.setMinLines(4);

        Spinner spinnerCat = new Spinner(getContext());
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item);
        if(todasCategorias != null) {
            for (CategoriaEntity c : todasCategorias) {
                catAdapter.add(c.nombre);
            }
        }
        catAdapter.add("+ Nueva categoría...");
        spinnerCat.setAdapter(catAdapter);

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50,40,50,10);
        layout.addView(inputTitulo);
        layout.addView(inputContenido);
        layout.addView(spinnerCat);

        builder.setView(layout);
        builder.setPositiveButton("Guardar", (d, w) -> {
            int index = spinnerCat.getSelectedItemPosition();
            int catId = -1;

            if(index == catAdapter.getCount()-1) {
                // DIÁLOGO PARA CREAR CATEGORÍA
                crearNuevaCategoria();
                return;
            }

            // Aquí deberías obtener el ID real de la categoría seleccionada si la lógica lo permite
            // Por simplicidad en este ejemplo rápido:
            // catId = todasCategorias.get(index).id;

            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
            notaViewModel.insert(new NotaEntity(
                    inputTitulo.getText().toString(),
                    inputContenido.getText().toString(),
                    fecha,
                    catId
            ));
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void crearNuevaCategoria() {
        AlertDialog.Builder bCat = new AlertDialog.Builder(getContext());
        bCat.setTitle("Nueva categoría");

        EditText inputNombreCat = new EditText(getContext());
        inputNombreCat.setHint("Nombre");

        LinearLayout layoutCat = new LinearLayout(getContext());
        layoutCat.setOrientation(LinearLayout.VERTICAL);
        layoutCat.setPadding(50,40,50,10);
        layoutCat.addView(inputNombreCat);

        // Paleta colores
        String[] colores = {"#F44336","#FF9800","#FFEB3B","#4CAF50","#2196F3","#9C27B0"};
        LinearLayout fila = new LinearLayout(getContext());
        for(String hex : colores){
            View colorView = new View(getContext());
            colorView.setBackgroundColor(Color.parseColor(hex));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(100,100);
            lp.setMargins(10,10,10,10);
            colorView.setLayoutParams(lp);
            colorView.setOnClickListener(vColor -> {
                inputNombreCat.setTag(hex);  // usamos TAG para guardar el color seleccionado
            });
            fila.addView(colorView);
        }
        layoutCat.addView(fila);

        bCat.setView(layoutCat);
        bCat.setPositiveButton("Crear", (dd, ww)->{
            String nombreCat = inputNombreCat.getText().toString();
            String colorSeleccionado = (String) inputNombreCat.getTag();
            if(colorSeleccionado == null) colorSeleccionado = "#FF9800"; // default naranja
            CategoriaEntity nueva = new CategoriaEntity(nombreCat, colorSeleccionado);
            categoriaViewModel.insert(nueva);
        });
        bCat.setNegativeButton("Cancelar", null);
        bCat.show();
    }

    private void mostrarDetalleNota(NotaEntity nota){
        Intent i = new Intent(getContext(), EditorNotaActivity.class);
        i.putExtra("id", nota.id);
        i.putExtra("titulo", nota.titulo);
        i.putExtra("contenido", nota.contenido);
        i.putExtra("categoriaId", nota.categoriaId);
        startActivity(i);
    }
}