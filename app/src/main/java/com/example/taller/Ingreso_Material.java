package com.example.taller;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Ingreso_Material extends AppCompatActivity {

    private TextView txtMenu;
    private TextView txtStockActual;

    private Spinner spinnerCodigo;
    private Spinner spinnerMaterial;
    private Spinner spinnerUnidadMedida;

    private EditText inputProveedor;
    private EditText inputCantidadIngreso;
    private EditText inputPrecioUnitario;
    private EditText inputFechaIngreso;
    private EditText inputObservacionIngreso;

    private ImageButton btnFechaIngreso;

    private AppCompatButton btnGuardarIngreso;
    private AppCompatButton btnActualizarIngreso;
    private AppCompatButton btnEliminarIngreso;
    private AppCompatButton btnLimpiarIngreso;
    private AppCompatButton btnVerHistorialIngreso;

    private TableLayout tablaIngresosMaterial;

    private ArrayList<MaterialItem> listaMateriales;

    private int idIngresoSeleccionado = -1;
    private double cantidadAnteriorSeleccionada = 0;
    private int idMaterialAnteriorSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ingreso_material);

        txtMenu = findViewById(R.id.txt_menu);
        txtStockActual = findViewById(R.id.txtStockActual);

        spinnerCodigo = findViewById(R.id.spinnerCodigo);
        spinnerMaterial = findViewById(R.id.spinnerMaterial);
        spinnerUnidadMedida = findViewById(R.id.spinnerUnidadMedida);

        inputProveedor = findViewById(R.id.inputProveedor);
        inputCantidadIngreso = findViewById(R.id.inputCantidadIngreso);
        inputPrecioUnitario = findViewById(R.id.inputPrecioUnitario);
        inputFechaIngreso = findViewById(R.id.inputFechaIngreso);
        inputObservacionIngreso = findViewById(R.id.inputObservacionIngreso);

        btnFechaIngreso = findViewById(R.id.btnFechaIngreso);

        btnGuardarIngreso = findViewById(R.id.btnGuardarIngreso);
        btnActualizarIngreso = findViewById(R.id.btnActualizarIngreso);
        btnEliminarIngreso = findViewById(R.id.btnEliminarIngreso);
        btnLimpiarIngreso = findViewById(R.id.btnLimpiarIngreso);
        btnVerHistorialIngreso = findViewById(R.id.btnVerHistorialIngreso);

        tablaIngresosMaterial = findViewById(R.id.tablaIngresosMaterial);

        spinnerCodigo.setEnabled(false);
        spinnerCodigo.setClickable(false);

        cargarUnidadesMedida();
        cargarMaterialesRegistrados();
        establecerFechaActual();
        cargarTablaIngresos();

        txtMenu.setOnClickListener(v -> mostrarMenuPrincipal(v));

        btnFechaIngreso.setOnClickListener(v -> mostrarSelectorFecha());
        inputFechaIngreso.setOnClickListener(v -> mostrarSelectorFecha());

        btnGuardarIngreso.setOnClickListener(v -> guardarIngreso());
        btnActualizarIngreso.setOnClickListener(v -> actualizarIngresoSeleccionado());
        btnEliminarIngreso.setOnClickListener(v -> eliminarIngresoSeleccionado());
        btnLimpiarIngreso.setOnClickListener(v -> limpiarCamposIngreso());

        btnVerHistorialIngreso.setOnClickListener(v -> {
            Intent intent = new Intent(Ingreso_Material.this, Historial_ingresoMateria.class);
            startActivity(intent);
        });

        spinnerMaterial.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                spinnerCodigo.setSelection(position);
                cargarDatosDelMaterialSeleccionado(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void cargarUnidadesMedida() {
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

        ArrayAdapter<String> adapterUnidad = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                unidades
        );

        adapterUnidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnidadMedida.setAdapter(adapterUnidad);
    }

    private void cargarMaterialesRegistrados() {
        listaMateriales = new ArrayList<>();

        ArrayList<String> listaCodigos = new ArrayList<>();
        ArrayList<String> listaNombres = new ArrayList<>();

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, nombre, unidad, stock, proveedor FROM materiales ORDER BY nombre ASC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                String unidad = cursor.getString(2);
                double stock = cursor.getDouble(3);
                String proveedor = cursor.getString(4);

                MaterialItem material = new MaterialItem(id, nombre, unidad, stock, proveedor);

                listaMateriales.add(material);
                listaCodigos.add(String.valueOf(id));
                listaNombres.add(nombre);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        if (listaMateriales.isEmpty()) {
            MaterialItem materialVacio = new MaterialItem(0, "No hay materiales registrados", "", 0, "");
            listaMateriales.add(materialVacio);

            listaCodigos.add("Sin registros");
            listaNombres.add("No hay materiales registrados");

            txtStockActual.setText("Stock actual: 0");
        }

        ArrayAdapter<String> adapterCodigo = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaCodigos
        );

        adapterCodigo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCodigo.setAdapter(adapterCodigo);

        ArrayAdapter<String> adapterMaterial = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaNombres
        );

        adapterMaterial.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMaterial.setAdapter(adapterMaterial);

        if (!listaMateriales.isEmpty()) {
            cargarDatosDelMaterialSeleccionado(0);
        }
    }

    private void cargarDatosDelMaterialSeleccionado(int position) {
        if (listaMateriales == null || listaMateriales.isEmpty()) {
            return;
        }

        if (position < 0 || position >= listaMateriales.size()) {
            return;
        }

        MaterialItem material = listaMateriales.get(position);

        if (material.id == 0) {
            txtStockActual.setText("Stock actual: 0");
            return;
        }

        if (material.proveedor != null) {
            inputProveedor.setText(material.proveedor);
        } else {
            inputProveedor.setText("");
        }

        seleccionarUnidad(material.unidad);

        txtStockActual.setText("Stock actual: " + material.stock + " " + material.unidad);
    }

    private void seleccionarUnidad(String unidad) {
        if (unidad == null) {
            return;
        }

        for (int i = 0; i < spinnerUnidadMedida.getCount(); i++) {
            String item = spinnerUnidadMedida.getItemAtPosition(i).toString();

            if (item.equalsIgnoreCase(unidad)) {
                spinnerUnidadMedida.setSelection(i);
                return;
            }
        }
    }

    private void establecerFechaActual() {
        Calendar calendario = Calendar.getInstance();
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        inputFechaIngreso.setText(formato.format(calendario.getTime()));
    }

    private void mostrarSelectorFecha() {
        Calendar calendario = Calendar.getInstance();

        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog selector = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String fecha = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    inputFechaIngreso.setText(fecha);
                },
                anio,
                mes,
                dia
        );

        selector.show();
    }

    private MaterialItem obtenerMaterialSeleccionado() {
        int posicion = spinnerMaterial.getSelectedItemPosition();

        if (listaMateriales == null || listaMateriales.isEmpty()) {
            return null;
        }

        if (posicion < 0 || posicion >= listaMateriales.size()) {
            return null;
        }

        MaterialItem material = listaMateriales.get(posicion);

        if (material.id == 0) {
            return null;
        }

        return material;
    }

    private boolean validarIngreso() {
        MaterialItem material = obtenerMaterialSeleccionado();

        if (material == null) {
            Toast.makeText(this, "Debe registrar primero un material", Toast.LENGTH_SHORT).show();
            return false;
        }

        String proveedor = inputProveedor.getText().toString().trim();
        String cantidadTexto = inputCantidadIngreso.getText().toString().trim();
        String precioTexto = inputPrecioUnitario.getText().toString().trim();
        String fecha = inputFechaIngreso.getText().toString().trim();
        String unidad = spinnerUnidadMedida.getSelectedItem().toString();

        if (proveedor.isEmpty()) {
            inputProveedor.setError("Ingrese el proveedor");
            inputProveedor.requestFocus();
            return false;
        }

        if (cantidadTexto.isEmpty()) {
            inputCantidadIngreso.setError("Ingrese la cantidad ingresada");
            inputCantidadIngreso.requestFocus();
            return false;
        }

        try {
            double cantidad = Double.parseDouble(cantidadTexto);

            if (cantidad <= 0) {
                inputCantidadIngreso.setError("La cantidad debe ser mayor a 0");
                inputCantidadIngreso.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {
            inputCantidadIngreso.setError("Cantidad inválida");
            inputCantidadIngreso.requestFocus();
            return false;
        }

        if (unidad.equals("Seleccione unidad")) {
            Toast.makeText(this, "Seleccione una unidad de medida", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (precioTexto.isEmpty()) {
            inputPrecioUnitario.setError("Ingrese el precio unitario");
            inputPrecioUnitario.requestFocus();
            return false;
        }

        try {
            double precio = Double.parseDouble(precioTexto);

            if (precio < 0) {
                inputPrecioUnitario.setError("El precio no puede ser negativo");
                inputPrecioUnitario.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {
            inputPrecioUnitario.setError("Precio inválido");
            inputPrecioUnitario.requestFocus();
            return false;
        }

        if (fecha.isEmpty()) {
            inputFechaIngreso.setError("Seleccione la fecha");
            inputFechaIngreso.requestFocus();
            return false;
        }

        return true;
    }

    private void guardarIngreso() {
        if (!validarIngreso()) {
            return;
        }

        MaterialItem material = obtenerMaterialSeleccionado();

        String proveedor = inputProveedor.getText().toString().trim();
        double cantidad = Double.parseDouble(inputCantidadIngreso.getText().toString().trim());
        String unidad = spinnerUnidadMedida.getSelectedItem().toString();
        double precioUnitario = Double.parseDouble(inputPrecioUnitario.getText().toString().trim());
        double total = cantidad * precioUnitario;
        String fecha = inputFechaIngreso.getText().toString().trim();
        String observacion = inputObservacionIngreso.getText().toString().trim();

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        try {
            db.beginTransaction();

            ContentValues ingreso = new ContentValues();
            ingreso.put("id_material", material.id);
            ingreso.put("codigo_material", String.valueOf(material.id));
            ingreso.put("nombre_material", material.nombre);
            ingreso.put("proveedor", proveedor);
            ingreso.put("cantidad", cantidad);
            ingreso.put("unidad", unidad);
            ingreso.put("precio_unitario", precioUnitario);
            ingreso.put("total", total);
            ingreso.put("fecha_ingreso", fecha);
            ingreso.put("observacion", observacion);

            long resultado = db.insert("ingresos_material", null, ingreso);

            if (resultado == -1) {
                throw new Exception("No se pudo registrar el ingreso");
            }

            db.execSQL(
                    "UPDATE materiales SET stock = stock + ? WHERE id = ?",
                    new Object[]{cantidad, material.id}
            );

            db.setTransactionSuccessful();

            Toast.makeText(this, "Ingreso registrado y stock aumentado correctamente", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar el ingreso: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }

        limpiarCamposIngreso();
        cargarMaterialesRegistrados();
        cargarTablaIngresos();
    }

    private void actualizarIngresoSeleccionado() {
        if (idIngresoSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un ingreso de la tabla", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarIngreso()) {
            return;
        }

        MaterialItem material = obtenerMaterialSeleccionado();

        String proveedor = inputProveedor.getText().toString().trim();
        double cantidadNueva = Double.parseDouble(inputCantidadIngreso.getText().toString().trim());
        String unidad = spinnerUnidadMedida.getSelectedItem().toString();
        double precioUnitario = Double.parseDouble(inputPrecioUnitario.getText().toString().trim());
        double total = cantidadNueva * precioUnitario;
        String fecha = inputFechaIngreso.getText().toString().trim();
        String observacion = inputObservacionIngreso.getText().toString().trim();

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        try {
            db.beginTransaction();

            db.execSQL(
                    "UPDATE materiales SET stock = stock - ? WHERE id = ?",
                    new Object[]{cantidadAnteriorSeleccionada, idMaterialAnteriorSeleccionado}
            );

            db.execSQL(
                    "UPDATE materiales SET stock = stock + ? WHERE id = ?",
                    new Object[]{cantidadNueva, material.id}
            );

            ContentValues ingreso = new ContentValues();
            ingreso.put("id_material", material.id);
            ingreso.put("codigo_material", String.valueOf(material.id));
            ingreso.put("nombre_material", material.nombre);
            ingreso.put("proveedor", proveedor);
            ingreso.put("cantidad", cantidadNueva);
            ingreso.put("unidad", unidad);
            ingreso.put("precio_unitario", precioUnitario);
            ingreso.put("total", total);
            ingreso.put("fecha_ingreso", fecha);
            ingreso.put("observacion", observacion);

            int filas = db.update(
                    "ingresos_material",
                    ingreso,
                    "id = ?",
                    new String[]{String.valueOf(idIngresoSeleccionado)}
            );

            if (filas <= 0) {
                throw new Exception("No se pudo actualizar el ingreso");
            }

            db.setTransactionSuccessful();

            Toast.makeText(this, "Ingreso actualizado y stock corregido", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al actualizar ingreso: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }

        limpiarCamposIngreso();
        cargarMaterialesRegistrados();
        cargarTablaIngresos();
    }

    private void eliminarIngresoSeleccionado() {
        if (idIngresoSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un ingreso de la tabla", Toast.LENGTH_SHORT).show();
            return;
        }

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getWritableDatabase();

        try {
            db.beginTransaction();

            int filas = db.delete(
                    "ingresos_material",
                    "id = ?",
                    new String[]{String.valueOf(idIngresoSeleccionado)}
            );

            if (filas <= 0) {
                throw new Exception("No se pudo eliminar el ingreso");
            }

            db.execSQL(
                    "UPDATE materiales SET stock = stock - ? WHERE id = ?",
                    new Object[]{cantidadAnteriorSeleccionada, idMaterialAnteriorSeleccionado}
            );

            db.setTransactionSuccessful();

            Toast.makeText(this, "Ingreso eliminado y stock corregido", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al eliminar ingreso: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }

        limpiarCamposIngreso();
        cargarMaterialesRegistrados();
        cargarTablaIngresos();
    }

    private void cargarTablaIngresos() {
        tablaIngresosMaterial.removeAllViews();

        TableRow encabezado = new TableRow(this);

        agregarCeldaIngreso(encabezado, "ID");
        agregarCeldaIngreso(encabezado, "Código");
        agregarCeldaIngreso(encabezado, "Material");
        agregarCeldaIngreso(encabezado, "Cantidad");
        agregarCeldaIngreso(encabezado, "Unidad");
        agregarCeldaIngreso(encabezado, "Precio");
        agregarCeldaIngreso(encabezado, "Total");
        agregarCeldaIngreso(encabezado, "Fecha");

        tablaIngresosMaterial.addView(encabezado);

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, id_material, codigo_material, nombre_material, proveedor, cantidad, unidad, precio_unitario, total, fecha_ingreso, observacion " +
                        "FROM ingresos_material ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int idIngreso = cursor.getInt(0);
                int idMaterial = cursor.getInt(1);
                String codigoMaterial = cursor.getString(2);
                String nombreMaterial = cursor.getString(3);
                String proveedor = cursor.getString(4);
                double cantidad = cursor.getDouble(5);
                String unidad = cursor.getString(6);
                double precioUnitario = cursor.getDouble(7);
                double total = cursor.getDouble(8);
                String fechaIngreso = cursor.getString(9);
                String observacion = cursor.getString(10);

                TableRow fila = new TableRow(this);

                agregarCeldaIngreso(fila, String.valueOf(idIngreso));
                agregarCeldaIngreso(fila, codigoMaterial);
                agregarCeldaIngreso(fila, nombreMaterial);
                agregarCeldaIngreso(fila, String.valueOf(cantidad));
                agregarCeldaIngreso(fila, unidad);
                agregarCeldaIngreso(fila, String.valueOf(precioUnitario));
                agregarCeldaIngreso(fila, String.valueOf(total));
                agregarCeldaIngreso(fila, fechaIngreso);

                fila.setOnClickListener(v -> {
                    idIngresoSeleccionado = idIngreso;
                    cantidadAnteriorSeleccionada = cantidad;
                    idMaterialAnteriorSeleccionado = idMaterial;

                    seleccionarMaterialPorId(idMaterial);

                    inputProveedor.setText(proveedor);
                    inputCantidadIngreso.setText(String.valueOf(cantidad));
                    inputPrecioUnitario.setText(String.valueOf(precioUnitario));
                    inputFechaIngreso.setText(fechaIngreso);

                    if (observacion != null) {
                        inputObservacionIngreso.setText(observacion);
                    } else {
                        inputObservacionIngreso.setText("");
                    }

                    seleccionarUnidad(unidad);

                    Toast.makeText(this, "Ingreso seleccionado número: " + idIngreso, Toast.LENGTH_SHORT).show();
                });

                tablaIngresosMaterial.addView(fila);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
    }

    private void agregarCeldaIngreso(TableRow fila, String texto) {
        TextView celda = new TextView(this);
        celda.setText(texto);
        celda.setTextColor(Color.WHITE);
        celda.setTextSize(13);
        celda.setPadding(12, 8, 12, 8);
        fila.addView(celda);
    }

    private void seleccionarMaterialPorId(int idMaterial) {
        if (listaMateriales == null) {
            return;
        }

        for (int i = 0; i < listaMateriales.size(); i++) {
            if (listaMateriales.get(i).id == idMaterial) {
                spinnerCodigo.setSelection(i);
                spinnerMaterial.setSelection(i);
                cargarDatosDelMaterialSeleccionado(i);
                return;
            }
        }
    }

    private void limpiarCamposIngreso() {
        inputProveedor.getText().clear();
        inputCantidadIngreso.getText().clear();
        inputPrecioUnitario.getText().clear();
        inputObservacionIngreso.getText().clear();

        establecerFechaActual();

        if (spinnerUnidadMedida.getAdapter() != null) {
            spinnerUnidadMedida.setSelection(0);
        }

        idIngresoSeleccionado = -1;
        cantidadAnteriorSeleccionada = 0;
        idMaterialAnteriorSeleccionado = -1;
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
            if (id == R.id.menu_inventario) {
                Intent intent = new Intent(this, InventarioTiempoReal.class);
                startActivity(intent);
                return true;
            }

            if (id == R.id.menu_control_salidas) {
                Intent intent = new Intent(this, Salida_Material.class);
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

        Intent intent = new Intent(Ingreso_Material.this, LoginActivity.class);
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

    private static class MaterialItem {

        int id;
        String nombre;
        String unidad;
        double stock;
        String proveedor;

        MaterialItem(int id, String nombre, String unidad, double stock, String proveedor) {
            this.id = id;
            this.nombre = nombre;
            this.unidad = unidad;
            this.stock = stock;
            this.proveedor = proveedor;
        }
    }
}