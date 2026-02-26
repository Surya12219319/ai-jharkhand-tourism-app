package com.example.travelapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.travelapp.domain.SliderItems
import com.example.travelapp.R

class SliderAdapter(
    private val sliderItems: List<SliderItems>,
    private val viewPager2: ViewPager2
) : RecyclerView.Adapter<SliderAdapter.SliderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.slider_item_container, parent, false)
        return SliderViewHolder(view)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        if (sliderItems.isNotEmpty()) {
            holder.setImage(sliderItems[position % sliderItems.size])
        }
    }

    override fun getItemCount(): Int = if (sliderItems.isEmpty()) 0 else Int.MAX_VALUE

    inner class SliderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.imageSlide)

        fun setImage(sliderItem: SliderItems) {
            Glide.with(itemView.context)
                .load(sliderItem.url)
                .into(imageView)
        }
    }
}
