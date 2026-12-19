package id.antasari.kampuscare.data.repository

enum class BidangForm { JUDUL, KATEGORI, LOKASI, DESKRIPSI }

/** Data mentah dari formulir. */
data class InputCatatan(
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String
) {
    fun dibersihkan() = copy(
        judul = judul.trim(),
        kategori = kategori.trim(),
        lokasi = lokasi.trim(),
        deskripsi = deskripsi.trim()
    )
}

/** Aturan validasi (bagian D) — murni Kotlin sehingga mudah diuji di JVM. */
object ValidasiCatatan {
    const val JUDUL_MIN = 5
    const val JUDUL_MAX = 100
    const val LOKASI_MIN = 3
    const val LOKASI_MAX = 80
    const val DESKRIPSI_MIN = 20
    const val DESKRIPSI_MAX = 500

    val KATEGORI: List<String> =
        listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")

    /** Mengembalikan peta bidang -> pesan perbaikan. Kosong berarti valid. */
    fun validasi(input: InputCatatan): Map<BidangForm, String> {
        val galat = linkedMapOf<BidangForm, String>()

        cekPanjang("Judul", input.judul.trim(), JUDUL_MIN, JUDUL_MAX)
            ?.let { galat[BidangForm.JUDUL] = it }

        if (input.kategori.trim() !in KATEGORI) {
            galat[BidangForm.KATEGORI] = "Pilih salah satu kategori dari daftar."
        }

        cekPanjang("Lokasi", input.lokasi.trim(), LOKASI_MIN, LOKASI_MAX)
            ?.let { galat[BidangForm.LOKASI] = it }

        cekPanjang("Deskripsi", input.deskripsi.trim(), DESKRIPSI_MIN, DESKRIPSI_MAX)
            ?.let { galat[BidangForm.DESKRIPSI] = it }

        return galat
    }

    private fun cekPanjang(nama: String, teks: String, min: Int, max: Int): String? = when {
        teks.isEmpty() ->
            "$nama wajib diisi. Tulis $min–$max karakter."
        teks.length < min ->
            "$nama terlalu pendek (${teks.length} karakter). Tulis minimal $min karakter."
        teks.length > max ->
            "$nama terlalu panjang (${teks.length} karakter). Persingkat hingga maksimal $max karakter."
        else -> null
    }
}