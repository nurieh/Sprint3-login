
package com.example.fresko.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fresko.R;
import com.example.fresko.database.FreskoDbHelper;
import com.example.fresko.model.Producto;

import java.util.*;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.Holder> {

    private final List<Producto> todos;
    private final List<Producto> visibles;
    private final Map<Integer, Integer> cantidades = new HashMap<>();

    private final FreskoDbHelper db;
    private final Runnable alAgregar;

    public ProductoAdapter(List<Producto> productos,
                           FreskoDbHelper db,
                           Runnable alAgregar) {

        this.todos = productos;
        this.visibles = new ArrayList<>(productos);
        this.db = db;
        this.alAgregar = alAgregar;

        cargar();
    }

    public void cargar() {
        for (Producto p : todos) {
            p.setFavorito(db.esFavorito(p.getId()));
        }
    }

    public void filtrar(String texto) {

        visibles.clear();

        String q = texto.toLowerCase(Locale.ROOT).trim();

        for (Producto p : todos) {

            String nombre = p.getNombre() == null ? "" : p.getNombre();
            String categoria = p.getCategoria() == null ? "" : p.getCategoria();

            if (nombre.toLowerCase(Locale.ROOT).contains(q)
                    || categoria.toLowerCase(Locale.ROOT).contains(q)) {
                visibles.add(p);
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);

        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {

        Producto p = visibles.get(position);

        h.nombre.setText(p.getNombre());
        h.categoria.setText(p.getCategoria());
        h.precio.setText(String.format(
                new Locale("es", "ES"), "%.2f €", p.getPrecio()
        ));

        h.stock.setText("Stock: " + p.getStock());

        int cantidad = cantidades.getOrDefault(p.getId(), 1);
        h.cantidad.setText(String.valueOf(cantidad));

        h.favorito.setImageResource(
                p.isFavorito()
                        ? android.R.drawable.btn_star_big_on
                        : android.R.drawable.btn_star_big_off
        );

        Glide.with(h.itemView)
                .load(p.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(h.imagen);

        boolean disponible = p.getStock() > 0;

        h.menos.setEnabled(disponible);
        h.mas.setEnabled(disponible);
        h.agregar.setEnabled(disponible);

        h.menos.setOnClickListener(v -> cambiar(h, p, -1));
        h.mas.setOnClickListener(v -> cambiar(h, p, 1));

        h.favorito.setOnClickListener(v -> {

            p.setFavorito(!p.isFavorito());

            db.guardarFavorito(p, p.isFavorito());

            h.favorito.setImageResource(
                    p.isFavorito()
                            ? android.R.drawable.btn_star_big_on
                            : android.R.drawable.btn_star_big_off
            );
        });

        h.agregar.setOnClickListener(v -> {

            db.agregarAlCarrito(
                    p,
                    cantidades.getOrDefault(p.getId(), 1)
            );

            Toast.makeText(
                    v.getContext(),
                    p.getNombre() + " añadido",
                    Toast.LENGTH_SHORT
            ).show();

            alAgregar.run();
        });
    }

    private void cambiar(Holder h, Producto p, int paso) {

        if (p.getStock() <= 0) return;

        int nueva = cantidades.getOrDefault(p.getId(), 1) + paso;

        nueva = Math.max(1, Math.min(nueva, p.getStock()));

        cantidades.put(p.getId(), nueva);

        h.cantidad.setText(String.valueOf(nueva));
    }

    @Override
    public int getItemCount() {
        return visibles.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        final ImageView imagen;
        final ImageButton favorito;

        final TextView nombre, categoria, precio, stock, cantidad;

        final Button menos, mas, agregar;

        Holder(View v) {
            super(v);

            imagen = v.findViewById(R.id.imgProducto);
            favorito = v.findViewById(R.id.btnFavorito);

            nombre = v.findViewById(R.id.txtNombre);
            categoria = v.findViewById(R.id.txtCategoria);
            precio = v.findViewById(R.id.txtPrecio);
            stock = v.findViewById(R.id.txtStock);
            cantidad = v.findViewById(R.id.txtCantidad);

            menos = v.findViewById(R.id.btnMenos);
            mas = v.findViewById(R.id.btnMas);
            agregar = v.findViewById(R.id.btnAgregar);
        }
    }
}
