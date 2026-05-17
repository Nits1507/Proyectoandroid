package com.example.taller;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class HistorialSalidaMateral extends AppCompatActivity {

    private TextView txtHistorialSalidas;
    private AppCompatButton btnRegresarHistorialSalida;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_salida_materal);

        txtHistorialSalidas = findViewById(R.id.txtHistorialIngresos);
        btnRegresarHistorialSalida = findViewById(R.id.btnRegresarHistorial);

        cargarHistorialSalidas();

        btnRegresarHistorialSalida.setOnClickListener(v -> {
            Intent intent = new Intent(HistorialSalidaMateral.this, Salida_Material.class);
            startActivity(intent);
            finish();
        });
    }

    private void cargarHistorialSalidas() {
        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, codigo_material, nombre_material, cantidad, unidad, destino_fase, responsable, fecha_salida, descripcion " +
                        "FROM salidas_material ORDER BY id DESC",
                null
        );

        StringBuilder historial = new StringBuilder();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String codigoMaterial = cursor.getString(1);
                String nombreMaterial = cursor.getString(2);
                double cantidad = cursor.getDouble(3);
                String unidad = cursor.getString(4);
                String destinoFase = cursor.getString(5);
                String responsable = cursor.getString(6);
                String fechaSalida = cursor.getString(7);
                String descripcion = cursor.getString(8);

                historial.append("SALIDA NÚMERO ").append(id).append("\n");
                historial.append("Código del material: ").append(codigoMaterial).append("\n");
                historial.append("Material: ").append(nombreMaterial).append("\n");
                historial.append("Cantidad utilizada: ").append(cantidad).append(" ").append(unidad).append("\n");
                historial.append("Destino o fase: ").append(destinoFase).append("\n");
                historial.append("Responsable: ").append(responsable).append("\n");
                historial.append("Fecha de salida: ").append(fechaSalida).append("\n");

                if (descripcion != null && !descripcion.trim().isEmpty()) {
                    historial.append("Descripción: ").append(descripcion).append("\n");
                }

                historial.append("\n-----------------------------\n\n");

            } while (cursor.moveToNext());
        } else {
            historial.append("No existen salidas de material registradas.");
        }

        cursor.close();
        db.close();

        txtHistorialSalidas.setText(historial.toString());
    }
}