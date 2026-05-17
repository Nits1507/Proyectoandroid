package com.example.taller;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BaseDatosSQLite extends SQLiteOpenHelper {

    public static final String NOMBRE_BD = "taller.db";
    public static final int VERSION = 8;

    public BaseDatosSQLite(Context context) {
        super(context, NOMBRE_BD, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        crearTablas(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        crearTablas(db);
    }

    private void crearTablas(SQLiteDatabase db) {

        String tablaUsuarios =
                "CREATE TABLE IF NOT EXISTS usuarios (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "cedula TEXT," +
                        "nombres TEXT," +
                        "apellidos TEXT," +
                        "edad TEXT," +
                        "correo TEXT," +
                        "password TEXT" +
                        ")";

        String tablaMateriales =
                "CREATE TABLE IF NOT EXISTS materiales (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "nombre TEXT NOT NULL," +
                        "categoria TEXT NOT NULL," +
                        "unidad TEXT NOT NULL," +
                        "stock REAL NOT NULL DEFAULT 0," +
                        "proveedor TEXT," +
                        "descripcion TEXT" +
                        ")";

        String tablaIngresosMaterial =
                "CREATE TABLE IF NOT EXISTS ingresos_material (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "id_material INTEGER NOT NULL," +
                        "codigo_material TEXT NOT NULL," +
                        "nombre_material TEXT NOT NULL," +
                        "proveedor TEXT NOT NULL," +
                        "cantidad REAL NOT NULL," +
                        "unidad TEXT NOT NULL," +
                        "precio_unitario REAL NOT NULL," +
                        "total REAL NOT NULL," +
                        "fecha_ingreso TEXT NOT NULL," +
                        "observacion TEXT" +
                        ")";

        String tablaSalidasMaterial =
                "CREATE TABLE IF NOT EXISTS salidas_material (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "id_material INTEGER NOT NULL," +
                        "codigo_material TEXT NOT NULL," +
                        "nombre_material TEXT NOT NULL," +
                        "cantidad REAL NOT NULL," +
                        "unidad TEXT NOT NULL," +
                        "destino_fase TEXT NOT NULL," +
                        "responsable TEXT NOT NULL," +
                        "fecha_salida TEXT NOT NULL," +
                        "descripcion TEXT" +
                        ")";

        db.execSQL(tablaUsuarios);
        db.execSQL(tablaMateriales);
        db.execSQL(tablaIngresosMaterial);
        db.execSQL(tablaSalidasMaterial);
    }
}