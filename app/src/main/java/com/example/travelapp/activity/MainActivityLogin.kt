package com.example.travelapp.activity

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelapp.databinding.ActivityMainLoginBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivityLogin : AppCompatActivity() {

    private lateinit var binding: ActivityMainLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // ✅ Already logged in → skip login
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupLogin()
        setupForgotPassword()
    }

    private fun setupLogin() {
        binding.btnLogin.setOnClickListener {
            val email = binding.emailET.text.toString().trim()
            val password = binding.passET.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.emailET.error = "Enter valid email"
                binding.emailET.requestFocus()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message ?: "Login failed", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun setupForgotPassword() {
        binding.forgotPasswordTv.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
        binding.createAccountBtn.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }
}
