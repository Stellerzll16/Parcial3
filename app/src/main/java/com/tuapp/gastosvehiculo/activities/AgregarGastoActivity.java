package com.tuapp.gastosvehiculo.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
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
    private MaterialAutoCompleteTextView spinnerVehiculo, spinnerCategoria;
    private DatabaseHelper db;
    private List<Vehiculo> vehiculos;
    private Calendar calendario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_gasto);

        db               = DatabaseHelper.getInstance(this);
        etMonto          = findViewById(R.id.et_monto);
        etFecha          = findViewById(R.id.et_fecha);
        etNotas          = findViewById(R.id.et_notas);
        etKilometraje    = findViewById(R.id.et_kilometraje);
        spinnerVehiculo  = findViewById(R.id.spinner_vehiculo);
        spinnerCategoria = findViewById(R.id.spinner_categoria);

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

        String[] nombresVehiculos = new String[vehiculos.size()];
        for (int i = 0; i < vehiculos.size(); i++) {
            nombresVehiculos[i] = vehiculos.get(i).getEmoji() +
                    " " + vehiculos.get(i).getNombre();
        }

        ArrayAdapter<String> vehAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, nombresVehiculos);
        spinnerVehiculo.setAdapter(vehAdapter);
        spinnerVehiculo.setText(nombresVehiculos[0], false);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Gasto.CATEGORIAS);
        spinnerCategoria.setAdapter(catAdapter);
        spinnerCategoria.setText(Gasto.CAT_GASOLINA, false);

        int preselId = getIntent().getIntExtra("vehiculo_id", -1);
        if (preselId != -1) {
            for (int i = 0; i < vehiculos.size(); i++) {
                if (vehiculos.get(i).getId() == preselId) {
                    spinnerVehiculo.setText(nombresVehiculos[i], false);
                    break;
                }
            }
        }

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

        String vehTexto = spinnerVehiculo.getText().toString();
        int vehIndex = 0;
        for (int i = 0; i < vehiculos.size(); i++) {
            String nombre = vehiculos.get(i).getEmoji() + " " +
                    vehiculos.get(i).getNombre();
            if (nombre.equals(vehTexto)) { vehIndex = i; break; }
        }
        int vehiculoId = vehiculos.get(vehIndex).getId();

        String fecha    = etFecha.getText() != null ?
                etFecha.getText().toString().trim() : "";
        String categoria = spinnerCategoria.getText().toString();
        String notas    = etNotas.getText() != null ?
                etNotas.getText().toString().trim() : "";
        String kmStr    = etKilometraje.getText() != null ?
                etKilometraje.getText().toString().trim() : "0";

        int km = 0;
        try { km = Integer.parseInt(kmStr); } catch (NumberFormatException ignored) {}

        Gasto g = new Gasto(vehiculoId, categoria, monto, fecha, notas, km);
        long id = db.insertarGasto(g);

        if (id > 0) {
            Toast.makeText(this, "Gasto guardado ✓", Toast.LENGTH_SHORT).show();
            finish();
            overridePendingTransition(android.R.anim.fade_in, R.anim.slide_up);
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}