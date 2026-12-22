package com.example.zacky_3tic.Panduan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zacky_3tic.databinding.FragmentPanduanBeritaBinding

class PanduanBeritaFragment : Fragment() {
    private var _binding: FragmentPanduanBeritaBinding? = null
    private val binding get() = _binding!!

    private val beritaList = listOf(
        PanduanItemModel(
            "Cara Membuat Kompos Sendiri di Rumah dengan Mudah",
            "Panduan komprehensif mengolah sampah organik rumah tangga menjadi pupuk berkualitas.",
            "Halodoc",
            "https://www.halodoc.com/artikel/cara-membuat-kompos-sendiri-di-rumah-dengan-mudah-dan-murah"
        ),
        PanduanItemModel(
            "Cara Buat Kompos Organik dari Limbah Dapur",
            "Langkah praktis mengolah limbah dapur organik tanpa menimbulkan bau tak sedap.",
            "Halodoc",
            "https://www.halodoc.com/artikel/cara-buat-kompos-organik-mudah-dari-limbah-rumah-tangga"
        ),
        PanduanItemModel(
            "Cara Membuat Kompos Sederhana & Cepat",
            "Teknik pematangan kompos cepat untuk skala pemula di lingkungan rumah.",
            "Halodoc",
            "https://www.halodoc.com/artikel/cara-membuat-kompos-sederhana-dan-cepat-di-rumah"
        ),
        PanduanItemModel(
            "Panduan Lengkap Cara Membuat Kompos",
            "Ulasan cara membuat kompos dengan peralatan sederhana yang ada di rumah.",
            "Liputan6",
            "https://www.liputan6.com/hot/read/6303004/cara-membuat-kompos"
        ),
        PanduanItemModel(
            "Cara Buat Kompos (Takakura & Vermikompos)",
            "Mengenal metode Takakura dan vermikompos untuk pengolahan sampah rumah tangga.",
            "Liputan6",
            "https://www.liputan6.com/hot/read/8307355/cara-buat-kompos-di-rumah"
        ),
        PanduanItemModel(
            "Olah Sampah Dapur Jadi Kompos",
            "Tutorial DIY mengolah sisa makanan menjadi nutrisi terbaik untuk tanaman.",
            "IDN Times",
            "https://www.idntimes.com/life/diy/cara-membuat-kompos-c1c2-01-5jrb6-b7718n"
        ),
        PanduanItemModel(
            "Cara Membuat Kompos Daun Tanpa Cincang",
            "12 langkah mudah mengolah sampah daun kering menjadi kompos gembur.",
            "Merdeka.com",
            "https://www.merdeka.com/trending/read/8342824/cara-membuat-kompos-daun-tanpa-perlu-dicacah-praktikkan-12-langkah-ini-di-rumah"
        ),
        PanduanItemModel(
            "Tutorial Mudah Membuat Pupuk Kompos Organik",
            "Edukasi praktis pembuatan pupuk organik untuk menjaga kesuburan tanah.",
            "Detik Jabar",
            "https://www.detik.com/jabar/berita/d-8490908/tutorial-mudah-membuat-pupuk-kompos-organik"
        ),
        PanduanItemModel(
            "Sampah Dapur Jangan Dibuang",
            "Himbauan edukatif memanfaatkan sisa dapur menjadi pupuk tanaman.",
            "Antara News",
            "https://www.antaranews.com/berita/5784805/sampah-dapur-jangan-dibuang-ini-cara-membuat-pupuk-kompos"
        ),
        PanduanItemModel(
            "Panduan Operasional Pengomposan Kota Bandung",
            "Dokumen manual operasional pengomposan resmi dalam format PDF.",
            "IGES Manual",
            "https://www.iges.or.jp/en/publication_documents/pub/training/id/10749/Bandung_compost_manual_bahasa.pdf"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanBeritaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = PanduanRecyclerAdapter(beritaList) { selected ->
            val intent = Intent(requireContext(), ArticleWebViewActivity::class.java)
            intent.putExtra("EXTRA_URL", selected.url)
            intent.putExtra("EXTRA_TITLE", selected.title)
            startActivity(intent)
        }
        binding.rvPanduan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPanduan.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
