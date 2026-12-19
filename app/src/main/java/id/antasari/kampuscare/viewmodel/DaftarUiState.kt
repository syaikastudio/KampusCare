package id.antasari.kampuscare.viewmodel

import id.antasari.kampuscare.data.entity.CatatanEntity

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data object Kosong : DaftarUiState
    data class Berhasil(val data: List<CatatanEntity>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}