
package com.example.zacky_3tic.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
//import com.example.zacky_3tic.DetailActivity
import com.example.zacky_3tic.LoginActivity
import com.example.zacky_3tic.R
import com.example.zacky_3tic.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // code yg ditambahkan - membuat binding
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // code yg ditambahkan - mengatur Toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "COMPOST"
            subtitle = "Selamat Datang!"
            setDisplayHomeAsUpEnabled(false)
        }

        // code yg ditambahkan - mengambil username
        val sharedPref = requireActivity().getSharedPreferences(
            "user_pref",
            android.content.Context.MODE_PRIVATE
        )
        val nama = sharedPref.getString("username", "Pengguna")
        binding.textViewNama.text = nama

        // code yg ditambahkan - tombol Detail
        binding.btnDetail.setOnClickListener {
            val intent = Intent(requireContext(), DetailActivity::class.java)
            intent.putExtra("judul", "COMPOST")
            startActivity(intent)
        }


        // code yg ditambahkan - tombol Logout
        binding.btnLogout.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences(
                "user_pref",
                Context.MODE_PRIVATE
            )

            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { dialog, _ ->
                    // code yg ditambahkan - menghapus status login
                    sharedPref.edit().clear().apply()
                    dialog.dismiss()

                    // code yg ditambahkan - kembali ke Login dan membersihkan back stack
                    val intent = Intent(
                        requireContext(),
                        LoginActivity::class.java
                    )
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

    }

    // code yg ditambahkan - membersihkan binding
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
