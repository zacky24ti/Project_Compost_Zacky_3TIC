package com.example.zacky_3tic.Home

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.zacky_3tic.R
import com.example.zacky_3tic.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        // code yg ditambahkan
        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.apply {
            title = "Detail Kompos"
            subtitle = "Panduan Membuat Kompos"
            setDisplayHomeAsUpEnabled(true)
        }
    }

    // code yg ditambahkan - tombol kembali pada Toolbar
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}