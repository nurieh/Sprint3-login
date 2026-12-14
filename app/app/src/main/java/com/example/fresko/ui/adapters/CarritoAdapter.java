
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
import com.example.fresko.model.ItemCarrito;
import com.example.fresko.model.Producto;

import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.Holder> {

    private final List<ItemCarrito> items;
    private final FreskoDbHelper db;
    private final Runnable alCambiar;

    public CarritoAdapter(List<ItemCarrito> items,
                          FreskoDbHelper db,
                          Runnable alCambiar) {

        this.items = items;
        this.db = db;
        this.alCambiar = alCambiar;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fila, parent, false);

        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {

        ItemCarrito item = items.get(position);
        Producto p = item.getProducto();

        h.texto.setText(String.format(
                Locale.getDefault(),
                "%s\n%.2f € × %d = %.2f €",
                p.getNombre(),
                p.getPrecio(),
                item.getCantidad(),
                item.getSubtotal()
        ));

        Glide.with(h.itemView)
                .load(p.getImagenUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(h.imagen);

        h.menos.setOnClickListener(v -> {
            cambiar(item, item.getCantidad() - 1);
        });

        h.mas.setOnClickListener(v -> {
            cambiar(item, item.getCantidad() + 1);
        });

        h.borrar.setOnClickListener(v -> {

            db.borrar(p.getId());

            items.remove(item);

            notifyDataSetChanged();

            alCambiar.run();
        });
    }

    private void cambiar(ItemCarrito item, int cantidad) {

        if (cantidad < 1) return;

        item.setCantidad(cantidad);

        db.cambiarCantidad(
                item.getProducto().getId(),
                cantidad
        );

        notifyDataSetChanged();

        alCambiar.run();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        final ImageView imagen;
        final TextView texto;
        final Button menos, mas;
        final ImageButton borrar;

        Holder(View v) {
            super(v);

            imagen = v.findViewById(R.id.img);
            texto = v.findViewById(R.id.txt);

            menos = v.findViewById(R.id.btnMenos);
            mas = v.findViewById(R.id.btnMas);
            borrar = v.findViewById(R.id.btnBorrar);
        }
    }
}
