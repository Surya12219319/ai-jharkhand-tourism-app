package com.example.travelapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CurrentActivity : AppCompatActivity() {

    private lateinit var etFirstConversion: EditText
    private lateinit var spinnerFirst: Spinner
    private lateinit var spinnerSecond: Spinner
    private lateinit var btnConvert: Button
    private lateinit var tvResult: TextView

    private var baseCurrency = "INR"
    private var convertedToCurrency = "USD"

    // 🔹 Static exchange rates (approximate for demo)
    private val currencyRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.78,
        "HKD" to 7.82,
        "IDR" to 15600.0,
        "ILS" to 3.72,
        "DKK" to 6.85,
        "INR" to 84.0,
        "CHF" to 0.89,
        "MXN" to 18.2,
        "CZK" to 23.5,
        "SGD" to 1.35,
        "THB" to 36.5,
        "MYR" to 4.7,
        "NOK" to 11.0,
        "CNY" to 7.15,
        "BGN" to 1.8,
        "PHP" to 57.8,
        "SEK" to 10.8,
        "PLN" to 4.0,
        "ZAR" to 18.5,
        "CAD" to 1.37,
        "BRL" to 5.6,
        "RON" to 4.6,
        "NZD" to 1.68,
        "TRY" to 34.0,
        "JPY" to 150.0,
        "RUB" to 93.0,
        "KRW" to 1380.0
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_current)

        // 🔹 Initialize Views
        etFirstConversion = findViewById(R.id.et_firstConversion)
        spinnerFirst = findViewById(R.id.spinner_firstConversion)
        spinnerSecond = findViewById(R.id.spinner_secondConversion)
        btnConvert = findViewById(R.id.btn_convert)
        tvResult = findViewById(R.id.tv_result)

        // 🔹 Setup Spinners

        // 🔹 Convert Button Click
        btnConvert.setOnClickListener {
            val amountText = etFirstConversion.text.toString()
            if (amountText.isEmpty()) {
                Toast.makeText(this, "Enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountText.toDoubleOrNull()
            if (amount == null) {
                Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            convertCurrency(amount)
        }
    }



    // 🔹 Convert using static rates
    private fun convertCurrency(amount: Double) {
        val baseRate = currencyRates[baseCurrency]
        val targetRate = currencyRates[convertedToCurrency]

        if (baseRate == null || targetRate == null) {
            Toast.makeText(this, "Currency not supported", Toast.LENGTH_SHORT).show()
            return
        }

        val usdAmount = amount / baseRate
        val convertedAmount = usdAmount * targetRate

        tvResult.text = String.format("%.2f %s = %.2f %s", amount, baseCurrency, convertedAmount, convertedToCurrency)
    }
}