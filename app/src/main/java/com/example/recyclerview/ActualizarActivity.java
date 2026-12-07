package com.example.recyclerview;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/** Formulario para modificar un producto que se eligió en la pantalla de consulta. */
public class ActualizarActivity extends AppCompatActivity {

    TextInputEditText etClave2, etNombre2, etDescripcion2, etPrecio2, etExistencias2;
    Spinner spCategoria2;
    Button btnActualizar2, btnEliminar2;
    BaseDatos baseDatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_actualizar);

        baseDatos = new BaseDatos(this);

        etClave2 = findViewById(R.id.etClave2);
        etNombre2 = findViewById(R.id.etNombre2);
        etDescripcion2 = findViewById(R.id.etDescripcion2);
        etPrecio2 = findViewById(R.id.etPrecio2);
        etExistencias2 = findViewById(R.id.etExistencias2);
        spCategoria2 = findViewById(R.id.spCategoria2);
        btnActualizar2 = findViewById(R.id.btnActualizar2);
        btnEliminar2 = findViewById(R.id.btnEliminar2);

        // 1) Recibir los datos del producto seleccionado y mostrarlos en el formulario
        Intent intent = getIntent();
        etClave2.setText(intent.getStringExtra("clave"));
        etNombre2.setText(intent.getStringExtra("nombre"));
        etDescripcion2.setText(intent.getStringExtra("descripcion"));
        etPrecio2.setText(intent.getStringExtra("precio"));
        etExistencias2.setText(intent.getStringExtra("existencias"));

        // La categoría llega como texto: se cargan las categorías al spinner y se selecciona esa
        cargarCategorias(intent.getStringExtra("categoria"));

        // 2) Guardar los cambios al presionar ACTUALIZAR
        btnActualizar2.setOnClickListener(v -> {
            if (datosValidos()) {
                actualizarProducto();
            }
        });

        // 3) Eliminar el producto al presionar ELIMINAR (solo necesita la clave)
        btnEliminar2.setOnClickListener(v -> eliminarProducto());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void actualizarProducto() {
        // Se crea el objeto con los valores modificados (trim() quita espacios sobrantes)
        Producto producto = new Producto(
                texto(etClave2),
                texto(etNombre2),
                texto(etDescripcion2),
                Double.parseDouble(texto(etPrecio2)),
                Integer.parseInt(texto(etExistencias2)),
                categoriaElegida());

        // Se envía al método UPDATE de la base de datos
        int filas = baseDatos.actualizar(producto);

        if (filas > 0) {
            Toast.makeText(this, "Producto actualizado correctamente", Toast.LENGTH_SHORT).show();

            regresarALaLista();
        } else {
            Toast.makeText(this, "No se encontró el producto", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarProducto() {
        // Solo se necesita la clave: aunque la pantalla muestra todos los campos
        int filas = baseDatos.eliminar(texto(etClave2));

        if (filas > 0) {
            Toast.makeText(this, "Producto eliminado correctamente", Toast.LENGTH_SHORT).show();
            regresarALaLista();
        } else {
            Toast.makeText(this, "No se encontró el producto", Toast.LENGTH_SHORT).show();
        }
    }

    /** Regresa a la pantalla de consulta, donde se ven los cambios. */
    private void regresarALaLista() {
        Intent regresar = new Intent(this, ConsultaActivity.class);
        regresar.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(regresar);
        finish();
    }

    /** Llena el spinner con la tabla categorias y deja seleccionada la categoría actual del producto. */
    private void cargarCategorias(String categoriaActual) {
        List<String> nombres = baseDatos.consultarNombresCategorias();

        // Si el producto tiene una categoría vieja que no está en la tabla, se agrega para no perderla
        if (categoriaActual != null && !categoriaActual.isEmpty() && !nombres.contains(categoriaActual)) {
            nombres.add(0, categoriaActual);
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                getApplicationContext(), android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria2.setAdapter(adaptador);

        int posicion = nombres.indexOf(categoriaActual);
        if (posicion >= 0) {
            spCategoria2.setSelection(posicion);
        }
    }

    /** Texto de la categoría seleccionada en el spinner ("" si no hay ninguna). */
    private String categoriaElegida() {
        Object elegido = spCategoria2.getSelectedItem();
        return elegido == null ? "" : elegido.toString();
    }

    private String texto(TextInputEditText campo) {
        return String.valueOf(campo.getText()).trim();
    }

    private boolean datosValidos() {
        if (texto(etNombre2).isEmpty()) {
            etNombre2.setError("El nombre es obligatorio");
            return false;
        }
        try {
            double precio = Double.parseDouble(texto(etPrecio2));
            if (precio < 0) {
                etPrecio2.setError("El precio no puede ser negativo");
                return false;
            }
        } catch (NumberFormatException e) {
            etPrecio2.setError("Escribe un precio válido");
            return false;
        }
        try {
            int existencias = Integer.parseInt(texto(etExistencias2));
            if (existencias < 0) {
                etExistencias2.setError("Las existencias no pueden ser negativas");
                return false;
            }
        } catch (NumberFormatException e) {
            etExistencias2.setError("Escribe una cantidad válida");
            return false;
        }
        return true;
    }
}
