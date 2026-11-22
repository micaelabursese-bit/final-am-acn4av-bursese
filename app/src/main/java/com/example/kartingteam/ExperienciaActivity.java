package com.example.kartingteam;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ExperienciaActivity extends AppCompatActivity {

    private static final String COLECCION = "experiencias";

    private Button btnFecha;
    private EditText etComentarios;
    private RadioGroup rgTipoSesion;
    private LinearLayout contenedorExperiencias;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_experiencia);

        // Binding de vistas
        Button btnVolver = findViewById(R.id.btnVolverExp);
        btnFecha = findViewById(R.id.btnFecha);
        etComentarios = findViewById(R.id.etComentarios);
        rgTipoSesion = findViewById(R.id.rgTipoSesion);
        contenedorExperiencias = findViewById(R.id.contenedorExperiencias);
        Button btnGuardar = findViewById(R.id.btnGuardarExp);

        // Base de datos en la nube (Firestore)
        db = FirebaseFirestore.getInstance();

        // Listener: Volver
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Listener: DatePicker
        btnFecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePicker();
            }
        });

        // Listener: Guardar (tarjeta dinámica + Firestore)
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarExperiencia();
            }
        });

        // Al abrir la pantalla, trae las experiencias ya guardadas
        cargarExperiencias();
    }

    private void mostrarDatePicker() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                ExperienciaActivity.this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int y, int m, int d) {
                        btnFecha.setText(d + "/" + (m + 1) + "/" + y);
                    }
                },
                year, month, day
        );
        dialog.show();
    }

    private void guardarExperiencia() {
        String comentarios = etComentarios.getText().toString().trim();

        if (TextUtils.isEmpty(comentarios)) {
            Toast.makeText(this, R.string.msg_comentario_vacio, Toast.LENGTH_SHORT).show();
            return;
        }

        // Fecha: la elegida, o la de hoy si no se eligió ninguna
        String fecha = btnFecha.getText().toString();
        if (fecha.equals(getString(R.string.btn_seleccionar_fecha))) {
            Calendar hoy = Calendar.getInstance();
            fecha = hoy.get(Calendar.DAY_OF_MONTH) + "/"
                    + (hoy.get(Calendar.MONTH) + 1) + "/"
                    + hoy.get(Calendar.YEAR);
        }

        // Tipo de sesión seleccionado
        String tipoSesion = "Sesión";
        int selectedId = rgTipoSesion.getCheckedRadioButtonId();
        if (selectedId != -1) {
            RadioButton rbSeleccionado = findViewById(selectedId);
            if (rbSeleccionado != null) {
                tipoSesion = rbSeleccionado.getText().toString();
            }
        }

        Map<String, Object> experiencia = new HashMap<>();
        experiencia.put("tipoSesion", tipoSesion);
        experiencia.put("fecha", fecha);
        experiencia.put("comentario", comentarios);
        experiencia.put("creado", System.currentTimeMillis());

        // 1) Tarjeta en pantalla (la más nueva arriba)
        contenedorExperiencias.addView(crearTarjeta(experiencia), 0);

        // 2) Guardado en Firestore
        db.collection(COLECCION)
                .add(experiencia)
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_exp_nube, Toast.LENGTH_LONG).show());

        // Limpieza de inputs
        Toast.makeText(this, R.string.msg_experiencia_agregada, Toast.LENGTH_SHORT).show();
        etComentarios.setText("");
        btnFecha.setText(R.string.btn_seleccionar_fecha);
    }

    // Lee la colección "experiencias" (del más nuevo al más viejo) y crea una tarjeta por documento
    private void cargarExperiencias() {
        db.collection(COLECCION)
                .orderBy("creado", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(resultado -> {
                    for (DocumentSnapshot doc : resultado.getDocuments()) {
                        Map<String, Object> datos = doc.getData();
                        if (datos != null) {
                            contenedorExperiencias.addView(crearTarjeta(datos));
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_exp_cargar, Toast.LENGTH_LONG).show());
    }

    // Arma la tarjeta de una experiencia (se usa al guardar y al cargar desde Firestore)
    private LinearLayout crearTarjeta(Map<String, Object> e) {
        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setBackgroundResource(R.drawable.bg_card);
        tarjeta.setPadding(32, 24, 32, 24);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        tarjeta.setLayoutParams(params);

        // Encabezado: tipo de sesión y fecha
        TextView tvHeader = new TextView(this);
        tvHeader.setText("🏎️ " + texto(e, "tipoSesion") + " • " + texto(e, "fecha"));
        tvHeader.setTextColor(ContextCompat.getColor(this, R.color.racing_red));
        tvHeader.setTextSize(13);
        tvHeader.setTypeface(null, android.graphics.Typeface.BOLD);

        // Comentarios
        TextView tvBody = new TextView(this);
        tvBody.setText(texto(e, "comentario"));
        tvBody.setTextColor(ContextCompat.getColor(this, R.color.text_white));
        tvBody.setTextSize(14);
        tvBody.setPadding(0, 8, 0, 0);

        tarjeta.addView(tvHeader);
        tarjeta.addView(tvBody);
        return tarjeta;
    }

    // Devuelve el valor de un campo como texto, o "-" si falta
    private String texto(Map<String, Object> e, String clave) {
        Object v = e.get(clave);
        return v == null ? "-" : v.toString();
    }
}