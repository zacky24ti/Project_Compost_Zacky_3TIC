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

        // Setup Spring Physics Accordion Toggle for FAQ cards
        setupFaqSpringToggle(binding.cardFaq1, binding.tvAnswer1, binding.ivArrow1)
        setupFaqSpringToggle(binding.cardFaq2, binding.tvAnswer2, binding.ivArrow2)
        setupFaqSpringToggle(binding.cardFaq3, binding.tvAnswer3, binding.ivArrow3)
        setupFaqSpringToggle(binding.cardFaq4, binding.tvAnswer4, binding.ivArrow4)
        setupFaqSpringToggle(binding.cardFaq5, binding.tvAnswer5, binding.ivArrow5)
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
