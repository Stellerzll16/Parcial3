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
import com.tuapp.gastosvehiculo.adapters.VehiculoAdapter;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Vehiculo;

import java.util.List;

public class VehiculosActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private VehiculoAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehiculos);

        db           = DatabaseHelper.getInstance(this);
        recyclerView = findViewById(R.id.recycler_vehiculos);
        tvVacio      = findViewById(R.id.tv_vacio);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.slide_up));

        FloatingActionButton fab = findViewById(R.id.fab_agregar_vehiculo);
        fab.setOnClickListener(v -> {
            startActivity(new Intent(this, AgregarVehiculoActivity.class));
            overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        cargarVehiculos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarVehiculos();
    }

    private void cargarVehiculos() {
        List<Vehiculo> lista = db.obtenerVehiculos();

        if (lista.isEmpty()) {
            tvVacio.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvVacio.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new VehiculoAdapter(lista,
                    vehiculo -> {
                        Intent intent = new Intent(this, HistorialActivity.class);
                        intent.putExtra("vehiculo_id", vehiculo.getId());
                        intent.putExtra("vehiculo_nombre", vehiculo.getNombre());
                        startActivity(intent);
                        overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
                    },
                    vehiculo -> new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Eliminar vehículo")
                            .setMessage("¿Eliminar " + vehiculo.getNombre() +
                                    " y todos sus gastos?")
                            .setPositiveButton("Eliminar", (d, w) -> {
                                db.eliminarVehiculo(vehiculo.getId());
                                cargarVehiculos();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show()
            );
            recyclerView.setAdapter(adapter);
        }
    }
}