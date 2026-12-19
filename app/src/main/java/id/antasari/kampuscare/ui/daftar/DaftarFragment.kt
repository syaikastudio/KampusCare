package id.antasari.kampuscare.ui.daftar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import id.antasari.kampuscare.adapter.CatatanAdapter
import id.antasari.kampuscare.databinding.FragmentDaftarBinding
import id.antasari.kampuscare.ui.NavigasiUtama
import id.antasari.kampuscare.ui.form.FormActivity
import id.antasari.kampuscare.viewmodel.CatatanViewModel
import id.antasari.kampuscare.viewmodel.DaftarUiState

class DaftarFragment : Fragment() {

    private var _binding: FragmentDaftarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatatanViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CatatanAdapter { id ->
            (requireActivity() as NavigasiUtama).bukaRincian(id)
        }
        binding.rvCatatan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCatatan.adapter = adapter

        val tambah = View.OnClickListener {
            startActivity(FormActivity.intentTambah(requireContext()))
        }
        binding.fabTambah.setOnClickListener(tambah)
        binding.btnBuatPertama.setOnClickListener(tambah)
        binding.btnCobaLagi.setOnClickListener { viewModel.muatUlang() }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                DaftarUiState.Memuat -> tampilkan(memuat = true)
                DaftarUiState.Kosong -> {
                    adapter.submitList(emptyList())
                    tampilkan(kosong = true)
                }
                is DaftarUiState.Berhasil -> {
                    adapter.submitList(state.data)
                    tampilkan(daftar = true)
                }
                is DaftarUiState.Gagal -> tampilkan(gagal = true)
            }
        }
    }

    private fun tampilkan(
        memuat: Boolean = false,
        kosong: Boolean = false,
        gagal: Boolean = false,
        daftar: Boolean = false
    ) {
        binding.progress.isVisible = memuat
        binding.layoutKosong.isVisible = kosong
        binding.layoutGagal.isVisible = gagal
        binding.rvCatatan.isVisible = daftar
        binding.fabTambah.isVisible = daftar
    }

    override fun onDestroyView() {
        binding.rvCatatan.adapter = null
        super.onDestroyView()
        _binding = null
    }
}