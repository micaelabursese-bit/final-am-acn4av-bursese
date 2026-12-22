package com.example.kartingteam;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText etNombre, etEmail, etPassword;
    private RadioGroup rgRol;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etNombre = findViewById(R.id.etNombreRegistro);
        etEmail = findViewById(R.id.etEmailRegistro);
        etPassword = findViewById(R.id.etPasswordRegistro);
        rgRol = findViewById(R.id.rgRol);
        Button btnRegistro = findViewById(R.id.btnRegistro);
        TextView tvIrLogin = findViewById(R.id.tvIrLogin);

        btnRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                crearCuenta();
            }
        });

        tvIrLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // vuelve al login
            }
        });
    }

    private void crearCuenta() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(nombre)) {
            Toast.makeText(this, R.string.au_error_nombre, Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.au_error_campos, Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, R.string.au_error_password, Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rbRol = findViewById(rgRol.getCheckedRadioButtonId());
        String rol = rbRol.getText().toString();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(resultado -> {
                    FirebaseUser usuario = resultado.getUser();
                    if (usuario == null) {
                        return;
                    }
                    guardarPerfil(usuario, nombre, email, rol);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.au_error_registro, Toast.LENGTH_LONG).show());
    }

    // Guarda el perfil del usuario en Firestore: colección "usuarios", documento = uid
    private void guardarPerfil(FirebaseUser usuario, String nombre, String email, String rol) {
        Map<String, Object> perfil = new HashMap<>();
        perfil.put("nombre", nombre);
        perfil.put("email", email);
        perfil.put("rol", rol);
        perfil.put("creado", System.currentTimeMillis());

        db.collection("usuarios")
                .document(usuario.getUid())
                .set(perfil)
                .addOnSuccessListener(v -> {
                    // Mail de verificación (opcional, suma puntos en la consigna)
                    usuario.sendEmailVerification();
                    Toast.makeText(this, R.string.au_msg_cuenta_creada, Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.au_error_perfil, Toast.LENGTH_LONG).show());
    }
}