package com.example.travelapp.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.travelapp.activity.DetailActivity
import com.example.travelapp.domain.ItemDomain
import com.example.travelapp.databinding.ViewholderRecommendedBinding

class RecommendedAdapter(
    private val items: ArrayList<ItemDomain>
) : RecyclerView.Adapter<RecommendedAdapter.ViewHolder>() {

    private lateinit var context: Context

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context
        val binding = ViewholderRecommendedBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.titleTxt.text = item.title
        holder.binding.priceTxt.text = "$${item.price}"
        holder.binding.addressTxt.text = item.address
        holder.binding.scoreTxt.text = item.score.toString()

        Glide.with(context)
            .load(item.pic)
            .into(holder.binding.pic)

        holder.itemView.setOnClickListener {
            // Handle click event (e.g., open detail activity)
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("object", item) // item must implement Serializable
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(val binding: ViewholderRecommendedBinding) :
        RecyclerView.ViewHolder(binding.root)
}
