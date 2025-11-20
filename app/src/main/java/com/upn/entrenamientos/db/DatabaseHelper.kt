package com.upn.entrenamientos.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Entrenamiento(
    val id: Long = 0,
    val fecha: String,
    val tipo: String,        // "Fuerza" o "Cardio"
    val nombre: String,
    val duracionMinutos: Int,
    val notas: String = ""
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "entrenamientos.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "entrenamientos"

        private const val COL_ID = "id"
        private const val COL_FECHA = "fecha"
        private const val COL_TIPO = "tipo"
        private const val COL_NOMBRE = "nombre"
        private const val COL_DURACION = "duracion"
        private const val COL_NOTAS = "notas"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FECHA TEXT NOT NULL,
                $COL_TIPO TEXT NOT NULL,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_DURACION INTEGER NOT NULL,
                $COL_NOTAS TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // ======================
    // === OPERACIONES CRUD ===
    // ======================

    fun insertar(ent: Entrenamiento): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_FECHA, ent.fecha)
            put(COL_TIPO, ent.tipo)
            put(COL_NOMBRE, ent.nombre)
            put(COL_DURACION, ent.duracionMinutos)
            put(COL_NOTAS, ent.notas)
        }
        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return id
    }

    fun obtenerTodos(): List<Entrenamiento> {
        val lista = mutableListOf<Entrenamiento>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COL_FECHA DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val ent = Entrenamiento(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_FECHA)),
                    tipo = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIPO)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOMBRE)),
                    duracionMinutos = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DURACION)),
                    notas = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTAS)) ?: ""
                )
                lista.add(ent)
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return lista      // ¡¡AQUÍ ESTABA EL ERROR!!
    }

    fun eliminar(id: Long): Int {
        val db = writableDatabase
        val filasEliminadas = db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return filasEliminadas
    }
}