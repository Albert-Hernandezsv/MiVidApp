package com.example.mividapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.example.mividapp.Informacion.InformacionFragment;
import com.example.mividapp.Informacion.PerfilFragment;
import com.example.mividapp.actividades.ActividadesFragment;
import com.example.mividapp.databinding.ActivityMainBinding;
import com.example.mividapp.finanzas.FinanzasFragment;
import com.example.mividapp.home.HomeFragment;
import com.example.mividapp.notas.NotasFragment;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configurar Toolbar personalizada
        setSupportActionBar(binding.appBarMain.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        navigationView.setNavigationItemSelectedListener(this);

        // Configuración inicial de navegación
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_actividades, R.id.nav_notas,
                R.id.nav_finanzas, R.id.nav_perfil, R.id.nav_informacion)
                .setOpenableLayout(drawer)
                .build();

        // Cargar Home por defecto y configurar icono inicial
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, new HomeFragment())
                    .commit();
            navigationView.setCheckedItem(R.id.nav_home);
            configurarIconoMenu(true); // true = mostrar hamburguesa
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Fragment fragment = null;
        boolean esPantallaPrincipal = true; // Asumimos que es principal por defecto

        if (id == R.id.nav_home) {
            fragment = new HomeFragment();
        } else if (id == R.id.nav_actividades) {
            fragment = new ActividadesFragment();
        } else if (id == R.id.nav_notas) {
            fragment = new NotasFragment();
        } else if (id == R.id.nav_finanzas) {
            fragment = new FinanzasFragment();
        } else if (id == R.id.nav_perfil) {
            fragment = new PerfilFragment();
            esPantallaPrincipal = false; // Perfil tendrá flecha
        } else if (id == R.id.nav_informacion) {
            fragment = new InformacionFragment();
            esPantallaPrincipal = false; // Información tendrá flecha
        } else if (id == R.id.nav_cerrar_sesion) {
            cerrarSesion();
            return true;
        }

        if (fragment != null) {
            // Cambiar el fragmento con animación suave
            getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                    .replace(R.id.nav_host_fragment_content_main, fragment)
                    .commit();

            // Ajustar el icono de la barra (Hamburguesa o Flecha)
            configurarIconoMenu(esPantallaPrincipal);
        }

        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // Método clave para cambiar entre Hamburguesa y Flecha
    private void configurarIconoMenu(boolean esPrincipal) {
        if (getSupportActionBar() == null) return;

        if (esPrincipal) {
            // Mostrar Hamburguesa (Abre menú)
            getSupportActionBar().setDisplayHomeAsUpEnabled(false); // Oculta flecha nativa
            binding.appBarMain.toolbar.setNavigationIcon(R.drawable.ic_hamburger);
            binding.appBarMain.toolbar.setNavigationOnClickListener(v -> abrirMenuLateral());
        } else {
            // Mostrar Flecha (Vuelve a Inicio)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Activa flecha nativa
            // Si quieres forzar un icono específico de flecha, descomenta la siguiente línea:
            // binding.appBarMain.toolbar.setNavigationIcon(R.drawable.abc_ic_ab_back_material);

            binding.appBarMain.toolbar.setNavigationOnClickListener(v -> {
                // Al tocar la flecha, volvemos a Home
                getSupportFragmentManager().beginTransaction()
                        .setCustomAnimations(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                        .replace(R.id.nav_host_fragment_content_main, new HomeFragment())
                        .commit();

                // Actualizamos el menú lateral para que marque "Inicio"
                binding.navView.setCheckedItem(R.id.nav_home);

                // Restauramos el icono de hamburguesa
                configurarIconoMenu(true);
            });
        }
    }

    public void abrirMenuLateral() {
        if (binding != null && binding.drawerLayout != null) {
            binding.drawerLayout.openDrawer(GravityCompat.START);
        }
    }

    private void cerrarSesion() {
        getSharedPreferences("mividapp_prefs", MODE_PRIVATE).edit().clear().apply();
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(Navigation.findNavController(this, R.id.nav_host_fragment_content_main), mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}