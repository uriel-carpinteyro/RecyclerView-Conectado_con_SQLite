package com.example.recyclerview;

/** Representa un registro de la tabla categorias (la segunda tabla de la base de datos). */
public class Categoria {

    public final int id;
    public final String nombre;

    public Categoria(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
