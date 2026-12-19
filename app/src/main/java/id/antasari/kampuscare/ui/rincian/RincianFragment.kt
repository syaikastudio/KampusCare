package id.antasari.kampuscare.ui.rincian

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import id.antasari.kampuscare.R
import id.antasari.kampuscare.data.entity.CatatanEntity
import id.antasari.kampuscare.databinding.FragmentRincianBinding
import id.antasari.kampuscare.ui.form.FormActivity
import id.antasari.kampuscare.util.FormatWaktu
import id.antasari.kampuscare.viewmodel.CatatanViewModel

class RincianFragment : Fragment() {

    private var _binding: FragmentRincianBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels()

    private var idCatatan = ID_TIDAK_VALID
    private var catatanSaatIni: CatatanEntity? = null
    private var sedangMenghapus = false
    private var sudahKeluar = false
    private var dialogHapus: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        idCatatan = arguments?.getLong(ARG_ID, ID_TIDAK_VALID) ?: ID_TIDAK_VALID
        sedangMenghapus = savedInstanceState?.getBoolean(STATE_MENGHAPUS) ?: false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRincianBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        // Hanya mengirim ID; FormActivity membaca data terbaru dari database
        binding.btnUbah.setOnClickListener {
            startActivity(FormActivity.intentUbah(requireContext(), idCatatan))
        }
        binding.btnHapus.setOnClickListener { tampilkanKonfirmasiHapus() }

        viewModel.catatan(idCatatan).observe(viewLifecycleOwner) { catatan ->
            if (catatan == null) {
                // Saat proses hapus, keluar ditangani hasilHapus
                if (!sedangMenghapus && !sudahKeluar) {
                    sudahKeluar = true
                    Toast.makeText(requireContext(), R.string.pesan_tidak_ditemukan, Toast.LENGTH_LONG).show()
                    keluar()
                }
            } else {
                catatanSaatIni = catatan
                tampilkan(catatan)
            }
        }

        viewModel.hasilHapus.observe(viewLifecycleOwner) { peristiwa ->
            val berhasil = peristiwa?.ambilJikaBelum() ?: return@observe
            if (berhasil) {
                sudahKeluar = true
                Toast.makeText(requireContext(), R.string.pesan_dihapus, Toast.LENGTH_SHORT).show()
                keluar()
            } else {
                sedangMenghapus = false
                Snackbar.make(binding.root, R.string.pesan_gagal_hapus, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun tampilkan(c: CatatanEntity) {
        binding.tvJudul.text = c.judul
        binding.tvKategori.text = c.kategori
        binding.tvLokasi.text = c.lokasi
        binding.tvWaktu.text = FormatWaktu.format(c.waktuDibuat)
        binding.tvDeskripsi.text = c.deskripsi
    }

    private fun tampilkanKonfirmasiHapus() {
        val catatan = catatanSaatIni ?: return
        dialogHapus = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.hapus_judul)
            .setMessage(getString(R.string.hapus_pesan, catatan.judul))
            .setNegativeButton(R.string.aksi_batal, null) // Batal: data tetap
            .setPositiveButton(R.string.aksi_hapus) { _, _ ->
                sedangMenghapus = true
                viewModel.hapus(catatan.id)
            }
            .show()
    }

    private fun keluar() {
        if (isAdded) parentFragmentManager.popBackStack()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_MENGHAPUS, sedangMenghapus)
    }

    override fun onDestroyView() {
        dialogHapus?.dismiss()
        dialogHapus = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ID = "arg_id"
        private const val STATE_MENGHAPUS = "state_menghapus"
        private const val ID_TIDAK_VALID = -1L

        fun baru(id: Long) = RincianFragment().apply {
            arguments = bundleOf(ARG_ID to id)
        }
    }
}