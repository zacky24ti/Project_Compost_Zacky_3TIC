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
            "Efektivitas Pupuk Organik Cair",
            "Studi pengaruh pemberian POC limbah rumah tangga terhadap pertumbuhan tanaman cabai rawit.",
            "Jurnal Pertanian Tropika",
            "https://www.kompas.com/homey/read/2021/04/18/143500276/cara-membuat-pupuk-organik-cair-dari-sampah-dapur"
        ),
        PanduanItemModel(
            "Analisis Kualitas Kompos Sampah Kota",
            "Perbandingan kandungan unsur hara makro pada metode komposter Takakura dan Aerob.",
            "Jurnal Sain Lingkungan",
            "https://sains.kompas.com/read/2022/02/21/140000723/cara-memilah-sampah-organik-dan-anorganik-di-rumah"
        ),
        PanduanItemModel(
            "Mikroorganisme Lokal (MOL) Tape",
            "Pemanfaatan MOL singkong sebagai aktivator alami dalam percepatan dekomposisi sampah.",
            "Jurnal Bioteknologi Pertanian",
            "https://www.kompas.com/edu/read/2022/03/15/150000171/cara-membuat-kompos-dari-sampah-dapur"
        ),
        PanduanItemModel(
            "Dampak Pengomposan terhadap TPST",
            "Evaluasi penurunan volume sampah organik di Tempat Pembuangan Akhir melalui program mandiri.",
            "Jurnal Teknik Lingkungan",
            "https://nasional.tempo.co/read/1563212/manfaat-pupuk-kompos-untuk-tanaman-dan-lingkungan"
        ),
        PanduanItemModel(
            "Ekonomi Sirkular Pengelolaan Sampah",
            "Analisis nilai ekonomis pengolahan sampah organik menjadi kompos bernilai jual tinggi.",
            "Jurnal Ekonomi Pertanian",
            "https://www.kompas.com/skola/read/2021/07/06/120000369/zero-waste-pengertian-tujuan-manfaat-dan-cara-penerapannya"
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
