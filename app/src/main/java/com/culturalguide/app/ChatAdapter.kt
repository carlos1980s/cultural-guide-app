package com.culturalguide.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.culturalguide.app.databinding.ItemChatMessageBinding

class ChatAdapter(private val messages: List<ChatMessage>) : 
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {
    
    class MessageViewHolder(private val binding: ItemChatMessageBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(message: ChatMessage) {
            binding.messageText.text = message.text
            
            // Style differently based on sender
            if (message.isUser) {
                binding.messageContainer.setBackgroundResource(R.drawable.user_message_background)
                binding.messageText.setTextColor(binding.root.context.getColor(android.R.color.white))
                
                // Align to right
                val params = binding.messageContainer.layoutParams as ViewGroup.MarginLayoutParams
                params.leftMargin = 100
                params.rightMargin = 16
            } else {
                binding.messageContainer.setBackgroundResource(R.drawable.bot_message_background)
                binding.messageText.setTextColor(binding.root.context.getColor(android.R.color.black))
                
                // Align to left
                val params = binding.messageContainer.layoutParams as ViewGroup.MarginLayoutParams
                params.leftMargin = 16
                params.rightMargin = 100
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemChatMessageBinding.inflate(
            LayoutInflater.from(parent.context), 
            parent, 
            false
        )
        return MessageViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }
    
    override fun getItemCount(): Int = messages.size
}