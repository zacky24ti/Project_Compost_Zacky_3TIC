package com.example.zacky_3tic.Home

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.databinding.ItemHomeCompostBinding

class HomeCompostAdapter(
    private val compostList: List<CompostEntity>
) : RecyclerView.Adapter<HomeCompostAdapter.HomeCompostViewHolder>() {

    class HomeCompostViewHolder(val binding: ItemHomeCompostBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeCompostViewHolder {
        val binding = ItemHomeCompostBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HomeCompostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HomeCompostViewHolder, position: Int) {
        val item = compostList[position]
        with(holder.binding) {
            tvCompostTitle.text = item.namaKompos
            tvCompostBahan.text = "Bahan: ${item.jenisBahan}"
            tvCompostStatus.text = "● ${item.status}"
            tvCompostDate.text = "Mulai: ${item.tanggalMulai}"

            if (item.fotoUri.isNotBlank()) {
                Glide.with(holder.itemView.context)
                    .load(item.fotoUri)
                    .centerCrop()
                    .into(itemImg)
            } else {
                itemImg.setImageResource(R.drawable.compostlogo)
            }

            cardCompost.setOnClickListener {
                val context = holder.itemView.context
                val intent = Intent(context, MonitoringActivity::class.java)
                intent.putExtra("KOMPOS_ID", item.id)
                intent.putExtra("KOMPOS_NAMA", item.namaKompos)
                context.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int = compostList.size
}
