package com.example.travelapp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.travelapp.R
import com.example.travelapp.model.MessageModel
import com.example.travelapp.model.MessageType

class MessageAdapter(
    private val messageList: MutableList<MessageModel>,
    private val onOptionClick: (String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_ME = 1
        const val VIEW_TYPE_GPT = 2
        const val VIEW_TYPE_BUTTONS = 3
    }

    override fun getItemViewType(position: Int): Int {
        val message = messageList[position]

        return when {
            message.type == MessageType.BUTTONS -> VIEW_TYPE_BUTTONS
            message.sentBy == MessageModel.SENT_BY_ME -> VIEW_TYPE_ME
            else -> VIEW_TYPE_GPT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return when (viewType) {

            VIEW_TYPE_ME -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_chat_me, parent, false)
                MeViewHolder(view)
            }

            VIEW_TYPE_GPT -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.chat_layout, parent, false)
                GptViewHolder(view)
            }

            VIEW_TYPE_BUTTONS -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_buttons, parent, false)
                ButtonViewHolder(view)
            }

            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun getItemCount(): Int = messageList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        val message = messageList[position]

        when (holder) {

            is MeViewHolder -> {
                holder.messageText.text = message.message
            }

            is GptViewHolder -> {
                holder.messageText.text = message.message
            }

            is ButtonViewHolder -> {

                holder.buttonContainer.removeAllViews()

                message.options.forEach { option ->

                    val button = Button(holder.itemView.context).apply {
                        text = option
                        setBackgroundColor(Color.parseColor("#FFD54F"))
                        setTextColor(Color.BLACK)
                        setPadding(32, 16, 32, 16)
                        setOnClickListener {
                            onOptionClick(option)
                        }
                    }

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(12, 8, 12, 8)

                    button.layoutParams = params

                    holder.buttonContainer.addView(button)
                }
            }
        }
    }

    inner class MeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.text_message_me)
    }

    inner class GptViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.text_message_gpt)
    }

    inner class ButtonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val buttonContainer: LinearLayout = itemView.findViewById(R.id.buttonContainer)
    }
}