package com.example.travelapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.databinding.ItemNotificationBinding
import com.example.travelapp.model.NotificationModel

class NotificationAdapter(
    private val notifications: MutableList<NotificationModel>,
    private val onDeleteClick: (NotificationModel) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        holder.binding.titleTv.text = notification.title
        holder.binding.descTv.text = notification.description
        
        holder.binding.deleteBtn.setOnClickListener {
            onDeleteClick(notification)
        }
    }

    override fun getItemCount(): Int = notifications.size
}
