package com.example.taller;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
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
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class Salida_Material extends AppCompatActivity {

    private ImageButton textMenu;

    private Spinner spinnerCodigoSalida;
    private Spinner spinnerMaterialSalida;
    private Spinner spinnerUnidadMedida;

    private TextView txtStockActualSalida;

    private EditText inputCantidadSalida;
    private EditText inputResponsable;
    private EditText inputFechaSalida;
    private EditText inputDescripcion;

    private ImageButton btnFechaSalida;

    private Button btnCementacion;
    private Button btnEstructura;

    private AppCompatButton btnGuardarSalida;
    private AppCompatButton btnActualizarSalida;
    private AppCompatButton btnEliminarSalida;
    private AppCompatButton btnLimpiarSalida;
    private AppCompatButton btnVerHistorialSalida;

    private TableLayout tablaSalidasMaterial;

    private ArrayList<MaterialItem> listaMateriales;

    private String destinoSeleccionado = "Cementación";

    private int idSalidaSeleccionada = -1;
    private double cantidadAnteriorSeleccionada = 0;
    private int idMaterialAnteriorSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_salida_material);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                }
        );

        textMenu = findViewById(R.id.text_Menu);

        spinnerCodigoSalida = findViewById(R.id.spinnerCodigoSalida);
        spinnerMaterialSalida = findViewById(R.id.spinnerMaterialSalida);
        spinnerUnidadMedida = findViewById(R.id.spUnidadMedida);

        txtStockActualSalida = findViewById(R.id.txtStockActualSalida);

        inputCantidadSalida = findViewById(R.id.inputCantidadIngreso2);
        inputResponsable = findViewById(R.id.inputResponsable);
        inputFechaSalida = findViewById(R.id.inputFechaSalida);
        inputDescripcion = findViewById(R.id.inputObservacionIngreso);

        btnFechaSalida = findViewById(R.id.ImgFechaSalida);

        btnCementacion = findViewById(R.id.btn_cementacion);
        btnEstructura = findViewById(R.id.btn_Estructura);

        btnGuardarSalida = findViewById(R.id.btnGuardarSalida);
        btnActualizarSalida = findViewById(R.id.btnActualizarSalida);
        btnEliminarSalida = findViewById(R.id.btnEliminarSalida);
        btnLimpiarSalida = findViewById(R.id.btnLimpiarSalida);
        btnVerHistorialSalida = findViewById(R.id.btnVerHistoria_Salida);

        tablaSalidasMaterial = findViewById(R.id.tablaSalidasMaterial);

        spinnerCodigoSalida.setEnabled(false);
        spinnerCodigoSalida.setClickable(false);

        cargarUnidadesMedida();
        cargarMaterialesRegistrados();
        establecerFechaActual();
        cargarTablaSalidas();

        textMenu.setOnClickListener(v -> mostrarMenuPrincipal(v));

        btnFechaSalida.setOnClickListener(v -> mostrarSelectorFecha());
        inputFechaSalida.setOnClickListener(v -> mostrarSelectorFecha());

        btnGuardarSalida.setOnClickListener(v -> guardarSalida());
        btnActualizarSalida.setOnClickListener(v -> actualizarSalidaSeleccionada());
        btnEliminarSalida.setOnClickListener(v -> eliminarSalidaSeleccionada());
        btnLimpiarSalida.setOnClickListener(v -> limpiarCamposSalida());

        btnVerHistorialSalida.setOnClickListener(v -> {
            Intent intent = new Intent(Salida_Material.this, HistorialSalidaMateral.class);
            startActivity(intent);
        });

        configurarBotonesDestino();

        spinnerMaterialSalida.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                spinnerCodigoSalida.setSelection(position);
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

            txtStockActualSalida.setText("Stock actual: 0");
        }

        ArrayAdapter<String> adapterCodigo = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaCodigos
        );

        adapterCodigo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCodigoSalida.setAdapter(adapterCodigo);

        ArrayAdapter<String> adapterMaterial = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaNombres
        );

        adapterMaterial.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMaterialSalida.setAdapter(adapterMaterial);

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
            txtStockActualSalida.setText("Stock actual: 0");
            return;
        }

        seleccionarUnidad(material.unidad);
        txtStockActualSalida.setText("Stock actual: " + material.stock + " " + material.unidad);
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
        inputFechaSalida.setText(formato.format(calendario.getTime()));
    }

    private void mostrarSelectorFecha() {
        Calendar calendario = Calendar.getInstance();

        int year = calendario.get(Calendar.YEAR);
        int month = calendario.get(Calendar.MONTH);
        int day = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                Salida_Material.this,
                (view, year1, month1, dayOfMonth) -> {
                    String fechaSeleccionada = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month1 + 1,
                            year1
                    );

                    inputFechaSalida.setText(fechaSeleccionada);
                },
                year,
                month,
                day
        );

        datePickerDialog.show();
    }

    private void configurarBotonesDestino() {
        destinoSeleccionado = "Cementación";

        btnCementacion.setSelected(true);
        btnEstructura.setSelected(false);

        pintarDestinoSeleccionado();

        btnCementacion.setOnClickListener(v -> {
            destinoSeleccionado = "Cementación";
            btnCementacion.setSelected(true);
            btnEstructura.setSelected(false);
            pintarDestinoSeleccionado();

            Toast.makeText(this, "Seleccionado: Cementación", Toast.LENGTH_SHORT).show();
        });

        btnEstructura.setOnClickListener(v -> {
            destinoSeleccionado = "Estructura";
            btnEstructura.setSelected(true);
            btnCementacion.setSelected(false);
            pintarDestinoSeleccionado();

            Toast.makeText(this, "Seleccionado: Estructura", Toast.LENGTH_SHORT).show();
        });
    }

    private void pintarDestinoSeleccionado() {
        if (btnCementacion.isSelected()) {
            btnCementacion.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            btnEstructura.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4D4A48")));
        } else {
            btnEstructura.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            btnCementacion.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4D4A48")));
        }
    }

    private MaterialItem obtenerMaterialSeleccionado() {
        int posicion = spinnerMaterialSalida.getSelectedItemPosition();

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

    private boolean validarSalida() {
        MaterialItem material = obtenerMaterialSeleccionado();

        if (material == null) {
            Toast.makeText(this, "Debe registrar primero un material", Toast.LENGTH_SHORT).show();
            return false;
        }

        String cantidadTexto = inputCantidadSalida.getText().toString().trim();
        String unidad = spinnerUnidadMedida.getSelectedItem().toString();
        String responsable = inputResponsable.getText().toString().trim();
        String fechaSalida = inputFechaSalida.getText().toString().trim();
        String descripcion = inputDescripcion.getText().toString().trim();

        if (cantidadTexto.isEmpty()) {
            inputCantidadSalida.setError("Ingrese la cantidad de salida");
            inputCantidadSalida.requestFocus();
            return false;
        }

        try {
            double cantidad = Double.parseDouble(cantidadTexto);

            if (cantidad <= 0) {
                inputCantidadSalida.setError("La cantidad debe ser mayor a 0");
                inputCantidadSalida.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {
            inputCantidadSalida.setError("Cantidad inválida");
            inputCantidadSalida.requestFocus();
            return false;
        }

        if (unidad.equals("Seleccione unidad")) {
            Toast.makeText(this, "Seleccione una unidad de medida", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (responsable.isEmpty()) {
            inputResponsable.setError("Ingrese el responsable");
            inputResponsable.requestFocus();
            return false;
        }

        if (fechaSalida.isEmpty()) {
            inputFechaSalida.setError("Seleccione la fecha de salida");
            inputFechaSalida.requestFocus();
            return false;
        }

        if (descripcion.isEmpty()) {
            inputDescripcion.setError("Ingrese la descripción del uso del material");
            inputDescripcion.requestFocus();
            return false;
        }

        return true;
    }

    private void guardarSalida() {
        if (!validarSalida()) {
            return;
        }

        MaterialItem material = obtenerMaterialSeleccionado();

        double cantidad = Double.parseDouble(inputCantidadSalida.getText().toString().trim());
        String unidad = spinnerUnidadMedida.getSelectedItem().toString();
        String responsable = inputResponsable.getText().toString().trim();
        String fechaSalida = inputFechaSalida.getText().toString().trim();
        String descripcion = inputDescripcion.getText().toString().trim();

        if (cantidad > material.stock) {
            Toast.makeText(
                    this,
                    "Stock insuficiente. Disponible: " + material.stock + " " + material.unidad,
                    Toast.LENGTH_LONG
            ).show();

            inputCantidadSalida.setError("No puede superar el stock disponible");
            inputCantidadSalida.requestFocus();
            return;
        }

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = null;

        try {
            db = admin.getWritableDatabase();
            db.beginTransaction();

            ContentValues salida = new ContentValues();
            salida.put("id_material", material.id);
            salida.put("codigo_material", String.valueOf(material.id));
            salida.put("nombre_material", material.nombre);
            salida.put("cantidad", cantidad);
            salida.put("unidad", unidad);
            salida.put("destino_fase", destinoSeleccionado);
            salida.put("responsable", responsable);
            salida.put("fecha_salida", fechaSalida);
            salida.put("descripcion", descripcion);

            long resultado = db.insert("salidas_material", null, salida);

            if (resultado == -1) {
                throw new Exception("No se pudo registrar la salida");
            }

            db.execSQL(
                    "UPDATE materiales SET stock = stock - ? WHERE id = ?",
                    new Object[]{cantidad, material.id}
            );

            db.setTransactionSuccessful();

            Toast.makeText(this, "Salida registrada y stock descontado correctamente", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al guardar salida: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db != null) {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
                db.close();
            }
        }

        limpiarCamposSalida();
        cargarMaterialesRegistrados();
        cargarTablaSalidas();
    }

    private void actualizarSalidaSeleccionada() {
        if (idSalidaSeleccionada == -1) {
            Toast.makeText(this, "Seleccione una salida de la tabla", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarSalida()) {
            return;
        }

        MaterialItem material = obtenerMaterialSeleccionado();

        double cantidadNueva = Double.parseDouble(inputCantidadSalida.getText().toString().trim());
        String unidad = spinnerUnidadMedida.getSelectedItem().toString();
        String responsable = inputResponsable.getText().toString().trim();
        String fechaSalida = inputFechaSalida.getText().toString().trim();
        String descripcion = inputDescripcion.getText().toString().trim();

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = null;

        try {
            db = admin.getWritableDatabase();
            db.beginTransaction();

            db.execSQL(
                    "UPDATE materiales SET stock = stock + ? WHERE id = ?",
                    new Object[]{cantidadAnteriorSeleccionada, idMaterialAnteriorSeleccionado}
            );

            double stockDisponibleActualizado = obtenerStockActualDesdeBase(db, material.id);

            if (cantidadNueva > stockDisponibleActualizado) {
                throw new Exception("Stock insuficiente. Disponible: " + stockDisponibleActualizado + " " + material.unidad);
            }

            db.execSQL(
                    "UPDATE materiales SET stock = stock - ? WHERE id = ?",
                    new Object[]{cantidadNueva, material.id}
            );

            ContentValues salida = new ContentValues();
            salida.put("id_material", material.id);
            salida.put("codigo_material", String.valueOf(material.id));
            salida.put("nombre_material", material.nombre);
            salida.put("cantidad", cantidadNueva);
            salida.put("unidad", unidad);
            salida.put("destino_fase", destinoSeleccionado);
            salida.put("responsable", responsable);
            salida.put("fecha_salida", fechaSalida);
            salida.put("descripcion", descripcion);

            int filas = db.update(
                    "salidas_material",
                    salida,
                    "id = ?",
                    new String[]{String.valueOf(idSalidaSeleccionada)}
            );

            if (filas <= 0) {
                throw new Exception("No se pudo actualizar la salida");
            }

            db.setTransactionSuccessful();

            Toast.makeText(this, "Salida actualizada y stock corregido", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db != null) {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
                db.close();
            }
        }

        limpiarCamposSalida();
        cargarMaterialesRegistrados();
        cargarTablaSalidas();
    }

    private void eliminarSalidaSeleccionada() {
        if (idSalidaSeleccionada == -1) {
            Toast.makeText(this, "Seleccione una salida de la tabla", Toast.LENGTH_SHORT).show();
            return;
        }

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = null;

        try {
            db = admin.getWritableDatabase();
            db.beginTransaction();

            int filas = db.delete(
                    "salidas_material",
                    "id = ?",
                    new String[]{String.valueOf(idSalidaSeleccionada)}
            );

            if (filas <= 0) {
                throw new Exception("No se pudo eliminar la salida");
            }

            db.execSQL(
                    "UPDATE materiales SET stock = stock + ? WHERE id = ?",
                    new Object[]{cantidadAnteriorSeleccionada, idMaterialAnteriorSeleccionado}
            );

            db.setTransactionSuccessful();

            Toast.makeText(this, "Salida eliminada y stock devuelto correctamente", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Error al eliminar salida: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            if (db != null) {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
                db.close();
            }
        }

        limpiarCamposSalida();
        cargarMaterialesRegistrados();
        cargarTablaSalidas();
    }

    private double obtenerStockActualDesdeBase(SQLiteDatabase db, int idMaterial) {
        double stock = 0;

        Cursor cursor = db.rawQuery(
                "SELECT stock FROM materiales WHERE id = ?",
                new String[]{String.valueOf(idMaterial)}
        );

        if (cursor.moveToFirst()) {
            stock = cursor.getDouble(0);
        }

        cursor.close();

        return stock;
    }

    private void cargarTablaSalidas() {
        tablaSalidasMaterial.removeAllViews();

        TableRow encabezado = new TableRow(this);

        agregarCeldaSalida(encabezado, "ID");
        agregarCeldaSalida(encabezado, "Código");
        agregarCeldaSalida(encabezado, "Material");
        agregarCeldaSalida(encabezado, "Cantidad");
        agregarCeldaSalida(encabezado, "Unidad");
        agregarCeldaSalida(encabezado, "Destino");
        agregarCeldaSalida(encabezado, "Responsable");
        agregarCeldaSalida(encabezado, "Fecha");

        tablaSalidasMaterial.addView(encabezado);

        BaseDatosSQLite admin = new BaseDatosSQLite(this);
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, id_material, codigo_material, nombre_material, cantidad, unidad, destino_fase, responsable, fecha_salida, descripcion " +
                        "FROM salidas_material ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int idSalida = cursor.getInt(0);
                int idMaterial = cursor.getInt(1);
                String codigoMaterial = cursor.getString(2);
                String nombreMaterial = cursor.getString(3);
                double cantidad = cursor.getDouble(4);
                String unidad = cursor.getString(5);
                String destinoFase = cursor.getString(6);
                String responsable = cursor.getString(7);
                String fechaSalida = cursor.getString(8);
                String descripcion = cursor.getString(9);

                TableRow fila = new TableRow(this);

                agregarCeldaSalida(fila, String.valueOf(idSalida));
                agregarCeldaSalida(fila, codigoMaterial);
                agregarCeldaSalida(fila, nombreMaterial);
                agregarCeldaSalida(fila, String.valueOf(cantidad));
                agregarCeldaSalida(fila, unidad);
                agregarCeldaSalida(fila, destinoFase);
                agregarCeldaSalida(fila, responsable);
                agregarCeldaSalida(fila, fechaSalida);

                fila.setOnClickListener(v -> {
                    idSalidaSeleccionada = idSalida;
                    cantidadAnteriorSeleccionada = cantidad;
                    idMaterialAnteriorSeleccionado = idMaterial;

                    seleccionarMaterialPorId(idMaterial);

                    inputCantidadSalida.setText(String.valueOf(cantidad));
                    seleccionarUnidad(unidad);
                    inputResponsable.setText(responsable);
                    inputFechaSalida.setText(fechaSalida);

                    if (descripcion != null) {
                        inputDescripcion.setText(descripcion);
                    } else {
                        inputDescripcion.setText("");
                    }

                    seleccionarDestino(destinoFase);

                    Toast.makeText(this, "Salida seleccionada número: " + idSalida, Toast.LENGTH_SHORT).show();
                });

                tablaSalidasMaterial.addView(fila);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
    }

    private void agregarCeldaSalida(TableRow fila, String texto) {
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
                spinnerCodigoSalida.setSelection(i);
                spinnerMaterialSalida.setSelection(i);
                cargarDatosDelMaterialSeleccionado(i);
                return;
            }
        }
    }

    private void seleccionarDestino(String destino) {
        if (destino == null) {
            return;
        }

        if (destino.equalsIgnoreCase("Estructura")) {
            destinoSeleccionado = "Estructura";
            btnEstructura.setSelected(true);
            btnCementacion.setSelected(false);
        } else {
            destinoSeleccionado = "Cementación";
            btnCementacion.setSelected(true);
            btnEstructura.setSelected(false);
        }

        pintarDestinoSeleccionado();
    }

    private void limpiarCamposSalida() {
        inputCantidadSalida.getText().clear();
        inputResponsable.getText().clear();
        inputDescripcion.getText().clear();

        establecerFechaActual();

        if (spinnerUnidadMedida.getAdapter() != null) {
            spinnerUnidadMedida.setSelection(0);
        }

        destinoSeleccionado = "Cementación";
        btnCementacion.setSelected(true);
        btnEstructura.setSelected(false);
        pintarDestinoSeleccionado();

        idSalidaSeleccionada = -1;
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

        Intent intent = new Intent(Salida_Material.this, LoginActivity.class);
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