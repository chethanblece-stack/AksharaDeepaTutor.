package com.example.aksharadeepa.tutor.chatbot

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aksharadeepa.tutor.BuildConfig
import com.example.aksharadeepa.tutor.adapters.ChatAdapter
import com.example.aksharadeepa.tutor.api.GeminiContent
import com.example.aksharadeepa.tutor.api.GeminiPart
import com.example.aksharadeepa.tutor.api.GeminiRequest
import com.example.aksharadeepa.tutor.api.RetrofitClient
import com.example.aksharadeepa.tutor.databinding.ActivityChatBinding
import com.example.aksharadeepa.tutor.utils.hide
import com.example.aksharadeepa.tutor.utils.show
import com.example.aksharadeepa.tutor.utils.toast
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var chatAdapter: ChatAdapter

    // System prompt for educational AI tutor behavior
    private val systemPrompt = """
        You are Akshara-Deepa AI Tutor, an expert educational assistant for school students.
        
        Guidelines:
        - Explain concepts clearly and simply, suitable for school students
        - Use examples, analogies, and step-by-step explanations
        - Be encouraging and supportive
        - Break down complex problems into smaller steps
        - When solving math problems, show every step
        - For science concepts, relate to real-world examples
        - Keep answers concise but complete
        - Use bullet points or numbered lists when explaining steps
        - End with a brief summary or key takeaway
        
        Always respond in the same language the student uses (English/Tamil/Hindi/Kannada).
    """.trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupChat()

        // Handle initial prompt from ChapterActivity
        intent.getStringExtra("initial_prompt")?.let { prompt ->
            sendMessage(prompt)
        }
    }

    private fun setupChat() {
        chatAdapter = ChatAdapter()
        binding.rvChat.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(this@ChatActivity).apply {
                stackFromEnd = true
            }
        }

        binding.fabSend.setOnClickListener { sendUserMessage() }
        binding.etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendUserMessage()
                true
            } else false
        }

        // Welcome message
        chatAdapter.addMessage(ChatMessage(
            message = "👋 Hello! I'm your AI Tutor. Ask me anything about your studies — " +
                    "concepts, problems, summaries, or explanations. I'm here to help!",
            isUser = false
        ))
    }

    private fun sendUserMessage() {
        val text = binding.etMessage.text.toString().trim()
        if (text.isEmpty()) return
        binding.etMessage.setText("")
        sendMessage(text)
    }

    private fun sendMessage(userText: String) {
        // Add user message
        chatAdapter.addMessage(ChatMessage(message = userText, isUser = true))
        scrollToBottom()

        // Show typing indicator
        binding.tvTyping.show()

        // Add placeholder AI message
        val thinkingMsg = ChatMessage(message = "...", isUser = false)
        chatAdapter.addMessage(thinkingMsg)
        scrollToBottom()

        lifecycleScope.launch {
            try {
                val fullPrompt = "$systemPrompt\n\nStudent: $userText"
                val request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(parts = listOf(GeminiPart(text = fullPrompt)))
                    )
                )
                val response = RetrofitClient.geminiApi.generateContent(
                    apiKey = BuildConfig.GEMINI_API_KEY,
                    request = request
                )

                binding.tvTyping.hide()

                if (response.isSuccessful) {
                    val aiText = response.body()
                        ?.candidates?.firstOrNull()
                        ?.content?.parts?.firstOrNull()
                        ?.text ?: "I couldn't generate a response. Please try again."

                    chatAdapter.updateLastMessage(
                        ChatMessage(message = aiText, isUser = false)
                    )
                } else {
                    chatAdapter.updateLastMessage(
                        ChatMessage(
                            message = "⚠️ Error ${response.code()}: Unable to get a response. " +
                                    "Please check your connection and try again.",
                            isUser = false
                        )
                    )
                }
            } catch (e: Exception) {
                binding.tvTyping.hide()
                chatAdapter.updateLastMessage(
                    ChatMessage(
                        message = "⚠️ Connection error: ${e.localizedMessage}. Please try again.",
                        isUser = false
                    )
                )
            }
            scrollToBottom()
        }
    }

    private fun scrollToBottom() {
        binding.rvChat.smoothScrollToPosition(chatAdapter.itemCount - 1)
    }
}