package id.antasari.kampuscare

import android.os.Bundle
import android.util.Log
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import id.antasari.kampuscare.databinding.ActivityMainBinding
import id.antasari.kampuscare.ui.NavigasiUtama
import id.antasari.kampuscare.ui.beranda.BerandaFragment
import id.antasari.kampuscare.ui.daftar.DaftarFragment
import id.antasari.kampuscare.ui.pengaturan.PengaturanFragment
import id.antasari.kampuscare.ui.rincian.RincianFragment
import id.antasari.kampuscare.util.aktifkanEdgeToEdgeTerang

/** Induk Fragment Beranda, Daftar, Rincian, dan Pengaturan. */
class MainActivity : AppCompatActivity(), NavigasiUtama {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        catat("onCreate (dipulihkan=${savedInstanceState != null})")
        aktifkanEdgeToEdgeTerang()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            // Inset bawah/kiri/kanan untuk bottom nav ditangani BottomNavigationView sendiri.
            binding.root.setPadding(0, bars.top, 0, 0)
            binding.fragmentContainer.setPadding(bars.left, 0, bars.right, 0)
            insets
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            pilihTab(item.itemId)
            true
        }
        // Menekan tab yang sedang aktif saat Rincian terbuka -> kembali ke layar tab
        binding.bottomNav.setOnItemReselectedListener {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.menu_beranda
        }

        onBackPressedDispatcher.addCallback(this) {
            when {
                supportFragmentManager.backStackEntryCount > 0 ->
                    supportFragmentManager.popBackStack()
                binding.bottomNav.selectedItemId != R.id.menu_beranda ->
                    binding.bottomNav.selectedItemId = R.id.menu_beranda
                else -> {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }

    private fun pilihTab(itemId: Int) {
        val (tag, buat) = when (itemId) {
            R.id.menu_daftar -> "tab_daftar" to { DaftarFragment() as Fragment }
            R.id.menu_pengaturan -> "tab_pengaturan" to { PengaturanFragment() as Fragment }
            else -> "tab_beranda" to { BerandaFragment() as Fragment }
        }

        val saatIni = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (saatIni?.tag == tag && supportFragmentManager.backStackEntryCount == 0) return

        // Pindah tab tidak menumpuk back stack
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, buat(), tag)
            .commit()
    }

    override fun bukaRincian(id: Long) {
        val saatIni = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        if (saatIni is RincianFragment) return // cegah ketukan ganda

        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainer, RincianFragment.baru(id))
            .addToBackStack(null)
            .commit()
    }

    // ---- Pengamatan lifecycle (Praktikum 02) ----
    private fun catat(peristiwa: String) = Log.d(TAG, "MainActivity.$peristiwa")

    override fun onStart() { super.onStart(); catat("onStart") }
    override fun onResume() { super.onResume(); catat("onResume") }
    override fun onPause() { catat("onPause"); super.onPause() }
    override fun onStop() { catat("onStop"); super.onStop() }
    override fun onDestroy() { catat("onDestroy (isChangingConfigurations=$isChangingConfigurations)"); super.onDestroy() }

    companion object {
        const val TAG = "KampusCareLifecycle"
    }
}