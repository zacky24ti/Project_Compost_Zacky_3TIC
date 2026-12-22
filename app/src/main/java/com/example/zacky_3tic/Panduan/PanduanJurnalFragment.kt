package com.example.zacky_3tic.Panduan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.zacky_3tic.databinding.FragmentPanduanJurnalBinding

class PanduanJurnalFragment : Fragment() {
    private var _binding: FragmentPanduanJurnalBinding? = null
    private val binding get() = _binding!!

    private val jurnalList = listOf(
        PanduanItemModel(
            "Jurnal Agroekotek View (ULM)",
            "Penelitian ilmiah mengenai efektivitas pengomposan sampah organik.",
            "Agroekotek View ULM",
            "https://ppjp.ulm.ac.id/journals/index.php/agv/article/view/5091"
        ),
        PanduanItemModel(
            "Pemanfaatan Daun Sebagai Kompos (UMSU)",
            "Jurnal Pengabdian Prodikmas UMSU tentang aplikasi kompos daun untuk tanaman bawang merah.",
            "Prodikmas UMSU",
            "https://jurnal.umsu.ac.id/index.php/prodikmas/article/download/5746/4906"
        ),
        PanduanItemModel(
            "Pengelolaan Sampah Dapur Menjadi Kompos",
            "Jurnal Kreativitas Cendekia UNKHAIR mengenai program pengabdian masyarakat.",
            "UNKHAIR Journal",
            "https://ejournal.unkhair.ac.id/index.php/jkc/article/download/9131/5320"
        ),
        PanduanItemModel(
            "Pelatihan Kompos Takakura Berbasis Video",
            "Jurnal Abdimas Galuh UNIGAL tentang efektivitas modul edukasi video komposter.",
            "Abdimas Galuh",
            "https://jurnal.unigal.ac.id/abdimasgaluh/article/download/4088/3298"
        ),
        PanduanItemModel(
            "Kajian Pengelolaan Sampah Rumah Tangga (UGM)",
            "Dokumen tesis dan skripsi UGM tentang strategi pengelolaan sampah organik.",
            "ETD UGM Repository",
            "https://etd.repository.ugm.ac.id/home/detail_pencarian_downloadfiles/598049"
        ),
        PanduanItemModel(
            "Dokumen Kompos dan Media 3D (UMK)",
            "Karya ilmiah UMK tentang media edukasi visual pembuatan kompos.",
            "UMK Repository",
            "https://eprints.umk.ac.id/13138/2/BAB%20I.pdf"
        ),
        PanduanItemModel(
            "Buku Panduan Kompos Organik Bahasa Indonesia",
            "Dokumen panduan komprehensif pengomposan organik rumah tangga.",
            "IGES Japan",
            "https://www.iges.or.jp/en/publication_documents/pub/data/id/4922/Kompos_Organik_Bahasa.pdf"
        ),
        PanduanItemModel(
            "Laporan Pengolahan Limbah Dapur (UPN Jatim)",
            "Karya ilmiah KKN UPN Jatim mengenai konversi sisa makanan menjadi kompos.",
            "UPN Jatim Repository",
            "https://repository.upnjatim.ac.id/44002/2/bab%20i%20Laporan%20Kelompok.pdf"
        ),
        PanduanItemModel(
            "Modul Pembuatan Kompos Sampah Organik (UNAIR)",
            "Modul perkuliahan resmi Universitas Airlangga mengenai teknik komposter.",
            "UNAIR MyAmoora",
            "https://myamoora.unair.ac.id/mod/resource/view.php?id=7380"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanJurnalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = PanduanRecyclerAdapter(jurnalList) { selected ->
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
