package id.antasari.kampuscare.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Struktur tabel "catatan".
 * - id           : primary key otomatis, tidak berubah saat catatan diubah
 * - waktuDibuat  : epoch millis, diisi sekali saat pertama disimpan
 */
@Entity(tableName = "catatan")
data class CatatanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val waktuDibuat: Long
)