package com.example.taller;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegistroActivity extends AppCompatActivity {

    private EditText inputCedula;
    private EditText inputNombres;
    private EditText inputApellido;
    private EditText inputEdad;
    private EditText inputCorreo;
    private EditText inputPassword;

    private Spinner spinnerNacionalidad;
    private Spinner spinnerGenero;

    private RadioGroup radioEstadoCivil;

    private AppCompatButton btnFechaNacimiento;
    private TextView txtFechaNacimiento;

    private RatingBar ratingIngles;

    private AppCompatButton btnRegistrar;
    private AppCompatButton btnBorrar;
    private AppCompatButton btnCancelar;

    private String fechaSeleccionada = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registro_activity);

        inputCedula = findViewById(R.id.inputCantidad);
        inputNombres = findViewById(R.id.inputNombres);
        inputApellido = findViewById(R.id.inputApellidos);
        inputEdad = findViewById(R.id.inputEdad);

        inputCorreo = findViewById(R.id.inputCorreo);
        inputPassword = findViewById(R.id.inputPassword);

        spinnerNacionalidad = findViewById(R.id.spinnerNacionalidad);
        spinnerGenero = findViewById(R.id.spinnerGenero);

        radioEstadoCivil = findViewById(R.id.radioEstadoCivil);

        btnFechaNacimiento = findViewById(R.id.btnFechaNacimiento);
        txtFechaNacimiento = findViewById(R.id.txtFechaNacimiento);

        ratingIngles = findViewById(R.id.ratingIngles);

        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnBorrar = findViewById(R.id.btnBorrar);
        btnCancelar = findViewById(R.id.btnCancelar);

        cargarSpinners();

        btnFechaNacimiento.setOnClickListener(v -> mostrarCalendarView());

        btnRegistrar.setOnClickListener(v -> registrarDatos());

        btnBorrar.setOnClickListener(v -> borrarDatos());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void cargarSpinners() {

        String[] nacionalidades = {
                "Seleccione nacionalidad",
                "Ecuador",
                "Colombia",
                "Perú",
                "Venezuela",
                "Argentina",
                "Chile",
                "Otros"
        };

        String[] generos = {
                "Seleccione género",
                "Masculino",
                "Femenino",
                "Otros"
        };

        ArrayAdapter<String> adapterNacionalidad = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nacionalidades
        );

        adapterNacionalidad.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerNacionalidad.setAdapter(adapterNacionalidad);

        ArrayAdapter<String> adapterGenero = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                generos
        );

        adapterGenero.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerGenero.setAdapter(adapterGenero);
    }

    private void mostrarCalendarView() {

        CalendarView calendarView = new CalendarView(this);

        fechaSeleccionada = obtenerFechaFormateada(calendarView.getDate());

        calendarView.setOnDateChangeListener((view, anio, mes, dia) -> {
            fechaSeleccionada = dia + "/" + (mes + 1) + "/" + anio;
        });

        new AlertDialog.Builder(this)
                .setTitle("Seleccione fecha de nacimiento")
                .setView(calendarView)
                .setPositiveButton("Aceptar", (dialog, which) -> {
                    txtFechaNacimiento.setText(fechaSeleccionada);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private String obtenerFechaFormateada(long fechaMillis) {

        SimpleDateFormat formato =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        return formato.format(new Date(fechaMillis));
    }

    private void registrarDatos() {

        String cedula = inputCedula.getText().toString().trim();
        String nombres = inputNombres.getText().toString().trim();
        String apellidos = inputApellido.getText().toString().trim();
        String edad = inputEdad.getText().toString().trim();

        String correo = inputCorreo.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        String nacionalidad = spinnerNacionalidad.getSelectedItem().toString();
        String genero = spinnerGenero.getSelectedItem().toString();

        String nivelIngles =
                String.valueOf(ratingIngles.getRating());

        if (cedula.isEmpty()) {
            inputCedula.setError("Ingrese la cédula");
            inputCedula.requestFocus();
            return;
        }

        if (cedula.length() < 10) {
            inputCedula.setError("La cédula debe tener 10 dígitos");
            inputCedula.requestFocus();
            return;
        }

        if (nombres.isEmpty()) {
            inputNombres.setError("Ingrese los nombres");
            inputNombres.requestFocus();
            return;
        }

        if (apellidos.isEmpty()) {
            inputApellido.setError("Ingrese los apellidos");
            inputApellido.requestFocus();
            return;
        }

        if (edad.isEmpty()) {
            inputEdad.setError("Ingrese la edad");
            inputEdad.requestFocus();
            return;
        }

        if (correo.isEmpty()) {
            inputCorreo.setError("Ingrese el correo");
            inputCorreo.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            inputPassword.setError("Ingrese la contraseña");
            inputPassword.requestFocus();
            return;
        }

        if (nacionalidad.equals("Seleccione nacionalidad")) {
            Toast.makeText(this,
                    "Seleccione una nacionalidad",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (genero.equals("Seleccione género")) {
            Toast.makeText(this,
                    "Seleccione un género",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int idEstadoCivilSeleccionado =
                radioEstadoCivil.getCheckedRadioButtonId();

        if (idEstadoCivilSeleccionado == -1) {
            Toast.makeText(this,
                    "Seleccione el estado civil",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (fechaSeleccionada.isEmpty()) {
            Toast.makeText(this,
                    "Seleccione la fecha de nacimiento",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton radioSeleccionado =
                findViewById(idEstadoCivilSeleccionado);

        String estadoCivil =
                radioSeleccionado.getText().toString();

        Log.d("REGISTRO", "Cédula: " + cedula);
        Log.d("REGISTRO", "Nombres: " + nombres);
        Log.d("REGISTRO", "Apellidos: " + apellidos);
        Log.d("REGISTRO", "Edad: " + edad);
        Log.d("REGISTRO", "Correo: " + correo);
        Log.d("REGISTRO", "Password: " + password);
        Log.d("REGISTRO", "Nacionalidad: " + nacionalidad);
        Log.d("REGISTRO", "Género: " + genero);
        Log.d("REGISTRO", "Estado civil: " + estadoCivil);
        Log.d("REGISTRO", "Fecha nacimiento: " + fechaSeleccionada);
        Log.d("REGISTRO", "Nivel inglés: " + nivelIngles);

        BaseDatosSQLite admin =
                new BaseDatosSQLite(this);

        SQLiteDatabase db =
                admin.getWritableDatabase();

        ContentValues registro =
                new ContentValues();

        registro.put("cedula", cedula);
        registro.put("nombres", nombres);
        registro.put("apellidos", apellidos);
        registro.put("edad", edad);
        registro.put("correo", correo);
        registro.put("password", password);

        db.insert("usuarios", null, registro);

        db.close();

        Toast.makeText(this,
                "Usuario registrado correctamente",
                Toast.LENGTH_SHORT).show();

        borrarDatos();

        Intent intent =
                new Intent(RegistroActivity.this,
                        LoginActivity.class);

        startActivity(intent);

        finish();
    }

    private void borrarDatos() {

        inputCedula.getText().clear();
        inputNombres.getText().clear();
        inputApellido.getText().clear();
        inputEdad.getText().clear();

        inputCorreo.getText().clear();
        inputPassword.getText().clear();

        spinnerNacionalidad.setSelection(0);
        spinnerGenero.setSelection(0);

        radioEstadoCivil.clearCheck();

        fechaSeleccionada = "";

        txtFechaNacimiento.setText(
                "Fecha no seleccionada"
        );

        ratingIngles.setRating(0f);

        Toast.makeText(this,
                "Formulario limpiado",
                Toast.LENGTH_SHORT).show();
    }
}