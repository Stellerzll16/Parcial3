package com.tuapp.gastosvehiculo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Gasto;
import com.tuapp.gastosvehiculo.models.Vehiculo;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvTotalMes, tvVehiculoNombre, tvUltimoGasto, tvSaludo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db               = DatabaseHelper.getInstance(this);
        tvTotalMes       = findViewById(R.id.tv_total_mes);
        tvVehiculoNombre = findViewById(R.id.tv_vehiculo_nombre);
        tvUltimoGasto    = findViewById(R.id.tv_ultimo_gasto);
        tvSaludo         = findViewById(R.id.tv_saludo);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_vehiculos) {
                startActivity(new Intent(this, VehiculosActivity.class));
                overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
                return true;
            } else if (id == R.id.nav_historial) {
                startActivity(new Intent(this, HistorialActivity.class));
                overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
                return true;
            } else if (id == R.id.nav_estadisticas) {
                startActivity(new Intent(this, EstadisticasActivity.class));
                overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
                return true;
            }
            return false;
        });

        FloatingActionButton fab = findViewById(R.id.fab_agregar);
        fab.setOnClickListener(v -> {
            startActivity(new Intent(this, AgregarGastoActivity.class));
            overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
        });

        findViewById(R.id.btn_ir_vehiculos).setOnClickListener(v -> {
            startActivity(new Intent(this, VehiculosActivity.class));
            overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
        });

        findViewById(R.id.btn_ir_historial).setOnClickListener(v -> {
            startActivity(new Intent(this, HistorialActivity.class));
            overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
        });

        cargarResumen();
        animarEntrada();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarResumen();
    }

    private void cargarResumen() {
        int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hora < 12)      tvSaludo.setText("¡Buenos días! 🌅");
        else if (hora < 18) tvSaludo.setText("¡Buenas tardes! ☀️");
        else                tvSaludo.setText("¡Buenas noches! 🌙");

        List<Vehiculo> vehiculos = db.obtenerVehiculos();
        if (vehiculos.isEmpty()) {
            tvVehiculoNombre.setText("Sin vehículos registrados");
            tvTotalMes.setText("$0");
            tvUltimoGasto.setText("—");
            return;
        }

        Vehiculo principal = vehiculos.get(0);
        tvVehiculoNombre.setText(principal.getEmoji() + " " + principal.getNombre());

        String mesActual = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(new Date());
        double total = db.obtenerTotalMes(principal.getId(), mesActual);
        tvTotalMes.setText(String.format("$%,.0f", total));

        List<Gasto> gastos = db.obtenerGastosPorVehiculo(principal.getId());
        if (!gastos.isEmpty()) {
            Gasto ultimo = gastos.get(0);
            tvUltimoGasto.setText(ultimo.getEmojiCategoria() + " " +
                    ultimo.getCategoria() + " — " + ultimo.getMontoFormateado());
        } else {
            tvUltimoGasto.setText("Sin gastos aún");
        }
    }

    private void animarEntrada() {
        Animation slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);
        findViewById(R.id.card_resumen).startAnimation(slideDown);
    }
}