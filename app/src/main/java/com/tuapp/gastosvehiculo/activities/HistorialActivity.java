package com.tuapp.gastosvehiculo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.adapters.GastoAdapter;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Gasto;

import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private GastoAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvVacio, tvTitulo;
    private int vehiculoId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        db           = DatabaseHelper.getInstance(this);
        recyclerView = findViewById(R.id.recycler_gastos);
        tvVacio      = findViewById(R.id.tv_vacio);
        tvTitulo     = findViewById(R.id.tv_titulo);

        vehiculoId = getIntent().getIntExtra("vehiculo_id", -1);
        String vehiculoNombre = getIntent().getStringExtra("vehiculo_nombre");

        if (vehiculoNombre != null) {
            tvTitulo.setText("📋 " + vehiculoNombre);
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.slide_up));

        FloatingActionButton fab = findViewById(R.id.fab_agregar_gasto);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AgregarGastoActivity.class);
            if (vehiculoId != -1) intent.putExtra("vehiculo_id", vehiculoId);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        cargarGastos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarGastos();
    }

    private void cargarGastos() {
        List<Gasto> lista;
        if (vehiculoId != -1) {
            lista = db.obtenerGastosPorVehiculo(vehiculoId);
        } else {
            lista = db.obtenerTodosGastos();
        }

        if (lista.isEmpty()) {
            tvVacio.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvVacio.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new GastoAdapter(lista,
                    gasto -> new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Eliminar gasto")
                            .setMessage("¿Eliminar este gasto de " +
                                    gasto.getMontoFormateado() + "?")
                            .setPositiveButton("Eliminar", (d, w) -> {
                                db.eliminarGasto(gasto.getId());
                                cargarGastos();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show()
            );
            recyclerView.setAdapter(adapter);
        }
    }
}