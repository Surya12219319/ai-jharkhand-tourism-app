package com.example.travelapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.travelapp.activity.MainActivity
import com.example.travelapp.databinding.ActivityOtpBinding
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
import java.util.concurrent.TimeUnit

class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private lateinit var auth: FirebaseAuth
    private var phoneNumber: String = ""
    private var password: String = ""
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        phoneNumber = intent.getStringExtra("phone")!!
        password = intent.getStringExtra("pass")!!

        binding.showEmail.text = phoneNumber

        sendOtp(phoneNumber)

        binding.tvResend.setOnClickListener { sendOtp(phoneNumber) }

        binding.button.setOnClickListener { verifyOtp() }
    }

    private fun sendOtp(phone: String) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber("+91$phone") // Include country code
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    // Auto verification (optional)
                }

                override fun onVerificationFailed(p0: FirebaseException) {
                    Toast.makeText(this@OtpActivity, "OTP Failed: ${p0.message}", Toast.LENGTH_LONG).show()
                }

                override fun onCodeSent(id: String, token: ForceResendingToken) {
                    super.onCodeSent(id, token)
                    verificationId = id
                    Toast.makeText(this@OtpActivity, "OTP Sent", Toast.LENGTH_SHORT).show()
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOtp() {
        val code = buildString {
            append(binding.otp1.text)
            append(binding.otp2.text)
            append(binding.otp3.text)
            append(binding.otp4.text)
            append(binding.otp5.text)
            append(binding.otp6.text)
        }

        if (code.length < 6 || verificationId == null) {
            Toast.makeText(this, "Enter valid OTP", Toast.LENGTH_SHORT).show()
            return
        }

        val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
        auth.signInWithCredential(credential).addOnCompleteListener {
            if (it.isSuccessful) {
                // Save user email & password in Firebase Auth
                auth.createUserWithEmailAndPassword(intent.getStringExtra("email")!!, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, task.exception?.message, Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
