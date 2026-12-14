
package com.example.fresko.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fresko.MainActivity;
import com.example.fresko.R;
import com.example.fresko.database.FreskoDbHelper;
import com.example.fresko.model.ItemCarrito;
import com.example.fresko.network.ApiClient;
import com.example.fresko.ui.adapters.CarritoAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class CarritoFragment extends Fragment {

    private FreskoDbHelper db;
    private List<ItemCarrito> items;
    private TextView resumen;

    public CarritoFragment() {
        super(R.layout.fragment_lista);
    }

    @Override
    public void onViewCreated(View view, Bundle state) {
        db = new FreskoDbHelper(requireContext().getApplicationContext());
        items = db.leerCarrito();

        resumen = view.findViewById(R.id.txtResumen);

        RecyclerView lista = view.findViewById(R.id.rvLista);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        lista.setAdapter(new CarritoAdapter(items, db, this::actualizar));

        view.findViewById(R.id.btnConfirmar).setOnClickListener(this::pedirDatos);

        actualizar();
    }

    private double total() {
        double t = 0;
        for (ItemCarrito i : items) {
            t += i.getSubtotal();
        }
        return Math.round(t * 100) / 100.0;
    }

    private void actualizar() {
        double t = total();

        resumen.setText(items.isEmpty()
                ? "Tu carrito está vacío"
                : String.format(
                "Base: %.2f €\nIVA 10%%: %.2f €\nTotal: %.2f €",
                t / 1.1, t - t / 1.1, t));

        if (isAdded()) {
            ((MainActivity) requireActivity()).actualizarBadge();
        }
    }

    private void pedirDatos(View boton) {
        if (items.isEmpty()) {
            Toast.makeText(requireContext(),
                    "El carrito está vacío",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout caja = new LinearLayout(requireContext());
        caja.setOrientation(LinearLayout.VERTICAL);

        EditText nombre = new EditText(requireContext());
        nombre.setHint("Nombre");

        EditText direccion = new EditText(requireContext());
        direccion.setHint("Dirección");

        caja.addView(nombre);
        caja.addView(direccion);

        new AlertDialog.Builder(requireContext())
                .setTitle("Datos del pedido")
                .setView(caja)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Enviar", (d, w) -> {

                    String n = nombre.getText().toString().trim();
                    String dir = direccion.getText().toString().trim();

                    if (n.isEmpty() || dir.isEmpty()) {
                        Toast.makeText(requireContext(),
                                "Rellena los dos campos",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        enviar(boton, n, dir);
                    }
                })
                .show();
    }

    private void enviar(View boton, String nombre, String direccion) {

        JSONObject pedido = new JSONObject();

        try {
            JSONArray productos = new JSONArray();

            for (ItemCarrito i : items) {
                JSONObject producto = new JSONObject();

                producto.put("producto_id", i.getProducto().getId());
                producto.put("cantidad", i.getCantidad());

                productos.put(producto);
            }

            pedido.put("nombre_cliente", nombre);
            pedido.put("direccion_entrega", direccion);
            pedido.put("productos", productos);

        } catch (JSONException e) {
            Toast.makeText(requireContext(),
                    "Error preparando el pedido",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boton.setEnabled(false);

        ApiClient.pedir("crear_pedido.php", pedido,
                new ApiClient.Respuesta() {

                    @Override
                    public void ok(JSONObject json) throws Exception {

                        if (!isAdded()) return;

                        int idPedido = json.getInt("pedido_id");
                        double totalServidor = json.getDouble("total");

                        db.vaciarCarrito();
                        items.clear();

                        RecyclerView lista = requireView().findViewById(R.id.rvLista);
                        lista.getAdapter().notifyDataSetChanged();

                        actualizar();
                        boton.setEnabled(true);

                        Toast.makeText(requireContext(),
                                "Pedido #" + idPedido +
                                        " confirmado: " + totalServidor + " €",
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void error(String mensaje) {

                        if (!isAdded()) return;

                        boton.setEnabled(true);

                        Toast.makeText(requireContext(),
                                mensaje,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
