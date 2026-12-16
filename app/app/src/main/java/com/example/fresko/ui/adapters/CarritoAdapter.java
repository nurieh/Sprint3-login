package com.example.fresko.ui.adapters;

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.fresko.R;
import com.example.fresko.database.FreskoDbHelper;
import com.example.fresko.model.*;
import java.util.List;

public class CarritoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final List<ItemCarrito> items;
    private final FreskoDbHelper db;
    private final Runnable alCambiar;

    public CarritoAdapter(List<ItemCarrito> items, FreskoDbHelper db, Runnable alCambiar) {
        this.items = items;
        this.db = db;
        this.alCambiar = alCambiar;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fila, parent, false);
        return new RecyclerView.ViewHolder(v) {};
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder h, int pos) {
        ItemCarrito i = items.get(pos);
        Producto p = i.getProducto();
        View v = h.itemView;
        ((TextView) v.findViewById(R.id.txt)).setText(String.format("%s\n%.2f € × %d = %.2f €",
                p.getNombre(), p.getPrecio(), i.getCantidad(), i.getSubtotal()));
        Glide.with(v).load(p.getImagenUrl()).placeholder(android.R.drawable.ic_menu_gallery)
                .into((ImageView) v.findViewById(R.id.img));
        v.findViewById(R.id.btnMenos).setOnClickListener(x -> cambiar(i, i.getCantidad() - 1));
        v.findViewById(R.id.btnMas).setOnClickListener(x -> cambiar(i, i.getCantidad() + 1));
        v.findViewById(R.id.btnBorrar).setOnClickListener(x -> {
            db.borrar(p.getId());
            items.remove(i);
            notifyDataSetChanged();
            alCambiar.run();
        });
    }

    private void cambiar(ItemCarrito i, int cantidad) {
        if (cantidad < 1) return;
        i.setCantidad(cantidad);
        db.cambiarCantidad(i.getProducto().getId(), cantidad);
        notifyDataSetChanged();
        alCambiar.run();
    }

    @Override
    public int getItemCount() { return items.size(); }
}
