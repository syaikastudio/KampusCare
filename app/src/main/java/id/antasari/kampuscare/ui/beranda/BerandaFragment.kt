package id.antasari.kampuscare.ui.beranda

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import id.antasari.kampuscare.R
import id.antasari.kampuscare.databinding.FragmentBerandaBinding
import id.antasari.kampuscare.ui.form.FormActivity
import id.antasari.kampuscare.viewmodel.CatatanViewModel

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnTambah.setOnClickListener {
            startActivity(FormActivity.intentTambah(requireContext()))
        }

        // Jumlah dibaca langsung dari database (Room Flow -> LiveData)
        viewModel.jumlah.observe(viewLifecycleOwner) { jumlah ->
            binding.tvJumlah.text = jumlah.toString()
            binding.tvStatusJumlah.setText(
                if (jumlah == 0) R.string.beranda_status_kosong else R.string.beranda_status_ada
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}