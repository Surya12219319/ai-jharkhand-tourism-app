package com.example.travelapp.activity

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.travelapp.databinding.ActivityIntroBinding
import com.google.firebase.auth.FirebaseAuth

class IntroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntroBinding
    private lateinit var prefs: SharedPreferences
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("intro_pref", Context.MODE_PRIVATE)

        // ✅ Check if intro was already shown
        if (prefs.getBoolean("intro_shown", false)) {
            goNext()
            return
        }

        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animateButton()

        binding.btnContinue.setOnClickListener {
            prefs.edit().putBoolean("intro_shown", true).apply()
            goNext()
        }
    }

    private fun goNext() {
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            startActivity(Intent(this, MainActivityLogin::class.java))
        }
        finish()
    }

    private fun animateButton() {
        binding.btnContinue.animate()
            .scaleX(1.05f)
            .scaleY(1.05f)
            .setDuration(800)
            .withEndAction {
                binding.btnContinue.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(800)
                    .start()
            }
            .start()
    }
}
