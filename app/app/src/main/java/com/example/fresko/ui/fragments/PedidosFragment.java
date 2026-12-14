package com.example.fresko.ui.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.example.fresko.R;
import com.example.fresko.network.ApiClient;
import com.example.fresko.ui.adapters.PedidoAdapter;
import org.json.JSONObject;

public class PedidosFragment extends Fragment {
    public PedidosFragment() { super(R.layout.fragment_lista); }

    @Override
    public void onViewCreated(View view, Bundle state) {
        view.findViewById(R.id.btnConfirmar).setVisibility(View.GONE);
        TextView aviso = view.findViewById(R.id.txtResumen);
        aviso.setText("Cargando pedidos…");
        RecyclerView lista = view.findViewById(R.id.rvLista);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        ApiClient.pedir("historial_pedidos.php", null, new ApiClient.Respuesta() {
            @Override
            public void ok(JSONObject json) throws Exception {
                lista.setAdapter(new PedidoAdapter(json.getJSONArray("pedidos")));
                aviso.setText(json.getJSONArray("pedidos").length() == 0 ? "Aún no hay pedidos" : "");
            }

            @Override
            public void error(String mensaje) { aviso.setText(mensaje); }
        });
    }
}
