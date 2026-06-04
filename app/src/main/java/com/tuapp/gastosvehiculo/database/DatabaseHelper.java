package com.tuapp.gastosvehiculo.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.tuapp.gastosvehiculo.models.Gasto;
import com.tuapp.gastosvehiculo.models.Vehiculo;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "gastos_vehiculo.db";
    private static final int    DB_VERSION = 1;

    private static final String TABLE_VEHICULOS = "vehiculos";
    private static final String COL_V_ID        = "id";
    private static final String COL_V_NOMBRE    = "nombre";
    private static final String COL_V_PLACA     = "placa";
    private static final String COL_V_TIPO      = "tipo";
    private static final String COL_V_COLOR     = "color";
    private static final String COL_V_MARCA     = "marca";
    private static final String COL_V_MODELO    = "modelo";
    private static final String COL_V_FECHA_REG = "fecha_registro";

    private static final String TABLE_GASTOS    = "gastos";
    private static final String COL_G_ID        = "id";
    private static final String COL_G_VEH_ID    = "vehiculo_id";
    private static final String COL_G_CATEGORIA = "categoria";
    private static final String COL_G_MONTO     = "monto";
    private static final String COL_G_FECHA     = "fecha";
    private static final String COL_G_NOTAS     = "notas";
    private static final String COL_G_KM        = "kilometraje";
    private static final String COL_G_TIMESTAMP = "timestamp";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_VEHICULOS + " (" +
                COL_V_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_V_NOMBRE    + " TEXT NOT NULL, " +
                COL_V_PLACA     + " TEXT, " +
                COL_V_TIPO      + " TEXT NOT NULL, " +
                COL_V_COLOR     + " TEXT, " +
                COL_V_MARCA     + " TEXT, " +
                COL_V_MODELO    + " TEXT, " +
                COL_V_FECHA_REG + " INTEGER" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_GASTOS + " (" +
                COL_G_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_G_VEH_ID    + " INTEGER NOT NULL, " +
                COL_G_CATEGORIA + " TEXT NOT NULL, " +
                COL_G_MONTO     + " REAL NOT NULL, " +
                COL_G_FECHA     + " TEXT NOT NULL, " +
                COL_G_NOTAS     + " TEXT, " +
                COL_G_KM        + " INTEGER DEFAULT 0, " +
                COL_G_TIMESTAMP + " INTEGER, " +
                "FOREIGN KEY(" + COL_G_VEH_ID + ") REFERENCES " +
                TABLE_VEHICULOS + "(" + COL_V_ID + ")" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GASTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VEHICULOS);
        onCreate(db);
    }

    // ========== VEHÍCULOS ==========

    public long insertarVehiculo(Vehiculo v) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_V_NOMBRE,    v.getNombre());
        cv.put(COL_V_PLACA,     v.getPlaca());
        cv.put(COL_V_TIPO,      v.getTipo());
        cv.put(COL_V_COLOR,     v.getColor());
        cv.put(COL_V_MARCA,     v.getMarca());
        cv.put(COL_V_MODELO,    v.getModelo());
        cv.put(COL_V_FECHA_REG, System.currentTimeMillis());
        return db.insert(TABLE_VEHICULOS, null, cv);
    }

    public List<Vehiculo> obtenerVehiculos() {
        List<Vehiculo> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_VEHICULOS, null, null, null,
                null, null, COL_V_NOMBRE + " ASC");
        while (c.moveToNext()) {
            Vehiculo v = new Vehiculo();
            v.setId(c.getInt(c.getColumnIndexOrThrow(COL_V_ID)));
            v.setNombre(c.getString(c.getColumnIndexOrThrow(COL_V_NOMBRE)));
            v.setPlaca(c.getString(c.getColumnIndexOrThrow(COL_V_PLACA)));
            v.setTipo(c.getString(c.getColumnIndexOrThrow(COL_V_TIPO)));
            v.setColor(c.getString(c.getColumnIndexOrThrow(COL_V_COLOR)));
            v.setMarca(c.getString(c.getColumnIndexOrThrow(COL_V_MARCA)));
            v.setModelo(c.getString(c.getColumnIndexOrThrow(COL_V_MODELO)));
            v.setFechaRegistro(c.getLong(c.getColumnIndexOrThrow(COL_V_FECHA_REG)));
            lista.add(v);
        }
        c.close();
        return lista;
    }

    public Vehiculo obtenerVehiculoPorId(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_VEHICULOS, null,
                COL_V_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        if (c.moveToFirst()) {
            Vehiculo v = new Vehiculo();
            v.setId(c.getInt(c.getColumnIndexOrThrow(COL_V_ID)));
            v.setNombre(c.getString(c.getColumnIndexOrThrow(COL_V_NOMBRE)));
            v.setPlaca(c.getString(c.getColumnIndexOrThrow(COL_V_PLACA)));
            v.setTipo(c.getString(c.getColumnIndexOrThrow(COL_V_TIPO)));
            v.setColor(c.getString(c.getColumnIndexOrThrow(COL_V_COLOR)));
            v.setMarca(c.getString(c.getColumnIndexOrThrow(COL_V_MARCA)));
            v.setModelo(c.getString(c.getColumnIndexOrThrow(COL_V_MODELO)));
            c.close();
            return v;
        }
        c.close();
        return null;
    }

    public int eliminarVehiculo(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_GASTOS, COL_G_VEH_ID + "=?",
                new String[]{String.valueOf(id)});
        return db.delete(TABLE_VEHICULOS, COL_V_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // ========== GASTOS ==========

    public long insertarGasto(Gasto g) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_G_VEH_ID,    g.getVehiculoId());
        cv.put(COL_G_CATEGORIA, g.getCategoria());
        cv.put(COL_G_MONTO,     g.getMonto());
        cv.put(COL_G_FECHA,     g.getFecha());
        cv.put(COL_G_NOTAS,     g.getNotas());
        cv.put(COL_G_KM,        g.getKilometraje());
        cv.put(COL_G_TIMESTAMP, System.currentTimeMillis());
        return db.insert(TABLE_GASTOS, null, cv);
    }

    public List<Gasto> obtenerGastosPorVehiculo(int vehiculoId) {
        List<Gasto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_GASTOS, null,
                COL_G_VEH_ID + "=?", new String[]{String.valueOf(vehiculoId)},
                null, null, COL_G_TIMESTAMP + " DESC");
        while (c.moveToNext()) lista.add(cursorToGasto(c));
        c.close();
        return lista;
    }

    public List<Gasto> obtenerTodosGastos() {
        List<Gasto> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_GASTOS, null, null, null,
                null, null, COL_G_TIMESTAMP + " DESC");
        while (c.moveToNext()) lista.add(cursorToGasto(c));
        c.close();
        return lista;
    }

    public double obtenerTotalMes(int vehiculoId, String mesAnio) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(" + COL_G_MONTO + ") FROM " + TABLE_GASTOS +
                        " WHERE " + COL_G_VEH_ID + "=? AND " + COL_G_FECHA + " LIKE ?",
                new String[]{String.valueOf(vehiculoId), mesAnio + "%"});
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public double obtenerTotalPorCategoria(int vehiculoId, String categoria) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(" + COL_G_MONTO + ") FROM " + TABLE_GASTOS +
                        " WHERE " + COL_G_VEH_ID + "=? AND " + COL_G_CATEGORIA + "=?",
                new String[]{String.valueOf(vehiculoId), categoria});
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }

    public int eliminarGasto(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_GASTOS, COL_G_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    private Gasto cursorToGasto(Cursor c) {
        Gasto g = new Gasto();
        g.setId(c.getInt(c.getColumnIndexOrThrow(COL_G_ID)));
        g.setVehiculoId(c.getInt(c.getColumnIndexOrThrow(COL_G_VEH_ID)));
        g.setCategoria(c.getString(c.getColumnIndexOrThrow(COL_G_CATEGORIA)));
        g.setMonto(c.getDouble(c.getColumnIndexOrThrow(COL_G_MONTO)));
        g.setFecha(c.getString(c.getColumnIndexOrThrow(COL_G_FECHA)));
        g.setNotas(c.getString(c.getColumnIndexOrThrow(COL_G_NOTAS)));
        g.setKilometraje(c.getInt(c.getColumnIndexOrThrow(COL_G_KM)));
        g.setTimestamp(c.getLong(c.getColumnIndexOrThrow(COL_G_TIMESTAMP)));
        return g;
    }
}