package com.example.taller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.PopupMenu;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class InventarioTiempoReal extends AppCompatActivity {

    private TextView txtResumenInventario;
    private TextView txtMenu;
    private TableLayout tablaInventario;
    private AppCompatButton btnActualizarInventario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventario_tiempo_real);

        txtResumenInventario = findViewById(R.id.txtResumenInventario);
        txtMenu = findViewById(R.id.txt_menu);
        tablaInventario = findViewById(R.id.tablaInventario);
        btnActualizarInventario = findViewById(R.id.btnActualizarInventario);

        cargarInventario();

        btnActualizarInventario.setOnClickListener(v -> cargarInventario());

        txtMenu.setOnClickListener(v -> mostrarMenuPrincipal());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarInventario();
    }

    private void cargarInventario() {
        tablaInventario.removeAllViews();

        TableRow encabezado = new TableRow(this);

        agregarCelda(encabezado, "ID", true, false, false);
        agregarCelda(encabezado, "Material", true, false, false);
        agregarCelda(encabezado, "Categoría", true, false, false);
        agregarCelda(encabezado, "Unidad", true, false, false);
        agregarCelda(encabezado, "Stock actual", true, false, false);
        agregarCelda(encabezado, "Proveedor", true, false, false);
        agregarCelda(encabezado, "Estado", true, false, false);

        tablaInventario.addView(encabezado);

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, nombre, categoria, unidad, stock, proveedor FROM materiales ORDER BY nombre ASC",
                null
        );

        int totalMateriales = 0;
        int materialesSinStock = 0;
        int materialesStockBajo = 0;

        if (cursor.moveToFirst()) {
            do {
                totalMateriales++;

                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                String categoria = cursor.getString(2);
                String unidad = cursor.getString(3);
                double stock = cursor.getDouble(4);
                String proveedor = cursor.getString(5);

                String estado;
                boolean esStockCero = false;
                boolean esStockBajo = false;

                if (stock <= 0) {
                    estado = "Sin stock";
                    esStockCero = true;
                    materialesSinStock++;
                } else if (stock <= 5) {
                    estado = "Stock bajo";
                    esStockBajo = true;
                    materialesStockBajo++;
                } else {
                    estado = "Disponible";
                }

                TableRow fila = new TableRow(this);

                agregarCelda(fila, String.valueOf(id), false, esStockCero, esStockBajo);
                agregarCelda(fila, nombre, false, esStockCero, esStockBajo);
                agregarCelda(fila, categoria, false, esStockCero, esStockBajo);
                agregarCelda(fila, unidad, false, esStockCero, esStockBajo);
                agregarCelda(fila, String.valueOf(stock), false, esStockCero, esStockBajo);
                agregarCelda(fila, proveedor, false, esStockCero, esStockBajo);
                agregarCelda(fila, estado, false, esStockCero, esStockBajo);

                tablaInventario.addView(fila);

            } while (cursor.moveToNext());
        } else {
            TableRow filaVacia = new TableRow(this);
            agregarCelda(filaVacia, "No hay materiales registrados", false, false, false);
            tablaInventario.addView(filaVacia);
        }

        cursor.close();
        db.close();

        txtResumenInventario.setText(
                "Materiales registrados: " + totalMateriales +
                        " | Stock bajo: " + materialesStockBajo +
                        " | Sin stock: " + materialesSinStock
        );
    }

    private void agregarCelda(TableRow fila, String texto, boolean esEncabezado, boolean esStockCero, boolean esStockBajo) {
        TextView celda = new TextView(this);

        celda.setText(texto);
        celda.setTextSize(esEncabezado ? 14 : 13);
        celda.setPadding(14, 10, 14, 10);

        if (esEncabezado) {
            celda.setTextColor(Color.rgb(218, 192, 163));
            celda.setTypeface(null, Typeface.BOLD);
        } else if (esStockCero) {
            celda.setTextColor(Color.RED);
            celda.setTypeface(null, Typeface.BOLD);
        } else if (esStockBajo) {
            celda.setTextColor(Color.rgb(255, 193, 7));
            celda.setTypeface(null, Typeface.BOLD);
        } else {
            celda.setTextColor(Color.WHITE);
        }

        fila.addView(celda);
    }

    private void mostrarMenuPrincipal() {
        PopupMenu popupMenu = new PopupMenu(this, txtMenu);
        popupMenu.getMenuInflater().inflate(R.menu.menu_principal, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {

            int id = item.getItemId();

            if (id == R.id.menu_inicio) {
                Intent intent = new Intent(this, Inicio.class);
                startActivity(intent);
                return true;
            }

            if (id == R.id.menu_registro_material) {
                Intent intent = new Intent(this, RegistroMateriales.class);
                startActivity(intent);
                return true;
            }

            if (id == R.id.menu_control_ingresos) {
                Intent intent = new Intent(this, Ingreso_Material.class);
                startActivity(intent);
                return true;
            }

            if (id == R.id.menu_control_salidas) {
                Intent intent = new Intent(this, Salida_Material.class);
                startActivity(intent);
                return true;
            }

            if (id == R.id.menu_inventario) {
                Toast.makeText(this, "Ya estás en Inventario", Toast.LENGTH_SHORT).show();
                return true;
            }

            if (id == R.id.menu_acerca_de) {
                mostrarVentanaAcercaDe();
                return true;
            }

            if (id == R.id.menu_cerrar_sesion) {
                cerrarSesion();
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    private void cerrarSesion() {
        SharedPreferences preferencias = getSharedPreferences("datos_login", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferencias.edit();

        editor.clear();
        editor.apply();

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void mostrarVentanaAcercaDe() {
        android.view.View vistaModal = getLayoutInflater().inflate(R.layout.dialog_acerca_de, null);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setView(vistaModal)
                .create();

        AppCompatButton btnCerrar = vistaModal.findViewById(R.id.btnCerrarAcerca);

        btnCerrar.setOnClickListener(v -> dialogo.dismiss());

        dialogo.show();

        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialogo.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.90),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }
}