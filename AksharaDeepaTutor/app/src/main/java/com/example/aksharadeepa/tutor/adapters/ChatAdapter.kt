package com.example.aksharadeepa.tutor.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aksharadeepa.tutor.chatbot.ChatMessage
import com.example.aksharadeepa.tutor.databinding.ItemChatAiBinding
import com.example.aksharadeepa.tutor.databinding.ItemChatUserBinding
import java.text.SimpleDateFormat
import java.util.*

class ChatAdapter(private val messages: MutableList<ChatMessage> = mutableListOf())
    : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_USER = 0
        const val VIEW_TYPE_AI = 1
    }

    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    inner class UserViewHolder(val binding: ItemChatUserBinding)
        : RecyclerView.ViewHolder(binding.root)

    inner class AiViewHolder(val binding: ItemChatAiBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int) =
        if (messages[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_AI

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            UserViewHolder(ItemChatUserBinding.inflate(
                LayoutInflater.from(parent.context), parent, false))
        } else {
            AiViewHolder(ItemChatAiBinding.inflate(
                LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        val time = timeFormat.format(Date(msg.timestamp))
        if (holder is UserViewHolder) {
            holder.binding.tvMessage.text = msg.message
            holder.binding.tvTime.text = time
        } else if (holder is AiViewHolder) {
            holder.binding.tvMessage.text = msg.message
            holder.binding.tvTime.text = time
        }
    }

    override fun getItemCount() = messages.size

    fun addMessage(msg: ChatMessage) {
        messages.add(msg)
        notifyItemInserted(messages.size - 1)
    }

    fun updateLastMessage(msg: ChatMessage) {
        if (messages.isNotEmpty()) {
            messages[messages.size - 1] = msg
            notifyItemChanged(messages.size - 1)
        }
    }
}