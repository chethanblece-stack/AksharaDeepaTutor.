package com.example.aksharadeepa.tutor.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aksharadeepa.tutor.chatbot.ChatActivity
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.ActivityChapterBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.utils.Constants
import com.example.aksharadeepa.tutor.utils.toast
import kotlinx.coroutines.launch

class ChapterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChapterBinding
    private var subjectId = ""
    private var chapterId = ""
    private var chapterTitle = ""
    private var pdfUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChapterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        subjectId = intent.getStringExtra(Constants.KEY_SUBJECT_ID) ?: ""
        chapterId = intent.getStringExtra(Constants.KEY_CHAPTER_ID) ?: ""
        chapterTitle = intent.getStringExtra(Constants.KEY_CHAPTER_TITLE) ?: ""

        setupToolbar()
        loadChapterContent()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = chapterTitle
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun loadChapterContent() {
        lifecycleScope.launch {
            val chapters = FirestoreHelper.getChaptersBySubject(subjectId)
            val chapter = chapters.find { it.id == chapterId }
            
            chapter?.let {
                binding.tvChapterTitle.text = it.title
                binding.tvContent.text = it.content.ifEmpty { "Content coming soon..." }
                
                if (it.pdfUrl.isNotEmpty()) {
                    pdfUrl = it.pdfUrl
                    binding.btnViewPdf.visibility = android.view.View.VISIBLE
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnMarkComplete.setOnClickListener { markAsComplete() }
        
        binding.btnTakeQuiz.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java).apply {
                putExtra(Constants.KEY_SUBJECT_ID, subjectId)
                putExtra(Constants.KEY_CHAPTER_ID, chapterId)
            }
            startActivity(intent)
        }

        binding.btnViewPdf.setOnClickListener {
            pdfUrl?.let { url ->
                val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                startActivity(intent)
            }
        }

        binding.btnAskAi.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("initial_prompt",
                    "Explain the chapter '$chapterTitle' in simple terms for a student.")
            }
            startActivity(intent)
        }
    }

    private fun markAsComplete() {
        val uid = FirebaseManager.currentUser?.uid ?: return
        lifecycleScope.launch {
            val success = FirestoreHelper.markChapterCompleted(uid, subjectId, chapterId)
            if (success) {
                toast("Chapter marked as complete! ✅")
                binding.btnMarkComplete.text = "✅ Completed!"
                binding.btnMarkComplete.isEnabled = false
            } else {
                toast("Failed to mark as complete. Check your internet or permissions.")
            }
        }
    }
}