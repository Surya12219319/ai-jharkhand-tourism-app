package com.example.travelapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.travelapp.domain.ItemDomain
import com.example.travelapp.R
import com.example.travelapp.databinding.ViewholderCartBinding

class CartAdapter(
    private val items: MutableList<ItemDomain>,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.titleTxt.text = item.title
        holder.binding.priceTxt.text = holder.itemView.context.getString(R.string.price_format, item.price.toDouble())

        Glide.with(holder.itemView.context)
            .load(item.pic)
            .into(holder.binding.pic)

        holder.binding.deleteBtn.setOnClickListener {
            onDeleteClick(position)
        }
    }

    override fun getItemCount(): Int = items.size
}
