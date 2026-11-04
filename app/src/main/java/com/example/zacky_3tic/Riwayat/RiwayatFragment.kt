package com.example.zacky_3tic.Riwayat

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
import com.example.zacky_3tic.R
import com.example.zacky_3tic.databinding.FragmentRiwayatBinding

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private val riwayatList = listOf(
        RiwayatModel("Kompos Rumah", "6 Oktober – 20 November", "3.5 kg sisa sayuran & daun kering", "Selesai"),
        RiwayatModel("Kompos Dapur", "1 Desember – 10 Januari", "2 kg sisa buah & kulit telur", "Selesai"),
        RiwayatModel("Kompos Daun Taman", "15 Januari – 28 Februari", "5 kg dedaunan kering & ranting", "Selesai"),
        RiwayatModel("Kompos Sisa Sayuran", "3 Maret – 15 April", "2.5 kg sisa sayuran segar", "Proses"),
        RiwayatModel("Kompos Kulit Buah", "10 April – 25 Mei", "3 kg kulit buah dan limbah dapur", "Selesai"),
        RiwayatModel("Kompos Daun Kering", "1 Juni – 20 Juli", "4 kg daun kering kebun", "Selesai"),
        RiwayatModel("Kompos Campuran Organik", "5 Agustus – 18 September", "3.2 kg sampah organik serbaguna", "Selesai"),
        RiwayatModel("Kompos Kebun Mini", "1 Oktober – 15 November", "2.8 kg rumput dan dedaunan", "Selesai")
    )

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

        // Memasang Toolbar
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "Riwayat Kompos"

        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_search -> {
                        Toast.makeText(requireContext(), "Search Clicked", Toast.LENGTH_SHORT).show()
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

        val adapter = RiwayatAdapter(requireContext(), riwayatList)
        binding.listRiwayatItems.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
