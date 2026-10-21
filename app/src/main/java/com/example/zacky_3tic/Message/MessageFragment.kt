package com.example.zacky_3tic.Message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.zacky_3tic.databinding.FragmentMessageBinding

class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    // code yg ditambahkan: data pesan bertema COMPOST

    // code yg ditambahkan: data riwayat kompos
    private val messageList = listOf(
        MessageModel("Kompos Rumah", "6 Okt – 20 Nov • 3,5 kg • Selesai", "https://i.pravatar.cc/150?img=47"),
        MessageModel("Kompos Dapur", "1 Des – 10 Jan • 2 kg • Selesai", "https://i.pravatar.cc/150?img=12"),
        MessageModel("Kompos Daun Taman", "15 Jan – 28 Feb • 5 kg • Selesai", "https://i.pravatar.cc/150?img=44"),
        MessageModel("Kompos Sisa Sayuran", "3 Mar – 15 Apr • 2,5 kg • Selesai", "https://i.pravatar.cc/150?img=13"),
        MessageModel("Kompos Kulit Buah", "10 Apr – 25 Mei • 3 kg • Selesai", "https://i.pravatar.cc/150?img=49"),
        MessageModel("Kompos Daun Kering", "1 Jun – 20 Jul • 4 kg • Selesai", "https://i.pravatar.cc/150?img=14"),
        MessageModel("Kompos Campuran Organik", "5 Agu – 18 Sep • 3,2 kg • Selesai", "https://i.pravatar.cc/150?img=45"),
        MessageModel("Kompos Kebun Mini", "1 Okt – 15 Nov • 2,8 kg • Selesai", "https://i.pravatar.cc/150?img=48"),
        MessageModel("Kompos Kulit Pisang", "3 Jan – 18 Feb • 1,8 kg • Selesai", "https://i.pravatar.cc/150?img=11"),
        MessageModel("Kompos Ampas Kopi", "10 Feb – 25 Mar • 2,2 kg • Selesai", "https://i.pravatar.cc/150?img=32"),
        MessageModel("Kompos Daun Mangga", "5 Mar – 20 Apr • 4,5 kg • Selesai", "https://i.pravatar.cc/150?img=15"),
        MessageModel("Kompos Sisa Buah", "12 Apr – 28 Mei • 3,1 kg • Selesai", "https://i.pravatar.cc/150?img=23"),
        MessageModel("Kompos Serbuk Kayu", "1 Mei – 15 Jun • 2,7 kg • Selesai", "https://i.pravatar.cc/150?img=36"),
        MessageModel("Kompos Kebun Belakang", "10 Jun – 25 Jul • 5,2 kg • Selesai", "https://i.pravatar.cc/150?img=25"),
        MessageModel("Kompos Organik Mingguan", "1 Agu – 15 Sep • 3,8 kg • Selesai", "https://i.pravatar.cc/150?img=41")
    )



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // code yg ditambahkan: membuat binding
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Memasang Toolbar
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        // Mengatur judul Toolbar
        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "Riwayat"

        // code yg ditambahkan: memasang adapter ke ListView
        val adapter = MessageAdapter(requireContext(), messageList)
        binding.listMessageItems.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()

        // code yg ditambahkan: membersihkan binding
        _binding = null
    }
}
