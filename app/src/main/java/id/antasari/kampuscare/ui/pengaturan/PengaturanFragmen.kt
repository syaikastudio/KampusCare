package id.antasari.kampuscare.ui.pengaturan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import id.antasari.kampuscare.R
import id.antasari.kampuscare.data.preferences.PreferensiAplikasi
import id.antasari.kampuscare.databinding.FragmentPengaturanBinding
import id.antasari.kampuscare.viewmodel.CatatanViewModel

class PengaturanFragment : Fragment() {

    private var _binding: FragmentPengaturanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPengaturanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Menampilkan pilihan yang tersimpan (dipulihkan dari SharedPreferences)
        viewModel.urutan.observe(viewLifecycleOwner) { urutan ->
            val id = if (urutan == PreferensiAplikasi.TERLAMA) R.id.rbTerlama else R.id.rbTerbaru
            if (binding.rgUrutan.checkedRadioButtonId != id) binding.rgUrutan.check(id)
        }

        binding.rgUrutan.setOnCheckedChangeListener { _, checkedId ->
            val pilihan = if (checkedId == R.id.rbTerlama) {
                PreferensiAplikasi.TERLAMA
            } else {
                PreferensiAplikasi.TERBARU
            }
            if (viewModel.urutan.value != pilihan) {
                viewModel.setUrutan(pilihan)
                Snackbar.make(binding.root, R.string.pesan_urutan_tersimpan, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}