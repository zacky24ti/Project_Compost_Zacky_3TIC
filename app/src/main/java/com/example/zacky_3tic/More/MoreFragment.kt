package com.example.zacky_3tic.More

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.zacky_3tic.databinding.FragmentMoreBinding

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    // code yg ditambahkan: data panduan kompos beserta tautan web

    // code yg ditambahkan: data panduan kompos beserta tautan web

    // code yg ditambahkan: 12 data panduan kompos beserta tautan web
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
        ),
        mapOf(
            "title" to "Menggunakan Kompos untuk Tanaman",
            "desc" to "Pelajari pemanfaatan kompos untuk mendukung pertumbuhan tanaman.",
            "url" to "https://keslan.kemkes.go.id/view_artikel/1977/yuk-membuat-kompos-sederhana-di-rumah"
        )
    )



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // code yg ditambahkan: membuat binding
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mengatur Toolbar
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "Panduan Kompos"

        // code yg ditambahkan: menampilkan daftar panduan
        val adapter = SimpleAdapter(
            requireContext(),
            dataPanduan,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )

        binding.listViewItems.adapter = adapter

        // code yg ditambahkan: membuka halaman web saat panduan dipilih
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

    // code yg ditambahkan: fungsi untuk membuka panduan melalui browser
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
        // code yg ditambahkan: membersihkan binding
        _binding = null
    }
}
