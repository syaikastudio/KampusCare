package id.antasari.kampuscare.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.antasari.kampuscare.data.entity.CatatanEntity
import id.antasari.kampuscare.databinding.ItemCatatanBinding
import id.antasari.kampuscare.util.FormatWaktu

class CatatanAdapter(
    private val onItemClick: (Long) -> Unit
) : ListAdapter<CatatanEntity, CatatanAdapter.CatatanViewHolder>(DIFF) {

    class CatatanViewHolder(val binding: ItemCatatanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatatanViewHolder {
        val binding = ItemCatatanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CatatanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatatanViewHolder, position: Int) {
        val catatan = getItem(position)
        with(holder.binding) {
            tvJudul.text = catatan.judul
            tvKategori.text = catatan.kategori
            tvLokasi.text = catatan.lokasi
            tvWaktu.text = FormatWaktu.format(catatan.waktuDibuat)
            root.setOnClickListener { onItemClick(catatan.id) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CatatanEntity>() {
            override fun areItemsTheSame(a: CatatanEntity, b: CatatanEntity) = a.id == b.id
            override fun areContentsTheSame(a: CatatanEntity, b: CatatanEntity) = a == b
        }
    }
}