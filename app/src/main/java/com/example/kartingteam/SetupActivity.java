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

    private RadioGroup rgSetupNumero;
    private EditText etCorona, etPresionFrio, etPresionCaliente;
    private EditText etNeumaticos, etAlturaEje, etNotasSetup;
    private CheckBox cbTensores;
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
        etCorona = findViewById(R.id.etCorona);
        etPresionFrio = findViewById(R.id.etPresionFrio);
        etPresionCaliente = findViewById(R.id.etPresionCaliente);
        etNeumaticos = findViewById(R.id.etNeumaticos);
        etAlturaEje = findViewById(R.id.etAlturaEje);
        etNotasSetup = findViewById(R.id.etNotasSetup);
        cbTensores = findViewById(R.id.cbTensores);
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

        // Qué setup (1 a 4) está seleccionado
        RadioButton rbSeleccionado = findViewById(rgSetupNumero.getCheckedRadioButtonId());
        String numeroSetup = rbSeleccionado.getText().toString();

        String presionFrio = etPresionFrio.getText().toString().trim();
        String presionCaliente = etPresionCaliente.getText().toString().trim();
        String alturaEje = etAlturaEje.getText().toString().trim();
        boolean tensores = cbTensores.isChecked();
        String notas = etNotasSetup.getText().toString().trim();

        // 1) Tarjeta en pantalla (la más nueva arriba)
        contenedorSetups.addView(
                crearTarjeta(numeroSetup, corona, neumaticos, presionFrio,
                        presionCaliente, alturaEje, tensores, notas), 0);

        // 2) Guardado en Firestore
        Map<String, Object> setup = new HashMap<>();
        setup.put("piloto", nombrePiloto != null ? nombrePiloto : "");
        setup.put("numeroSetup", numeroSetup);
        setup.put("corona", corona);
        setup.put("neumaticos", neumaticos);
        setup.put("presionFrio", presionFrio);
        setup.put("presionCaliente", presionCaliente);
        setup.put("alturaEje", alturaEje);
        setup.put("tensores", tensores);
        setup.put("notas", notas);
        setup.put("creado", System.currentTimeMillis());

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
                        contenedorSetups.addView(crearTarjeta(
                                doc.getString("numeroSetup"),
                                doc.getString("corona"),
                                doc.getString("neumaticos"),
                                doc.getString("presionFrio"),
                                doc.getString("presionCaliente"),
                                doc.getString("alturaEje"),
                                Boolean.TRUE.equals(doc.getBoolean("tensores")),
                                doc.getString("notas")));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_setup_cargar, Toast.LENGTH_LONG).show());
    }

    // Arma la tarjeta de un setup (se usa al guardar y al cargar desde Firestore)
    private LinearLayout crearTarjeta(String numeroSetup, String corona, String neumaticos,
                                      String presionFrio, String presionCaliente,
                                      String alturaEje, boolean tensores, String notas) {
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

        // Encabezado: "Setup usado 2"
        tarjeta.addView(crearTexto(
                getString(R.string.label_setup_numero) + " " + valor(numeroSetup),
                R.color.racing_red, 14, true));

        // Detalles
        tarjeta.addView(crearTexto(
                getString(R.string.label_corona) + ": " + valor(corona)
                        + "  •  " + getString(R.string.label_neumaticos) + ": " + valor(neumaticos),
                R.color.text_white, 13, false));

        tarjeta.addView(crearTexto(
                getString(R.string.label_presion_frio) + ": " + valor(presionFrio)
                        + "  •  " + getString(R.string.label_presion_caliente) + ": " + valor(presionCaliente),
                R.color.text_white, 13, false));

        String textoTensores = getString(tensores ? R.string.valor_si : R.string.valor_no);
        tarjeta.addView(crearTexto(
                getString(R.string.label_altura_eje) + ": " + valor(alturaEje)
                        + "  •  " + getString(R.string.check_tensores) + ": " + textoTensores,
                R.color.text_white, 13, false));

        if (notas != null && !notas.isEmpty()) {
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

    // Devuelve el texto, o "-" si está vacío o es nulo
    private String valor(String t) {
        return (t == null || t.trim().isEmpty()) ? "-" : t.trim();
    }

    private void limpiarFormulario() {
        etCorona.setText("");
        etPresionFrio.setText("");
        etPresionCaliente.setText("");
        etNeumaticos.setText("");
        etAlturaEje.setText("");
        etNotasSetup.setText("");
        cbTensores.setChecked(false);

        // Usa el nombre recibido desde MainActivity; si no llegó, mensaje genérico
        String mensaje = (nombrePiloto != null)
                ? getString(R.string.msg_setup_guardado_piloto, nombrePiloto)
                : getString(R.string.msg_setup_guardado);
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}