package com.example.zacky_3tic.Home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.zacky_3tic.R
import com.example.zacky_3tic.data.AppDatabase
import com.example.zacky_3tic.data.api.RetrofitClient
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.data.entity.PerawatanEntity
import com.example.zacky_3tic.data.model.PerawatanCreateRequest
import com.example.zacky_3tic.databinding.ActivityMonitoringBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MonitoringActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMonitoringBinding
    private lateinit var db: AppDatabase
    private var currentCompost: CompostEntity? = null
    private lateinit var perawatanAdapter: PerawatanAdapter
    private val perawatanList = mutableListOf<PerawatanEntity>()

    // Launcher untuk mengganti foto dari galeri
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && currentCompost != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            updateCompostPhoto(uri.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMonitoringBinding.inflate(layoutInflater)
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

        val komposId = intent.getIntExtra("KOMPOS_ID", -1)
        val komposNama = intent.getStringExtra("KOMPOS_NAMA") ?: "Kompos Aktif"

        setSupportActionBar(binding.toolbarMonitoring)
        supportActionBar?.apply {
            title = "Monitoring: $komposNama"
            setDisplayHomeAsUpEnabled(true)
        }

        perawatanAdapter = PerawatanAdapter(perawatanList) { item ->
            deletePerawatanLog(item)
        }

        binding.rvRiwayatPerawatan.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayatPerawatan.adapter = perawatanAdapter

        // Nonaktifkan tombol simpan sampai data kompos selesai dimuat
        binding.btnSimpanPerawatan.isEnabled = false

        if (komposId != -1) {
            lifecycleScope.launch {
                val compost = db.compostDao().getCompostById(komposId)
                if (compost != null) {
                    currentCompost = compost
                    displayCompostDetails(compost)
                    loadPerawatanLogs(compost.id)
                    binding.btnSimpanPerawatan.isEnabled = true
                } else {
                    Toast.makeText(this@MonitoringActivity, "Data kompos tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            lifecycleScope.launch {
                val list = db.compostDao().getAllCompost()
                if (list.isNotEmpty()) {
                    currentCompost = list[0]
                    displayCompostDetails(list[0])
                    loadPerawatanLogs(list[0].id)
                    binding.btnSimpanPerawatan.isEnabled = true
                } else {
                    binding.tvMonitoringNama.text = komposNama
                    Toast.makeText(this@MonitoringActivity, "Silakan buat proyek kompos terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Tombol Simpan Perawatan (Menyimpan ke Lokal & Cloud Supabase, lalu kembali ke Home)
        binding.btnSimpanPerawatan.setOnClickListener {
            val catatan = binding.edtCatatanPerawatan.text.toString().trim()
            val compost = currentCompost

            if (catatan.isBlank()) {
                Toast.makeText(this, "Tuliskan catatan perawatan terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (compost == null) {
                Toast.makeText(this, "Proyek kompos sedang dimuat, mohon tunggu sebentar...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Membaca status centang dari 5 Checkbox Perawatan Berkala secara otomatis
            val tindakanList = mutableListOf<String>()
            if (binding.cbDiaduk.isChecked) tindakanList.add("Pengadukan")
            if (binding.cbBahanCokelat.isChecked) tindakanList.add("Bahan Cokelat")
            if (binding.cbPembersihan.isChecked) tindakanList.add("Pembersihan Wadah")

            val kondisiList = mutableListOf<String>()
            if (binding.cbKelembapan.isChecked) kondisiList.add("Lembap (Ideal)") else kondisiList.add("Kering")
            if (binding.cbSuhuBak.isChecked) kondisiList.add("Suhu Normal")

            val tindakanFormatted = if (tindakanList.isNotEmpty()) tindakanList.joinToString(", ") else "Perawatan Rutin"
            val kondisiFormatted = if (kondisiList.isNotEmpty()) kondisiList.joinToString(" | ") else "Kondisi Stabil"

            val todayStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            Toast.makeText(this, "Menyimpan perawatan ke Cloud...", Toast.LENGTH_SHORT).show()

            binding.btnSimpanPerawatan.isEnabled = false

            lifecycleScope.launch {
                var isLocalSaved = false
                try {
                    // 1. Simpan ke Room Database Lokal
                    val log = PerawatanEntity(
                        compostId = compost.id,
                        tanggalPerawatan = todayStr,
                        catatan = catatan,
                        tindakan = tindakanFormatted,
                        kondisiKompos = kondisiFormatted
                    )
                    db.perawatanDao().insertPerawatan(log)
                    isLocalSaved = true
                } catch (e: Exception) {
                    Toast.makeText(applicationContext, "Gagal menyimpan lokal: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }

                if (isLocalSaved) {
                    // 2. Kirim ke Supabase via Retrofit REST API
                    try {
                        val perawatanRequest = PerawatanCreateRequest(
                            compostId = compost.id,
                            tanggalPerawatan = todayStr,
                            catatan = catatan,
                            kondisiKompos = kondisiFormatted,
                            tindakan = tindakanFormatted
                        )
                        
                        val response = withContext(Dispatchers.IO) {
                            RetrofitClient.service.addPerawatan(
                                RetrofitClient.API_KEY,
                                "Bearer ${RetrofitClient.API_KEY}",
                                perawatanRequest
                            )
                        }

                        if (response.isSuccessful) {
                            Toast.makeText(applicationContext, "Perawatan berhasil disimpan ke Lokal & Supabase!", Toast.LENGTH_SHORT).show()
                        } else {
                            val errorBody = response.errorBody()?.string() ?: ""
                            Log.e("SupabasePerawatan", "Error ${response.code()}: $errorBody")
                            Toast.makeText(applicationContext, "Lokal tersimpan (Cloud error: ${response.code()})", Toast.LENGTH_SHORT).show()
                        }
                    } catch (netEx: Exception) {
                        Log.e("SupabasePerawatan", "Network exception: ${netEx.message}", netEx)
                        Toast.makeText(applicationContext, "Lokal tersimpan (Koneksi cloud terputus)", Toast.LENGTH_SHORT).show()
                    }

                    // 3. Kembali ke halaman sebelumnya
                    finish()
                } else {
                    binding.btnSimpanPerawatan.isEnabled = true
                }
            }
        }

        // Tombol Tandai Selesai (Mengubah status menjadi "Selesai" di Room Database & Supabase Cloud)
        binding.btnTandaiSelesai.setOnClickListener {
            val compostToUpdate = currentCompost
            if (compostToUpdate != null) {
                lifecycleScope.launch {
                    // 1. Update status di Room Database Lokal
                    val updatedCompost = compostToUpdate.copy(status = "Selesai")
                    db.compostDao().insertCompost(updatedCompost)

                    // 2. Update status di Supabase Cloud via PATCH
                    try {
                        val patchBody = mapOf("status" to "Selesai")
                        val response = withContext(Dispatchers.IO) {
                            RetrofitClient.service.editCompost(
                                RetrofitClient.API_KEY,
                                "Bearer ${RetrofitClient.API_KEY}",
                                "eq.${compostToUpdate.namaKompos}",
                                patchBody
                            )
                        }
                        if (response.isSuccessful) {
                            Toast.makeText(applicationContext, "Proyek '${compostToUpdate.namaKompos}' ditandai Selesai di Lokal & Cloud!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(applicationContext, "Ditandai Selesai di lokal!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(applicationContext, "Ditandai Selesai di lokal!", Toast.LENGTH_SHORT).show()
                    }

                    finish()
                }
            } else {
                Toast.makeText(this, "Proyek kompos belum siap!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadPerawatanLogs(compostId: Int) {
        lifecycleScope.launch {
            val logs = db.perawatanDao().getPerawatanByCompostId(compostId)
            perawatanList.clear()
            perawatanList.addAll(logs)
            perawatanAdapter.notifyDataSetChanged()
        }
    }

    private fun deletePerawatanLog(log: PerawatanEntity) {
        lifecycleScope.launch {
            try {
                // 1. Hapus dari Room Database Lokal
                db.perawatanDao().deletePerawatan(log)

                // 2. Hapus dari Supabase Cloud berdasarkan catatan yang sama
                withContext(Dispatchers.IO) {
                    try {
                        RetrofitClient.service.deletePerawatan(
                            RetrofitClient.API_KEY,
                            "Bearer ${RetrofitClient.API_KEY}",
                            "eq.${log.catatan}"
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                currentCompost?.let { loadPerawatanLogs(it.id) }
                Toast.makeText(applicationContext, "Catatan perawatan dihapus dari Lokal & Supabase!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(applicationContext, "Gagal menghapus catatan: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateCompostPhoto(newUri: String) {
        val compost = currentCompost ?: return
        Toast.makeText(this, "Mengganti foto proyek di Cloud...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch {
            try {
                // 1. Update di Room Database Lokal
                val updatedCompost = compost.copy(fotoUri = newUri)
                db.compostDao().insertCompost(updatedCompost)
                currentCompost = updatedCompost
                displayCompostDetails(updatedCompost)

                // 2. Update di Supabase Cloud menggunakan PATCH berdasarkan nama_kompos (eq.namaKompos)
                val patchBody = mapOf("foto_uri" to newUri)
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.service.editCompost(
                        RetrofitClient.API_KEY,
                        "Bearer ${RetrofitClient.API_KEY}",
                        "eq.${compost.namaKompos}",
                        patchBody
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(applicationContext, "Foto berhasil diperbarui di Lokal & Supabase Cloud!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(applicationContext, "Foto lokal diperbarui, Cloud gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(applicationContext, "Gagal mengganti foto: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayCompostDetails(compost: CompostEntity) {
        binding.tvMonitoringNama.text = compost.namaKompos
        binding.tvMonitoringTanggal.text = compost.tanggalMulai
        binding.tvMonitoringJenisBahan.text = compost.jenisBahan
        binding.tvMonitoringBahan.text = compost.jumlahBahan

        // Tampilkan foto jika ada
        if (compost.fotoUri.isNotBlank()) {
            binding.imgMonitoringFoto.visibility = View.VISIBLE
            binding.btnHapusFoto.visibility = View.VISIBLE
            Glide.with(this)
                .load(compost.fotoUri)
                .centerCrop()
                .into(binding.imgMonitoringFoto)

            // Klik gambar untuk preview full-screen
            binding.imgMonitoringFoto.setOnClickListener {
                val dialogView = layoutInflater.inflate(R.layout.dialog_image_preview, null)
                val imgPreview = dialogView.findViewById<ImageView>(R.id.imgFullPreview)
                Glide.with(this).load(compost.fotoUri).into(imgPreview)

                val dialog = AlertDialog.Builder(this)
                    .setView(dialogView)
                    .setPositiveButton("Tutup", null)
                    .create()

                dialog.window?.attributes?.windowAnimations = R.style.DialogAnimation
                dialog.show()
            }
        } else {
            binding.imgMonitoringFoto.visibility = View.VISIBLE
            binding.btnHapusFoto.visibility = View.VISIBLE
            binding.imgMonitoringFoto.setImageResource(R.drawable.compostlogo)
        }

        // Tombol Ganti Gambar (Membuka galeri untuk mengubah foto)
        binding.btnHapusFoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Hitung target hari & progress bar dinamis berdasarkan perawatan
        val targetDays = when {
            compost.jenisBahan.contains("Testing Express", ignoreCase = true) -> 1
            compost.jenisBahan.contains("Sisa sayuran", ignoreCase = true) -> 25
            compost.jenisBahan.contains("Daun kering", ignoreCase = true) -> 50
            compost.jenisBahan.contains("Sisa makanan", ignoreCase = true) -> 35
            compost.jenisBahan.contains("Kotoran hewan", ignoreCase = true) -> 45
            else -> 30
        }

        val estimasiText = when {
            compost.jenisBahan.contains("Testing Express", ignoreCase = true) -> "Express (Siap Panen Selesai)"
            compost.jenisBahan.contains("Sisa sayuran", ignoreCase = true) -> "± 25 Hari Lagi (Selesai)"
            compost.jenisBahan.contains("Daun kering", ignoreCase = true) -> "± 50 Hari Lagi (Selesai)"
            compost.jenisBahan.contains("Sisa makanan", ignoreCase = true) -> "± 35 Hari Lagi (Selesai)"
            compost.jenisBahan.contains("Kotoran hewan", ignoreCase = true) -> "± 45 Hari Lagi (Selesai)"
            else -> "± 30 Hari Lagi (Selesai)"
        }
        binding.tvMonitoringEstimasi.text = estimasiText

        // Hitung progress dinamis dari Room Database (0% untuk kompos baru)
        lifecycleScope.launch {
            val careCount = db.perawatanDao().getPerawatanByCompostId(compost.id).size
            val currentDays = (careCount * 3).coerceAtMost(targetDays)
            val percent = if (compost.status.equals("Selesai", ignoreCase = true)) 100
                          else if (targetDays == 1 && careCount > 0) 100
                          else if (careCount == 0) 0
                          else ((currentDays.toDouble() / targetDays) * 100).toInt().coerceAtMost(100)

            val stageStr = when {
                percent == 100 -> "Siap Panen (100%)"
                percent == 0 -> "Baru Dibuat (0%)"
                percent < 30 -> "Tahap Awal Mesofilik ($percent%)"
                percent < 70 -> "Tahap Aktif Termofilik ($percent%)"
                else -> "Tahap Pematangan ($percent%)"
            }

            binding.progressMonitoring.progress = percent
            binding.tvMonitoringDays.text = "Hari $currentDays / $targetDays hari"
            binding.tvMonitoringStage.text = stageStr
            binding.tvMonitoringPercent.text = "$percent%"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
