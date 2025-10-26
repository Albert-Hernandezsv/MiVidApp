package com.example.mividapp.Informacion;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.mividapp.R;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class InformacionFragment extends Fragment implements OnMapReadyCallback {

    private static final double SUC_LAT = 13.71616407553732;
    private static final double SUC_LNG = -89.20323510302985;
    private static final float  ZOOM    = 15f;

    private GoogleMap googleMap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_informacion, container, false);

        // Versión
        TextView tvVersionValue = v.findViewById(R.id.tvVersionValue);
        tvVersionValue.setText("1.0.0");

        // Correo
        Button btnEmail = v.findViewById(R.id.btnEmail);
        btnEmail.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:servicioalcliente@mividapp.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Consulta MiVidApp");
            startActivity(Intent.createChooser(intent, "Enviar correo…"));
        });

        // Mapa embebido
        FrameLayout mapContainer = v.findViewById(R.id.map_container);
        setupMapFragment();

        // Abrir en Google Maps (app externa)
        Button btnAbrirMaps = v.findViewById(R.id.btnAbrirMaps);
        btnAbrirMaps.setOnClickListener(view -> {
            String geo = "geo:" + SUC_LAT + "," + SUC_LNG + "?q=" + SUC_LAT + "," + SUC_LNG + "(Sucursal MiVidApp)";
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(geo));
            mapIntent.setPackage("com.google.android.apps.maps"); // intenta abrir la app de Maps
            startActivity(mapIntent);
        });

        return v;
    }

    private void setupMapFragment() {
        // Crea o reutiliza un SupportMapFragment como hijo
        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentByTag("map_child");

        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.map_container, mapFragment, "map_child")
                    .commitNow(); // asegura que se añada antes de getMapAsync
        }

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;
        LatLng sucursal = new LatLng(SUC_LAT, SUC_LNG);
        map.addMarker(new MarkerOptions().position(sucursal).title("Sucursal MiVidApp"));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(sucursal, ZOOM));

        // Opcional: controles básicos
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setMapToolbarEnabled(true);
    }
}
