package com.example.travelapp.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.travelapp.R
import com.example.travelapp.activity.MainActivityLogin
import com.example.travelapp.activity.SignUpActivity
import com.example.travelapp.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private var _binding: ActivityProfileBinding? = null
    private val binding get() = _binding!!

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance("https://travel-app-capstone-default-rtdb.firebaseio.com/").reference
    private val storage = FirebaseStorage.getInstance().reference

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { uploadProfileImage(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = ActivityProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkUserStatus()

        binding.logoutBtn.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), MainActivityLogin::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.profileLoginBtn.setOnClickListener {
            startActivity(Intent(requireContext(), MainActivityLogin::class.java))
        }

        binding.profileSignUpBtn.setOnClickListener {
            startActivity(Intent(requireContext(), SignUpActivity::class.java))
        }

        binding.userImage.setOnClickListener {
            if (auth.currentUser != null) {
                galleryLauncher.launch("image/*")
            }
        }
    }

    private fun checkUserStatus() {
        if (auth.currentUser == null) {
            // Guest Mode
            binding.userNameTxt.text = getString(R.string.guest_user)
            binding.userEmailTxt.text = getString(R.string.signin_signup_features)
            binding.logoutBtn.visibility = View.GONE
            binding.profileGuestLayout.visibility = View.VISIBLE
            binding.userImage.setImageResource(R.drawable.loginimage)
        } else {
            // Logged In Mode
            binding.logoutBtn.visibility = View.VISIBLE
            binding.profileGuestLayout.visibility = View.GONE
            loadUserData()
        }
    }

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        
        lifecycleScope.launch {
            try {
                val snapshot = withContext(Dispatchers.IO) {
                    database.child("Users").child(uid).get().await()
                }
                
                if (snapshot.exists() && _binding != null) {
                    binding.userNameTxt.text = snapshot.child("name").value.toString()
                    binding.userEmailTxt.text = snapshot.child("email").value.toString()

                    val imageUrl = snapshot.child("profileImageUrl").value.toString()
                    if (imageUrl.isNotEmpty() && imageUrl != "null") {
                        Glide.with(this@ProfileFragment)
                            .load(imageUrl)
                            .placeholder(R.drawable.loginimage)
                            .into(binding.userImage)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun uploadProfileImage(uri: Uri) {
        val uid = auth.currentUser?.uid ?: return
        val profileImageRef = storage.child("profileImages/$uid.jpg")

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    profileImageRef.putFile(uri).await()
                    val downloadUri = profileImageRef.downloadUrl.await()
                    database.child("Users").child(uid).child("profileImageUrl").setValue(downloadUri.toString()).await()
                    
                    withContext(Dispatchers.Main) {
                        if (_binding != null) {
                            Glide.with(this@ProfileFragment).load(downloadUri).into(binding.userImage)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
