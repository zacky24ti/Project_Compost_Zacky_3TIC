package com.example.zacky_3tic.Home

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.dynamicanimation.animation.DynamicAnimation
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import com.example.zacky_3tic.R
import com.example.zacky_3tic.databinding.ActivityFaqBinding
import com.google.android.material.tabs.TabLayout

class FaqActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFaqBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityFaqBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbarFaq)
        supportActionBar?.apply {
            title = "FAQ & Bantuan"
            setDisplayHomeAsUpEnabled(true)
        }

        // Setup TabLayout Categories
        binding.tabLayoutFaq.addTab(binding.tabLayoutFaq.newTab().setText("Info Kompos"))
        binding.tabLayoutFaq.addTab(binding.tabLayoutFaq.newTab().setText("Panduan Aplikasi COMPOST"))

        binding.tabLayoutFaq.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 0) {
                    binding.layoutFaqKompos.visibility = View.VISIBLE
                    binding.layoutFaqAplikasi.visibility = View.GONE
                } else {
                    binding.layoutFaqKompos.visibility = View.GONE
                    binding.layoutFaqAplikasi.visibility = View.VISIBLE
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Setup Spring Physics Accordion Toggle for Info Kompos cards
        setupFaqSpringToggle(binding.cardFaq1, binding.tvAnswer1, binding.ivArrow1)
        setupFaqSpringToggle(binding.cardFaq2, binding.tvAnswer2, binding.ivArrow2)
        setupFaqSpringToggle(binding.cardFaq3, binding.tvAnswer3, binding.ivArrow3)

        // Setup Spring Physics Accordion Toggle for App Guide cards
        setupFaqSpringToggle(binding.cardAppFaq1, binding.tvAppAnswer1, binding.ivAppArrow1)
        setupFaqSpringToggle(binding.cardAppFaq2, binding.tvAppAnswer2, binding.ivAppArrow2)
        setupFaqSpringToggle(binding.cardAppFaq3, binding.tvAppAnswer3, binding.ivAppArrow3)
        setupFaqSpringToggle(binding.cardAppFaq4, binding.tvAppAnswer4, binding.ivAppArrow4)
    }

    private fun setupFaqSpringToggle(card: View, answer: View, arrow: android.widget.ImageView) {
        card.setOnClickListener {
            // Spring Animation Bounce Effect
            val scaleX = SpringAnimation(card, DynamicAnimation.SCALE_X, 1f).apply {
                spring.stiffness = SpringForce.STIFFNESS_LOW
                spring.dampingRatio = SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY
            }
            val scaleY = SpringAnimation(card, DynamicAnimation.SCALE_Y, 1f).apply {
                spring.stiffness = SpringForce.STIFFNESS_LOW
                spring.dampingRatio = SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY
            }
            card.scaleX = 0.95f
            card.scaleY = 0.95f
            scaleX.start()
            scaleY.start()

            val isVisible = answer.visibility == View.VISIBLE
            answer.visibility = if (isVisible) View.GONE else View.VISIBLE
            arrow.animate().rotation(if (isVisible) 0f else 180f).setDuration(250).start()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
