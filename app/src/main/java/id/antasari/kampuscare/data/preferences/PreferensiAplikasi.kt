package id.antasari.kampuscare.data.preferences

import android.content.Context
import android.content.SharedPreferences

class PreferensiAplikasi(context: Context) {

    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(
            "kampuscare_preferences",
            Context.MODE_PRIVATE
        )

    companion object {
        private const val KEY_URUTAN = "urutan_catatan"

        const val TERBARU = "terbaru"
        const val TERLAMA = "terlama"
    }

    /** Menyimpan pilihan urutan daftar (dipulihkan saat aplikasi dibuka ulang). */
    fun simpanUrutan(urutan: String) {
        val nilai = if (urutan == TERLAMA) TERLAMA else TERBARU
        preferences.edit().putString(KEY_URUTAN, nilai).apply()
    }

    fun ambilUrutan(): String {
        return if (preferences.getString(KEY_URUTAN, TERBARU) == TERLAMA) TERLAMA else TERBARU
    }
}