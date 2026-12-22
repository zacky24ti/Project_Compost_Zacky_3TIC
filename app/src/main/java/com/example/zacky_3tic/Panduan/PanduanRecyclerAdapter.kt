package com.example.zacky_3tic.Panduan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.zacky_3tic.databinding.ItemPanduanRecyclerBinding

class PanduanRecyclerAdapter(
    private val itemList: List<PanduanItemModel>,
    private val onItemClick: (PanduanItemModel) -> Unit
) : RecyclerView.Adapter<PanduanRecyclerAdapter.PanduanViewHolder>() {

    inner class PanduanViewHolder(val binding: ItemPanduanRecyclerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanduanViewHolder {
        val binding = ItemPanduanRecyclerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PanduanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanduanViewHolder, position: Int) {
        val item = itemList[position]
        with(holder.binding) {
            tvTitle.text = item.title
            tvKeterangan.text = item.keterangan
            tvSumber.text = "Sumber: ${item.sumber}"
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = itemList.size
}
