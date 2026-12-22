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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zacky_3tic.R
import com.example.zacky_3tic.Tutorial.TutorialMessageActivity
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.data.api.RetrofitClient
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.databinding.FragmentRiwayatBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

        // ItemTouchHelper untuk Gesture Swipe-to-Delete ke Kiri
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (pos in displayedList.indices) {
                    val itemToDelete = displayedList[pos]
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Hapus Proyek Kompos")
                        .setMessage("Yakin ingin menghapus '${itemToDelete.namaKompos}' dari riwayat dan cloud?")
                        .setPositiveButton("Ya") { _, _ -> deleteCompost(itemToDelete) }
                        .setNegativeButton("Batal") { _, _ -> adapter.notifyItemChanged(pos) }
                        .setOnCancelListener { adapter.notifyItemChanged(pos) }
                        .show()
                }
            }
        })
        itemTouchHelper.attachToRecyclerView(binding.listRiwayatItems)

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
            try {
                // 1. Hapus dari Room Database Lokal
                db.compostDao().deleteCompost(compost)

                // 2. Hapus dari Supabase Cloud berdasarkan nama_kompos yang cocok (eq.namaKompos)
                withContext(Dispatchers.IO) {
                    try {
                        RetrofitClient.service.deleteCompost(
                            RetrofitClient.API_KEY,
                            "Bearer ${RetrofitClient.API_KEY}",
                            "eq.${compost.namaKompos}"
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                fetchCompostData()
                Toast.makeText(requireContext(), "Kompos '${compost.namaKompos}' berhasil dihapus!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menghapus kompos: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.listRiwayatItems.adapter = null
        _binding = null
    }
}
