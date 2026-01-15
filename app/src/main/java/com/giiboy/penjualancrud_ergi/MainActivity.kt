package com.giiboy.penjualancrud_ergi

import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    var selectedId = -1
    lateinit var dbHelper: DBHelper
    lateinit var listView: ListView
    lateinit var adapter: ArrayAdapter<String>

    val listData = ArrayList<String>()
    val listId = ArrayList<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DBHelper(this)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etJumlah = findViewById<EditText>(R.id.etJumlah)
        val etHarga = findViewById<EditText>(R.id.etHarga)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)


        listView = findViewById(R.id.listView)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listData)
        listView.adapter = adapter

        tampilData()

        // ================= SIMPAN =================
        btnSimpan.setOnClickListener {
            val db = dbHelper.writableDatabase
            val values = ContentValues()

            values.put("nama_barang", etNama.text.toString())
            values.put("jumlah", etJumlah.text.toString())
            values.put("harga", etHarga.text.toString())

            db.insert("penjualan", null, values)

            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()

            etNama.text.clear()
            etJumlah.text.clear()
            etHarga.text.clear()

            tampilData()

        }

        // ================= PILIH DATA =================
        listView.setOnItemClickListener { _, _, position, _ ->
            selectedId = listId[position]

            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery(
                "SELECT * FROM penjualan WHERE id=?",
                arrayOf(selectedId.toString())
            )

            if (cursor.moveToFirst()) {
                etNama.setText(cursor.getString(1))
                etJumlah.setText(cursor.getInt(2).toString())
                etHarga.setText(cursor.getInt(3).toString())
            }
            cursor.close()

            btnUpdate.isEnabled = true
        }

        // ================= UPDATE =================
        btnUpdate.setOnClickListener {
            if (selectedId != -1) {
                val db = dbHelper.writableDatabase
                val values = ContentValues()

                values.put("nama_barang", etNama.text.toString())
                values.put("jumlah", etJumlah.text.toString())
                values.put("harga", etHarga.text.toString())

                db.update(
                    "penjualan",
                    values,
                    "id=?",
                    arrayOf(selectedId.toString())
                )

                // ================= DELETE =================
                listView.setOnItemLongClickListener { _, _, position, _ ->
                    val id = listId[position]

                    val builder = android.app.AlertDialog.Builder(this)
                    builder.setTitle("Hapus Data")
                    builder.setMessage("Yakin ingin menghapus data ini?")

                    builder.setPositiveButton("Ya") { _, _ ->
                        val db = dbHelper.writableDatabase
                        db.delete("penjualan", "id=?", arrayOf(id.toString()))
                        Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                        tampilData()

                    }

                    builder.setNegativeButton("Tidak", null)
                    builder.show()

                    true
                }

                // ================= HASIL TOTAL =================
                fun hitungTotal() {
                    var total = 0

                    val db = dbHelper.readableDatabase
                    val cursor = db.rawQuery("SELECT jumlah, harga FROM penjualan", null)

                    if (cursor.moveToFirst()) {
                        do {
                            val jumlah = cursor.getInt(0)
                            val harga = cursor.getInt(1)
                            total += jumlah * harga
                        } while (cursor.moveToNext())
                    }

                    cursor.close()

                    val tvTotal = findViewById<TextView>(R.id.tvTotal)
                    tvTotal.text = "Total Penjualan: Rp $total"
                }


                Toast.makeText(this, "Data berhasil diupdate", Toast.LENGTH_SHORT).show()

                etNama.text.clear()
                etJumlah.text.clear()
                etHarga.text.clear()

                btnUpdate.isEnabled = false
                selectedId = -1

                tampilData()
            }
        }
    }

    // ================= TAMPIL DATA =================
    fun tampilData() {
        listData.clear()
        listId.clear()

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM penjualan", null)

        if (cursor.moveToFirst()) {
            do {
                listId.add(cursor.getInt(0))
                val data =
                    cursor.getString(1) +
                            " | Jumlah: " + cursor.getInt(2) +
                            " | Harga: " + cursor.getInt(3)
                listData.add(data)
            } while (cursor.moveToNext())
        }

        // ================= HITUNG TOTAL =================
        fun hitungTotal() {
            var total = 0

            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery("SELECT jumlah, harga FROM penjualan", null)

            if (cursor.moveToFirst()) {
                do {
                    val jumlah = cursor.getInt(0)
                    val harga = cursor.getInt(1)
                    total += jumlah * harga
                } while (cursor.moveToNext())
            }

            cursor.close()

            val tvTotal = findViewById<TextView>(R.id.tvTotal)
            tvTotal.text = "Total Penjualan: Rp $total"
        }


        cursor.close()
        adapter.notifyDataSetChanged()
        hitungTotal()
    }
}
