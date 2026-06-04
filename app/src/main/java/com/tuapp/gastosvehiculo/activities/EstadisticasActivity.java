package com.tuapp.gastosvehiculo.activities;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Gasto;
import com.tuapp.gastosvehiculo.models.Vehiculo;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EstadisticasActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private PieChart pieChart;
    private TextView tvTotalGeneral, tvMesMayorGasto, tvCategoriaMayor;
    private TextView tvVehiculoSeleccionado;
    private List<Vehiculo> vehiculos;
    private int vehiculoIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estadisticas);

        db                     = DatabaseHelper.getInstance(this);
        pieChart               = findViewById(R.id.pie_chart);
        tvTotalGeneral         = findViewById(R.id.tv_total_general);
        tvMesMayorGasto        = findViewById(R.id.tv_mes_mayor);
        tvCategoriaMayor       = findViewById(R.id.tv_categoria_mayor);
        tvVehiculoSeleccionado = findViewById(R.id.tv_vehiculo_seleccionado);

        vehiculos = db.obtenerVehiculos();

        if (!vehiculos.isEmpty()) {
            tvVehiculoSeleccionado.setText(
                    vehiculos.get(0).getEmoji() + " " + vehiculos.get(0).getNombre());
            cargarEstadisticas(vehiculos.get(0).getId());
        }

        // Selector de vehículo con AlertDialog
        findViewById(R.id.btn_seleccionar_vehiculo).setOnClickListener(v -> {
            if (vehiculos.isEmpty()) return;
            String[] nombres = new String[vehiculos.size()];
            for (int i = 0; i < vehiculos.size(); i++) {
                nombres[i] = vehiculos.get(i).getEmoji() + " " +
                        vehiculos.get(i).getNombre();
            }
            new AlertDialog.Builder(this)
                    .setTitle("Selecciona el vehículo")
                    .setItems(nombres, (dialog, which) -> {
                        vehiculoIndex = which;
                        tvVehiculoSeleccionado.setText(nombres[which]);
                        cargarEstadisticas(vehiculos.get(which).getId());
                    })
                    .show();
        });

        configurarPieChart();
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.card_chart).startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.slide_up));
    }

    private void configurarPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.parseColor("#1A1A1A"));
        pieChart.setHoleRadius(55f);
        pieChart.setTransparentCircleRadius(60f);
        pieChart.setTransparentCircleColor(Color.parseColor("#222222"));
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Gastos\npor categoría");
        pieChart.setCenterTextColor(Color.WHITE);
        pieChart.setCenterTextSize(13f);
        pieChart.getLegend().setTextColor(Color.WHITE);
        pieChart.getLegend().setTextSize(11f);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setEntryLabelTextSize(10f);
    }

    private void cargarEstadisticas(int vehiculoId) {
        List<PieEntry> entradas = new ArrayList<>();
        double totalGeneral   = 0;
        String categoriaMayor = "";
        double maxCategoria   = 0;

        for (String cat : Gasto.CATEGORIAS) {
            double total = db.obtenerTotalPorCategoria(vehiculoId, cat);
            if (total > 0) {
                entradas.add(new PieEntry((float) total, cat));
                totalGeneral += total;
                if (total > maxCategoria) {
                    maxCategoria   = total;
                    categoriaMayor = cat;
                }
            }
        }

        tvTotalGeneral.setText(String.format("$%,.0f", totalGeneral));
        tvCategoriaMayor.setText(categoriaMayor.isEmpty() ? "—" : categoriaMayor);

        String mesActual = new SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(new Date());
        double totalMes = db.obtenerTotalMes(vehiculoId, mesActual);
        tvMesMayorGasto.setText(String.format("$%,.0f", totalMes));

        if (!entradas.isEmpty()) {
            int[] colores = {
                    0xFFFF6B00, 0xFFFFD700, 0xFF00BCD4, 0xFFF44336,
                    0xFF4CAF50, 0xFF9C27B0, 0xFF2196F3, 0xFF607D8B,
                    0xFF009688, 0xFFE91E63, 0xFF3F51B5, 0xFFFF9800
            };
            List<Integer> colorList = new ArrayList<>();
            for (int c : colores) colorList.add(c);

            PieDataSet dataSet = new PieDataSet(entradas, "");
            dataSet.setColors(colorList);
            dataSet.setValueTextColor(Color.WHITE);
            dataSet.setValueTextSize(11f);
            dataSet.setSliceSpace(3f);

            PieData data = new PieData(dataSet);
            pieChart.setData(data);
            pieChart.invalidate();
            pieChart.animateY(800);
        } else {
            pieChart.clear();
            pieChart.setCenterText("Sin datos");
            pieChart.invalidate();
        }
    }
}