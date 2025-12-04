package com.example.mividapp.Informacion;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.mividapp.R;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class InformacionFragment extends Fragment implements OnMapReadyCallback {

    // Coordenadas ejemplo (UES Santa Ana según documento)
    private static final double LAT = 13.978945;
    private static final double LNG = -89.563636;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle s) {
        View v = inflater.inflate(R.layout.fragment_informacion, container, false);

        v.findViewById(R.id.btnEmail).setOnClickListener(btn -> {
            Intent i = new Intent(Intent.ACTION_SENDTO);
            i.setData(Uri.parse("mailto:contacto@mividapp.com"));
            startActivity(Intent.createChooser(i, "Contactar soporte"));
        });

        // Requerimiento 10: Inicializar Mapa Google
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map_container);
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getChildFragmentManager().beginTransaction().replace(R.id.map_container, mapFragment).commit();
        }
        mapFragment.getMapAsync(this);

        return v;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        LatLng ubicacion = new LatLng(LAT, LNG);
        googleMap.addMarker(new MarkerOptions().position(ubicacion).title("Sede MiVidApp"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacion, 16f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }
}