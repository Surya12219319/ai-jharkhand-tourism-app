package com.example.travelapp.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.BuildConfig
import com.example.travelapp.adapter.MessageAdapter
import com.example.travelapp.databinding.ActivityMainChatBotBinding
import com.example.travelapp.model.MessageModel
import com.example.travelapp.model.MessageType
import com.example.travelapp.api.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

class MainActivityChatBot : AppCompatActivity() {

    private lateinit var binding: ActivityMainChatBotBinding
    private lateinit var messageList: MutableList<MessageModel>
    private lateinit var adapter: MessageAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase
        .getInstance("https://travel-app-capstone-default-rtdb.firebaseio.com/")
        .reference

    private var userName: String = "Traveler"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainChatBotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        messageList = mutableListOf()

        adapter = MessageAdapter(messageList) { option ->
            handleOptionClick(option)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        loadUserName()

        binding.btnSend.setOnClickListener {
            val question = binding.editTextText2.text.toString().trim()

            if (question.isNotEmpty()) {

                // 🔥 Remove any button message when user types
                messageList.removeAll { it.type == MessageType.BUTTONS }
                adapter.notifyDataSetChanged()

                addMessage(question, MessageModel.SENT_BY_ME)
                binding.editTextText2.setText("")
                callOpenRouterApi(question)
            }
        }
    }

    // 🔹 Load name and show first options
    private fun loadUserName() {
        val uid = auth.currentUser?.uid ?: return

        database.child("Users").child(uid).get().addOnSuccessListener {
            userName = it.child("name").value?.toString() ?: "Traveler"

            addMessage("Hey $userName 👋 Welcome to Travel App!", MessageModel.SENT_BY_GPT)

            showMainOptions()
        }
    }

    // 🔹 Show main options inside chat
    private fun showMainOptions() {
        addButtonOptions(listOf("✈ Travel", "💬 Other"))
    }

    // 🔹 Add buttons inside chat
    private fun addButtonOptions(options: List<String>) {
        messageList.add(
            MessageModel(
                message = "",
                sentBy = MessageModel.SENT_BY_GPT,
                type = MessageType.BUTTONS,
                options = options
            )
        )
        adapter.notifyItemInserted(messageList.size - 1)
        binding.recyclerView.scrollToPosition(messageList.size - 1)
    }

    // 🔹 Handle button clicks
    private fun handleOptionClick(option: String) {

        // Remove current button set
        messageList.removeAll { it.type == MessageType.BUTTONS }
        adapter.notifyDataSetChanged()

        addMessage(option, MessageModel.SENT_BY_ME)

        when (option) {

            "✈ Travel" -> {
                addMessage("Great! Choose an option 👇", MessageModel.SENT_BY_GPT)
                addButtonOptions(listOf("🌍 Suggest Places", "🧭 Help Choose"))
            }

            "🌍 Suggest Places" -> {
                addMessage("Select category 👇", MessageModel.SENT_BY_GPT)
                addButtonOptions(
                    listOf(
                        "🛕 Devotional",
                        "🌿 Nature",
                        "🏛 Monuments",
                        "🎭 Cultural",
                        "➕ Other"
                    )
                )
            }

            "🧭 Help Choose" -> {
                callOpenRouterApi("Help me choose a travel destination in Jharkhand")
            }

            "➕ Other" -> {
                addMessage("Please type your preference 😊", MessageModel.SENT_BY_GPT)
            }

            else -> {
                callOpenRouterApi(option)
            }
        }
    }

    private fun addMessage(message: String, sentBy: String) {
        messageList.add(MessageModel(message, sentBy))
        adapter.notifyItemInserted(messageList.size - 1)
        binding.recyclerView.scrollToPosition(messageList.size - 1)
    }

    private fun replaceLastMessage(newText: String) {
        val lastIndex = messageList.size - 1
        messageList[lastIndex] =
            MessageModel(newText, MessageModel.SENT_BY_GPT)
        adapter.notifyItemChanged(lastIndex)
    }

    private fun callOpenRouterApi(question: String) {

        addMessage("Thinking...", MessageModel.SENT_BY_GPT)

        lifecycleScope.launch {
            try {

                val api = OpenRouterClient.create(BuildConfig.OPENROUTER_API_KEY)

                val request = OpenRouterRequest(
                    model = "meta-llama/llama-3-8b-instruct",
                    messages = listOf(
                        Message(
                            role = "system",
                            content = """
You are Travel AI inside the Jharkhand Tourism App.
User name is $userName.
Always greet the user by name.
Provide Jharkhand tourism suggestions.
"""
                        ),
                        Message("user", question)
                    )
                )

                val response = api.sendMessage(request)

                val answer = response.body()
                    ?.choices?.firstOrNull()
                    ?.message?.content ?: "No response"

                replaceLastMessage(answer.trim())

            } catch (e: Exception) {
                replaceLastMessage("Error: ${e.localizedMessage}")
            }
        }
    }
}