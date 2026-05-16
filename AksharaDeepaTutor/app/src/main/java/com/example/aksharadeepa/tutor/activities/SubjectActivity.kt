package com.example.aksharadeepa.tutor.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aksharadeepa.tutor.adapters.ChapterAdapter
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.ActivitySubjectBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.models.Subject
import com.example.aksharadeepa.tutor.utils.Constants
import com.example.aksharadeepa.tutor.utils.hide
import com.example.aksharadeepa.tutor.utils.show
import kotlinx.coroutines.launch

class SubjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubjectBinding
    private var subjectId = ""
    private var subjectName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        subjectId = intent.getStringExtra(Constants.KEY_SUBJECT_ID) ?: ""
        subjectName = intent.getStringExtra(Constants.KEY_SUBJECT_NAME) ?: "Subject"

        setupToolbar()
        setupRecyclerView()
        loadData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = subjectName
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRecyclerView() {
        binding.rvChapters.layoutManager = LinearLayoutManager(this)
    }

    private fun loadData() {
        val uid = FirebaseManager.currentUser?.uid
        if (uid == null) {
            // Should theoretically not happen if app flow is correct
            binding.progressBar.hide()
            binding.emptyState.show()
            return
        }

        lifecycleScope.launch {
            try {
                // 1. Fetch Subject Details
                val subject = FirestoreHelper.getSubjectById(subjectId)
                subject?.let { updateHeader(it) }

                // 2. Fetch Chapters
                val chapters = FirestoreHelper.getChaptersBySubject(subjectId)
                val completedIds = FirestoreHelper.getCompletedChapters(uid, subjectId).toSet()

                binding.progressBar.hide()

                if (chapters.isEmpty()) {
                    binding.rvChapters.hide()
                    binding.emptyState.show()
                } else {
                    binding.emptyState.hide()
                    binding.rvChapters.show()
                    binding.rvChapters.adapter = ChapterAdapter(chapters, completedIds) { chapter ->
                        val intent = Intent(this@SubjectActivity, ChapterActivity::class.java).apply {
                            putExtra(Constants.KEY_SUBJECT_ID, subjectId)
                            putExtra(Constants.KEY_CHAPTER_ID, chapter.id)
                            putExtra(Constants.KEY_CHAPTER_TITLE, chapter.title)
                        }
                        startActivity(intent)
                    }
                }
            } catch (e: Exception) {
                binding.progressBar.hide()
                binding.emptyState.show()
                // Log error
            }
        }
    }

    private fun updateHeader(subject: Subject) {
        with(binding) {
            headerLayout.show()
            tvSubjectDesc.text = subject.description
            tvChapterCount.text = "${subject.totalChapters} Chapters"
            tvGrade.text = subject.grade
            
            // Set background color from subject
            try {
                val color = android.graphics.Color.parseColor(subject.colorHex)
                appBarLayout.setBackgroundColor(color)
                toolbar.setBackgroundColor(color)
                window.statusBarColor = color
            } catch (e: Exception) {
                // Keep default primary color if parsing fails
            }

            supportActionBar?.title = subject.name
        }
    }
}
