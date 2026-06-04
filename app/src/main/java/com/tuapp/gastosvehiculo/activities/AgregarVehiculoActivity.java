package com.tuapp.gastosvehiculo.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Vehiculo;

public class AgregarVehiculoActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etPlaca, etColor, etMarca, etModelo;
    private MaterialAutoCompleteTextView spinnerTipo;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_vehiculo);

        db          = DatabaseHelper.getInstance(this);
        etNombre    = findViewById(R.id.et_nombre);
        etPlaca     = findViewById(R.id.et_placa);
        etColor     = findViewById(R.id.et_color);
        etMarca     = findViewById(R.id.et_marca);
        etModelo    = findViewById(R.id.et_modelo);
        spinnerTipo = findViewById(R.id.spinner_tipo);

        String[] tipos = {"Carro", "Moto"};
        ArrayAdapter<String> tipoAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, tipos);
        spinnerTipo.setAdapter(tipoAdapter);
        spinnerTipo.setText("Carro", false);

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarVehiculo());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void guardarVehiculo() {
        String nombre = etNombre.getText() != null ?
                etNombre.getText().toString().trim() : "";
        String tipo   = spinnerTipo.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre es obligatorio");
            return;
        }

        Vehiculo v = new Vehiculo(
                nombre,
                etPlaca.getText()  != null ? etPlaca.getText().toString().trim()  : "",
                tipo,
                etColor.getText()  != null ? etColor.getText().toString().trim()  : "",
                etMarca.getText()  != null ? etMarca.getText().toString().trim()  : "",
                etModelo.getText() != null ? etModelo.getText().toString().trim() : ""
        );

        long id = db.insertarVehiculo(v);
        if (id > 0) {
            Toast.makeText(this, tipo + " guardado ✓", Toast.LENGTH_SHORT).show();
            finish();
            overridePendingTransition(android.R.anim.fade_in, R.anim.slide_up);
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}