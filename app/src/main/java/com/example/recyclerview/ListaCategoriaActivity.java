package com.example.recyclerview;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/** Lista de categorías (segunda tabla de SQLite) con un botón para agregar más. */
public class ListaCategoriaActivity extends AppCompatActivity {

    RecyclerView listaCategorias;
    ExtendedFloatingActionButton btnAgregarCategoria;
    TextView tvVacioCategorias;

    BaseDatos baseDatos;
    CategoriaAdaptador adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lista_categoria);

        listaCategorias = findViewById(R.id.listaCategorias);
        btnAgregarCategoria = findViewById(R.id.btnAgregarCategoria);
        tvVacioCategorias = findViewById(R.id.tvVacioCategorias);

        // 1) Conectar con SQLite
        baseDatos = new BaseDatos(this);
        baseDatos.insertarCategoriasEjemploSiEstaVacia();   // si no hay categorías, crea algunas

        // 2) Preparar la lista
        adaptador = new CategoriaAdaptador(new ArrayList<>());
        listaCategorias.setLayoutManager(new LinearLayoutManager(this));
        listaCategorias.setAdapter(adaptador);

        // 3) Botón para abrir el formulario de agregar
        btnAgregarCategoria.setOnClickListener(v ->
                startActivity(new Intent(ListaCategoriaActivity.this, AgregarCategoriaActivity.class)));

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /** Cada vez que se regresa a esta pantalla se vuelve a leer la tabla categorias. */
    @Override
    protected void onResume() {
        super.onResume();
        List<Categoria> categorias = baseDatos.consultarCategorias();
        adaptador.actualizar(categorias);
        tvVacioCategorias.setVisibility(categorias.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
