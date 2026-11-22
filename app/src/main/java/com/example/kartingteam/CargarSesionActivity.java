package com.example.kartingteam;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CargarSesionActivity extends AppCompatActivity {

    private Button btnFecha;
    private RadioGroup rgTipo;
    private EditText etVueltas, etTemp, etPresDI, etPresDD, etPresTI, etPresTD;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cargar_sesion);

        Button btnVolver = findViewById(R.id.btnVolverCs);
        Button btnGuardar = findViewById(R.id.btnGuardarCs);
        btnFecha = findViewById(R.id.btnFechaCs);
        rgTipo = findViewById(R.id.rgTipoCs);
        etVueltas = findViewById(R.id.etVueltasCs);
        etTemp = findViewById(R.id.etTempCs);
        etPresDI = findViewById(R.id.etPresDI);
        etPresDD = findViewById(R.id.etPresDD);
        etPresTI = findViewById(R.id.etPresTI);
        etPresTD = findViewById(R.id.etPresTD);

        db = FirebaseFirestore.getInstance();

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnFecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePicker();
            }
        });

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarSesion();
            }
        });
    }

    private void mostrarDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                CargarSesionActivity.this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int y, int m, int d) {
                        btnFecha.setText(d + "/" + (m + 1) + "/" + y);
                    }
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void guardarSesion() {
        // Vueltas: al menos 2 tiempos válidos
        List<Double> vueltas = parsearLista(etVueltas.getText().toString());
        if (vueltas == null || vueltas.size() < 2) {
            Toast.makeText(this, R.string.cs_error_vueltas, Toast.LENGTH_LONG).show();
            return;
        }

        // Temperaturas: válidas y una por vuelta
        List<Double> temps = parsearLista(etTemp.getText().toString());
        if (temps == null || temps.size() != vueltas.size()) {
            Toast.makeText(this, R.string.cs_error_temp, Toast.LENGTH_LONG).show();
            return;
        }

        // Presiones: las 4 gomas
        Long di = parsearEntero(etPresDI);
        Long dd = parsearEntero(etPresDD);
        Long ti = parsearEntero(etPresTI);
        Long td = parsearEntero(etPresTD);
        if (di == null || dd == null || ti == null || td == null) {
            Toast.makeText(this, R.string.cs_error_presion, Toast.LENGTH_LONG).show();
            return;
        }

        // Fecha: la elegida, o la de hoy
        String fecha = btnFecha.getText().toString();
        if (fecha.equals(getString(R.string.btn_seleccionar_fecha))) {
            Calendar hoy = Calendar.getInstance();
            fecha = hoy.get(Calendar.DAY_OF_MONTH) + "/"
                    + (hoy.get(Calendar.MONTH) + 1) + "/"
                    + hoy.get(Calendar.YEAR);
        }

        String tipo = "Sesión";
        RadioButton rb = findViewById(rgTipo.getCheckedRadioButtonId());
        if (rb != null) {
            tipo = rb.getText().toString();
        }

        List<Long> presiones = new ArrayList<>();
        presiones.add(di);
        presiones.add(dd);
        presiones.add(ti);
        presiones.add(td);

        Map<String, Object> sesion = new HashMap<>();
        sesion.put("fecha", fecha);
        sesion.put("tipoSesion", tipo);
        sesion.put("vueltas", vueltas);
        sesion.put("tempMotor", temps);
        sesion.put("presiones", presiones); // orden: del. izq, del. der, tras. izq, tras. der
        sesion.put("creado", System.currentTimeMillis());

        db.collection("sesiones")
                .add(sesion)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, R.string.cs_msg_guardada, Toast.LENGTH_SHORT).show();
                    finish(); // vuelve a Métricas, que se actualiza sola
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.cs_error_nube, Toast.LENGTH_LONG).show());
    }

    // Convierte "50,87 48.78 48.5" en una lista de números. Devuelve null si algo no es válido.
    private List<Double> parsearLista(String texto) {
        String limpio = texto.trim().replace(",", ".");
        if (limpio.isEmpty()) {
            return null;
        }
        List<Double> lista = new ArrayList<>();
        for (String parte : limpio.split("\\s+")) {
            try {
                lista.add(Double.parseDouble(parte));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return lista;
    }

    private Long parsearEntero(EditText et) {
        try {
            return Long.parseLong(et.getText().toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}