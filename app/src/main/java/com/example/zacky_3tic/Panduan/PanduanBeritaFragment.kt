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
            "Gerakan Zero Waste di Perkotaan",
            "Warga perumahan sukses mengolah 1 ton sampah organik per bulan menjadi pupuk kompos.",
            "Kompas.com",
            "https://www.kompas.com/skola/read/2021/07/06/120000369/zero-waste-pengertian-tujuan-manfaat-dan-cara-penerapannya"
        ),
        PanduanItemModel(
            "Inovasi Komposter Rumah Tangga",
            "Alat komposter otomatis tanpa bau kini jadi tren di kalangan ibu rumah tangga.",
            "Detik News",
            "https://m.detik.com/properti/tips-dan-panduan/d-6910103/cara-membuat-pupuk-kompos-dari-sampah-organik-rumah-tangga"
        ),
        PanduanItemModel(
            "Pentingnya Memilah Sampah dari Rumah",
            "Pemerintah galakkan edukasi pemilahan sampah organik dan anorganik sejak dini.",
            "Kompas Sains",
            "https://sains.kompas.com/read/2022/02/21/140000723/cara-memilah-sampah-organik-dan-anorganik-di-rumah"
        ),
        PanduanItemModel(
            "Kompos untuk Ketahanan Pangan Keluarga",
            "Memanfaatkan pupuk organik buatan sendiri untuk menanam sayuran hidroponik dan tabulampot.",
            "Tempo.co",
            "https://nasional.tempo.co/read/1563212/manfaat-pupuk-kompos-untuk-tanaman-dan-lingkungan"
        ),
        PanduanItemModel(
            "Edukasi Pengolahan Sampah Organik",
            "Anak muda kembangkan pelatihan pengomposan mandiri gratis untuk warga sekitar.",
            "Kompas Edukasi",
            "https://www.kompas.com/edu/read/2022/03/15/150000171/cara-membuat-kompos-dari-sampah-dapur"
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
