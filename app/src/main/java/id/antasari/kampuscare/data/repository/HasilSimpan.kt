package id.antasari.kampuscare.data.repository

sealed interface HasilSimpan {
    data class Berhasil(val id: Long) : HasilSimpan
    data class TidakValid(val galat: Map<BidangForm, String>) : HasilSimpan
    data object TidakDitemukan : HasilSimpan
    data class Gagal(val pesan: String) : HasilSimpan
}