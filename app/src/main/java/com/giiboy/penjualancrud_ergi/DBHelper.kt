package com.giiboy.penjualancrud_ergi

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "penjualan.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE penjualan (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nama_barang TEXT," +
                    "jumlah INTEGER," +
                    "harga INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS penjualan")
        onCreate(db)
    }
}