package com.example.aksharadeepa.tutor.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.ActivityQuizBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.models.QuizQuestion
import com.example.aksharadeepa.tutor.models.QuizScore
import com.example.aksharadeepa.tutor.utils.Constants
import com.example.aksharadeepa.tutor.utils.hide
import com.example.aksharadeepa.tutor.utils.show
import com.example.aksharadeepa.tutor.utils.toast
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private var questions: List<QuizQuestion> = emptyList()
    private var currentIndex = 0
    private var score = 0
    private var selectedOption = -1
    private var timer: CountDownTimer? = null
    private var subjectId = ""
    private var chapterId = ""

    private val optionPrefixes = listOf("A", "B", "C", "D")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        subjectId = intent.getStringExtra(Constants.KEY_SUBJECT_ID) ?: ""
        chapterId = intent.getStringExtra(Constants.KEY_CHAPTER_ID) ?: ""

        android.util.Log.d("QuizActivity", "Started with subjectId: '$subjectId', chapterId: '$chapterId'")

        // Default to math_10 if no specific subject or chapter is provided
        if (subjectId.isEmpty() && chapterId.isEmpty()) {
            subjectId = "math_10"
            android.util.Log.d("QuizActivity", "Defaulting to subjectId: '$subjectId'")
        }

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        loadQuiz()
        setupClickListeners()
    }

    private fun loadQuiz() {
        lifecycleScope.launch {
            android.util.Log.d("QuizActivity", "Loading quiz for subject: $subjectId, chapter: $chapterId")
            
            // 1. Try fetching by Chapter first
            var fetchedQuestions = if (chapterId.isNotEmpty()) {
                FirestoreHelper.getQuizByChapter(chapterId)
            } else {
                emptyList()
            }

            // 2. If no chapter questions, try Subject level
            if (fetchedQuestions.isEmpty() && subjectId.isNotEmpty()) {
                android.util.Log.d("QuizActivity", "No chapter questions, trying subject: $subjectId")
                fetchedQuestions = FirestoreHelper.getQuizBySubject(subjectId)
            }

            questions = fetchedQuestions
            android.util.Log.d("QuizActivity", "Total fetched questions: ${questions.size}")

            if (questions.isEmpty()) {
                toast("No quiz found in Firestore for this topic. Loading demo quiz.")
                questions = getDemoQuestions()
            }
            showQuestion()
        }
    }

    private fun getDemoQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(id="q1", question="What is the HCF of 12 and 18?",
            options=listOf("4","6","8","12"), correctAnswer=1,
            explanation="HCF of 12 and 18 is 6, as 6 is the largest number that divides both."),
        QuizQuestion(id="q2", question="Which of the following is an irrational number?",
            options=listOf("√4","√9","√2","√16"), correctAnswer=2,
            explanation="√2 is irrational as it cannot be expressed as p/q."),
        QuizQuestion(id="q3", question="The value of π is approximately?",
            options=listOf("3.14","3.12","3.16","3.18"), correctAnswer=0,
            explanation="π (Pi) ≈ 3.14159, commonly approximated as 3.14.")
    )

    private fun showQuestion() {
        if (currentIndex >= questions.size) {
            finishQuiz()
            return
        }
        val q = questions[currentIndex]
        val progress = ((currentIndex + 1) * 100) / questions.size

        binding.tvQuestion.text = q.question
        binding.tvQuestionCount.text = "Question ${currentIndex + 1} of ${questions.size}"
        binding.pbQuiz.progress = progress
        binding.btnNext.hide()
        selectedOption = -1

        val optionButtons = listOf(binding.btnOption1, binding.btnOption2,
            binding.btnOption3, binding.btnOption4)

        q.options.forEachIndexed { i, option ->
            if (i < optionButtons.size) {
                optionButtons[i].text = "${optionPrefixes[i]}. $option"
                optionButtons[i].visibility = View.VISIBLE
                resetButtonStyle(optionButtons[i])
            }
        }
        // Hide extra buttons if fewer options
        for (i in q.options.size until optionButtons.size) {
            optionButtons[i].visibility = View.GONE
        }

        startTimer()
    }

    private fun setupClickListeners() {
        val optionButtons = listOf(binding.btnOption1, binding.btnOption2,
            binding.btnOption3, binding.btnOption4)
        optionButtons.forEachIndexed { index, button ->
            button.setOnClickListener { selectOption(index, optionButtons) }
        }
        binding.btnNext.setOnClickListener {
            currentIndex++
            showQuestion()
        }
    }

    private fun selectOption(index: Int, buttons: List<MaterialButton>) {
        if (selectedOption != -1) return // Already answered
        timer?.cancel()
        selectedOption = index
        val correct = questions[currentIndex].correctAnswer

        buttons.forEachIndexed { i, btn ->
            when {
                i == correct -> {
                    btn.setBackgroundColor(Color.parseColor("#4CAF50"))
                    btn.setTextColor(Color.WHITE)
                }
                i == index && index != correct -> {
                    btn.setBackgroundColor(Color.parseColor("#EF4444"))
                    btn.setTextColor(Color.WHITE)
                }
            }
        }

        if (index == correct) score++
        binding.btnNext.show()
    }

    private fun resetButtonStyle(button: MaterialButton) {
        button.setBackgroundColor(Color.WHITE)
        button.setTextColor(Color.parseColor("#1A1A2E"))
        button.strokeColor = android.content.res.ColorStateList.valueOf(
            Color.parseColor("#E5E7EB"))
    }

    private fun startTimer() {
        timer?.cancel()
        binding.tvTimer.text = Constants.QUIZ_TIME_SECONDS.toString()
        timer = object : CountDownTimer(Constants.QUIZ_TIME_SECONDS * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secs = millisUntilFinished / 1000
                binding.tvTimer.text = secs.toString()
                if (secs <= 10) binding.tvTimer.setTextColor(Color.parseColor("#EF4444"))
                else binding.tvTimer.setTextColor(Color.parseColor("#FFD700"))
            }
            override fun onFinish() {
                binding.tvTimer.text = "0"
                // Auto-advance on timeout
                if (selectedOption == -1) {
                    val buttons = listOf(binding.btnOption1, binding.btnOption2,
                        binding.btnOption3, binding.btnOption4)
                    val correct = questions[currentIndex].correctAnswer
                    if (correct < buttons.size) {
                        buttons[correct].setBackgroundColor(Color.parseColor("#4CAF50"))
                        buttons[correct].setTextColor(Color.WHITE)
                    }
                    binding.btnNext.show()
                }
            }
        }.start()
    }

    private fun finishQuiz() {
        timer?.cancel()
        val uid = FirebaseManager.currentUser?.uid ?: ""
        lifecycleScope.launch {
            val success = FirestoreHelper.saveQuizScore(QuizScore(
                userId = uid,
                subjectId = subjectId,
                score = score,
                totalQuestions = questions.size
            ))
            if (!success) {
                // We don't block transition to ResultActivity, but log/toast failure
                println("Failed to save quiz score to Firestore")
            }
        }
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra(Constants.KEY_QUIZ_SCORE, score)
            putExtra(Constants.KEY_TOTAL_QUESTIONS, questions.size)
            putExtra(Constants.KEY_SUBJECT_ID, subjectId)
            putExtra(Constants.KEY_CHAPTER_ID, chapterId)
        }
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}