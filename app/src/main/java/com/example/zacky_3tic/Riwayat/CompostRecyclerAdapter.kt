package com.example.zacky_3tic.Riwayat

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.zacky_3tic.R
import com.example.zacky_3tic.Home.MonitoringActivity
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.databinding.ItemRiwayatBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CompostRecyclerAdapter(
    private val compostList: List<CompostEntity>,
    private val onDelete: (CompostEntity) -> Unit
) : RecyclerView.Adapter<CompostRecyclerAdapter.CompostViewHolder>() {

    class CompostViewHolder(val binding: ItemRiwayatBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompostViewHolder {
        val binding = ItemRiwayatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CompostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompostViewHolder, position: Int) {
        val item = compostList[position]
        with(holder.binding) {
            textTitle.text = item.namaKompos
            textDate.text = "Mulai: ${item.tanggalMulai}"
            textDesc.text = "Bahan: ${item.jenisBahan}"
            textStatus.text = item.status

            if (item.fotoUri.isNotBlank()) {
                Glide.with(holder.itemView.context)
                    .load(item.fotoUri)
                    .centerCrop()
                    .into(itemImg)
            } else {
                itemImg.setImageResource(R.drawable.compostlogo)
            }

            // Klik item card membuka MonitoringActivity
            root.setOnClickListener {
                val context = holder.itemView.context
                val intent = Intent(context, MonitoringActivity::class.java)
                intent.putExtra("KOMPOS_ID", item.id)
                intent.putExtra("KOMPOS_NAMA", item.namaKompos)
                context.startActivity(intent)
            }

            btnDelete.setOnClickListener {
                MaterialAlertDialogBuilder(holder.itemView.context)
                    .setTitle("Hapus Proyek Kompos")
                    .setMessage("Yakin ingin menghapus '${item.namaKompos}' dari riwayat?")
                    .setPositiveButton("Ya") { _, _ -> onDelete(item) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    override fun getItemCount(): Int = compostList.size
}
