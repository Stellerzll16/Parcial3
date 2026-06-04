package com.tuapp.gastosvehiculo.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.database.DatabaseHelper;
import com.tuapp.gastosvehiculo.models.Vehiculo;

public class AgregarVehiculoActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etPlaca, etColor, etMarca, etModelo;
    private TextView tvTipoSeleccionado;
    private DatabaseHelper db;
    private String tipoSeleccionado = "Carro";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_vehiculo);

        db                  = DatabaseHelper.getInstance(this);
        etNombre            = findViewById(R.id.et_nombre);
        etPlaca             = findViewById(R.id.et_placa);
        etColor             = findViewById(R.id.et_color);
        etMarca             = findViewById(R.id.et_marca);
        etModelo            = findViewById(R.id.et_modelo);
        tvTipoSeleccionado  = findViewById(R.id.tv_tipo_seleccionado);

        tvTipoSeleccionado.setText("🚗 Carro");

        // Abrir dialogo al tocar el selector de tipo
        findViewById(R.id.btn_seleccionar_tipo).setOnClickListener(v -> {
            String[] tipos = {"🚗 Carro", "🏍️ Moto"};
            new AlertDialog.Builder(this)
                    .setTitle("Selecciona el tipo de vehículo")
                    .setItems(tipos, (dialog, which) -> {
                        if (which == 0) {
                            tipoSeleccionado = "Carro";
                            tvTipoSeleccionado.setText("🚗 Carro");
                        } else {
                            tipoSeleccionado = "Moto";
                            tvTipoSeleccionado.setText("🏍️ Moto");
                        }
                    })
                    .show();
        });

        findViewById(R.id.btn_guardar).setOnClickListener(v -> guardarVehiculo());
        findViewById(R.id.btn_cancelar).setOnClickListener(v -> finish());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void guardarVehiculo() {
        String nombre = etNombre.getText() != null ?
                etNombre.getText().toString().trim() : "";

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre es obligatorio");
            return;
        }

        Vehiculo v = new Vehiculo(
                nombre,
                etPlaca.getText()  != null ? etPlaca.getText().toString().trim()  : "",
                tipoSeleccionado,
                etColor.getText()  != null ? etColor.getText().toString().trim()  : "",
                etMarca.getText()  != null ? etMarca.getText().toString().trim()  : "",
                etModelo.getText() != null ? etModelo.getText().toString().trim() : ""
        );

        long id = db.insertarVehiculo(v);
        if (id > 0) {
            Toast.makeText(this, tipoSeleccionado + " guardado ✓",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }
}