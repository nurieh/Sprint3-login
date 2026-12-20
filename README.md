# 🛒 Fresko — Tienda online y gestión de pedidos

Aplicación Android nativa (Java + XML) para un supermercado de proximidad. Permite consultar el catálogo, gestionar una cesta que se conserva sin conexión (SQLite), tramitar pedidos contra un servidor propio (PHP + MySQL) y revisar el historial de compras.

> Práctica de Desarrollo Móvil · Android Studio · SQLite · API REST (PHP + MySQL + JSON)
> Autores: **[Nombre Persona 1]** (backend PHP/MySQL) · **[Nombre Persona 2]** (aplicación Android)

---

## ✨ Funcionalidades

| Pantalla | Qué hace |
|---|---|
| **Catálogo** | Carga los productos desde la API (solo con stock). Buscador en tiempo real, chips por categoría, selector de cantidad, favoritos y botón *Añadir*. Avisa cuando quedan pocas unidades. |
| **Carrito** | Guardado en SQLite: se conserva al cerrar la app o sin conexión. Cambiar cantidad, eliminar, y resumen con base imponible, IVA (10 %) y total. |
| **Confirmar pedido** | Pide nombre y dirección, envía el pedido por POST y, si todo va bien, muestra el número de pedido y vacía el carrito. |
| **Pedidos** | Historial desde el servidor. Al pulsar un pedido se abre el detalle de sus productos. |

Extras: contador (badge) en el icono del carrito, favoritos persistentes, límite de cantidad según stock, reintentos automáticos de red y mensajes de error sin cierres forzados.

---

## 🧱 Arquitectura

```
┌────────────────────┐   HTTP + JSON    ┌───────────────────────┐
│  App Android       │ ───────────────► │  PHP 8 (XAMPP)        │
│  Fragments + UI    │ ◄─────────────── │  productos.php        │
│  SQLite (carrito,  │                  │  crear_pedido.php     │
│  favoritos)        │                  │  historial_pedidos.php│
└────────────────────┘                  └──────────┬────────────┘
                                                   │ mysqli
                                           ┌───────▼────────┐
                                           │ MySQL fresko_db │
                                           └────────────────┘
```

### Estructura del repositorio

```
Fresko-integrado/
├── README.md
├── database/
│   ├── fresko_db.sql            ← estructura y datos base
│   ├── migracion_cliente.sql    ← añade cliente y dirección a pedidos
│   └── mas_productos.sql        ← 20 productos adicionales
├── backend_php/                 ← API (copiar a htdocs/fresko_api/)
│   ├── conexion.php
│   ├── productos.php
│   ├── crear_pedido.php
│   ├── historial_pedidos.php
│   └── imagenes/                ← fotos de los productos
└── app/                         ← proyecto de Android Studio
    └── app/src/main/java/com/example/fresko/
        ├── MainActivity.java
        ├── model/               Producto, ItemCarrito
        ├── database/            FreskoDbHelper (SQLite)
        ├── network/             ApiClient (HTTP + JSON)
        └── ui/{fragments,adapters}/
```

---

## ⚙️ Requisitos

- [XAMPP](https://www.apachefriends.org/) (Apache + MySQL, PHP 8.x)
- [Android Studio](https://developer.android.com/studio) reciente, con un emulador (por ejemplo Pixel 7)
- Navegador web

---

## 🚀 Puesta en marcha

### 1. Base de datos

1. Abre XAMPP y pulsa **Start** en **Apache** y **MySQL**.
2. Entra en `http://localhost/phpmyadmin` y crea la base de datos **`fresko_db`** (cotejamiento `utf8mb4_general_ci`).
3. Con `fresko_db` seleccionada, ve a **Importar** y ejecuta **en este orden**:
   1. `database/fresko_db.sql`
   2. `database/migracion_cliente.sql`
   3. `database/mas_productos.sql`

   (Si ejecutas la migración dos veces dará error de columna duplicada: es normal.)

### 2. Backend PHP

1. Crea la carpeta `C:\xampp\htdocs\fresko_api\`.
2. Copia **todo el contenido** de `backend_php/` dentro (incluida la carpeta `imagenes`).
3. Comprueba en el navegador:
   - `http://localhost/fresko_api/productos.php` → JSON con `"success": true` y 35 productos.
   - `http://localhost/fresko_api/imagenes/manzanas.jpg` → se ve una imagen.

> Si algo falla aquí, no sigas: el problema está en el servidor, no en la app.

### 3. Aplicación Android

1. En Android Studio: **File → Open** y selecciona la carpeta **`app/`** (la que contiene `settings.gradle.kts`).
2. Espera a que termine el **Gradle Sync** (acepta instalar el SDK si lo pide).
3. Crea y arranca un emulador desde **Device Manager**.
4. Pulsa **▶ Run**.

### 4. Conexión de la app con el servidor

La dirección del servidor está en `network/ApiClient.java`:

```java
private static final String BASE = "http://10.0.2.2/fresko_api/";
```

| Dónde pruebas | Valor de `BASE` |
|---|---|
| Emulador de Android Studio | `http://10.0.2.2/fresko_api/` (por defecto) |
| Móvil físico por Wi-Fi | `http://IP_DE_TU_PC/fresko_api/` (la ves con `ipconfig`) |
| Apache en otro puerto | `http://10.0.2.2:8080/fresko_api/` |

El manifiesto ya incluye el permiso `INTERNET` y `usesCleartextTraffic="true"` para permitir HTTP en desarrollo.

---

## 🔌 API

Todas las respuestas son JSON (`Content-Type: application/json; charset=UTF-8`).

| Método y endpoint | Entrada | Respuesta |
|---|---|---|
| `GET /productos.php` | — | `{"success":true,"productos":[{id, nombre, descripcion, precio, stock, categoria, imagen}]}` (solo `stock > 0`) |
| `POST /crear_pedido.php` | `{"cliente_nombre":"Laura","direccion":"Calle Mayor 14","productos":[{"producto_id":1,"cantidad":2}]}` | `{"success":true,"pedido_id":15}` (HTTP 201). El servidor calcula el total y descuenta el stock en una transacción. |
| `GET /historial_pedidos.php` | — | `{"success":true,"pedidos":[{id, fecha, total, estado, cliente_nombre, productos:[…]}]}` |

Si hay un error (stock insuficiente, datos inválidos…) devuelve `{"success":false,"mensaje":"…"}` con código HTTP 4xx/5xx.

---

## ✅ Cómo probarlo

1. **Catálogo:** cargan los productos con imagen. Prueba el buscador, los chips de categoría, **− / +**, la estrella y **Añadir** (sube el número del icono del carrito).
2. **Carrito:** cambia cantidades, borra un producto y comprueba base, IVA y total. Cierra la app del todo y ábrela: el carrito sigue igual.
3. **Pedido:** pulsa *Confirmar pedido*, escribe nombre y dirección y *Enviar*. Aparece "Pedido #N confirmado" y el carrito se vacía.
4. **Historial:** abre *Pedidos* y pulsa un pedido para ver el detalle.
5. **phpMyAdmin:** hay una fila nueva en `pedidos`, filas en `lineas_pedido` y el `stock` ha bajado.
6. **Errores:** apaga Apache y abre el catálogo: la app no se cierra, muestra el error y permite reintentar tocando el mensaje. El carrito sigue funcionando.

---

## 🖼️ Imágenes de los productos

Las fotos viven en `htdocs/fresko_api/imagenes/` y el nombre de archivo es el que guarda la columna `imagen` de la base de datos (`manzanas.jpg`, `leche.jpg`…). Se incluyen imágenes de relleno. Para usar fotos reales, sustituye cada archivo por otro **con el mismo nombre**; no hay que tocar código ni base de datos.

---

## 🛠️ Solución de problemas

| Síntoma | Causa y solución |
|---|---|
| *"failed to connect to /10.0.2.2 (port 80)"* | Con `targetSdk 37` Android 17 bloquea la red local. El proyecto usa `targetSdk = 36` (en `app/app/build.gradle.kts`). Desinstala la app del emulador y vuelve a ejecutar. |
| El navegador del emulador ve la API pero la app no | Mismo caso de arriba. |
| *"Respuesta no válida (404)"* | La carpeta no se llama `fresko_api` o los `.php` no están dentro. |
| *"Respuesta no válida (200)"* | PHP devuelve texto en lugar de JSON, normalmente error de base de datos: comprueba que MySQL está en marcha y que la base se llama `fresko_db`. |
| *"Unknown column cliente_nombre"* al confirmar | Falta ejecutar `migracion_cliente.sql`. |
| Catálogo vacío con "no devuelve productos" | La base está vacía o todo tiene stock 0: reimporta `fresko_db.sql`. |
| Apache no arranca | Puerto 80 ocupado (Skype, IIS…). Cambia el puerto en XAMPP y ajústalo en `BASE`. |
| Falla en móvil físico | Usa la IP del PC en `BASE`, misma red Wi-Fi y permite Apache en el firewall de Windows. |
| Errores de compilación *"duplicate class"* | Un archivo `.java` tiene dentro el código de otra clase. El nombre de la clase debe coincidir con el del archivo. |
| Red del emulador rara | Device Manager → ⋮ → **Cold Boot Now**. |

---

## 📚 Tecnologías

Java · XML · Material Design · Fragments · RecyclerView · Glide · SQLite (`SQLiteOpenHelper`) · `HttpURLConnection` + JSON · PHP 8 · MySQL/MariaDB · XAMPP