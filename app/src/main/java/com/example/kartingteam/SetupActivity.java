package com.example.kartingteam;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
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

import java.util.HashMap;
import java.util.Map;

public class SetupActivity extends AppCompatActivity {

    private static final String COLECCION = "setups";

    private RadioGroup rgSetupNumero, rgEstadoPista;
    private EditText etClima, etCorona, etPresionFrio, etPresionCaliente;
    private EditText etNeumaticos, etAlturaEje, etBarraDelantera, etAlineacion, etNotasSetup;
    private CheckBox cbTensores, cbMejorVuelta;
    private LinearLayout contenedorSetups;
    private String nombrePiloto;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        // Binding de vistas
        Button btnVolver = findViewById(R.id.btnVolverSetup);
        Button btnGuardar = findViewById(R.id.btnGuardarSetup);
        rgSetupNumero = findViewById(R.id.rgSetupNumero);
        rgEstadoPista = findViewById(R.id.rgEstadoPista);
        etClima = findViewById(R.id.etClima);
        etCorona = findViewById(R.id.etCorona);
        etPresionFrio = findViewById(R.id.etPresionFrio);
        etPresionCaliente = findViewById(R.id.etPresionCaliente);
        etNeumaticos = findViewById(R.id.etNeumaticos);
        etAlturaEje = findViewById(R.id.etAlturaEje);
        etBarraDelantera = findViewById(R.id.etBarraDelantera);
        etAlineacion = findViewById(R.id.etAlineacion);
        etNotasSetup = findViewById(R.id.etNotasSetup);
        cbTensores = findViewById(R.id.cbTensores);
        cbMejorVuelta = findViewById(R.id.cbMejorVuelta);
        contenedorSetups = findViewById(R.id.contenedorSetups);

        // Base de datos en la nube (Firestore)
        db = FirebaseFirestore.getInstance();

        // Dato recibido desde MainActivity (pasaje de datos entre activities)
        nombrePiloto = getIntent().getStringExtra("nombrePiloto");

        // Evento: volver
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Evento: guardar setup (tarjeta dinámica + Firestore)
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarSetup();
            }
        });

        // Al abrir la pantalla, trae los setups ya guardados
        cargarSetupsGuardados();
    }

    private void guardarSetup() {
        String corona = etCorona.getText().toString().trim();
        String neumaticos = etNeumaticos.getText().toString().trim();

        // Validación: corona y neumáticos son obligatorios
        if (corona.isEmpty() || neumaticos.isEmpty()) {
            Toast.makeText(this, R.string.error_setup_vacio, Toast.LENGTH_SHORT).show();
            return;
        }

        // Qué setup (1 a 4) y qué estado de pista están seleccionados
        RadioButton rbSetup = findViewById(rgSetupNumero.getCheckedRadioButtonId());
        RadioButton rbPista = findViewById(rgEstadoPista.getCheckedRadioButtonId());

        Map<String, Object> setup = new HashMap<>();
        setup.put("piloto", nombrePiloto != null ? nombrePiloto : "");
        setup.put("numeroSetup", rbSetup.getText().toString());
        setup.put("climaC", etClima.getText().toString().trim());
        setup.put("estadoPista", rbPista.getText().toString());
        setup.put("corona", corona);
        setup.put("neumaticos", neumaticos);
        setup.put("presionFrio", etPresionFrio.getText().toString().trim());
        setup.put("presionCaliente", etPresionCaliente.getText().toString().trim());
        setup.put("alturaEje", etAlturaEje.getText().toString().trim());
        setup.put("barraDelantera", etBarraDelantera.getText().toString().trim());
        setup.put("alineacion", etAlineacion.getText().toString().trim());
        setup.put("tensores", cbTensores.isChecked());
        setup.put("mejorVuelta", cbMejorVuelta.isChecked());
        setup.put("notas", etNotasSetup.getText().toString().trim());
        setup.put("creado", System.currentTimeMillis());

        // 1) Tarjeta en pantalla (la más nueva arriba)
        contenedorSetups.addView(crearTarjeta(setup), 0);

        // 2) Guardado en Firestore
        db.collection(COLECCION)
                .add(setup)
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_setup_nube, Toast.LENGTH_LONG).show());

        limpiarFormulario();
    }

    // Lee la colección "setups" (del más nuevo al más viejo) y crea una tarjeta por documento
    private void cargarSetupsGuardados() {
        db.collection(COLECCION)
                .orderBy("creado", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(resultado -> {
                    for (DocumentSnapshot doc : resultado.getDocuments()) {
                        Map<String, Object> datos = doc.getData();
                        if (datos != null) {
                            contenedorSetups.addView(crearTarjeta(datos));
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_setup_cargar, Toast.LENGTH_LONG).show());
    }

    // Arma la tarjeta de un setup (se usa al guardar y al cargar desde Firestore)
    private LinearLayout crearTarjeta(Map<String, Object> s) {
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

        // Encabezado: "Setup usado 2" (+ marca si fue el de la mejor vuelta)
        String encabezado = getString(R.string.label_setup_numero) + " " + texto(s, "numeroSetup");
        if (Boolean.TRUE.equals(s.get("mejorVuelta"))) {
            encabezado += "   " + getString(R.string.badge_mejor_vuelta);
        }
        tarjeta.addView(crearTexto(encabezado, R.color.racing_red, 14, true));

        // Detalles
        tarjeta.addView(crearTexto(
                getString(R.string.label_clima_card) + ": " + texto(s, "climaC") + " °C"
                        + "  •  " + getString(R.string.label_pista_card) + ": " + texto(s, "estadoPista"),
                R.color.text_white, 13, false));

        tarjeta.addView(crearTexto(
                getString(R.string.label_corona) + ": " + texto(s, "corona")
                        + "  •  " + getString(R.string.label_neumaticos) + ": " + texto(s, "neumaticos"),
                R.color.text_white, 13, false));

        tarjeta.addView(crearTexto(
                getString(R.string.label_presion_frio) + ": " + texto(s, "presionFrio")
                        + "  •  " + getString(R.string.label_presion_caliente) + ": " + texto(s, "presionCaliente"),
                R.color.text_white, 13, false));

        tarjeta.addView(crearTexto(
                getString(R.string.label_altura_eje) + ": " + texto(s, "alturaEje")
                        + "  •  " + getString(R.string.label_barra_delantera) + ": " + texto(s, "barraDelantera"),
                R.color.text_white, 13, false));

        String textoTensores = getString(
                Boolean.TRUE.equals(s.get("tensores")) ? R.string.valor_si : R.string.valor_no);
        tarjeta.addView(crearTexto(
                getString(R.string.label_alineacion) + ": " + texto(s, "alineacion")
                        + "  •  " + getString(R.string.check_tensores) + ": " + textoTensores,
                R.color.text_white, 13, false));

        String notas = texto(s, "notas");
        if (!notas.equals("-")) {
            tarjeta.addView(crearTexto(notas, R.color.text_gray, 12, false));
        }

        return tarjeta;
    }

    // Crea un TextView con el estilo de las tarjetas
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

    // Devuelve el valor de un campo como texto, o "-" si falta o está vacío
    private String texto(Map<String, Object> s, String clave) {
        Object v = s.get(clave);
        if (v == null) {
            return "-";
        }
        String t = v.toString().trim();
        return t.isEmpty() ? "-" : t;
    }

    private void limpiarFormulario() {
        etClima.setText("");
        etCorona.setText("");
        etPresionFrio.setText("");
        etPresionCaliente.setText("");
        etNeumaticos.setText("");
        etAlturaEje.setText("");
        etBarraDelantera.setText("");
        etAlineacion.setText("");
        etNotasSetup.setText("");
        cbTensores.setChecked(false);
        cbMejorVuelta.setChecked(false);
        rgEstadoPista.check(R.id.rbPistaSeca);

        // Usa el nombre recibido desde MainActivity; si no llegó, mensaje genérico
        String mensaje = (nombrePiloto != null)
                ? getString(R.string.msg_setup_guardado_piloto, nombrePiloto)
                : getString(R.string.msg_setup_guardado);
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}