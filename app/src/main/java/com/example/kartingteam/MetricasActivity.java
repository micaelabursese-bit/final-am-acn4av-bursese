package com.example.kartingteam;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.List;
import java.util.Locale;

public class MetricasActivity extends AppCompatActivity {

    // Datos de ejemplo: se usan mientras no haya ninguna sesión guardada en Firestore
    private float[] vueltas = {50.87f, 48.78f, 48.5f, 48.3f, 48.6f, 48.2f, 48.0f, 47.95f};
    private float[] tempMotor = {40f, 45f, 47f, 48f, 49f, 48f, 49f, 49f};
    private int[] presiones = {950, 955, 945, 965}; // DI, DD, TI, TD
    private String[] etiquetas = {"V1", "V2", "V3", "V4", "V5", "V6", "V7", "V8"};

    // Presión de neumáticos (gr): ideal 950 por goma, con tolerancia de 10 gr
    private static final int PRESION_IDEAL = 950;
    private static final int PRESION_TOLERANCIA = 10;

    private LinearLayout containerMetrics;
    private Button btnVueltas, btnTemperaturas;
    private TextView tvLabelSesion;
    private float density;
    private boolean tabVueltas = true;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_metricas);
        density = getResources().getDisplayMetrics().density;
        db = FirebaseFirestore.getInstance();

        Button btnVolver = findViewById(R.id.btnVolver);
        Button btnCargar = findViewById(R.id.btnCargarSesion);
        btnVueltas = findViewById(R.id.btnVueltas);
        btnTemperaturas = findViewById(R.id.btnTemperaturas);
        containerMetrics = findViewById(R.id.containerMetrics);
        tvLabelSesion = findViewById(R.id.tvLabelSesion);

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Abre la pantalla para cargar una sesión nueva
        btnCargar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MetricasActivity.this, CargarSesionActivity.class));
            }
        });

        btnVueltas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tabVueltas = true;
                mostrarTabActual();
            }
        });

        btnTemperaturas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tabVueltas = false;
                mostrarTabActual();
            }
        });

        // Primero se muestran los datos de ejemplo; onResume trae los reales
        mostrarTabActual();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarUltimaSesion();
    }

    // Busca en Firestore la sesión más reciente y, si existe, reemplaza los datos
    private void cargarUltimaSesion() {
        db.collection("sesiones")
                .orderBy("creado", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(resultado -> {
                    if (resultado.isEmpty()) {
                        return;
                    }
                    DocumentSnapshot doc = resultado.getDocuments().get(0);

                    float[] v = aFloats((List<?>) doc.get("vueltas"));
                    float[] t = aFloats((List<?>) doc.get("tempMotor"));
                    int[] p = aInts((List<?>) doc.get("presiones"));

                    // Solo se reemplaza si el documento está completo
                    if (v == null || v.length < 2 || t == null || t.length != v.length
                            || p == null || p.length != 4) {
                        return;
                    }
                    vueltas = v;
                    tempMotor = t;
                    presiones = p;

                    etiquetas = new String[v.length];
                    for (int i = 0; i < v.length; i++) {
                        etiquetas[i] = "V" + (i + 1);
                    }

                    String tipo = doc.getString("tipoSesion");
                    String fecha = doc.getString("fecha");
                    if (tipo != null && fecha != null) {
                        tvLabelSesion.setText(getString(R.string.metricas_ultima_sesion)
                                + "  •  " + tipo + "  •  " + fecha);
                    }
                    mostrarTabActual();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.cs_error_cargar, Toast.LENGTH_LONG).show());
    }

    private float[] aFloats(List<?> lista) {
        if (lista == null) return null;
        float[] r = new float[lista.size()];
        for (int i = 0; i < r.length; i++) {
            Object o = lista.get(i);
            if (!(o instanceof Number)) return null;
            r[i] = ((Number) o).floatValue();
        }
        return r;
    }

    private int[] aInts(List<?> lista) {
        if (lista == null) return null;
        int[] r = new int[lista.size()];
        for (int i = 0; i < r.length; i++) {
            Object o = lista.get(i);
            if (!(o instanceof Number)) return null;
            r[i] = ((Number) o).intValue();
        }
        return r;
    }

    private void mostrarTabActual() {
        seleccionarTab(tabVueltas);
        if (tabVueltas) {
            mostrarVueltas();
        } else {
            mostrarTemperaturas();
        }
    }

    // Pinta de naranja la pestaña activa y deja la otra apagada
    private void seleccionarTab(boolean esVueltas) {
        btnVueltas.setBackgroundResource(esVueltas ? R.drawable.bg_button_red : R.drawable.bg_pill_button);
        btnVueltas.setTextColor(ContextCompat.getColor(this, esVueltas ? R.color.text_white : R.color.text_gray));
        btnTemperaturas.setBackgroundResource(esVueltas ? R.drawable.bg_pill_button : R.drawable.bg_button_red);
        btnTemperaturas.setTextColor(ContextCompat.getColor(this, esVueltas ? R.color.text_gray : R.color.text_white));
    }

    private void mostrarVueltas() {
        containerMetrics.removeAllViews();

        LinearLayout fila = crearFila();
        fila.addView(crearTarjetaStat(getString(R.string.metricas_promedio),
                String.format(Locale.US, "%.2f", promedio(vueltas)), R.color.text_white, 8));
        fila.addView(crearTarjetaStat(getString(R.string.metricas_mejor),
                String.format(Locale.US, "%.2f", minimo(vueltas)), R.color.racing_red, 8));
        fila.addView(crearTarjetaStat(getString(R.string.label_consistencia),
                getString(R.string.val_consistencia), R.color.accent_blue, 0));
        containerMetrics.addView(fila);

        containerMetrics.addView(crearTarjetaGrafico(
                getString(R.string.metricas_chart_vueltas), vueltas, "%.2f"));
    }

    private void mostrarTemperaturas() {
        containerMetrics.removeAllViews();

        LinearLayout fila = crearFila();
        fila.addView(crearTarjetaStat(getString(R.string.metricas_prom_motor),
                String.format(Locale.US, "%.1f°", promedio(tempMotor)), R.color.text_white, 8));
        fila.addView(crearTarjetaStat(getString(R.string.metricas_min),
                String.format(Locale.US, "%.0f°", minimo(tempMotor)), R.color.accent_blue, 8));
        fila.addView(crearTarjetaStat(getString(R.string.metricas_max),
                String.format(Locale.US, "%.0f°", maximo(tempMotor)), R.color.racing_red, 0));
        containerMetrics.addView(fila);

        containerMetrics.addView(crearTarjetaGrafico(
                getString(R.string.metricas_chart_motor), tempMotor, "%.0f°"));

        // Presión de neumáticos (azul = dentro del ideal, naranja = fuera de rango)
        TextView tvTitulo = new TextView(this);
        tvTitulo.setText(R.string.metricas_neumaticos);
        tvTitulo.setAllCaps(true);
        tvTitulo.setLetterSpacing(0.15f);
        tvTitulo.setTextSize(11f);
        tvTitulo.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        tvTitulo.setPadding(0, dp(4), 0, dp(10));
        containerMetrics.addView(tvTitulo);

        LinearLayout fila1 = crearFila();
        fila1.addView(crearTarjetaPresion(getString(R.string.tire_del_izq), presiones[0], 8));
        fila1.addView(crearTarjetaPresion(getString(R.string.tire_del_der), presiones[1], 0));
        containerMetrics.addView(fila1);

        LinearLayout fila2 = crearFila();
        fila2.addView(crearTarjetaPresion(getString(R.string.tire_tras_izq), presiones[2], 8));
        fila2.addView(crearTarjetaPresion(getString(R.string.tire_tras_der), presiones[3], 0));
        containerMetrics.addView(fila2);
    }

    // Tarjeta de presión: azul si está dentro de la tolerancia del ideal, naranja si no
    private View crearTarjetaPresion(String label, int presion, int margenFinalDp) {
        boolean dentroDelIdeal = Math.abs(presion - PRESION_IDEAL) <= PRESION_TOLERANCIA;
        int color = dentroDelIdeal ? R.color.accent_blue : R.color.racing_red;
        return crearTarjetaStat(label, presion + " gr", color, margenFinalDp);
    }

    // Fila horizontal para acomodar tarjetas una al lado de la otra
    private LinearLayout crearFila() {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setBaselineAligned(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));
        fila.setLayoutParams(params);
        return fila;
    }

    // Tarjeta con número grande y etiqueta en mayúsculas
    private View crearTarjetaStat(String label, String valor, int colorRes, int margenFinalDp) {
        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setBackgroundResource(R.drawable.bg_card);
        tarjeta.setPadding(dp(14), dp(14), dp(14), dp(14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMarginEnd(dp(margenFinalDp));
        tarjeta.setLayoutParams(params);

        TextView tvValor = new TextView(this);
        tvValor.setText(valor);
        tvValor.setTextColor(ContextCompat.getColor(this, colorRes));
        tvValor.setTextSize(26f);
        tvValor.setIncludeFontPadding(false);
        Typeface condensada = ResourcesCompat.getFont(this, R.font.barlow_condensed_extrabold_italic);
        if (condensada != null) {
            tvValor.setTypeface(condensada);
        }

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setAllCaps(true);
        tvLabel.setLetterSpacing(0.15f);
        tvLabel.setTextSize(10f);
        tvLabel.setTextColor(ContextCompat.getColor(this, R.color.text_gray));
        tvLabel.setPadding(0, dp(4), 0, 0);
        Typeface media = ResourcesCompat.getFont(this, R.font.barlow_medium);
        if (media != null) {
            tvLabel.setTypeface(media);
        }

        tarjeta.addView(tvValor);
        tarjeta.addView(tvLabel);
        return tarjeta;
    }

    // Tarjeta ancha con título y gráfico de línea
    private View crearTarjetaGrafico(String titulo, float[] valores, String formato) {
        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setBackgroundResource(R.drawable.bg_card);
        tarjeta.setPadding(dp(16), dp(16), dp(16), dp(12));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(12));
        tarjeta.setLayoutParams(params);

        TextView tvTitulo = new TextView(this);
        tvTitulo.setText(titulo);
        tvTitulo.setAllCaps(true);
        tvTitulo.setLetterSpacing(0.05f);
        tvTitulo.setTextSize(16f);
        tvTitulo.setTextColor(ContextCompat.getColor(this, R.color.text_white));
        Typeface negrita = ResourcesCompat.getFont(this, R.font.barlow_condensed_bold);
        if (negrita != null) {
            tvTitulo.setTypeface(negrita);
        }

        LineChartView grafico = new LineChartView(this);
        grafico.setDatos(valores, etiquetas, formato, ContextCompat.getColor(this, R.color.racing_red));
        LinearLayout.LayoutParams paramsGrafico = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(210));
        paramsGrafico.setMargins(0, dp(12), 0, 0);
        grafico.setLayoutParams(paramsGrafico);

        tarjeta.addView(tvTitulo);
        tarjeta.addView(grafico);
        return tarjeta;
    }

    private float promedio(float[] v) {
        float suma = 0;
        for (float x : v) suma += x;
        return suma / v.length;
    }

    private float minimo(float[] v) {
        float m = v[0];
        for (float x : v) m = Math.min(m, x);
        return m;
    }

    private float maximo(float[] v) {
        float m = v[0];
        for (float x : v) m = Math.max(m, x);
        return m;
    }

    private int dp(int valor) {
        return (int) (valor * density);
    }
}