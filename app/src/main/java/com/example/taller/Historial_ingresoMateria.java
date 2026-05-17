package com.example.taller;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class Historial_ingresoMateria extends AppCompatActivity {

    private AppCompatButton btnRegresarHistoria;
    private TextView txtHistorialIngresos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_ingresos);

        btnRegresarHistoria = findViewById(R.id.btnRegresarHistorial);
        txtHistorialIngresos = findViewById(R.id.txtHistorialIngresos);

        cargarHistorialIngresos();

        btnRegresarHistoria.setOnClickListener(v -> {
            Intent intent = new Intent(Historial_ingresoMateria.this, Ingreso_Material.class);
            startActivity(intent);
            finish();
        });
    }

    private void cargarHistorialIngresos() {
        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, codigo_material, nombre_material, proveedor, cantidad, unidad, precio_unitario, total, fecha_ingreso, observacion " +
                        "FROM ingresos_material ORDER BY id DESC",
                null
        );

        StringBuilder historial = new StringBuilder();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String codigoMaterial = cursor.getString(1);
                String nombreMaterial = cursor.getString(2);
                String proveedor = cursor.getString(3);
                double cantidad = cursor.getDouble(4);
                String unidad = cursor.getString(5);
                double precioUnitario = cursor.getDouble(6);
                double total = cursor.getDouble(7);
                String fechaIngreso = cursor.getString(8);
                String observacion = cursor.getString(9);

                historial.append("INGRESO NÚMERO ").append(id).append("\n");
                historial.append("Código del material: ").append(codigoMaterial).append("\n");
                historial.append("Material: ").append(nombreMaterial).append("\n");
                historial.append("Proveedor: ").append(proveedor).append("\n");
                historial.append("Cantidad ingresada: ").append(cantidad).append(" ").append(unidad).append("\n");
                historial.append("Precio unitario: $").append(precioUnitario).append("\n");
                historial.append("Total: $").append(total).append("\n");
                historial.append("Fecha de ingreso: ").append(fechaIngreso).append("\n");

                if (observacion != null && !observacion.trim().isEmpty()) {
                    historial.append("Observación: ").append(observacion).append("\n");
                }

                historial.append("\n-----------------------------\n\n");

            } while (cursor.moveToNext());
        } else {
            historial.append("No existen ingresos registrados.");
        }

        cursor.close();
        db.close();

        txtHistorialIngresos.setText(historial.toString());
    }
}