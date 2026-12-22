package com.example.zacky_3tic.Riwayat

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zacky_3tic.R
import com.example.zacky_3tic.Tutorial.TutorialMessageActivity
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.databinding.FragmentRiwayatBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase
    private lateinit var adapter: CompostRecyclerAdapter
    private val allCompostList = mutableListOf<CompostEntity>()
    private val displayedList = mutableListOf<CompostEntity>()
    private var currentFilter = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())

        // Memasang Toolbar
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "Riwayat Kompos"

        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.message_toolbar_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_tutorial -> {
                        startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        adapter = CompostRecyclerAdapter(displayedList) { compost ->
            deleteCompost(compost)
        }

        binding.listRiwayatItems.layoutManager = LinearLayoutManager(requireContext())
        binding.listRiwayatItems.adapter = adapter

        // ChipGroup Filter Listener dengan Smooth Layout & Staggered Animation
        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            if (selectedChipId != null) {
                val chip = group.findViewById<Chip>(selectedChipId)
                currentFilter = chip.text.toString()
                filterData(currentFilter)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            fetchCompostData()
        }
    }

    private fun fetchCompostData() {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = db.compostDao().getAllCompost()
            allCompostList.clear()
            allCompostList.addAll(result)

            // Hitung Total Terpanen (kg) dari status "Selesai" dan Total Kompos
            var totalKg = 0.0
            for (item in allCompostList) {
                if (item.status.equals("Selesai", ignoreCase = true)) {
                    totalKg += parseKg(item.jumlahBahan)
                }
            }

            val totalKgStr = if (totalKg % 1.0 == 0.0) totalKg.toInt().toString() else totalKg.toString()
            binding.textTotalTerpanen.text = "Total Terpanen: $totalKgStr kg"
            binding.textTotalKompos.text = "Total: ${allCompostList.size} Kompos"

            filterData(currentFilter)
        }
    }

    private fun parseKg(jumlahStr: String): Double {
        return try {
            val numeric = jumlahStr.replace("kg", "").trim()
            numeric.toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    private fun filterData(filter: String) {
        displayedList.clear()
        if (filter == "Semua") {
            displayedList.addAll(allCompostList)
        } else if (filter.equals("Proses", ignoreCase = true)) {
            displayedList.addAll(allCompostList.filter {
                it.status.contains("Proses", ignoreCase = true) || it.status.contains("Diproses", ignoreCase = true) || it.status.contains("Berjalan", ignoreCase = true)
            })
        } else {
            displayedList.addAll(allCompostList.filter {
                it.status.equals(filter, ignoreCase = true) || it.status.contains(filter, ignoreCase = true)
            })
        }
        adapter.notifyDataSetChanged()
        
        // Memicu Staggered Animation setiap kali filter chip diklik atau data diperbarui
        binding.listRiwayatItems.scheduleLayoutAnimation()
    }

    private fun deleteCompost(compost: CompostEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.compostDao().deleteCompost(compost)
            fetchCompostData()
            Toast.makeText(requireContext(), "Kompos berhasil dihapus dari riwayat", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.listRiwayatItems.adapter = null
        _binding = null
    }
}
