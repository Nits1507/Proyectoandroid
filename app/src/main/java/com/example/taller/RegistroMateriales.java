package com.example.taller;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class RegistroMateriales extends AppCompatActivity {

    private EditText edtIdMaterial;
    private EditText edtNombreMaterial;
    private EditText edtStockInicial;
    private EditText edtProveedor;
    private EditText edtDescripcion;

    private Spinner spCategoria;
    private Spinner spUnidad;

    private AppCompatButton btnRegistrarMaterial;
    private AppCompatButton btnActualizarMaterial;
    private AppCompatButton btnEliminarMaterial;

    private TextView txtmenu;

    private TableLayout tablaMateriales;
    private int idMaterialSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_materiales);

        txtmenu = findViewById(R.id.txt_menu);

        edtIdMaterial = findViewById(R.id.edtIdMaterial);
        edtNombreMaterial = findViewById(R.id.edtNombreMaterial);
        edtStockInicial = findViewById(R.id.edtStockInicial);
        edtProveedor = findViewById(R.id.edtProveedor);
        edtDescripcion = findViewById(R.id.edtDescripcion);

        spCategoria = findViewById(R.id.spCategoria);
        spUnidad = findViewById(R.id.spUnidad);

        btnRegistrarMaterial = findViewById(R.id.btnRegistrarMaterial);
        btnActualizarMaterial = findViewById(R.id.btnActualizarMaterial);
        btnEliminarMaterial = findViewById(R.id.btnEliminarMaterial);

        tablaMateriales = findViewById(R.id.tablaMateriales);

        edtIdMaterial.setEnabled(false);
        edtIdMaterial.setFocusable(false);
        edtIdMaterial.setClickable(false);
        edtIdMaterial.setText("ID automático");

        cargarSpinners();
        cargarTablaMateriales();

        btnRegistrarMaterial.setOnClickListener(v -> registrarMaterial());
        btnActualizarMaterial.setOnClickListener(v -> actualizarMaterial());
        btnEliminarMaterial.setOnClickListener(v -> eliminarMaterial());

        txtmenu.setOnClickListener(v -> mostrarMenuPrincipal(v));
    }

    private void cargarSpinners() {
        String[] categorias = {
                "Seleccione categoría",
                "Cemento",
                "Arena",
                "Varilla",
                "Grava",
                "Bloques",
                "Pintura",
                "Herramientas",
                "Otros"
        };

        String[] unidades = {
                "Seleccione unidad",
                "Bolsa",
                "Unidad",
                "Metro",
                "Metro cúbico",
                "Kilogramo",
                "Tonelada",
                "Caja",
                "Galón"
        };

        ArrayAdapter<String> adapterCategoria = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );
        adapterCategoria.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapterCategoria);

        ArrayAdapter<String> adapterUnidad = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                unidades
        );
        adapterUnidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUnidad.setAdapter(adapterUnidad);
    }

    private boolean validarDatos() {
        String nombre = edtNombreMaterial.getText().toString().trim();
        String categoria = spCategoria.getSelectedItem().toString();
        String unidad = spUnidad.getSelectedItem().toString();
        String stockTexto = edtStockInicial.getText().toString().trim();
        String proveedor = edtProveedor.getText().toString().trim();

        if (nombre.isEmpty()) {
            edtNombreMaterial.setError("Ingrese el nombre del material");
            edtNombreMaterial.requestFocus();
            return false;
        }

        if (categoria.equals("Seleccione categoría")) {
            Toast.makeText(this, "Seleccione una categoría", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (unidad.equals("Seleccione unidad")) {
            Toast.makeText(this, "Seleccione una unidad", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (stockTexto.isEmpty()) {
            edtStockInicial.setError("Ingrese el stock inicial");
            edtStockInicial.requestFocus();
            return false;
        }

        try {
            double stock = Double.parseDouble(stockTexto);

            if (stock < 0) {
                edtStockInicial.setError("El stock no puede ser negativo");
                edtStockInicial.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {
            edtStockInicial.setError("Cantidad inválida");
            edtStockInicial.requestFocus();
            return false;
        }

        if (proveedor.isEmpty()) {
            edtProveedor.setError("Ingrese el proveedor");
            edtProveedor.requestFocus();
            return false;
        }

        return true;
    }

    private void registrarMaterial() {
        if (!validarDatos()) {
            return;
        }

        String nombre = edtNombreMaterial.getText().toString().trim();
        String categoria = spCategoria.getSelectedItem().toString();
        String unidad = spUnidad.getSelectedItem().toString();
        double stock = Double.parseDouble(edtStockInicial.getText().toString().trim());
        String proveedor = edtProveedor.getText().toString().trim();
        String descripcion = edtDescripcion.getText().toString().trim();

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        ContentValues registro = new ContentValues();
        registro.put("nombre", nombre);
        registro.put("categoria", categoria);
        registro.put("unidad", unidad);
        registro.put("stock", stock);
        registro.put("proveedor", proveedor);
        registro.put("descripcion", descripcion);

        long resultado = db.insert("materiales", null, registro);

        db.close();

        if (resultado != -1) {
            Toast.makeText(this, "Material registrado correctamente", Toast.LENGTH_SHORT).show();
            limpiarCampos();
            cargarTablaMateriales();
        } else {
            Toast.makeText(this, "Error al registrar material", Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarMaterial() {
        if (idMaterialSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un material de la tabla", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarDatos()) {
            return;
        }

        String nombre = edtNombreMaterial.getText().toString().trim();
        String categoria = spCategoria.getSelectedItem().toString();
        String unidad = spUnidad.getSelectedItem().toString();
        double stock = Double.parseDouble(edtStockInicial.getText().toString().trim());
        String proveedor = edtProveedor.getText().toString().trim();
        String descripcion = edtDescripcion.getText().toString().trim();

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        ContentValues registro = new ContentValues();
        registro.put("nombre", nombre);
        registro.put("categoria", categoria);
        registro.put("unidad", unidad);
        registro.put("stock", stock);
        registro.put("proveedor", proveedor);
        registro.put("descripcion", descripcion);

        int filas = db.update(
                "materiales",
                registro,
                "id=?",
                new String[]{String.valueOf(idMaterialSeleccionado)}
        );

        db.close();

        if (filas > 0) {
            Toast.makeText(this, "Material actualizado correctamente", Toast.LENGTH_SHORT).show();
            limpiarCampos();
            cargarTablaMateriales();
        } else {
            Toast.makeText(this, "No se pudo actualizar el material", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarMaterial() {
        if (idMaterialSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un material de la tabla", Toast.LENGTH_SHORT).show();
            return;
        }

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = null;
        boolean eliminadoCorrectamente = false;

        try {
            db = admin.getWritableDatabase();
            db.beginTransaction();

            db.delete(
                    "ingresos_material",
                    "id_material=?",
                    new String[]{String.valueOf(idMaterialSeleccionado)}
            );

            int filas = db.delete(
                    "materiales",
                    "id=?",
                    new String[]{String.valueOf(idMaterialSeleccionado)}
            );

            if (filas <= 0) {
                throw new Exception("No se pudo eliminar el material");
            }

            db.setTransactionSuccessful();
            eliminadoCorrectamente = true;

        } catch (Exception e) {
            Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db != null) {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
                db.close();
            }
        }

        if (eliminadoCorrectamente) {
            Toast.makeText(this, "Material eliminado correctamente", Toast.LENGTH_SHORT).show();
            limpiarCampos();
            cargarTablaMateriales();
        }
    }

    private void cargarTablaMateriales() {
        tablaMateriales.removeAllViews();

        TableRow encabezado = new TableRow(this);

        agregarCelda(encabezado, "ID");
        agregarCelda(encabezado, "Material");
        agregarCelda(encabezado, "Categoría");
        agregarCelda(encabezado, "Unidad");
        agregarCelda(encabezado, "Stock");
        agregarCelda(encabezado, "Proveedor");

        tablaMateriales.addView(encabezado);

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, nombre, categoria, unidad, stock, proveedor, descripcion FROM materiales ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                String categoria = cursor.getString(2);
                String unidad = cursor.getString(3);
                double stock = cursor.getDouble(4);
                String proveedor = cursor.getString(5);
                String descripcion = cursor.getString(6);

                TableRow fila = new TableRow(this);

                agregarCelda(fila, String.valueOf(id));
                agregarCelda(fila, nombre);
                agregarCelda(fila, categoria);
                agregarCelda(fila, unidad);
                agregarCelda(fila, String.valueOf(stock));
                agregarCelda(fila, proveedor);

                fila.setOnClickListener(v -> {
                    idMaterialSeleccionado = id;

                    edtIdMaterial.setText(String.valueOf(id));
                    edtNombreMaterial.setText(nombre);
                    edtStockInicial.setText(String.valueOf(stock));
                    edtProveedor.setText(proveedor);

                    if (descripcion != null) {
                        edtDescripcion.setText(descripcion);
                    } else {
                        edtDescripcion.setText("");
                    }

                    seleccionarSpinner(spCategoria, categoria);
                    seleccionarSpinner(spUnidad, unidad);

                    Toast.makeText(this, "Material seleccionado: " + nombre, Toast.LENGTH_SHORT).show();
                });

                tablaMateriales.addView(fila);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
    }

    private void agregarCelda(TableRow fila, String texto) {
        TextView celda = new TextView(this);
        celda.setText(texto);
        celda.setTextColor(Color.WHITE);
        celda.setTextSize(13);
        celda.setPadding(12, 8, 12, 8);
        fila.addView(celda);
    }

    private void seleccionarSpinner(Spinner spinner, String valor) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(valor)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void limpiarCampos() {
        edtIdMaterial.setText("ID automático");
        edtNombreMaterial.getText().clear();
        edtStockInicial.getText().clear();
        edtProveedor.getText().clear();
        edtDescripcion.getText().clear();

        spCategoria.setSelection(0);
        spUnidad.setSelection(0);

        idMaterialSeleccionado = -1;
    }

    private void mostrarMenuPrincipal(android.view.View vistaMenu) {
        PopupMenu popupMenu = new PopupMenu(this, vistaMenu);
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
                Intent intent = new Intent(this, InventarioTiempoReal.class);
                startActivity(intent);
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

        Intent intent = new Intent(RegistroMateriales.this, LoginActivity.class);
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