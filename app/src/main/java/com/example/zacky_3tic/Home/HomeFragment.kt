package com.example.zacky_3tic.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var adapter: HomeCompostAdapter
    private val activeCompostList = mutableListOf<CompostEntity>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getInstance(requireContext())

        // Mengatur Toolbar dengan warna putih
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "COMPOST"
            setDisplayHomeAsUpEnabled(false)
        }

        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_search -> {
                        val searchSheet = SearchBottomSheetDialogFragment()
                        searchSheet.show(childFragmentManager, "SEARCH_SHEET")
                        true
                    }
                    R.id.action_faq -> {
                        startActivity(Intent(requireContext(), FaqActivity::class.java))
                        true
                    }
                    R.id.action_settings -> {
                        Toast.makeText(requireContext(), "Settings Clicked", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        // Mengambil username dari SharedPreferences
        val sharedPref = requireActivity().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )
        val nama = sharedPref.getString("username", "Pengguna")
        binding.textViewGreetingTitle.text = "Selamat Datang, $nama"

        adapter = HomeCompostAdapter(activeCompostList)

        binding.rvActiveComposts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvActiveComposts.adapter = adapter

        // Tombol Buat Kompos Baru (FAB) -> BuatActivity
        binding.fabAddNote.setOnClickListener {
            val intent = Intent(requireContext(), BuatActivity::class.java)
            startActivity(intent)
        }

        // Banner Monitoring & Button Buka Monitoring (Pilihan Dialog Proyek Aktif)
        val openMonitoring = View.OnClickListener {
            if (activeCompostList.isNotEmpty()) {
                if (activeCompostList.size == 1) {
                    val intent = Intent(requireContext(), MonitoringActivity::class.java)
                    intent.putExtra("KOMPOS_ID", activeCompostList[0].id)
                    intent.putExtra("KOMPOS_NAMA", activeCompostList[0].namaKompos)
                    startActivity(intent)
                } else {
                    val compostNames = activeCompostList.map { it.namaKompos }.toTypedArray()
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Pilih Proyek Kompos Aktif")
                        .setItems(compostNames) { _, which ->
                            val selected = activeCompostList[which]
                            val intent = Intent(requireContext(), MonitoringActivity::class.java)
                            intent.putExtra("KOMPOS_ID", selected.id)
                            intent.putExtra("KOMPOS_NAMA", selected.namaKompos)
                            startActivity(intent)
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Kompos aktif belum tersedia. Silakan buat kompos baru terlebih dahulu!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        binding.cardBannerMonitoring.setOnClickListener(openMonitoring)
        binding.btnBukaMonitoringBanner.setOnClickListener(openMonitoring)

        // Menu "Kompos Aktif" di Grid Utama -> Smooth scroll ke section Daftar Kompos
        binding.menuKomposAktif.setOnClickListener {
            binding.nestedScrollView.smoothScrollTo(0, binding.rvActiveComposts.top)
        }

        binding.menuRiwayat.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)?.selectedItemId = R.id.riwayat
        }

        binding.menuPanduan.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)?.selectedItemId = R.id.panduan
        }

        binding.menuFaq.setOnClickListener {
            val intent = Intent(requireContext(), FaqActivity::class.java)
            startActivity(intent)
        }

        // --- LOGIKA KALKULATOR KOMPOS CERDAS (Nilai Tambah UAS dengan komentar) ---
        val calcBahanList = listOf(
            "Sisa sayuran & buah",
            "Daun kering & ranting",
            "Sisa makanan dapur",
            "Kotoran hewan ternak"
        )
        val calcAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, calcBahanList)
        binding.autoCalcBahan.setAdapter(calcAdapter)

        binding.btnHitungKalkulator.setOnClickListener {
            val kgStr = binding.edtCalcKg.text.toString().trim()
            val bahanPilihan = binding.autoCalcBahan.text.toString().trim()

            if (kgStr.isBlank()) {
                Toast.makeText(requireContext(), "Masukkan berat sampah organik terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val beratKg = kgStr.toDoubleOrNull() ?: 0.0
            if (beratKg <= 0) {
                Toast.makeText(requireContext(), "Berat sampah harus lebih dari 0 kg", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val estimasiHasilKg = beratKg * 0.45
            val estimasiHari = when {
                bahanPilihan.contains("Sisa sayuran", ignoreCase = true) -> 25
                bahanPilihan.contains("Daun kering", ignoreCase = true) -> 50
                bahanPilihan.contains("Sisa makanan", ignoreCase = true) -> 35
                bahanPilihan.contains("Kotoran hewan", ignoreCase = true) -> 45
                else -> 30
            }

            val hasilTeks = String.format(
                Locale.getDefault(),
                "Estimasi Pupuk Matang: ~%.1f kg\nEstimasi Waktu Panen: %d Hari",
                estimasiHasilKg,
                estimasiHari
            )
            binding.tvCalcResult.text = hasilTeks
            Toast.makeText(requireContext(), "Kalkulasi berhasil dihitung!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            loadComposts()
        }
    }

    private fun loadComposts() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = db.compostDao().getAllCompost()
            if (_binding != null) {
                activeCompostList.clear()
                // Hanya menampilkan kompos yang sedang diproses (belum selesai)
                activeCompostList.addAll(list.filter { !it.status.equals("Selesai", ignoreCase = true) })
                adapter.notifyDataSetChanged()
                
                // Memicu Staggered Entrance Animation pada RecyclerView Home
                binding.rvActiveComposts.scheduleLayoutAnimation()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvActiveComposts.adapter = null
        _binding = null
    }
}
