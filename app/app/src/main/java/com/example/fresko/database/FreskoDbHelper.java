
package com.example.fresko.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.fresko.model.Producto;
import com.example.fresko.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;

public class FreskoDbHelper extends SQLiteOpenHelper {

    public FreskoDbHelper(Context context) {
        super(context, "freshmarket_local.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE carrito_local (" +
                "id_local INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "producto_id INTEGER UNIQUE, " +
                "nombre TEXT, " +
                "precio REAL, " +
                "cantidad INTEGER, " +
                "imagen_url TEXT)");

        db.execSQL("CREATE TABLE favoritos_local (" +
                "producto_id INTEGER PRIMARY KEY, " +
                "nombre TEXT, " +
                "precio REAL, " +
                "categoria TEXT, " +
                "imagen_url TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No borrar las tablas para evitar perder los datos locales.
    }

    // Añadir productos al carrito
    public void agregarAlCarrito(Producto p, int cantidad) {

        if (p.getStock() <= 0 || cantidad <= 0) return;

        SQLiteDatabase db = getWritableDatabase();

        int actual = 0;

        try (Cursor c = db.rawQuery(
                "SELECT cantidad FROM carrito_local WHERE producto_id = ?",
                new String[]{String.valueOf(p.getId())})) {

            if (c.moveToFirst()) {
                actual = c.getInt(0);
            }
        }

        int nuevaCantidad = Math.min(actual + cantidad, p.getStock());

        if (nuevaCantidad <= 0) return;

        ContentValues v = new ContentValues();

        v.put("producto_id", p.getId());
        v.put("nombre", p.getNombre());
        v.put("precio", p.getPrecio());
        v.put("cantidad", nuevaCantidad);
        v.put("imagen_url", p.getImagenUrl());

        db.insertWithOnConflict(
                "carrito_local",
                null,
                v,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    // Contar unidades del carrito
    public int contarUnidades() {

        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT IFNULL(SUM(cantidad), 0) FROM carrito_local",
                null)) {

            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // Comprobar si un producto es favorito
    public boolean esFavorito(int id) {

        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM favoritos_local WHERE producto_id = ?",
                new String[]{String.valueOf(id)})) {

            return c.moveToFirst();
        }
    }

    // Guardar o eliminar favorito
    public void guardarFavorito(Producto p, boolean favorito) {

        SQLiteDatabase db = getWritableDatabase();

        if (!favorito) {
            db.delete(
                    "favoritos_local",
                    "producto_id = ?",
                    new String[]{String.valueOf(p.getId())}
            );
            return;
        }

        ContentValues v = new ContentValues();

        v.put("producto_id", p.getId());
        v.put("nombre", p.getNombre());
        v.put("precio", p.getPrecio());
        v.put("categoria", p.getCategoria());
        v.put("imagen_url", p.getImagenUrl());

        db.insertWithOnConflict(
                "favoritos_local",
                null,
                v,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    // Leer todos los productos del carrito
    public List<ItemCarrito> leerCarrito() {

        List<ItemCarrito> items = new ArrayList<>();

        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT producto_id, nombre, precio, cantidad, imagen_url " +
                        "FROM carrito_local",
                null)) {

            while (c.moveToNext()) {

                Producto p = new Producto(
                        c.getInt(0),
                        c.getString(1),
                        "",
                        c.getDouble(2),
                        Integer.MAX_VALUE,
                        c.getString(4)
                );

                items.add(new ItemCarrito(p, c.getInt(3)));
            }
        }

        return items;
    }

    // Cambiar cantidad
    public void cambiarCantidad(int id, int cantidad) {

        if (cantidad <= 0) {
            borrar(id);
            return;
        }

        ContentValues v = new ContentValues();
        v.put("cantidad", cantidad);

        getWritableDatabase().update(
                "carrito_local",
                v,
                "producto_id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Borrar producto
    public void borrar(int id) {

        getWritableDatabase().delete(
                "carrito_local",
                "producto_id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Vaciar carrito
    public void vaciarCarrito() {
        getWritableDatabase().delete("carrito_local", null, null);
    }
}
