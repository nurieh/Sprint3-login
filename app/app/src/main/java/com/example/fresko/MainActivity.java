package com.example.fresko;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.fresko.database.FreskoDbHelper;
import com.example.fresko.ui.fragments.CarritoFragment;
import com.example.fresko.ui.fragments.CatalogoFragment;
import com.example.fresko.ui.fragments.PedidosFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView navegacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });
        navegacion = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) cargar(new CatalogoFragment());

        navegacion.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_catalogo) cargar(new CatalogoFragment());
            else if (id == R.id.nav_carrito) cargar(new CarritoFragment());
            else if (id == R.id.nav_pedidos) cargar(new PedidosFragment());
            return true;
        });

        actualizarBadge();
    }

    public void actualizarBadge() {
        int unidades = new FreskoDbHelper(this).contarUnidades();
        if (unidades > 0) navegacion.getOrCreateBadge(R.id.nav_carrito).setNumber(unidades);
        else navegacion.removeBadge(R.id.nav_carrito);
    }

    private void cargar(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
