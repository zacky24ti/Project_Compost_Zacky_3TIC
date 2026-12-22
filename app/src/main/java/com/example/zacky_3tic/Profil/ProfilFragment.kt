package com.example.zacky_3tic.Profil

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.zacky_3tic.LoginActivity
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.databinding.FragmentProfilBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private var profilePhotoUriStr: String = ""

    private val pickProfilePhotoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                requireActivity().contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            profilePhotoUriStr = uri.toString()
            saveProfilePhotoUri(profilePhotoUriStr)
            loadProfilePhoto(profilePhotoUriStr)
            Toast.makeText(requireContext(), "Foto profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mengatur Toolbar
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.apply {
                title = "Profil Pengguna"
                setDisplayHomeAsUpEnabled(false)
            }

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

        // Mengambil username dari SharedPreferences
        val sharedPref = requireActivity().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )
        val nama = sharedPref.getString("username", "Budi Santoso")
        binding.textViewNamaProfil.text = nama
        if (!nama.isNullOrBlank()) {
            binding.tvAvatarInitial.text = nama.take(1).uppercase()
        }

        profilePhotoUriStr = sharedPref.getString("profile_photo_uri", "") ?: ""
        loadProfilePhoto(profilePhotoUriStr)

        // Aksi Edit Profil & Pilih Foto Profil
        binding.btnEditProfil.setOnClickListener {
            pickProfilePhotoLauncher.launch("image/*")
        }

        binding.cardAvatar.setOnClickListener {
            if (profilePhotoUriStr.isNotBlank()) {
                showFullProfilePhotoDialog(profilePhotoUriStr)
            } else {
                pickProfilePhotoLauncher.launch("image/*")
            }
        }

        // Aksi Panduan Dasar Kompos -> Alihkan ke Tab Panduan
        binding.btnPanduanDasar.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)?.selectedItemId = R.id.panduan
        }

        // Tombol Keluar dari Akun (Logout dengan AlertDialog)
        binding.btnKeluar.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Keluar Akun")
                .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                .setPositiveButton("Ya") { dialog, _ ->
                    sharedPref.edit().clear().apply()
                    dialog.dismiss()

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

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            calculateProfileSummary()
        }
    }

    private fun calculateProfileSummary() {
        val db = AppDatabase.getInstance(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val allComposts = db.compostDao().getAllCompost()
            val completedList = allComposts.filter { it.status.equals("Selesai", ignoreCase = true) }
            val completedCount = completedList.size

            var totalKgProcessed = 0.0
            for (c in completedList) {
                totalKgProcessed += parseKg(c.jumlahBahan)
            }

            binding.tvKomposSelesaiBatch.text = "$completedCount Batch"
            val totalKgStr = if (totalKgProcessed % 1.0 == 0.0) totalKgProcessed.toInt().toString() else totalKgProcessed.toString()
            binding.tvSampahTerolahKg.text = "$totalKgStr kg"
        }
    }

    private fun parseKg(jumlahStr: String): Double {
        return try {
            val numeric = jumlahStr.replace("kg", "").trim()
            numeric.toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    private fun loadProfilePhoto(uriStr: String) {
        if (uriStr.isNotBlank()) {
            binding.imgAvatarPhoto.visibility = View.VISIBLE
            Glide.with(this)
                .load(uriStr)
                .centerCrop()
                .into(binding.imgAvatarPhoto)
        } else {
            binding.imgAvatarPhoto.visibility = View.GONE
        }
    }

    private fun saveProfilePhotoUri(uriStr: String) {
        val sharedPref = requireActivity().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )
        sharedPref.edit().putString("profile_photo_uri", uriStr).apply()
    }

    private fun showFullProfilePhotoDialog(uriStr: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_image_preview, null)
        val imgPreview = dialogView.findViewById<ImageView>(R.id.imgFullPreview)
        Glide.with(this).load(uriStr).into(imgPreview)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Ganti Foto") { _, _ ->
                pickProfilePhotoLauncher.launch("image/*")
            }
            .create()

        dialog.window?.attributes?.windowAnimations = R.style.DialogAnimation
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
