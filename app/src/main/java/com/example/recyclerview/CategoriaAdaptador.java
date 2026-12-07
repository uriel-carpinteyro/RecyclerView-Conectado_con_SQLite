package com.example.recyclerview;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Muestra en la lista las categorías que se recuperaron de SQLite. */
public class CategoriaAdaptador extends RecyclerView.Adapter<CategoriaAdaptador.Vista> {

    private final List<Categoria> categorias;

    public CategoriaAdaptador(List<Categoria> categorias) {
        this.categorias = categorias;
    }

    /** Reemplaza los datos de la lista y vuelve a dibujarla. */
    public void actualizar(List<Categoria> nuevas) {
        categorias.clear();
        categorias.addAll(nuevas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vista onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_categoria, parent, false);
        return new Vista(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Vista holder, int position) {
        Categoria c = categorias.get(position);
        holder.tvIdCategoria.setText("Id: " + c.id);
        holder.tvNombreCategoria.setText(c.nombre);
    }

    @Override
    public int getItemCount() {
        return categorias.size();
    }

    public static class Vista extends RecyclerView.ViewHolder {
        TextView tvIdCategoria, tvNombreCategoria;

        public Vista(@NonNull View itemView) {
            super(itemView);
            tvIdCategoria = itemView.findViewById(R.id.tvIdCategoria);
            tvNombreCategoria = itemView.findViewById(R.id.tvNombreCategoria);
        }
    }
}
