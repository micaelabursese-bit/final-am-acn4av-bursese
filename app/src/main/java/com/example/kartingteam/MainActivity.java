package com.example.kartingteam;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    // Foto del piloto alojada en GitHub (se descarga con Glide)
    private static final String URL_FOTO_PILOTO =
            "https://raw.githubusercontent.com/micaelabursese-bit/parcial-1-am-acn5av-bursese/main/app/src/main/res/drawable/foto_piloto.png";

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si no hay sesión iniciada, vuelve al login
        auth = FirebaseAuth.getInstance();
        FirebaseUser usuario = auth.getCurrentUser();
        if (usuario == null) {
            irALogin();
            return;
        }

        setContentView(R.layout.activity_main);

        // 0. Saludo con los datos del usuario (documento de Firestore)
        cargarPerfil(usuario);

        // 1. Inserción dinámica por código (Barra de progreso)
        LinearLayout progressContainer = findViewById(R.id.containerProgressBar);
        generarBarrasProgresoDinamicas(progressContainer);

        // 2. Evento Click para la pantalla de Métricas
        Button btnVerMetricas = findViewById(R.id.btnVerMetricas);
        btnVerMetricas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MetricasActivity.class);
                startActivity(intent);
            }
        });

        // 3. Evento Click para la pantalla de Experiencia / Sensaciones
        Button btnExperiencia = findViewById(R.id.btnExperiencia);
        btnExperiencia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ExperienciaActivity.class);
                startActivity(intent);
            }
        });

        // 4. Evento Click para la pantalla de Setup del Kart (pasa el nombre del piloto)
        Button btnSetup = findViewById(R.id.btnSetup);
        btnSetup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SetupActivity.class);
                intent.putExtra("nombrePiloto", getString(R.string.driver_name));
                startActivity(intent);
            }
        });

        // 5. Evento Click para la pantalla de Taller (reparaciones y cambios de piezas)
        Button btnTaller = findViewById(R.id.btnTaller);
        btnTaller.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, TallerActivity.class);
                startActivity(intent);
            }
        });

        // 6. Evento Click para cerrar sesión
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                Toast.makeText(MainActivity.this, R.string.au_msg_sesion_cerrada,
                        Toast.LENGTH_SHORT).show();
                irALogin();
            }
        });

        // 7. Glide: carga la foto del piloto desde una URL (con imagen local de respaldo)
        ImageView imgDriver = findViewById(R.id.imgDriver);
        Glide.with(this)
                .load(URL_FOTO_PILOTO)
                .placeholder(R.drawable.foto_piloto)
                .error(R.drawable.foto_piloto)
                .centerCrop()
                .into(imgDriver);
    }

    // Trae el documento usuarios/{uid} de Firestore y muestra nombre y rol
    private void cargarPerfil(FirebaseUser usuario) {
        TextView tvSaludo = findViewById(R.id.tvSaludo);
        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuario.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String nombre = doc.getString("nombre");
                        String rol = doc.getString("rol");
                        tvSaludo.setText(getString(R.string.au_saludo,
                                nombre != null ? nombre : "-",
                                rol != null ? rol : "-"));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.au_error_usuario, Toast.LENGTH_LONG).show());
    }

    // Vuelve al login y cierra la pantalla actual
    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void generarBarrasProgresoDinamicas(LinearLayout container) {
        int totalCarreras = 6;
        int carrerasCompletadas = 4;
        float density = getResources().getDisplayMetrics().density;
        int margen = (int) (3 * density);

        for (int i = 0; i < totalCarreras; i++) {
            View segment = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1.0f
            );
            params.setMargins(margen, 0, margen, 0);
            segment.setLayoutParams(params);

            // Segmento redondeado: naranja si la carrera ya se corrió, gris si no
            GradientDrawable forma = new GradientDrawable();
            forma.setCornerRadius(3 * density);
            forma.setColor(ContextCompat.getColor(this,
                    i < carrerasCompletadas ? R.color.racing_red : R.color.surface_card_alt));
            segment.setBackground(forma);

            container.addView(segment);
        }
    }
}