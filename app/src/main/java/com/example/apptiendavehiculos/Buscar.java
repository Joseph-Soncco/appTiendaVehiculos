package com.example.apptiendavehiculos;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class Buscar extends AppCompatActivity {

    EditText edtBuscar;
    Button btnBuscar, btnEliminar;
    LinearLayout layoutResultado;
    TextView txtMarca, txtModelo, txtColor, txtPrecio, txtPlaca;

    RequestQueue requestQueue;

    // 🔹 Tu API base
    private final String URL = "http://192.168.18.26:3000/vehiculos/";

    int idVehiculo = -1; // Guardar ID del vehículo encontrado (para eliminar)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar);

        // Inicializar vistas
        edtBuscar = findViewById(R.id.edtBuscar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnEliminar = findViewById(R.id.btnEliminar);
        layoutResultado = findViewById(R.id.layoutResultado);

        txtMarca = findViewById(R.id.txtMarca);
        txtModelo = findViewById(R.id.txtModelo);
        txtColor = findViewById(R.id.txtColor);
        txtPrecio = findViewById(R.id.txtPrecio);
        txtPlaca = findViewById(R.id.txtPlaca);

        requestQueue = Volley.newRequestQueue(this);

        // Acción buscar
        btnBuscar.setOnClickListener(v -> buscarVehiculo());

        // Acción eliminar
        btnEliminar.setOnClickListener(v -> {
            if (idVehiculo != -1) {
                eliminarVehiculo(idVehiculo);
            } else {
                Toast.makeText(this, "Debe buscar un vehículo primero", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buscarVehiculo() {
        String placa = edtBuscar.getText().toString().trim();

        if (placa.isEmpty()) {
            Toast.makeText(this, "Ingrese una placa", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = URL + placa;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        // Guardar ID
                        idVehiculo = response.getInt("id");

                        // Mostrar datos en TextView
                        txtMarca.setText("Marca: " + response.getString("marca"));
                        txtModelo.setText("Modelo: " + response.getString("modelo"));
                        txtColor.setText("Color: " + response.getString("color"));
                        txtPrecio.setText("Precio: $" + response.getDouble("precio"));
                        txtPlaca.setText("Placa: " + response.getString("placa"));

                        layoutResultado.setVisibility(View.VISIBLE);

                    } catch (Exception e) {
                        Log.e("Error parseo:", e.toString());
                        Toast.makeText(this, "Error procesando datos", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Vehículo no encontrado", Toast.LENGTH_SHORT).show();
                    layoutResultado.setVisibility(View.GONE);
                    idVehiculo = -1;
                }
        );

        requestQueue.add(request);
    }

    private void eliminarVehiculo(int id) {
        String url = URL + id;

        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(this, "Vehículo eliminado correctamente", Toast.LENGTH_SHORT).show();
                    layoutResultado.setVisibility(View.GONE);
                    edtBuscar.setText("");
                    idVehiculo = -1;
                },
                error -> {
                    Log.e("Error delete:", error.toString());
                    Toast.makeText(this, "Error eliminando vehículo", Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(request);
    }
}
