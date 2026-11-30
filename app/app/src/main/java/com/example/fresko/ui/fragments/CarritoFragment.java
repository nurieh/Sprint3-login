package com.example.fresko.ui.fragments;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CarritoFragment extends Fragment {

    @Nullable
    @Override
    public android.view.View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        TextView texto = new TextView(requireContext());

        texto.setText("Tu carrito está vacío");
        texto.setTextSize(24);
        texto.setTextColor(0xFF172033);
        texto.setGravity(Gravity.CENTER);

        return texto;
    }
}