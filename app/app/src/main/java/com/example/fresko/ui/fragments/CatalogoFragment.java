package com.example.fresko.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fresko.MainActivity;
import com.example.fresko.R;
import com.example.fresko.database.FreskoDbHelper;
import com.example.fresko.model.Producto;
import com.example.fresko.ui.adapters.ProductoAdapter;

import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import com.example.fresko.network.ApiClient;
import org.json.JSONArray;
import org.json.JSONObject;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;

public class CatalogoFragment extends Fragment {

    public CatalogoFragment() {
        super(R.layout.fragment_catalogo);
    }

    private static String urlImagen(String f) {
        return f.isEmpty() || f.startsWith("http") ? f : ApiClient.IMAGENES + f;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        List<Producto> productos = new ArrayList<>();
        View cargando = view.findViewById(R.id.progreso);
        TextView estado = view.findViewById(R.id.txtEstado);

        ProductoAdapter adapter = new ProductoAdapter(productos,
                new FreskoDbHelper(requireContext()),
                () -> ((MainActivity) requireActivity()).actualizarBadge());

        RecyclerView lista = view.findViewById(R.id.rvProductos);
        lista.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        lista.setAdapter(adapter);

        SearchView buscador = view.findViewById(R.id.buscador);
        buscador.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String texto) {
                adapter.filtrar(texto);
                return true;
            }
        });
    
        ApiClient.pedir("productos.php", null, new ApiClient.Respuesta() {
            @Override
            public void ok(JSONObject json) throws Exception {
                if (getView() != view) return;
                cargando.setVisibility(View.GONE);
                JSONArray a = json.getJSONArray("productos");
                for (int i = 0; i < a.length(); i++) {
                    JSONObject o = a.getJSONObject(i);
                    productos.add(new Producto(o.getInt("id"), o.getString("nombre"),
                            o.getString("categoria"), o.getDouble("precio"),
                            o.getInt("stock"), urlImagen(o.optString("imagen"))));
                }
                ChipGroup grupo = view.findViewById(R.id.chips);
                java.util.Set<String> cats = new java.util.LinkedHashSet<>();
                for (Producto p : productos) cats.add(p.getCategoria());
                List<String> nombres = new ArrayList<>();
                nombres.add("");
                nombres.addAll(cats);
                for (String c : nombres) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(c.isEmpty() ? "Todos" : c);
                    chip.setCheckable(true);
                    chip.setChecked(c.isEmpty());
                    chip.setOnClickListener(x -> adapter.setCategoria(c));
                    grupo.addView(chip);
                }
                adapter.cargar();
                adapter.filtrar(buscador.getQuery().toString());
                if (productos.isEmpty()) {
                    estado.setVisibility(View.VISIBLE);
                    estado.setText("El servidor responde pero no devuelve productos");
                }
            }

            @Override
            public void error(String mensaje) {
                if (getView() != view) return;
                cargando.setVisibility(View.GONE);
                Log.e("FRESKO", mensaje);
                estado.setVisibility(View.VISIBLE);
                estado.setText(mensaje + "\n\nToca aquí para reintentar");
                estado.setOnClickListener(x -> getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CatalogoFragment()).commit());
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }
}
