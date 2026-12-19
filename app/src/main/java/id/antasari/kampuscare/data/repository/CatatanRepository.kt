package id.antasari.kampuscare.data.repository

import id.antasari.kampuscare.data.dao.CatatanDao
import id.antasari.kampuscare.data.entity.CatatanEntity
import id.antasari.kampuscare.data.preferences.PreferensiAplikasi
import kotlinx.coroutines.flow.Flow

/**
 * Memusatkan validasi dan akses DAO.
 * [sumberWaktu] dapat diganti pada pengujian agar urutan waktu deterministik.
 */
class CatatanRepository(
    private val dao: CatatanDao,
    private val sumberWaktu: () -> Long = { System.currentTimeMillis() }
) {

    suspend fun tambah(input: InputCatatan): HasilSimpan {
        val galat = ValidasiCatatan.validasi(input)
        if (galat.isNotEmpty()) return HasilSimpan.TidakValid(galat)

        val bersih = input.dibersihkan()
        val idBaru = dao.insert(
            CatatanEntity(
                judul = bersih.judul,
                kategori = bersih.kategori,
                lokasi = bersih.lokasi,
                deskripsi = bersih.deskripsi,
                waktuDibuat = sumberWaktu()
            )
        )
        return HasilSimpan.Berhasil(idBaru)
    }

    /** Memperbarui record yang sama: id dan waktuDibuat dipertahankan lewat copy(). */
    suspend fun ubah(id: Long, input: InputCatatan): HasilSimpan {
        val galat = ValidasiCatatan.validasi(input)
        if (galat.isNotEmpty()) return HasilSimpan.TidakValid(galat)

        val lama = dao.getById(id) ?: return HasilSimpan.TidakDitemukan
        val bersih = input.dibersihkan()
        val baris = dao.update(
            lama.copy(
                judul = bersih.judul,
                kategori = bersih.kategori,
                lokasi = bersih.lokasi,
                deskripsi = bersih.deskripsi
            )
        )
        return if (baris > 0) HasilSimpan.Berhasil(id) else HasilSimpan.TidakDitemukan
    }

    /** true bila ada record yang terhapus. */
    suspend fun hapus(id: Long): Boolean = dao.deleteById(id) > 0

    suspend fun ambil(id: Long): CatatanEntity? = dao.getById(id)

    suspend fun hitung(): Int = dao.hitung()

    fun observe(id: Long): Flow<CatatanEntity?> = dao.observeById(id)

    fun daftar(urutan: String): Flow<List<CatatanEntity>> =
        if (urutan == PreferensiAplikasi.TERLAMA) dao.observeTerlama() else dao.observeTerbaru()

    fun jumlah(): Flow<Int> = dao.observeJumlah()
}