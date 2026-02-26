package com.example.travelapp.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.travelapp.R
import com.example.travelapp.databinding.ActivityMainBinding
import com.example.travelapp.fragment.CartFragment
import com.example.travelapp.fragment.HomeFragment
import com.example.travelapp.fragment.ProfileFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            uploadProfileImage(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDrawer()
        setupBottomNavigation()
        checkUserStatus()

        binding.imageView2.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }
    }

    private fun checkUserStatus() {
        if (auth.currentUser == null) {
            binding.glassOverlay.visibility = View.VISIBLE
            binding.loginPromptCard.visibility = View.VISIBLE
            
            binding.drawerName.text = getString(R.string.welcome_traveler)
            binding.drawerEmail.text = getString(R.string.signin_signup_features)
            binding.drawerProfileImg.setImageResource(R.drawable.loginimage)
            binding.drawerLogout.visibility = View.GONE
            binding.drawerGuestButtons.visibility = View.VISIBLE

            binding.btnGoToLogin.setOnClickListener {
                startActivity(Intent(this, MainActivityLogin::class.java))
            }
            
            binding.btnAskMeLater.setOnClickListener {
                binding.glassOverlay.visibility = View.GONE
                binding.loginPromptCard.visibility = View.GONE
            }

            binding.drawerLoginBtn.setOnClickListener {
                startActivity(Intent(this, MainActivityLogin::class.java))
            }

            binding.drawerSignUpBtn.setOnClickListener {
                startActivity(Intent(this, SignUpActivity::class.java))
            }
        } else {
            binding.glassOverlay.visibility = View.GONE
            binding.loginPromptCard.visibility = View.GONE
            binding.drawerLogout.visibility = View.VISIBLE
            binding.drawerGuestButtons.visibility = View.GONE
            loadUserData()
        }
    }

    private fun showLoginPrompt() {
        binding.glassOverlay.visibility = View.VISIBLE
        binding.loginPromptCard.visibility = View.VISIBLE
    }

    private fun setupDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, 
            binding.drawerLayout, 
            R.string.open, 
            R.string.close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.profileImgTop.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        binding.drawerLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.navigationView.findViewById<View>(R.id.btnEditProfilePic)?.setOnClickListener {
            if (auth.currentUser != null) {
                pickImage.launch("image/*")
            } else {
                Toast.makeText(this, "Please login to change profile picture", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadProfileImage(uri: Uri) {
        val uid = auth.currentUser?.uid ?: return
        val ref = storage.reference.child("profile_images/$uid.jpg")
        
        lifecycleScope.launch {
            try {
                ref.putFile(uri).await()
                val downloadUri = ref.downloadUrl.await()
                
                database.getReference("Users").child(uid).child("profileImageUrl")
                    .setValue(downloadUri.toString()).await()
                
                Glide.with(this@MainActivity).load(downloadUri).into(binding.profileImgTop)
                binding.navigationView.findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.drawerProfileImg)?.let {
                    Glide.with(this@MainActivity).load(downloadUri).into(it)
                }
                
                Toast.makeText(this@MainActivity, "Profile updated", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNavigation() {
        binding.chipNavigationBar.setItemSelected(R.id.explorer, true)
        binding.chipNavigationBar.setOnItemSelectedListener { id ->
            val isGuest = auth.currentUser == null
            
            val fragment: Fragment? = when (id) {
                R.id.cart -> {
                    if (isGuest) {
                        showLoginPrompt()
                        binding.chipNavigationBar.setItemSelected(R.id.explorer, true)
                        null
                    } else {
                        CartFragment()
                    }
                }
                R.id.profile -> ProfileFragment()
                R.id.chatbot -> {
                    if (isGuest) {
                        showLoginPrompt()
                        binding.chipNavigationBar.setItemSelected(R.id.explorer, true)
                        null
                    } else {
                        startActivity(Intent(this, MainActivityChatBot::class.java))
                        null
                    }
                }
                else -> HomeFragment()
            }
            
            fragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, it)
                    .commit()
            }

            binding.topBar.visibility = if (id == R.id.explorer) View.VISIBLE else View.GONE
        }
    }

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        
        lifecycleScope.launch {
            try {
                val snapshot = withContext(Dispatchers.IO) {
                    database.getReference("Users").child(uid).get().await()
                }
                
                if (snapshot.exists() && !isFinishing) {
                    val name = snapshot.child("name").value.toString()
                    val email = snapshot.child("email").value.toString()
                    val profileImg = snapshot.child("profileImageUrl").value.toString()

                    binding.drawerName.text = name
                    binding.drawerEmail.text = email

                    if (profileImg.isNotEmpty() && profileImg != "null") {
                        Glide.with(this@MainActivity).load(profileImg).into(binding.profileImgTop)
                        binding.navigationView.findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.drawerProfileImg)?.let {
                            Glide.with(this@MainActivity).load(profileImg).into(it)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
