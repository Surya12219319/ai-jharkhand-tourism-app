package com.example.travelapp.fragment

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.activity.CartActivity
import com.example.travelapp.activity.TicketActivity
import com.example.travelapp.adapter.CartAdapter
import com.example.travelapp.R
import com.example.travelapp.databinding.ActivityCartBinding

class CartFragment : Fragment() {

    private var _binding: ActivityCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CartAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = ActivityCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        calculateTotal()

        binding.payNowButton.setOnClickListener {
            if (CartActivity.cartList.isNotEmpty()) {
                val intent = Intent(requireContext(), TicketActivity::class.java)
                intent.putExtra("object", CartActivity.cartList[0])
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), R.string.cart_is_empty, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(CartActivity.cartList) { position ->
            CartActivity.cartList.removeAt(position)
            adapter.notifyItemRemoved(position)
            adapter.notifyItemRangeChanged(position, CartActivity.cartList.size)
            calculateTotal()
            
            if (CartActivity.cartList.isEmpty()) {
                // Optionally show empty state
            }
        }
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.cartRecyclerView.adapter = adapter
    }

    private fun calculateTotal() {
        var total = 0.0
        for (item in CartActivity.cartList) {
            total += item.price
        }
        binding.totalPriceTextView.text = getString(R.string.total_price, total)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
        calculateTotal()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
