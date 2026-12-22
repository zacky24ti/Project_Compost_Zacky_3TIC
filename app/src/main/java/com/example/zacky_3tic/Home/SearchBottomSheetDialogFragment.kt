package com.example.zacky_3tic.Home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.databinding.DialogSearchBottomSheetBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class SearchBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogSearchBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val allRecommendations = mutableListOf<SearchItemModel>()
    private val filteredList = mutableListOf<SearchItemModel>()
    private lateinit var adapter: SearchAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSearchBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Populate Default Recommendations
        allRecommendations.clear()
        allRecommendations.add(SearchItemModel("Monitoring Kompos Aktif", "Halaman Pantau Suhu & Kelembapan Real-Time", "MONITORING"))
        allRecommendations.add(SearchItemModel("Riwayat Kompos & Panen", "Arsip Proyek & Total Terpanen (kg)", "RIWAYAT"))
        allRecommendations.add(SearchItemModel("Panduan & Edukasi Daur Ulang", "Artikel, Video & Jurnal Kompos", "PANDUAN"))
        allRecommendations.add(SearchItemModel("FAQ & Bantuan Mandiri", "Common Questions & Solusi Kompos Berbau", "FAQ"))

        // Fetch user composts from database to include in search!
        val db = AppDatabase.getInstance(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val list = db.compostDao().getAllCompost()
            for (c in list) {
                allRecommendations.add(
                    SearchItemModel(
                        title = c.namaKompos,
                        subtitle = "Kompos (${c.jenisBahan}) - Status: ${c.status}",
                        actionType = "KOMPOS_DETAIL",
                        extraId = c.id
                    )
                )
            }
            filterSearch("")
        }

        adapter = SearchAdapter(filteredList) { item ->
            handleNavigation(item)
            dismiss()
        }

        binding.rvSearchResults.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSearchResults.adapter = adapter

        // Real-Time Live Search Filter
        binding.edtSearchQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSearch(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.edtSearchQuery.text?.clear()
            filterSearch("")
        }
    }

    private fun filterSearch(query: String) {
        filteredList.clear()
        if (query.isBlank()) {
            filteredList.addAll(allRecommendations)
        } else {
            val q = query.trim().lowercase()
            filteredList.addAll(allRecommendations.filter {
                it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
            })
        }
        adapter.notifyDataSetChanged()
    }

    private fun handleNavigation(item: SearchItemModel) {
        val act = activity ?: return
        when (item.actionType) {
            "MONITORING" -> {
                val intent = Intent(act, MonitoringActivity::class.java)
                startActivity(intent)
            }
            "RIWAYAT" -> {
                act.findViewById<BottomNavigationView>(R.id.bottom_nav_view)?.selectedItemId = R.id.riwayat
            }
            "PANDUAN" -> {
                act.findViewById<BottomNavigationView>(R.id.bottom_nav_view)?.selectedItemId = R.id.panduan
            }
            "FAQ" -> {
                val intent = Intent(act, FaqActivity::class.java)
                startActivity(intent)
            }
            "KOMPOS_DETAIL" -> {
                val intent = Intent(act, MonitoringActivity::class.java)
                intent.putExtra("KOMPOS_ID", item.extraId)
                intent.putExtra("KOMPOS_NAMA", item.title)
                startActivity(intent)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
