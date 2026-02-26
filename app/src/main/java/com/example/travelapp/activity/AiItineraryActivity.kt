package com.example.travelapp.activity

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.travelapp.BuildConfig
import com.example.travelapp.R
import com.example.travelapp.api.*
import com.example.travelapp.databinding.ActivityAiItineraryBinding
import kotlinx.coroutines.launch

class AiItineraryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiItineraryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiItineraryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnGenerate.setOnClickListener {
            generateItinerary()
        }
    }

    private fun setupSpinners() {
        val daysList = listOf("1 Day", "2 Days", "3 Days", "4 Days", "5 Days")
        val budgetList = listOf("Low Budget", "Medium Budget", "Luxury")

        val daysAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daysList)
        binding.spinnerDays.adapter = daysAdapter

        val budgetAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, budgetList)
        binding.spinnerBudget.adapter = budgetAdapter
    }

    private fun generateItinerary() {
        val selectedDays = binding.spinnerDays.selectedItem.toString()
        val selectedBudget = binding.spinnerBudget.selectedItem.toString()

        val interests = mutableListOf<String>()
        if (binding.checkWaterfalls.isChecked) interests.add("Waterfalls")
        if (binding.checkTemples.isChecked) interests.add("Temples")
        if (binding.checkWildlife.isChecked) interests.add("Wildlife")
        if (binding.checkCulture.isChecked) interests.add("Culture")

        if (interests.isEmpty()) {
            Toast.makeText(this, "Please select at least one interest", Toast.LENGTH_SHORT).show()
            return
        }

        binding.resultCard.visibility = View.VISIBLE
        binding.progressBar.visibility = View.VISIBLE
        binding.tvResult.text = "Crafting your perfect journey..."
        binding.btnGenerate.isEnabled = false

        val prompt = """
            You are an AI Travel Planner for Jharkhand Tourism.
            Create a detailed travel itinerary for a $selectedDays trip.
            Budget Level: $selectedBudget
            Interests: ${interests.joinToString(", ")}

            Please provide:
            1. Day-by-day plan with specific locations in Jharkhand.
            2. Estimated costs in INR.
            3. Local food recommendations.
            4. Travel tips.
            
            Format the output beautifully with clear headings and bullet points.
        """.trimIndent()

        lifecycleScope.launch {
            try {
                val api = OpenRouterClient.create(BuildConfig.OPENROUTER_API_KEY)
                val request = OpenRouterRequest(
                    model = "meta-llama/llama-3-8b-instruct",
                    messages = listOf(
                        Message(role = "system", content = "You are a helpful Jharkhand Tourism guide."),
                        Message(role = "user", content = prompt)
                    )
                )

                val response = api.sendMessage(request)
                if (response.isSuccessful) {
                    val content = response.body()?.choices?.firstOrNull()?.message?.content
                    binding.tvResult.text = content ?: "Sorry, I couldn't generate a plan right now."
                } else {
                    binding.tvResult.text = "Error: ${response.message()}"
                }
            } catch (e: Exception) {
                binding.tvResult.text = "Failed to connect: ${e.localizedMessage}"
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnGenerate.isEnabled = true
            }
        }
    }
}
