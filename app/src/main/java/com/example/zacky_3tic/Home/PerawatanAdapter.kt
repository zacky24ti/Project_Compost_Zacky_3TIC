package com.example.zacky_3tic.Home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.zacky_3tic.data.entity.PerawatanEntity
import com.example.zacky_3tic.databinding.ItemPerawatanBinding

class PerawatanAdapter(
    private val perawatanList: List<PerawatanEntity>,
    private val onDelete: (PerawatanEntity) -> Unit
) : RecyclerView.Adapter<PerawatanAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPerawatanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPerawatanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = perawatanList[position]
        with(holder.binding) {
            tvTanggalPerawatan.text = item.tanggalPerawatan
            tvCatatanPerawatan.text = item.catatan
            tvTindakanKondisi.text = "Tindakan: ${item.tindakan} | Kondisi: ${item.kondisiKompos}"
            btnDeletePerawatan.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount(): Int = perawatanList.size
}
