package com.example.fresko.ui.adapters;

import android.view.*;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import org.json.*;

public class PedidoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final JSONArray pedidos;

    public PedidoAdapter(JSONArray pedidos) { this.pedidos = pedidos; }

    private static TextView texto(ViewGroup parent) {
        TextView t = new TextView(parent.getContext());
        t.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        t.setPadding(32, 32, 32, 32);
        t.setTextSize(16);
        return t;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
        return new RecyclerView.ViewHolder(texto(parent)) {};
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder h, int pos) {

        JSONObject p = pedidos.optJSONObject(pos);

        JSONArray productos = p.optJSONArray("productos");

        int articulos = 0;
        StringBuilder detalle = new StringBuilder();

        for (int i = 0; productos != null && i < productos.length(); i++) {

            JSONObject producto = productos.optJSONObject(i);

            articulos += producto.optInt("cantidad");

            detalle.append(producto.optInt("cantidad"))
                    .append(" × ")
                    .append(producto.optString("nombre"))
                    .append(" (")
                    .append(producto.optDouble("precio_unitario"))
                    .append(" €)\n");
        }

        TextView t = (TextView) h.itemView;

        t.setText(String.format(
                "Pedido #%d · %s\n%s · %d artículos · %.2f €",
                p.optInt("id"),
                p.optString("fecha"),
                p.optString("estado"),
                articulos,
                p.optDouble("total")
        ));

        t.setOnClickListener(v -> {

            BottomSheetDialog d = new BottomSheetDialog(v.getContext());

            TextView d1 = new TextView(v.getContext());
            d1.setPadding(32, 32, 32, 32);
            d1.setText(detalle);

            d.setContentView(d1);
            d.show();
        });
    }

    @Override
    public int getItemCount() { return pedidos.length(); }
}
