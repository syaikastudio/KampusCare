
package id.antasari.kampuscare.ui.form

import android.app.Activity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import id.antasari.kampuscare.R

class FormActivity : AppCompatActivity() {

    private lateinit var etJudul: EditText
    private lateinit var spKategori: Spinner
    private lateinit var etLokasi: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var btnSimpan: Button

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_JUDUL = "extra_judul"
        const val EXTRA_KATEGORI = "extra_kategori"
        const val EXTRA_LOKASI = "extra_lokasi"
        const val EXTRA_DESKRIPSI = "extra_deskripsi"
    }

    private val daftarKategori = listOf(
        "Pilih Kategori",
        "Elektronik",
        "Ruang Kelas",
        "Kebersihan",
        "Toilet",
        "Fasilitas Umum",
        "Lainnya"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form)

        // Menghubungkan komponen XML
        etJudul = findViewById(R.id.etJudul)
        spKategori = findViewById(R.id.spKategori)
        etLokasi = findViewById(R.id.etLokasi)
        etDeskripsi = findViewById(R.id.etDeskripsi)
        btnSimpan = findViewById(R.id.btnSimpan)

        // Mengatur pilihan kategori
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spKategori.adapter = adapter

        // Memeriksa apakah formulir digunakan untuk mengubah data
        isiDataJikaEdit()

        // Tombol simpan
        btnSimpan.setOnClickListener {
            simpanFormulir()
        }
    }

    private fun isiDataJikaEdit() {

        val judul = intent.getStringExtra(EXTRA_JUDUL)
        val kategori = intent.getStringExtra(EXTRA_KATEGORI)
        val lokasi = intent.getStringExtra(EXTRA_LOKASI)
        val deskripsi = intent.getStringExtra(EXTRA_DESKRIPSI)

        // Jika data lama tersedia, tampilkan pada formulir
        if (judul != null) {
            etJudul.setText(judul)
            etLokasi.setText(lokasi ?: "")
            etDeskripsi.setText(deskripsi ?: "")

            val posisi = daftarKategori.indexOf(kategori)
            if (posisi >= 0) {
                spKategori.setSelection(posisi)
            }

            btnSimpan.text = "Simpan Perubahan"
        }
    }

    private fun simpanFormulir() {

        val judul = etJudul.text.toString().trim()
        val kategori = spKategori.selectedItem.toString()
        val lokasi = etLokasi.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim()

        // Validasi input
        if (judul.isEmpty()) {
            etJudul.error = "Judul laporan harus diisi"
            etJudul.requestFocus()
            return
        }

        if (kategori == "Pilih Kategori") {
            Toast.makeText(
                this,
                "Silakan pilih kategori fasilitas",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (lokasi.isEmpty()) {
            etLokasi.error = "Lokasi harus diisi"
            etLokasi.requestFocus()
            return
        }

        if (deskripsi.isEmpty()) {
            etDeskripsi.error = "Deskripsi harus diisi"
            etDeskripsi.requestFocus()
            return
        }

        // Mengembalikan data formulir ke halaman pemanggil
        val hasil = intent.apply {
            putExtra(EXTRA_ID, intent.getLongExtra(EXTRA_ID, -1L))
            putExtra(EXTRA_JUDUL, judul)
            putExtra(EXTRA_KATEGORI, kategori)
            putExtra(EXTRA_LOKASI, lokasi)
            putExtra(EXTRA_DESKRIPSI, deskripsi)
        }

        setResult(Activity.RESULT_OK, hasil)

        Toast.makeText(
            this,
            "Data formulir berhasil divalidasi",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
