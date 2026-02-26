package com.example.travelapp.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.travelapp.domain.ItemDomain
import com.example.travelapp.databinding.ActivityTicketBinding

class TicketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketBinding
    private var item: ItemDomain? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (getIntentExtra()) {
            setVariable()
        } else {
            Toast.makeText(this, "Error: Ticket data not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun getIntentExtra(): Boolean {
        item = intent.getSerializableExtra("object") as? ItemDomain
        return item != null
    }

    private fun setVariable() {
        val currentItem = item ?: return

        // Load images using Glide
        Glide.with(this)
            .load(currentItem.pic)
            .into(binding.pic)

        Glide.with(this)
            .load(currentItem.tourGuidePic)
            .into(binding.profile)

        // Set text values
        binding.titleTxt.text = currentItem.title
        binding.durationTxt.text = currentItem.duration
        binding.tourGuideTxt.text = currentItem.dateTour
        binding.timeTxt.text = currentItem.timeTour
        binding.tourGuideNameTxt.text = currentItem.tourGuideName

        // Back button click
        binding.backBtn.setOnClickListener {
            finish()
        }

        // Call button click (opens SMS)
        binding.callBtn.setOnClickListener {
            val sendIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("sms:${currentItem.tourGuidePhone}")
                putExtra("sms_body", "type your message")
            }
            startActivity(sendIntent)
        }

        // Message button click (opens Dial)
        binding.messageBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", currentItem.tourGuidePhone, null))
            startActivity(intent)
        }
    }
}
