package id.antasari.kampuscare.ui.form

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import id.antasari.kampuscare.R
import id.antasari.kampuscare.data.repository.BidangForm
import id.antasari.kampuscare.data.repository.HasilSimpan
import id.antasari.kampuscare.data.repository.InputCatatan
import id.antasari.kampuscare.data.repository.ValidasiCatatan
import id.antasari.kampuscare.databinding.ActivityFormBinding
import id.antasari.kampuscare.util.aktifkanEdgeToEdgeTerang
import id.antasari.kampuscare.viewmodel.CatatanViewModel
import kotlinx.coroutines.launch

/** Formulir tambah/ubah. Mode ubah menerima ID melalui explicit Intent, data dibaca dari database. */
class FormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBinding
    private val viewModel: CatatanViewModel by viewModels()

    private var idCatatan = ID_BARU
    private var formSudahTerisi = false

    // Indeks 0 = petunjuk "Pilih kategori" (bukan kategori valid)
    private val daftarPilihan by lazy {
        listOf(getString(R.string.pilih_kategori)) + ValidasiCatatan.KATEGORI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        catat("onCreate (dipulihkan=${savedInstanceState != null})")
        aktifkanEdgeToEdgeTerang()
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Jaga field dan tombol tetap terjangkau saat keyboard terbuka
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout() or
                        WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        idCatatan = intent.getLongExtra(EXTRA_ID, ID_BARU)
        formSudahTerisi = savedInstanceState?.getBoolean(STATE_TERISI) ?: false

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.setTitle(
            if (idCatatan == ID_BARU) R.string.form_judul_tambah else R.string.form_judul_ubah
        )

        binding.spKategori.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, daftarPilihan
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        binding.btnSimpan.setOnClickListener { kirimFormulir() }

        viewModel.sedangMenyimpan.observe(this) { aturModeMenyimpan(it) }
        viewModel.hasilSimpan.observe(this) { peristiwa ->
            peristiwa?.ambilJikaBelum()?.let(::tanganiHasil)
        }

        // Prefill hanya sekali; setelah rotasi input pengguna tidak boleh tertimpa data awal
        if (idCatatan != ID_BARU && !formSudahTerisi) {
            lifecycleScope.launch { muatDataUbah() }
        }
    }

    private suspend fun muatDataUbah() {
        val catatan = viewModel.ambil(idCatatan)
        if (catatan == null) {
            // ID tidak ditemukan: pesan aman, tidak membuat record pengganti
            Toast.makeText(this, R.string.pesan_tidak_ditemukan, Toast.LENGTH_LONG).show()
            setResult(RESULT_CANCELED)
            finish()
            return
        }
        if (formSudahTerisi) return

        binding.etJudul.setText(catatan.judul)
        binding.etLokasi.setText(catatan.lokasi)
        binding.etDeskripsi.setText(catatan.deskripsi)
        val posisi = ValidasiCatatan.KATEGORI.indexOf(catatan.kategori)
        binding.spKategori.setSelection(if (posisi >= 0) posisi + 1 else 0)
        formSudahTerisi = true
    }

    private fun kirimFormulir() {
        bersihkanGalat()
        val posisi = binding.spKategori.selectedItemPosition
        val input = InputCatatan(
            judul = binding.etJudul.text?.toString().orEmpty(),
            kategori = if (posisi <= 0) "" else daftarPilihan[posisi],
            lokasi = binding.etLokasi.text?.toString().orEmpty(),
            deskripsi = binding.etDeskripsi.text?.toString().orEmpty()
        )
        // Proses simpan dikerjakan ViewModel -> Repository -> DAO
        viewModel.simpan(idCatatan, input)
    }

    private fun tanganiHasil(hasil: HasilSimpan) {
        when (hasil) {
            is HasilSimpan.Berhasil -> {
                val pesan = if (idCatatan == ID_BARU) R.string.pesan_tersimpan else R.string.pesan_diubah
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK, Intent().putExtra(EXTRA_ID, hasil.id))
                finish()
            }
            is HasilSimpan.TidakValid -> tampilkanGalat(hasil.galat)
            HasilSimpan.TidakDitemukan -> {
                Toast.makeText(this, R.string.pesan_tidak_ditemukan, Toast.LENGTH_LONG).show()
                setResult(RESULT_CANCELED)
                finish()
            }
            is HasilSimpan.Gagal ->
                Snackbar.make(binding.root, R.string.pesan_gagal_simpan, Snackbar.LENGTH_LONG).show()
        }
    }

    /** Menampilkan pesan perbaikan tanpa mengosongkan input yang sudah diketik. */
    private fun tampilkanGalat(galat: Map<BidangForm, String>) {
        binding.tilJudul.error = galat[BidangForm.JUDUL]
        binding.tilLokasi.error = galat[BidangForm.LOKASI]
        binding.tilDeskripsi.error = galat[BidangForm.DESKRIPSI]

        val galatKategori = galat[BidangForm.KATEGORI]
        binding.tvErrorKategori.text = galatKategori
        binding.tvErrorKategori.visibility = if (galatKategori != null) View.VISIBLE else View.GONE

        when {
            BidangForm.JUDUL in galat -> binding.etJudul.requestFocus()
            BidangForm.KATEGORI in galat -> binding.spKategori.requestFocus()
            BidangForm.LOKASI in galat -> binding.etLokasi.requestFocus()
            BidangForm.DESKRIPSI in galat -> binding.etDeskripsi.requestFocus()
        }
    }

    private fun bersihkanGalat() {
        binding.tilJudul.error = null
        binding.tilLokasi.error = null
        binding.tilDeskripsi.error = null
        binding.tvErrorKategori.visibility = View.GONE
    }

    private fun aturModeMenyimpan(menyimpan: Boolean) {
        binding.btnSimpan.isEnabled = !menyimpan
        binding.btnSimpan.setText(if (menyimpan) R.string.sedang_menyimpan else R.string.aksi_simpan)
        binding.progressSimpan.visibility = if (menyimpan) View.VISIBLE else View.INVISIBLE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_TERISI, formSudahTerisi)
    }

    // ---- Pengamatan lifecycle (Praktikum 02) ----
    private fun catat(peristiwa: String) = Log.d(TAG, "FormActivity.$peristiwa")

    override fun onStart() { super.onStart(); catat("onStart") }
    override fun onResume() { super.onResume(); catat("onResume") }
    override fun onPause() { catat("onPause"); super.onPause() }
    override fun onStop() { catat("onStop"); super.onStop() }
    override fun onDestroy() { catat("onDestroy (isChangingConfigurations=$isChangingConfigurations)"); super.onDestroy() }

    companion object {
        const val EXTRA_ID = "extra_id"
        const val ID_BARU = -1L
        private const val STATE_TERISI = "state_form_terisi"
        private const val TAG = "KampusCareLifecycle"

        fun intentTambah(context: Context) = Intent(context, FormActivity::class.java)

        fun intentUbah(context: Context, id: Long) =
            Intent(context, FormActivity::class.java).putExtra(EXTRA_ID, id)
    }
}