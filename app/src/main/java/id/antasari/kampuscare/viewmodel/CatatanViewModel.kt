class CatatanViewModel(
    private val repository: CatatanRepository
) : ViewModel() {

    fun tambahCatatan(
        judul: String,
        kategori: String,
        lokasi: String,
        deskripsi: String
    ) {
        viewModelScope.launch {
            // Validasi kemudian simpan melalui repository
        }
    }
}