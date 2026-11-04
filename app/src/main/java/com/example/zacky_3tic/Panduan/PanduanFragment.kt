package com.example.zacky_3tic.Panduan

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import com.example.zacky_3tic.R
import com.example.zacky_3tic.databinding.FragmentPanduanBinding

class PanduanFragment : Fragment() {

    private var _binding: FragmentPanduanBinding? = null
    private val binding get() = _binding!!

    private val dataPanduan = listOf(
        mapOf(
            "title" to "Cara Membuat Kompos di Rumah",
            "desc" to "Pelajari langkah dasar mengolah sampah organik menjadi kompos.",
            "url" to "https://keslan.kemkes.go.id/view_artikel/1977/yuk-membuat-kompos-sederhana-di-rumah"
        ),
        mapOf(
            "title" to "Membuat Kompos dengan Mudah",
            "desc" to "Panduan mengolah sisa makanan dan sampah organik rumah tangga.",
            "url" to "https://www.halodoc.com/artikel/bagaimana-cara-membuat-kompos-sendiri-di-rumah-dengan-mudah"
        ),
        mapOf(
            "title" to "Tutorial Kompos Tanpa Bau",
            "desc" to "Tonton tutorial untuk membantu mengurangi bau saat pengomposan.",
            "url" to "https://www.youtube.com/watch?v=kwajGch9cKA"
        ),
        mapOf(
            "title" to "Mengenal Bahan untuk Kompos",
            "desc" to "Kenali bahan organik yang dapat digunakan dalam proses pengomposan.",
            "url" to "https://keslan.kemkes.go.id/view_artikel/1977/yuk-membuat-kompos-sederhana-di-rumah"
        ),
        mapOf(
            "title" to "Mengolah Sisa Sayuran",
            "desc" to "Manfaatkan sisa sayuran dapur sebagai bahan kompos.",
            "url" to "https://www.halodoc.com/artikel/bagaimana-cara-membuat-kompos-sendiri-di-rumah-dengan-mudah"
        ),
        mapOf(
            "title" to "Menjaga Kelembapan Kompos",
            "desc" to "Ketahui pentingnya menjaga kondisi bahan selama pengomposan.",
            "url" to "https://www.youtube.com/watch?v=kwajGch9cKA"
        ),
        mapOf(
            "title" to "Mengurangi Sampah Organik",
            "desc" to "Pelajari cara memanfaatkan sampah organik rumah tangga.",
            "url" to "https://keslan.kemkes.go.id/view_artikel/1977/yuk-membuat-kompos-sederhana-di-rumah"
        ),
        mapOf(
            "title" to "Panduan Dasar Pengomposan",
            "desc" to "Pelajari tahapan awal untuk mulai membuat kompos sendiri.",
            "url" to "https://www.halodoc.com/artikel/bagaimana-cara-membuat-kompos-sendiri-di-rumah-dengan-mudah"
        ),
        mapOf(
            "title" to "Memanfaatkan Daun Kering",
            "desc" to "Kenali penggunaan daun kering dalam campuran bahan kompos.",
            "url" to "https://keslan.kemkes.go.id/view_artikel/1977/yuk-membuat-kompos-sederhana-di-rumah"
        ),
        mapOf(
            "title" to "Mengolah Sisa Buah",
            "desc" to "Cari tahu cara memanfaatkan sisa buah untuk pengomposan.",
            "url" to "https://www.halodoc.com/artikel/bagaimana-cara-membuat-kompos-sendiri-di-rumah-dengan-mudah"
        ),
        mapOf(
            "title" to "Mengenali Kompos yang Matang",
            "desc" to "Pelajari ciri-ciri umum kompos yang sudah siap digunakan.",
            "url" to "https://www.youtube.com/watch?v=kwajGch9cKA"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "Panduan Kompos"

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

        val adapter = SimpleAdapter(
            requireContext(),
            dataPanduan,
            R.layout.item_panduan,
            arrayOf("title", "desc"),
            intArrayOf(R.id.textTitle, R.id.textDesc)
        )

        binding.listViewItems.adapter = adapter

        binding.listViewItems.setOnItemClickListener { _, _, position, _ ->
            val url = dataPanduan[position]["url"]

            if (!url.isNullOrBlank()) {
                bukaWeb(url)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Tautan panduan tidak tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun bukaWeb(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Tidak dapat membuka halaman web",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
