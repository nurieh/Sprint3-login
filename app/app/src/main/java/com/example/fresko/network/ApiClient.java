package com.example.fresko.network;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class ApiClient {
    // Emulador: 10.0.2.2. Móvil físico: IP del PC
    private static final String BASE = "http://10.0.2.2/fresko_api/";
    public static final String IMAGENES = BASE + "imagenes/";
    private static final ExecutorService HILOS = Executors.newCachedThreadPool();
    private static final Handler UI = new Handler(Looper.getMainLooper());

    public interface Respuesta {
        void ok(JSONObject json) throws Exception;
        void error(String mensaje);
    }

    // cuerpo == null hace GET; si no, POST
    public static void pedir(String ruta, JSONObject cuerpo, Respuesta r) {
        intentar(ruta, cuerpo, r, 2);
    }

    // Las consultas GET se reintentan si falla la conexión; los POST nunca, para no duplicar pedidos
    private static void intentar(String ruta, JSONObject cuerpo, Respuesta r, int restantes) {
        HILOS.execute(() -> {
            HttpURLConnection con = null;
            try {
                con = (HttpURLConnection) new URL(BASE + ruta).openConnection();
                con.setConnectTimeout(12000);
                con.setReadTimeout(12000);
                if (cuerpo != null) {
                    con.setRequestMethod("POST");
                    con.setDoOutput(true);
                    con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    try (OutputStream o = con.getOutputStream()) {
                        o.write(cuerpo.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }
                int codigo = con.getResponseCode();
                InputStream flujo = codigo >= 400 ? con.getErrorStream() : con.getInputStream();
                StringBuilder texto = new StringBuilder();
                try (BufferedReader in = new BufferedReader(
                        new InputStreamReader(flujo, StandardCharsets.UTF_8))) {
                    String linea;
                    while ((linea = in.readLine()) != null) texto.append(linea);
                }
                JSONObject json;
                try {
                    json = new JSONObject(texto.toString());
                } catch (Exception e) {
                    if (cuerpo == null && restantes > 0
                            && (e instanceof ConnectException || e instanceof SocketTimeoutException)) {
                        intentar(ruta, null, r, restantes - 1);
                        return;
                    }
                    throw new IOException("Respuesta no válida (" + codigo + ")");
                }
                if (codigo >= 400 || !json.optBoolean("success"))
                    throw new IOException(json.optString("mensaje", "Error " + codigo));
                UI.post(() -> {
                    try { r.ok(json); } catch (Exception e) { r.error("Respuesta no válida"); }
                });
            } catch (Exception e) {
                if (cuerpo == null && restantes > 0
                        && (e instanceof ConnectException || e instanceof SocketTimeoutException)) {
                    intentar(ruta, null, r, restantes - 1);
                    return;
                }
                UI.post(() -> r.error("No se pudo conectar: " + e.getMessage()));
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }
}