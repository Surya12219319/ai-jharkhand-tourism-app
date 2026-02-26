package com.example.travelapp.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.adapter.CartAdapter
import com.example.travelapp.domain.ItemDomain
import com.example.travelapp.R
import com.example.travelapp.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        calculateTotal()

        binding.payNowButton.setOnClickListener {
            if (cartList.isNotEmpty()) {
                startActivity(Intent(this, TicketActivity::class.java))
            } else {
                Toast.makeText(this, R.string.cart_is_empty, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        // Using the shared cartList and providing the onDeleteClick lambda
        adapter = CartAdapter(cartList) { position ->
            cartList.removeAt(position)
            adapter.notifyItemRemoved(position)
            adapter.notifyItemRangeChanged(position, cartList.size)
            calculateTotal()
        }
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cartRecyclerView.adapter = adapter
    }

    private fun calculateTotal() {
        var total = 0.0
        for (item in cartList) {
            total += item.price
        }
        binding.totalPriceTextView.text = getString(R.string.total_price, total)
    }

    companion object {
        val cartList = ArrayList<ItemDomain>()
        fun addToCart(item: ItemDomain) {
            cartList.add(item)
        }
    }
}
