package com.example.zacky_3tic.Home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.data.api.RetrofitClient
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.data.model.CompostCreateRequest
import com.example.zacky_3tic.databinding.ActivityBuatBinding
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BuatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBuatBinding
    private lateinit var db: AppDatabase
    private var selectedImageUri: String = ""

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            selectedImageUri = uri.toString()
            binding.imgCompostPreview.visibility = View.VISIBLE
            Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(binding.imgCompostPreview)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityBuatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        setSupportActionBar(binding.toolbarBuat)
        supportActionBar?.apply {
            title = "Buat Kompos"
            setDisplayHomeAsUpEnabled(true)
        }

        // Setup Dropdown Jenis Bahan Utama
        val bahanList = listOf(
            "Sisa sayuran & buah",
            "Daun kering & ranting",
            "Sisa makanan dapur",
            "Kotoran hewan ternak",
            "Bahan Uji Coba (Testing Express)"
        )
        val adapterBahan = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bahanList)
        binding.autoCompleteBahan.setAdapter(adapterBahan)

        // Setup Klik Tambah Foto dari Galeri
        binding.layoutTambahFoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Setup Calendar Date Picker
        binding.edtTanggalMulai.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Pilih Tanggal Mulai")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val dateString = dateFormatter.format(Date(selection))
                binding.edtTanggalMulai.setText(dateString)
            }

            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }

        // Default tanggal hari ini
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.edtTanggalMulai.setText(todayStr)

        // Tombol Mulai Kompos (Morph Progress Feedback & Safe Local-Cloud Saving)
        binding.btnMulaiKompos.setOnClickListener {
            val nama = binding.edtNamaKompos.text.toString().trim()
            val tanggal = binding.edtTanggalMulai.text.toString().trim()
            val bahan = binding.autoCompleteBahan.text.toString().trim()
            val jumlahKg = binding.edtJumlahSampah.text.toString().trim()
            val jumlahBahanFormatted = if (jumlahKg.isNotBlank()) "$jumlahKg kg" else "2 kg"

            if (nama.isBlank() || tanggal.isBlank() || bahan.isBlank()) {
                Toast.makeText(this, "Mohon isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Morph Progress Feedback State
            binding.btnMulaiKompos.isEnabled = false
            binding.btnMulaiKompos.text = "Menyimpan..."

            lifecycleScope.launch {
                var isLocalSuccess = false

                try {
                    // 1. Simpan ke Room Database Lokal (Mandatori)
                    db.compostDao().insertCompost(
                        CompostEntity(
                            namaKompos = nama,
                            jenisBahan = bahan,
                            tanggalMulai = tanggal,
                            jumlahBahan = jumlahBahanFormatted,
                            fotoUri = selectedImageUri,
                            status = "Sedang Diproses"
                        )
                    )
                    isLocalSuccess = true
                } catch (e: Exception) {
                    Toast.makeText(applicationContext, "Gagal menyimpan lokal: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }

                if (isLocalSuccess) {
                    // 2. Kirim ke Supabase Cloud (Terisolasi di try-catch terpisah agar tidak memblokir)
                    try {
                        val compostRequest = CompostCreateRequest(
                            namaKompos = nama,
                            jenisBahan = bahan,
                            tanggalMulai = tanggal,
                            jumlahBahan = jumlahBahanFormatted,
                            fotoUri = selectedImageUri,
                            status = "Sedang Diproses"
                        )
                        
                        val response = withContext(Dispatchers.IO) {
                            RetrofitClient.service.addCompost(
                                RetrofitClient.API_KEY,
                                "Bearer ${RetrofitClient.API_KEY}",
                                compostRequest
                            )
                        }

                        if (response.isSuccessful) {
                            Toast.makeText(applicationContext, "Berhasil tersimpan di Lokal & Supabase Cloud!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(applicationContext, "Tersimpan lokal (Cloud offline)", Toast.LENGTH_SHORT).show()
                        }
                    } catch (netEx: Exception) {
                        Toast.makeText(applicationContext, "Tersimpan lokal (Koneksi cloud terputus)", Toast.LENGTH_SHORT).show()
                    }

                    // Tampilkan Morph Feedback Sukses
                    binding.btnMulaiKompos.text = "✓ Berhasil Disimpan"
                    finish()
                } else {
                    binding.btnMulaiKompos.isEnabled = true
                    binding.btnMulaiKompos.text = "Mulai Kompos"
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
