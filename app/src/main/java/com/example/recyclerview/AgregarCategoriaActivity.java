package com.example.recyclerview;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

/** Formulario para guardar una categoría nueva en la tabla categorias. */
public class AgregarCategoriaActivity extends AppCompatActivity {

    TextInputEditText etNombreCategoria;
    Button btnGuardarCategoria;
    BaseDatos baseDatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar_categoria);

        baseDatos = new BaseDatos(this);
        etNombreCategoria = findViewById(R.id.etNombreCategoria);
        btnGuardarCategoria = findViewById(R.id.btnGuardarCategoria);

        btnGuardarCategoria.setOnClickListener(v -> guardarCategoria());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void guardarCategoria() {
        String nombre = String.valueOf(etNombreCategoria.getText()).trim();   // quita espacios sobrantes
        if (nombre.isEmpty()) {
            etNombreCategoria.setError("El nombre es obligatorio");
            return;
        }

        long resultado = baseDatos.agregarCategoria(new Categoria(0, nombre));

        if (resultado == -1) {
            etNombreCategoria.setError("Ya existe una categoría con ese nombre");
        } else {
            Toast.makeText(this, "Categoría guardada correctamente", Toast.LENGTH_SHORT).show();
            finish();   // regresa a la lista, que se actualiza sola
        }
    }
}
