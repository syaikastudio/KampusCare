# KampusCare — Aplikasi Catatan Fasilitas Kampus

UTS Pemrograman Mobile 20261 · Teknologi Informasi · UIN Antasari Banjarmasin

## Identitas
| |                   |
|---|-------------------|
| Nama | Ghini Righida Syaika |
| NIM | 240104040153      |
| Kelas | TI24A   |

## Versi alat
| Alat | Versi |
|---|---|
| Android Studio | (isi) |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| KSP | 2.3.4 |
| Room | 2.8.5 |
| Material Components | 1.14.0 |
| compileSdk / targetSdk / minSdk | 37 / 37 / 26 |

## Cara menjalankan
1. Buka folder proyek di Android Studio, tunggu Gradle Sync selesai.
2. Pilih emulator atau perangkat (API 26+), tekan **Run**.
3. Terminal: `./gradlew assembleDebug` (APK ada di `app/build/outputs/apk/debug/`).
4. Uji unit: `./gradlew testDebugUnitTest`; uji instrumented: `./gradlew connectedDebugAndroidTest`.

## Fitur
- Tambah, lihat, ubah, hapus catatan fasilitas (CRUD) tersimpan di Room (SQLite).
- Validasi formulir dengan pesan perbaikan; input tidak hilang saat validasi gagal maupun rotasi.
- Hapus melalui dialog konfirmasi.
- Urutan daftar terbaru/terlama disimpan di SharedPreferences.
- Kondisi UI: memuat, kosong, gagal, berhasil.

## Struktur aplikasi
```
data/entity       CatatanEntity
data/dao          CatatanDao
data/database     KampusCareDatabase (skema diekspor ke app/schemas)
data/repository   CatatanRepository, ValidasiCatatan, HasilSimpan
data/preferences  PreferensiAplikasi (SharedPreferences)
viewmodel         CatatanViewModel, DaftarUiState
adapter           CatatanAdapter (RecyclerView + DiffUtil)
ui/beranda|daftar|rincian|pengaturan   Fragment (di dalam MainActivity)
ui/form           FormActivity (explicit Intent, EXTRA_ID)
```
Alur simpan: tombol **Simpan ke Perangkat** → `FormActivity.kirimFormulir()` →
`CatatanViewModel.simpan()` → `CatatanRepository.tambah/ubah()` (validasi) → `CatatanDao`
→ Room/SQLite → `Flow` → `LiveData` → daftar & beranda diperbarui otomatis.

## Hasil uji
Isi tabel U01–U15 (hasil aktual, status, bukti, perbaikan) pada laporan PDF.
Uji otomatis: `ValidasiCatatanTest` (JVM) dan `CatatanRepositoryTest` (instrumented).

## Keterbatasan
- Tidak ada sinkronisasi cloud atau lampiran foto.
- Tema hanya terang.
- Uji rotasi, force stop, dan layar sempit dilakukan manual.