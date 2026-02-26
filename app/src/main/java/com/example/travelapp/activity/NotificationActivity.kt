package com.example.travelapp.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.adapter.NotificationAdapter
import com.example.travelapp.databinding.ActivityNotificationBinding
import com.example.travelapp.model.NotificationModel

class NotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationBinding
    private val notifications = mutableListOf<NotificationModel>()
    private lateinit var adapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadNotifications()

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = NotificationAdapter(notifications) { notification ->
            notifications.remove(notification)
            adapter.notifyDataSetChanged()
            updateEmptyView()
        }
        binding.notificationRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.notificationRecyclerView.adapter = adapter
    }

    private fun loadNotifications() {
        // Sample notifications
        notifications.add(
            NotificationModel(
                "1",
                "New Feature: AI Trip Planner",
                "Try our new AI-powered trip planner to get personalized itineraries for your next journey!",
                System.currentTimeMillis()
            )
        )
        notifications.add(
            NotificationModel(
                "2",
                "Welcome to Jharkhand Tourism",
                "Explore the hidden gems of Jharkhand with our curated travel guides.",
                System.currentTimeMillis()
            )
        )
        notifications.add(
            NotificationModel(
                "3",
                "Special Offer",
                "Get 20% off on your first booking using code WELCOME20.",
                System.currentTimeMillis()
            )
        )
        adapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun updateEmptyView() {
        if (notifications.isEmpty()) {
            binding.emptyTv.visibility = View.VISIBLE
            binding.notificationRecyclerView.visibility = View.GONE
        } else {
            binding.emptyTv.visibility = View.GONE
            binding.notificationRecyclerView.visibility = View.VISIBLE
        }
    }
}
