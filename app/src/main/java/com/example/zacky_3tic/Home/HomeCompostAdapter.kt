package com.example.zacky_3tic.Home

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.databinding.ItemHomeCompostBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
        val context = holder.itemView.context
        val db = AppDatabase.getInstance(context)

        with(holder.binding) {
            tvCompostTitle.text = item.namaKompos
            tvCompostBahan.text = "Bahan: ${item.jenisBahan}"
            tvCompostStatus.text = "● ${item.status}"
            tvCompostDate.text = "Mulai: ${item.tanggalMulai}"

            if (item.fotoUri.isNotBlank()) {
                Glide.with(context)
                    .load(item.fotoUri)
                    .centerCrop()
                    .into(itemImg)
            } else {
                itemImg.setImageResource(R.drawable.compostlogo)
            }

            // Hitung Target Hari berdasarkan jenis bahan
            val targetDays = when {
                item.jenisBahan.contains("Testing Express", ignoreCase = true) -> 1
                item.jenisBahan.contains("Sisa sayuran", ignoreCase = true) -> 25
                item.jenisBahan.contains("Daun kering", ignoreCase = true) -> 50
                item.jenisBahan.contains("Sisa makanan", ignoreCase = true) -> 35
                item.jenisBahan.contains("Kotoran hewan", ignoreCase = true) -> 45
                else -> 30
            }

            // Awal baru dibuat = 0% progress
            if (item.status.equals("Selesai", ignoreCase = true)) {
                progressCompost.progress = 100
                tvCompostDays.text = "Hari $targetDays / $targetDays hari"
                tvCompostStage.text = "Siap Panen (100%)"
            } else {
                // Hitung progress dinamis berdasarkan jumlah perawatan
                CoroutineScope(Dispatchers.IO).launch {
                    val careCount = db.perawatanDao().getPerawatanByCompostId(item.id).size
                    val currentDays = (careCount * 3).coerceAtMost(targetDays)
                    val percent = if (targetDays == 1 && careCount > 0) 100 else if (targetDays > 0) ((currentDays.toDouble() / targetDays) * 100).toInt().coerceAtMost(100) else 0

                    val stageStr = when {
                        percent == 0 -> "Baru Dibuat (0%)"
                        percent < 30 -> "Tahap Awal Mesofilik ($percent%)"
                        percent < 70 -> "Tahap Aktif Termofilik ($percent%)"
                        else -> "Tahap Pematangan ($percent%)"
                    }

                    withContext(Dispatchers.Main) {
                        progressCompost.progress = percent
                        tvCompostDays.text = "Hari $currentDays / $targetDays hari"
                        tvCompostStage.text = stageStr
                    }
                }
            }

            cardCompost.setOnClickListener {
                val intent = Intent(context, MonitoringActivity::class.java)
                intent.putExtra("KOMPOS_ID", item.id)
                intent.putExtra("KOMPOS_NAMA", item.namaKompos)
                context.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int = compostList.size
}
