package com.example.fresko;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.fresko.ui.fragments.CatalogoFragment;
import com.example.fresko.ui.fragments.CarritoFragment;
import com.example.fresko.ui.fragments.PedidosFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Conectamos la navegación inferior
        bottomNavigation = findViewById(R.id.bottom_navigation);

        // Mostramos el catálogo al iniciar la aplicación
        if (savedInstanceState == null) {
            cargarFragment(new CatalogoFragment());
        }

        // Detectamos qué opción selecciona el usuario
        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment fragment = null;

            int id = item.getItemId();

            if (id == R.id.nav_catalogo) {
                fragment = new CatalogoFragment();

            } else if (id == R.id.nav_carrito) {
                fragment = new CarritoFragment();

            } else if (id == R.id.nav_pedidos) {
                fragment = new PedidosFragment();
            }

            if (fragment != null) {
                cargarFragment(fragment);
                return true;
            }

            return false;
        });
    }

    // Método para cambiar el fragment mostrado
    private void cargarFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}