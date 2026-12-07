package com.example.recyclerview;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BaseDatos extends SQLiteOpenHelper {

    public static final String NOMBRE_BD = "inventario.db";
    // Versión 2: se agregó la tabla categorias (cambio de estructura de la base de datos)
    public static final int VERSION = 2;

    private static final String COLUMNAS =
            "clave, nombre, descripcion, precio, existencias, categoria";

    // Segunda tabla: catálogo de categorías para los productos
    private static final String SQL_CREAR_CATEGORIAS =
            "CREATE TABLE IF NOT EXISTS categorias ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nombre TEXT NOT NULL UNIQUE)";

    public BaseDatos(Context context) {
        super(context, NOMBRE_BD, null, VERSION);
    }

    // Se ejecuta la primera vez: crea la tabla de productos
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE productos ("
                + "clave TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "descripcion TEXT, "
                + "precio REAL NOT NULL, "
                + "existencias INTEGER NOT NULL, "
                + "categoria TEXT)");
        db.execSQL(SQL_CREAR_CATEGORIAS);                    // segunda tabla
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int versionAnterior, int versionNueva) {
        // De la versión 1 a la 2 solo se agrega la tabla nueva.
        // NO se borra la tabla productos, para no perder los datos ya guardados.
        if (versionAnterior < 2) {
            db.execSQL(SQL_CREAR_CATEGORIAS);
        }
    }

    // ---------------------- CONSULTAS (R de CRUD) ----------------------

    /** SELECT * FROM productos: regresa todos los registros guardados. */
    public List<Producto> consultarTodos() {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();          // abre la BD solo para leer
        try (Cursor cursor = db.rawQuery(
                "SELECT " + COLUMNAS + " FROM productos ORDER BY nombre", null)) {
            while (cursor.moveToNext()) {                    // recorre registro por registro
                lista.add(leerProducto(cursor));
            }
        }
        return lista;
    }

    /** Búsqueda específica: por clave exacta o por parte del nombre. */
    public List<Producto> buscar(String texto) {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + COLUMNAS + " FROM productos "
                + "WHERE clave = ? OR nombre LIKE ? ORDER BY nombre";
        String[] argumentos = {texto, "%" + texto + "%"};    // los ? se reemplazan de forma segura
        try (Cursor cursor = db.rawQuery(sql, argumentos)) {
            while (cursor.moveToNext()) {
                lista.add(leerProducto(cursor));
            }
        }
        return lista;
    }

    /** Convierte la fila actual del Cursor en un objeto Producto. */
    private Producto leerProducto(Cursor c) {
        return new Producto(
                c.getString(0),     // clave
                c.getString(1),     // nombre
                c.getString(2),     // descripcion
                c.getDouble(3),     // precio
                c.getInt(4),        // existencias
                c.getString(5));    // categoria
    }

    // ---------------------- ACTUALIZAR (U de CRUD) ----------------------

    /**
     * UPDATE productos SET ... WHERE clave = ?
     * La clave es la llave primaria, por eso NO se modifica: solo se usa para
     * identificar cuál registro se va a cambiar.
     * @return cuántos registros se modificaron (1 si todo salió bien, 0 si no existe la clave)
     */
    public int actualizar(Producto producto) {
        SQLiteDatabase db = getWritableDatabase();            // abre la BD en modo escritura

        ContentValues valores = new ContentValues();          // nuevos valores de los campos
        valores.put("nombre", producto.nombre);
        valores.put("descripcion", producto.descripcion);
        valores.put("precio", producto.precio);
        valores.put("existencias", producto.existencias);
        valores.put("categoria", producto.categoria);

        int filas = db.update(
                "productos",                                  // tabla que se modifica
                valores,                                      // nuevos valores
                "clave = ?",                                  // condición para identificar el registro
                new String[]{producto.clave});                // el ? se reemplaza de forma segura

        db.close();                                           // cierra la conexión
        return filas;
    }

    // ---------------------- ELIMINAR (D de CRUD) ----------------------

    /**
     * DELETE FROM productos WHERE clave = ?
     * Para eliminar solo se necesita la clave, que identifica el registro.
     * @return cuántos registros se borraron (1 si todo salió bien, 0 si no existe la clave)
     */
    public int eliminar(String clave) {
        SQLiteDatabase db = getWritableDatabase();            // cuidado: vamos a cambiar la BD

        int filas = db.delete(
                "productos",                                  // tabla donde se borra
                "clave = ?",                                  // condición para saber cuál borrar
                new String[]{clave});                         // el ? se reemplaza de forma segura

        db.close();                                           // cierra la conexión
        return filas;
    }

    // ---------------------- CATEGORÍAS (segunda tabla) ----------------------

    /** INSERT en categorias. @return el id nuevo, o -1 si ya existe una categoría con ese nombre. */
    public long agregarCategoria(Categoria categoria) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", categoria.nombre);
        long resultado = db.insert("categorias", null, valores);
        db.close();
        return resultado;
    }

    /** SELECT * FROM categorias: regresa todas las categorías guardadas. */
    public List<Categoria> consultarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT id, nombre FROM categorias ORDER BY nombre", null)) {
            while (cursor.moveToNext()) {
                lista.add(new Categoria(cursor.getInt(0), cursor.getString(1)));
            }
        }
        return lista;
    }

    /** Solo los nombres de las categorías: es lo que se muestra en el spinner. */
    public List<String> consultarNombresCategorias() {
        List<String> nombres = new ArrayList<>();
        for (Categoria c : consultarCategorias()) {
            nombres.add(c.nombre);
        }
        return nombres;
    }

    /** UPDATE categorias SET nombre = ? WHERE id = ? */
    public int modificarCategoria(Categoria categoria) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", categoria.nombre);
        int filas = db.update("categorias", valores, "id = ?",
                new String[]{String.valueOf(categoria.id)});
        db.close();
        return filas;
    }

    /** DELETE FROM categorias WHERE id = ? */
    public int eliminarCategoria(Categoria categoria) {
        SQLiteDatabase db = getWritableDatabase();
        int filas = db.delete("categorias", "id = ?",
                new String[]{String.valueOf(categoria.id)});
        db.close();
        return filas;
    }

    /** Si la tabla categorias está vacía, inserta algunas para poder probar. */
    public void insertarCategoriasEjemploSiEstaVacia() {
        SQLiteDatabase db = getWritableDatabase();
        long total = 0;
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM categorias", null)) {
            if (cursor.moveToFirst()) {
                total = cursor.getLong(0);
            }
        }
        if (total > 0) {
            return;
        }
        String[] ejemplos = {"Pantallas", "Accesorios", "Audio", "Almacenamiento"};
        for (String nombre : ejemplos) {
            ContentValues valores = new ContentValues();
            valores.put("nombre", nombre);
            db.insert("categorias", null, valores);
        }
    }

    // ---------------------- DATOS DE EJEMPLO ----------------------

    /** Cuenta cuántos productos hay guardados. */
    public int contar() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM productos", null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    /** Si la tabla está vacía, inserta algunos productos para poder probar las consultas. */
    public void insertarEjemplosSiEstaVacia() {
        if (contar() > 0) {
            return;
        }
        insertarEjemplo("001", "Monitor", "Monitor LED de 24 pulgadas", 2500, 10, "Pantallas");
        insertarEjemplo("002", "Teclado", "Teclado inalámbrico", 450, 25, "Accesorios");
        insertarEjemplo("003", "Mouse", "Mouse óptico USB", 250, 40, "Accesorios");
        insertarEjemplo("004", "Audífonos", "Audífonos con micrófono", 600, 15, "Audio");
        insertarEjemplo("005", "Memoria USB", "Memoria USB de 64 GB", 180, 50, "Almacenamiento");
    }

    private void insertarEjemplo(String clave, String nombre, String descripcion,
                                 double precio, int existencias, String categoria) {
        ContentValues valores = new ContentValues();
        valores.put("clave", clave);
        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);
        valores.put("precio", precio);
        valores.put("existencias", existencias);
        valores.put("categoria", categoria);
        getWritableDatabase().insert("productos", null, valores);
    }
}