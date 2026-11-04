package com.example.zacky_3tic.Riwayat

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.zacky_3tic.databinding.ItemRiwayatBinding
import com.google.android.material.snackbar.Snackbar

class RiwayatAdapter(
    context: Context,
    private val riwayatList: List<RiwayatModel>
) : ArrayAdapter<RiwayatModel>(context, 0, riwayatList) {

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val binding = ItemRiwayatBinding.inflate(
            LayoutInflater.from(context), parent, false
        )
        val view = binding.root
        val data = riwayatList[position]

        binding.textTitle.text = data.title
        binding.textDate.text = data.date
        binding.textDesc.text = data.desc
        binding.textStatus.text = data.status

        // Aksi klik pada item riwayat dengan Snackbar kustom
        view.setOnClickListener {
            Snackbar.make(
                parent,
                "🌿 Memuat detail arsip: ${data.title} (${data.status})",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        return view
    }
}
