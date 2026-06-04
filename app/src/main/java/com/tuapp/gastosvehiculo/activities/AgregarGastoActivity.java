package com.tuapp.gastosvehiculo.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Gasto;
import com.tuapp.gastosvehiculo.models.Vehiculo;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AgregarGastoActivity extends AppCompatActivity {

    private TextInputEditText etMonto, etFecha, etNotas, etKilometraje;
    private TextView tvVehiculoSeleccionado, tvCategoriaSeleccionada;
    private DatabaseHelper db;
    private List<Vehiculo> vehiculos;
    private Calendar calendario;
    private int vehiculoIndex = 0;
    private String categoriaSeleccionada = Gasto.CAT_GASOLINA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_gasto);

        db                      = DatabaseHelper.getInstance(this);
        etMonto                 = findViewById(R.id.et_monto);
        etFecha                 = findViewById(R.id.et_fecha);
        etNotas                 = findViewById(R.id.et_notas);
        etKilometraje           = findViewById(R.id.et_kilometraje);
        tvVehiculoSeleccionado  = findViewById(R.id.tv_vehiculo_seleccionado);
        tvCategoriaSeleccionada = findViewById(R.id.tv_categoria_seleccionada);

        calendario = Calendar.getInstance();
        actualizarFecha();
        etFecha.setOnClickListener(v -> mostrarDatePicker());
        etFecha.setFocusable(false);

        vehiculos = db.obtenerVehiculos();
        if (vehiculos.isEmpty()) {
            Toast.makeText(this, "Primero agrega un vehículo",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Mostrar primer vehículo por defecto
        tvVehiculoSeleccionado.setText(
                vehiculos.get(0).getEmoji() + " " + vehiculos.get(0).getNombre());

        // Si viene con vehiculo_id preseleccionado
        int preselId = getIntent().getIntExtra("vehiculo_id", -1);
        if (preselId != -1) {
            for (int i = 0; i < vehiculos.size(); i++) {
                if (vehiculos.get(i).getId() == preselId) {
                    vehiculoIndex = i;
                    tvVehiculoSeleccionado.setText(
                            vehiculos.get(i).getEmoji() + " " + vehiculos.get(i).getNombre());
                    break;
                }
            }
        }

        // Categoría por defecto
        tvCategoriaSeleccionada.setText("⛽ " + Gasto.CAT_GASOLINA);

        // Selector vehículo
        findViewById(R.id.btn_seleccionar_vehiculo).setOnClickListener(v -> {
            String[] nombres = new String[vehiculos.size()];
            for (int i = 0; i < vehiculos.size(); i++) {
                nombres[i] = vehiculos.get(i).getEmoji() + " " + vehiculos.get(i).getNombre();
            }
            new AlertDialog.Builder(this)
                    .setTitle("Selecciona el vehículo")
                    .setItems(nombres, (dialog, which) -> {
                        vehiculoIndex = which;
                        tvVehiculoSeleccionado.setText(nombres[which]);
                    })
                    .show();
        });

        // Selector categoría
        findViewById(R.id.btn_seleccionar_categoria).setOnClickListener(v -> {
            String[] categoriasConEmoji = new String[Gasto.CATEGORIAS.length];
            for (int i = 0; i < Gasto.CATEGORIAS.length; i++) {
                Gasto temp = new Gasto();
                temp.setCategoria(Gasto.CATEGORIAS[i]);
                categoriasConEmoji[i] = temp.getEmojiCategoria() + " " + Gasto.CATEGORIAS[i];
            }
            new AlertDialog.Builder(this)
                    .setTitle("Selecciona la categoría")
                    .setItems(categoriasConEmoji, (dialog, which) -> {
                        categoriaSeleccionada = Gasto.CATEGORIAS[which];
                        tvCategoriaSeleccionada.setText(categoriasConEmoji[which]);
                    })
                    .show();
        });

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarGasto());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void mostrarDatePicker() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            calendario.set(year, month, day);
            actualizarFecha();
        },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void actualizarFecha() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        etFecha.setText(sdf.format(calendario.getTime()));
    }

    private void guardarGasto() {
        String montoStr = etMonto.getText() != null ?
                etMonto.getText().toString().trim() : "";

        if (TextUtils.isEmpty(montoStr)) {
            etMonto.setError("Ingresa el monto");
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(montoStr);
        } catch (NumberFormatException e) {
            etMonto.setError("Monto inválido");
            return;
        }

        int vehiculoId = vehiculos.get(vehiculoIndex).getId();
        String fecha   = etFecha.getText() != null ?
                etFecha.getText().toString().trim() : "";
        String notas   = etNotas.getText() != null ?
                etNotas.getText().toString().trim() : "";
        String kmStr   = etKilometraje.getText() != null ?
                etKilometraje.getText().toString().trim() : "0";

        int km = 0;
        try { km = Integer.parseInt(kmStr); } catch (NumberFormatException ignored) {}

        Gasto g = new Gasto(vehiculoId, categoriaSeleccionada, monto, fecha, notas, km);
        long id = db.insertarGasto(g);

        if (id > 0) {
            Toast.makeText(this, "Gasto guardado ✓", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}