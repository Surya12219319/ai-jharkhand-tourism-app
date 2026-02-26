package com.example.travelapp.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.travelapp.activity.CartActivity
import com.example.travelapp.domain.ItemDomain
import com.example.travelapp.databinding.ActivityDetailBinding

class DetailActivity : BaseActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var itemObject: ItemDomain? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getIntentExtra()
        setVariable()
    }

    private fun getIntentExtra() {
        itemObject = intent.getSerializableExtra("object") as? ItemDomain
    }

    private fun setVariable() {
        val item = itemObject ?: return

        binding.titleTxt.text = item.title
        binding.priceTxt.text = "$${item.price}"
        binding.bedTxt.text = "${item.bed} Bed"
        binding.durationTxt.text = item.duration
        binding.distanceTxt.text = item.distance
        binding.descriptionTxt.text = item.description
        binding.addressTxt.text = item.address
        binding.ratingTxt.text = "${item.score} Rating"
        binding.ratingBar.rating = item.score.toFloat()

        Glide.with(this)
            .load(item.pic)
            .into(binding.pic)

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.addToCartBtn.setOnClickListener {
            CartActivity.cartList.add(item)
            Toast.makeText(this, "Added to cart successfully", Toast.LENGTH_SHORT).show()
        }
    }
}
