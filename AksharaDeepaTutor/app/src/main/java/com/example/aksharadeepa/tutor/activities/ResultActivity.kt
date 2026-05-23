package com.example.aksharadeepa.tutor.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.aksharadeepa.tutor.databinding.ActivityResultBinding
import com.example.aksharadeepa.tutor.utils.Constants

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val score = intent.getIntExtra(Constants.KEY_QUIZ_SCORE, 0)
        val total = intent.getIntExtra(Constants.KEY_TOTAL_QUESTIONS, 10)
        val subjectId = intent.getStringExtra(Constants.KEY_SUBJECT_ID) ?: ""
        val chapterId = intent.getStringExtra(Constants.KEY_CHAPTER_ID) ?: ""

        val percentage = if (total > 0) (score * 100) / total else 0

        binding.tvScore.text = "$score/$total"
        binding.tvPercentage.text = "$percentage% Correct"

        binding.tvEmoji.text = when {
            percentage >= 90 -> "🏆"
            percentage >= 70 -> "🎉"
            percentage >= 50 -> "👍"
            else -> "📚"
        }

        binding.tvFeedback.text = when {
            percentage >= 90 -> "Excellent! You're a star student! ⭐"
            percentage >= 70 -> "Great job! Keep it up! 💪"
            percentage >= 50 -> "Good effort! Review and try again. 📖"
            else -> "Don't give up! Study and try again. 🌟"
        }

        binding.tvResultTitle.text = when {
            percentage >= 70 -> "Quiz Complete! 🎊"
            else -> "Quiz Complete!"
        }

        binding.btnGoHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
            finish()
        }

        binding.btnRetakeQuiz.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java).apply {
                putExtra(Constants.KEY_SUBJECT_ID, subjectId)
                putExtra(Constants.KEY_CHAPTER_ID, chapterId)
            }
            startActivity(intent)
            finish()
        }
    }
}