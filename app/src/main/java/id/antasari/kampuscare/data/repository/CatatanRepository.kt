fun validasi(
    judul: String,
    kategori: String,
    lokasi: String,
    deskripsi: String
): String? {

    if (judul.trim().length !in 5..100) {
        return "Judul harus 5–100 karakter."
    }

    if (kategori !in listOf(
            "Penerangan",
            "Kebersihan",
            "Perabot",
            "Jaringan",
            "Lainnya"
        )) {
        return "Silakan pilih kategori."
    }

    if (lokasi.trim().length !in 3..80) {
        return "Lokasi harus 3–80 karakter."
    }

    if (deskripsi.trim().length !in 20..500) {
        return "Deskripsi harus 20–500 karakter."
    }

    return null
}