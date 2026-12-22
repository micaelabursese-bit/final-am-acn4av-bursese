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

public class TallerActivity extends AppCompatActivity {

    private static final String COLECCION = "taller";

    private Button btnFecha;
    private RadioGroup rgTipo;
    private EditText etPieza, etDetalle, etCosto;
    private LinearLayout contenedorTaller;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_taller);

        Button btnVolver = findViewById(R.id.btnVolverTaller);
        Button btnGuardar = findViewById(R.id.btnGuardarTaller);
        btnFecha = findViewById(R.id.btnFechaTaller);
        rgTipo = findViewById(R.id.rgTipoTaller);
        etPieza = findViewById(R.id.etPieza);
        etDetalle = findViewById(R.id.etDetalleTaller);
        etCosto = findViewById(R.id.etCostoTaller);
        contenedorTaller = findViewById(R.id.contenedorTaller);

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
                guardarRegistro();
            }
        });

        cargarRegistros();
    }

    private void mostrarDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                TallerActivity.this,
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

    private void guardarRegistro() {
        String pieza = etPieza.getText().toString().trim();
        if (TextUtils.isEmpty(pieza)) {
            Toast.makeText(this, R.string.tl_error_pieza, Toast.LENGTH_SHORT).show();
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

        String tipo = "Registro";
        RadioButton rb = findViewById(rgTipo.getCheckedRadioButtonId());
        if (rb != null) {
            tipo = rb.getText().toString();
        }

        Map<String, Object> registro = new HashMap<>();
        registro.put("fecha", fecha);
        registro.put("tipo", tipo);
        registro.put("pieza", pieza);
        registro.put("detalle", etDetalle.getText().toString().trim());

        // El costo es opcional: solo se guarda si es un número válido
        String costoTexto = etCosto.getText().toString().trim();
        if (!costoTexto.isEmpty()) {
            try {
                registro.put("costo", Double.parseDouble(costoTexto));
            } catch (NumberFormatException e) {
                // se ignora: queda sin costo
            }
        }
        registro.put("creado", System.currentTimeMillis());

        // 1) Tarjeta en pantalla (la más nueva arriba)
        contenedorTaller.addView(crearTarjeta(registro), 0);

        // 2) Guardado en Firestore
        db.collection(COLECCION)
                .add(registro)
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.tl_error_nube, Toast.LENGTH_LONG).show());

        Toast.makeText(this, R.string.tl_msg_guardado, Toast.LENGTH_SHORT).show();
        limpiarFormulario();
    }

    private void cargarRegistros() {
        db.collection(COLECCION)
                .orderBy("creado", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(resultado -> {
                    for (DocumentSnapshot doc : resultado.getDocuments()) {
                        Map<String, Object> datos = doc.getData();
                        if (datos != null) {
                            contenedorTaller.addView(crearTarjeta(datos));
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.tl_error_cargar, Toast.LENGTH_LONG).show());
    }

    // Arma la tarjeta de un registro (al guardar y al cargar desde Firestore)
    private LinearLayout crearTarjeta(Map<String, Object> r) {
        int padding = getResources().getDimensionPixelSize(R.dimen.padding_card);
        int margen = getResources().getDimensionPixelSize(R.dimen.margin_small);

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setBackgroundResource(R.drawable.bg_card);
        tarjeta.setPadding(padding, padding, padding, padding);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, margen);
        tarjeta.setLayoutParams(params);

        tarjeta.addView(crearTexto("🔧 " + texto(r, "tipo") + " • " + texto(r, "pieza")
                + " • " + texto(r, "fecha"), R.color.racing_red, 14, true));

        String detalle = texto(r, "detalle");
        if (!detalle.equals("-")) {
            tarjeta.addView(crearTexto(detalle, R.color.text_white, 13, false));
        }

        Object costo = r.get("costo");
        if (costo instanceof Number) {
            tarjeta.addView(crearTexto(getString(R.string.tl_costo_card) + ": $ "
                            + String.format(java.util.Locale.US, "%.2f", ((Number) costo).doubleValue()),
                    R.color.text_gray, 12, false));
        }
        return tarjeta;
    }

    private TextView crearTexto(String texto, int colorRes, float sp, boolean negrita) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextColor(ContextCompat.getColor(this, colorRes));
        tv.setTextSize(sp);
        if (negrita) {
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        tv.setPadding(0, 4, 0, 4);
        return tv;
    }

    private String texto(Map<String, Object> r, String clave) {
        Object v = r.get(clave);
        if (v == null) {
            return "-";
        }
        String t = v.toString().trim();
        return t.isEmpty() ? "-" : t;
    }

    private void limpiarFormulario() {
        etPieza.setText("");
        etDetalle.setText("");
        etCosto.setText("");
        btnFecha.setText(R.string.btn_seleccionar_fecha);
        rgTipo.check(R.id.rbRotura);
    }
}