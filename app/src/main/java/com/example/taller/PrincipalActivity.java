package com.example.taller;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class PrincipalActivity extends AppCompatActivity {

    private AppCompatButton btnIrLogin;
    private AppCompatButton btnIrRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);

        btnIrLogin = findViewById(R.id.btn_ir_login);
        btnIrRegistro = findViewById(R.id.btn_ir_registro);


        btnIrLogin.setOnClickListener(v -> {
            Intent intent = new Intent(PrincipalActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        btnIrRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(PrincipalActivity.this, RegistroActivity.class);
            startActivity(intent);
        });

    }


}