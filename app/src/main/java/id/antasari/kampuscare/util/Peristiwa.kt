package id.antasari.kampuscare.util

/** Pembungkus event sekali-pakai agar hasil simpan/hapus tidak diproses ulang saat rotasi. */
class Peristiwa<out T>(private val isi: T) {
    private var sudahDiambil = false

    fun ambilJikaBelum(): T? =
        if (sudahDiambil) null else {
            sudahDiambil = true
            isi
        }
}