package com.example.taller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private AppCompatButton loginButton;
    private CheckBox rememberCheckBox;
    private TextView goRegisterText;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);
        loginButton = findViewById(R.id.login_btn);
        rememberCheckBox = findViewById(R.id.chk_remember);
        goRegisterText = findViewById(R.id.txt_go_register);


        cargarUsuarioGuardado();
        aplicarEstiloRegistro();

        loginButton.setOnClickListener(v -> validarLogin());

        goRegisterText.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegistroActivity.class
            );

            startActivity(intent);
        });


    }

    private void validarLogin() {

        String usuarioIngresado =
                usernameInput.getText().toString().trim();

        String claveIngresada =
                passwordInput.getText().toString().trim();

        if (usuarioIngresado.isEmpty()) {

            usernameInput.setError("Ingrese el correo");
            return;
        }

        if (claveIngresada.isEmpty()) {

            passwordInput.setError("Ingrese la contraseña");
            return;
        }

        BaseDatosSQLite admin =
                new BaseDatosSQLite(this);

        SQLiteDatabase db =
                admin.getReadableDatabase();

        Cursor fila = db.rawQuery(
                "SELECT * FROM usuarios WHERE correo=? AND password=?",
                new String[]{
                        usuarioIngresado,
                        claveIngresada
                }
        );

        if (fila.moveToFirst()) {

            if (rememberCheckBox.isChecked()) {

                guardarUsuario(usuarioIngresado);

            } else {

                borrarUsuarioGuardado();
            }

            Toast.makeText(
                    this,
                    "Login correcto",
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent =
                    new Intent(this, Inicio.class);

            startActivity(intent);

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Correo o contraseña incorrectos",
                    Toast.LENGTH_SHORT
            ).show();
        }

        fila.close();
        db.close();
    }

    private void guardarUsuario(String usuario) {

        SharedPreferences preferencias =
                getSharedPreferences(
                        "datos_login",
                        MODE_PRIVATE
                );

        SharedPreferences.Editor editor =
                preferencias.edit();

        editor.putString("usuario", usuario);
        editor.putBoolean("recordar", true);

        editor.apply();
    }

    private void cargarUsuarioGuardado() {

        SharedPreferences preferencias =
                getSharedPreferences(
                        "datos_login",
                        MODE_PRIVATE
                );

        boolean recordar =
                preferencias.getBoolean(
                        "recordar",
                        false
                );

        String usuarioGuardado =
                preferencias.getString(
                        "usuario",
                        ""
                );

        if (recordar) {

            usernameInput.setText(usuarioGuardado);
            rememberCheckBox.setChecked(true);
        }
    }

    private void borrarUsuarioGuardado() {

        SharedPreferences preferencias =
                getSharedPreferences(
                        "datos_login",
                        MODE_PRIVATE
                );

        SharedPreferences.Editor editor =
                preferencias.edit();

        editor.clear();
        editor.apply();
    }



    private void aplicarEstiloRegistro() {

        String textoCompleto =
                "¿No tienes una cuenta? Regístrate";

        String palabraRegistro =
                "Regístrate";

        SpannableString spannable =
                new SpannableString(textoCompleto);

        int inicio =
                textoCompleto.indexOf(palabraRegistro);

        int fin =
                inicio + palabraRegistro.length();

        spannable.setSpan(
                new ForegroundColorSpan(
                        Color.parseColor("#BB7528")
                ),
                inicio,
                fin,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        spannable.setSpan(
                new UnderlineSpan(),
                inicio,
                fin,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        spannable.setSpan(
                new StyleSpan(Typeface.BOLD),
                inicio,
                fin,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        goRegisterText.setText(spannable);
    }
}