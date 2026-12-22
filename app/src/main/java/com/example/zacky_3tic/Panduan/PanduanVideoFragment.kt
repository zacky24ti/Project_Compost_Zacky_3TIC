package com.example.zacky_3tic.Panduan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zacky_3tic.databinding.FragmentPanduanVideoBinding

class PanduanVideoFragment : Fragment() {
    private var _binding: FragmentPanduanVideoBinding? = null
    private val binding get() = _binding!!

    private val videoList = listOf(
        PanduanItemModel(
            "Tutorial Pembuatan Kompos Padat",
            "Video panduan lengkap cara mengolah sampah organik dapur menjadi pupuk padat berkualitas tinggi.",
            "YouTube Lingkungan",
            "https://m.youtube.com/results?search_query=tutorial+pembuatan+kompos+padat+rumah+tangga"
        ),
        PanduanItemModel(
            "Tips Mencegah Bau pada Kompos",
            "Cara mengatasi bau tak sedap dan menjaga sirkulasi udara yang baik dalam wadah kompos.",
            "YouTube Edukasi Hijau",
            "https://m.youtube.com/results?search_query=cara+mengatasi+kompos+berbau+busuk"
        ),
        PanduanItemModel(
            "Membuat Kompos Cair Organik (POC)",
            "Manfaatkan air lindi atau sisa cucian beras untuk pupuk cair tanaman di pekarangan rumah.",
            "YouTube Urban Farming",
            "https://m.youtube.com/results?search_query=cara+membuat+pupuk+organik+cair+poc"
        ),
        PanduanItemModel(
            "Pengenalan Komposter Takakura",
            "Mengenal berbagai jenis komposter drum dan metode Takakura untuk skala rumah tangga.",
            "YouTube Zero Waste ID",
            "https://m.youtube.com/results?search_query=cara+membuat+komposter+takakura"
        ),
        PanduanItemModel(
            "Panen Kompos Siap Pakai",
            "Ciri-ciri fisik kompos yang sudah matang, gembur, berbau tanah, dan siap digunakan.",
            "YouTube Tani Organik",
            "https://m.youtube.com/results?search_query=ciri+ciri+kompos+matang+siap+panen"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanVideoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = PanduanRecyclerAdapter(videoList) { selected ->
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
