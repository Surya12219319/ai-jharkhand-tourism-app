package com.example.travelapp.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

open class BaseActivity : AppCompatActivity() {

    protected lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase Realtime Database with specific URL
        database = FirebaseDatabase.getInstance("https://travel-app-capstone-default-rtdb.firebaseio.com/")
    }
}
