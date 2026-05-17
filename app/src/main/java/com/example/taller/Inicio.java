package com.example.taller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class Inicio extends AppCompatActivity {

    private TextView txtMenu;

    private AppCompatButton btnModuloMateriales;
    private AppCompatButton btnModuloIngresos;
    private AppCompatButton btnModuloSalidas;
    private AppCompatButton btnModuloInventario;
    private AppCompatButton btnModuloReportes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inicio);
//sistema control material de obra
        txtMenu = findViewById(R.id.txt_menu);
        btnModuloIngresos = findViewById(R.id.btn_controlingreso);
        btnModuloMateriales = findViewById(R.id.btn_RegistroMaterial);
        btnModuloSalidas = findViewById(R.id.btn_RegistroMaterialSalida);
        btnModuloInventario=findViewById(R.id.btn_Historialreal);

        BaseDatosSQLite baseDatos = new BaseDatosSQLite(this);
        baseDatos.getWritableDatabase();

        btnModuloIngresos.setOnClickListener(v -> {
            Toast.makeText(this, "Ingresando al módulo Control de Ingresos", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Inicio.this, Ingreso_Material.class);
            startActivity(intent);
        });

        btnModuloMateriales.setOnClickListener(v -> {
            Toast.makeText(this, "Ingresando al módulo Control de Ingresos", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Inicio.this, RegistroMateriales.class);
            startActivity(intent);
        });

        btnModuloInventario.setOnClickListener(v -> {
            Toast.makeText(this, "Ingresando al módulo Control de Ingresos", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Inicio.this, InventarioTiempoReal.class);
            startActivity(intent);
        });


        btnModuloSalidas.setOnClickListener(v -> {
            Toast.makeText(this, "Ingresando al módulo Control de Ingresos", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Inicio.this, Salida_Material.class);
            startActivity(intent);
        });

        txtMenu= findViewById(R.id.txt_menu);

        txtMenu.setOnClickListener(v -> mostrarMenuPrincipal(v));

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

        Intent intent = new Intent(Inicio.this, LoginActivity.class);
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