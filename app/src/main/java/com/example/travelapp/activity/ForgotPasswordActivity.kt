package com.example.travelapp.activity

import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelapp.databinding.ActivityForgotPasswordBinding
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.sendResetBtn.setOnClickListener {
            val email = binding.resetEmailET.text.toString().trim()
            sendResetEmail(email)
        }
    }

    private fun sendResetEmail(email: String) {

        // Empty check
        if (email.isEmpty()) {
            binding.resetEmailET.error = "Email required"
            binding.resetEmailET.requestFocus()
            return
        }

        // Email format check
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.resetEmailET.error = "Enter valid email"
            binding.resetEmailET.requestFocus()
            return
        }

        // Loading state
        binding.sendResetBtn.isEnabled = false
        binding.sendResetBtn.text = "Sending..."

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                binding.sendResetBtn.isEnabled = true
                binding.sendResetBtn.text = "Send Reset Link"

                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Reset link sent to your email",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        task.exception?.message ?: "Something went wrong",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}
