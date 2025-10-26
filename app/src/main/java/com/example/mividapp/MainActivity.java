package com.example.mividapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import com.example.mividapp.Informacion.InformacionFragment;
import com.example.mividapp.Informacion.PerfilFragment;
import com.example.mividapp.actividades.ActividadesFragment;
import com.example.mividapp.finanzas.FinanzasFragment;
import com.example.mividapp.home.HomeFragment;
import com.example.mividapp.notas.NotasFragment;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mividapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {


    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);


        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        if (savedInstanceState == null) {
            // Cargar nuestro dashboard al abrir la app
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, new HomeFragment())
                    .commit();
        }


        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        navigationView.setNavigationItemSelectedListener(this);

        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_actividades, R.id.nav_notas, R.id.nav_finanzas)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
    }

    @Override

    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        Fragment fragment = null;

        if (id == R.id.nav_home) {
            fragment = new HomeFragment();
            getSupportActionBar().setTitle("Inicio");
        } else if (id == R.id.nav_actividades) {
            fragment = new ActividadesFragment();
            getSupportActionBar().setTitle("Actividades");
        } else if (id == R.id.nav_notas) {
            fragment = new NotasFragment();
            getSupportActionBar().setTitle("Notas");
        } else if (id == R.id.nav_finanzas) {
            fragment = new FinanzasFragment();
            getSupportActionBar().setTitle("Finanzas");
        } else if (id == R.id.nav_perfil) {
            fragment = new PerfilFragment();
            getSupportActionBar().setTitle("Perfil");
        } else if (id == R.id.nav_informacion) {
            fragment = new InformacionFragment();
            getSupportActionBar().setTitle("Información");
        } else if (item.getItemId() == R.id.nav_cerrar_sesion) {
            cerrarSesion();
            return true;
        }


        if (fragment != null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.nav_host_fragment_content_main, fragment).commit();
        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }


    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void cerrarSesion(){


        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

}