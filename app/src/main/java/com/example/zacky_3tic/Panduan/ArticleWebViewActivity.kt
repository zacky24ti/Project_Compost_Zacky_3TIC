package com.example.zacky_3tic.Panduan

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.zacky_3tic.R
import com.example.zacky_3tic.databinding.ActivityArticleWebViewBinding

class ArticleWebViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArticleWebViewBinding
    private var targetUrl: String = "https://www.google.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityArticleWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        targetUrl = intent.getStringExtra("EXTRA_URL") ?: "https://www.google.com"
        val titleExtra = intent.getStringExtra("EXTRA_TITLE") ?: "Detail Artikel"

        setSupportActionBar(binding.toolbarWebView)
        supportActionBar?.apply {
            title = titleExtra
            setDisplayHomeAsUpEnabled(true)
        }

        binding.webViewContainer.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
        }

        binding.webViewContainer.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.progressBarWeb.visibility = View.GONE
            }
        }

        binding.webViewContainer.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress < 100) {
                    binding.progressBarWeb.visibility = View.VISIBLE
                    binding.progressBarWeb.progress = newProgress
                } else {
                    binding.progressBarWeb.visibility = View.GONE
                }
            }
        }

        binding.webViewContainer.loadUrl(targetUrl)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_web_view, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_open_in_browser -> {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                startActivity(browserIntent)
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
