
package com.example.fresko.network;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    private static final String BASE_URL =
            "http://10.0.2.2/freshmarket_api/";

    private static final int TIMEOUT = 8000;

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface Respuesta {
        void ok(JSONObject respuesta) throws Exception;
        void error(String mensaje);
    }

    public static void pedir(
            String ruta,
            JSONObject cuerpo,
            Respuesta callback) {

        executor.execute(() -> {

            HttpURLConnection conexion = null;

            try {
                URL url = new URL(BASE_URL + ruta);

                conexion = (HttpURLConnection) url.openConnection();

                conexion.setConnectTimeout(TIMEOUT);
                conexion.setReadTimeout(TIMEOUT);
                conexion.setRequestProperty("Accept", "application/json");

                if (cuerpo == null) {
                    conexion.setRequestMethod("GET");

                } else {
                    conexion.setRequestMethod("POST");
                    conexion.setDoOutput(true);

                    conexion.setRequestProperty(
                            "Content-Type",
                            "application/json; charset=UTF-8"
                    );

                    try (OutputStream salida = conexion.getOutputStream()) {
                        salida.write(cuerpo.toString()
                                .getBytes(StandardCharsets.UTF_8));
                    }
                }

                int codigo = conexion.getResponseCode();

                InputStream stream = codigo >= 200 && codigo < 300
                        ? conexion.getInputStream()
                        : conexion.getErrorStream();

                if (stream == null) {
                    throw new Exception("Respuesta HTTP: " + codigo);
                }

                StringBuilder resultado = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                stream,
                                StandardCharsets.UTF_8))) {

                    String linea;

                    while ((linea = reader.readLine()) != null) {
                        resultado.append(linea);
                    }
                }

                JSONObject json = new JSONObject(resultado.toString());

                if (codigo < 200 || codigo >= 300
                        || !json.optBoolean("success", false)) {

                    throw new Exception(
                            json.optString(
                                    "mensaje",
                                    "Error en la petición: HTTP " + codigo
                            )
                    );
                }

                mainHandler.post(() -> {
                    try {
                        callback.ok(json);
                    } catch (Exception e) {
                        callback.error("Error procesando la respuesta: "
                                + e.getMessage());
                    }
                });

            } catch (Exception e) {

                String mensaje = e.getMessage() != null
                        ? e.getMessage()
                        : "Error de conexión con el servidor";

                mainHandler.post(() -> callback.error(mensaje));

            } finally {

                if (conexion != null) {
                    conexion.disconnect();
                }
            }
        });
    }
}
