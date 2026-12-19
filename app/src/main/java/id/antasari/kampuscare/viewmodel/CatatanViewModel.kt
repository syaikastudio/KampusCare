package id.antasari.kampuscare.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import id.antasari.kampuscare.data.database.KampusCareDatabase
import id.antasari.kampuscare.data.entity.CatatanEntity
import id.antasari.kampuscare.data.preferences.PreferensiAplikasi
import id.antasari.kampuscare.data.repository.CatatanRepository
import id.antasari.kampuscare.data.repository.HasilSimpan
import id.antasari.kampuscare.data.repository.InputCatatan
import id.antasari.kampuscare.util.Peristiwa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class CatatanViewModel(application: Application) : AndroidViewModel(application) {

    private val preferensi = PreferensiAplikasi(application)
    private val repository = CatatanRepository(
        KampusCareDatabase.getDatabase(application).catatanDao()
    )

    // ---- Urutan daftar (SharedPreferences) ----
    private val _urutan = MutableLiveData(preferensi.ambilUrutan())
    val urutan: LiveData<String> = _urutan

    fun setUrutan(nilai: String) {
        if (_urutan.value == nilai) return
        preferensi.simpanUrutan(nilai)
        _urutan.value = nilai
    }

    // ---- State daftar: memuat, kosong, berhasil, gagal ----
    val uiState: LiveData<DaftarUiState> = _urutan.switchMap { urutan ->
        repository.daftar(urutan)
            .map<List<CatatanEntity>, DaftarUiState> { daftar ->
                if (daftar.isEmpty()) DaftarUiState.Kosong else DaftarUiState.Berhasil(daftar)
            }
            .onStart { emit(DaftarUiState.Memuat) }
            .catch { emit(DaftarUiState.Gagal(it.message ?: "Kesalahan database")) }
            .asLiveData()
    }

    /** Memicu pemuatan ulang daftar (tombol Coba Lagi). */
    fun muatUlang() {
        _urutan.value = _urutan.value
    }

    val jumlah: LiveData<Int> = repository.jumlah().asLiveData()

    fun catatan(id: Long): LiveData<CatatanEntity?> = repository.observe(id).asLiveData()

    suspend fun ambil(id: Long): CatatanEntity? = repository.ambil(id)

    // ---- Simpan (tambah / ubah) ----
    private val _sedangMenyimpan = MutableLiveData(false)
    val sedangMenyimpan: LiveData<Boolean> = _sedangMenyimpan

    private val _hasilSimpan = MutableLiveData<Peristiwa<HasilSimpan>>()
    val hasilSimpan: LiveData<Peristiwa<HasilSimpan>> = _hasilSimpan

    /** [id] = -1 berarti catatan baru. Ketukan berulang saat proses berjalan diabaikan. */
    fun simpan(id: Long, input: InputCatatan) {
        if (_sedangMenyimpan.value == true) return
        _sedangMenyimpan.value = true

        viewModelScope.launch {
            val hasil = try {
                if (id == -1L) repository.tambah(input) else repository.ubah(id, input)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                HasilSimpan.Gagal(e.message ?: "Kesalahan database")
            }
            // Setelah berhasil tombol tetap terkunci sampai layar ditutup.
            if (hasil !is HasilSimpan.Berhasil) _sedangMenyimpan.value = false
            _hasilSimpan.value = Peristiwa(hasil)
        }
    }

    // ---- Hapus ----
    private val _hasilHapus = MutableLiveData<Peristiwa<Boolean>>()
    val hasilHapus: LiveData<Peristiwa<Boolean>> = _hasilHapus

    fun hapus(id: Long) {
        viewModelScope.launch {
            val berhasil = try {
                repository.hapus(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _hasilHapus.value = Peristiwa(berhasil)
        }
    }
}