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
        JSONArray lineas = p.optJSONArray("productos");
        int articulos = 0;
        StringBuilder detalle = new StringBuilder();
        for (int i = 0; lineas != null && i < lineas.length(); i++) {
            JSONObject l = lineas.optJSONObject(i);
            articulos += l.optInt("cantidad");
            detalle.append(l.optInt("cantidad")).append(" × ")
                    .append(l.optString("nombre", "Producto " + l.optInt("producto_id")))
                    .append("  (").append(l.optDouble("precio_unitario")).append(" €)\n");
        }
        TextView t = (TextView) h.itemView;
        t.setText(String.format("Pedido #%d · %s\n%s · %s · %d artículos · %.2f €",
                p.optInt("id"), p.optString("fecha"), p.optString("cliente_nombre"), p.optString("estado"),
                articulos, p.optDouble("total")));
        t.setOnClickListener(v -> {
            BottomSheetDialog d = new BottomSheetDialog(v.getContext());
            TextView d1 = texto((ViewGroup) h.itemView.getParent());
            d1.setText(detalle);
            d.setContentView(d1);
            d.show();
        });
    }

    @Override
    public int getItemCount() { return pedidos.length(); }
}
