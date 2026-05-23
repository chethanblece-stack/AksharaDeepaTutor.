package com.example.aksharadeepa.tutor.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.aksharadeepa.tutor.R
import com.example.aksharadeepa.tutor.databinding.ActivityHomeBinding
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupNavigation()

//        // ── TEMPORARY SEED BUTTON ──────────────────────────
//        binding.btnSeedData.setOnClickListener {
//            seedFirestoreData()
//        }
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavigation.setupWithNavController(navController)
    }

    private fun seedFirestoreData() {
        val db = FirebaseFirestore.getInstance()
        val tag = "SEED_DEBUG"
        android.util.Log.d(tag, "Checking permissions on 'subjects' collection...")

        // Testing write on your ACTUAL collection
        db.collection("subjects").document("seed_check").set(mapOf("check" to true))
            .addOnSuccessListener {
                android.util.Log.d(tag, "✅ Permission confirmed. Starting full seed...")
                performFullSeed(db)
            }
            .addOnFailureListener { e ->
                android.util.Log.e(tag, "❌ PERMISSION ERROR: ${e.message}")
                Toast.makeText(this, "Rules Error: ${e.message}. Check Firebase Console!", Toast.LENGTH_LONG).show()
            }
    }

    private fun performFullSeed(db: FirebaseFirestore) {
        val tag = "SEED_DEBUG"

        // 1. SUBJECTS
        val subjects = listOf(
            mapOf("id" to "social_10", "name" to "Social Science", "grade" to "10", "colorHex" to "#E57B1E", "totalChapters" to 14)
        )

        subjects.forEach { s ->
            db.collection("subjects").document(s["id"] as String).set(s)
                .addOnSuccessListener { android.util.Log.d(tag, "✅ Subject ${s["id"]} added") }
        }

        // 2. CHAPTERS (Example)
        val chapters = listOf(

            mapOf(
                "id" to "kan_ch1",
                "subjectId" to "kannada_10",
                "title" to "ಕನ್ನಡ ಭಾಷೆಯ ಪರಿಚಯ",
                "orderIndex" to 1,
                "duration" to "40 mins",
                "content" to "ಕನ್ನಡವು ದ್ರಾವಿಡ ಭಾಷಾ ಕುಟುಂಬಕ್ಕೆ ಸೇರಿದ ಸಮೃದ್ಧ ಹಾಗೂ ಪ್ರಾಚೀನ ಭಾಷೆಯಾಗಿದೆ. ಕರ್ನಾಟಕ ರಾಜ್ಯದ ಅಧಿಕೃತ ಭಾಷೆಯಾಗಿರುವ ಕನ್ನಡವು ಸಾವಿರಾರು ವರ್ಷಗಳ ಸಾಹಿತ್ಯ ಪರಂಪರೆಯನ್ನು ಹೊಂದಿದೆ. ಕನ್ನಡ ಸಾಹಿತ್ಯದಲ್ಲಿ ಪಂಪ, ರನ್ನ, ಜನ್ನ, ಕುವೆಂಪು, ದ.ರಾ. ಬೇಂದ್ರೆ ಮೊದಲಾದ ಮಹಾನ್ ಕವಿಗಳು ಹಾಗೂ ಲೇಖಕರು ಮಹತ್ವದ ಕೊಡುಗೆ ನೀಡಿದ್ದಾರೆ. ಕನ್ನಡ ಭಾಷೆಯಲ್ಲಿ ಸ್ವರಗಳು, ವ್ಯಂಜನಗಳು, ಒತ್ತಕ್ಷರಗಳು ಮತ್ತು ಸಂಯುಕ್ತಾಕ್ಷರಗಳು ಪ್ರಮುಖ ಅಂಶಗಳಾಗಿವೆ. ಕನ್ನಡ ಭಾಷೆಯ ಬಳಕೆ ಶಿಕ್ಷಣ, ಸಾಹಿತ್ಯ, ಆಡಳಿತ, ಮಾಧ್ಯಮ ಹಾಗೂ ಸಂಸ್ಕೃತಿಯಲ್ಲಿ ವ್ಯಾಪಕವಾಗಿದೆ. ಕನ್ನಡವು ಕೇವಲ ಸಂವಹನದ ಸಾಧನವಾಗಿರದೆ, ಕರ್ನಾಟಕದ ಸಂಸ್ಕೃತಿ ಮತ್ತು ಪರಂಪರೆಯ ಪ್ರತೀಕವಾಗಿದೆ."
            )

            )

        chapters.forEach { c ->
            db.collection("chapters").document(c["id"] as String).set(c)
                .addOnSuccessListener { android.util.Log.d(tag, "✅ Chapter ${c["id"]} added") }
        }


        // 3. QUESTIONS (Example)
        val questions = listOf(
            mapOf(
                "id" to "q001",
                "chapterId" to "math_ch1",
                "question" to "Which is an irrational number?",
                "options" to listOf("2", "√2", "0.5", "4"),
                "correctAnswer" to 1
            ),

            mapOf(
                "id" to "q002",
                "chapterId" to "math_ch2",
                "question" to "What is the degree of the polynomial x² + 3x + 2?",
                "options" to listOf("1", "2", "3", "4"),
                "correctAnswer" to 1
            ),

            mapOf(
                "id" to "q003",
                "chapterId" to "math_ch4",
                "question" to "What is the formula used to solve quadratic equations?",
                "options" to listOf("Pythagoras Formula", "Distance Formula", "Quadratic Formula", "Area Formula"),
                "correctAnswer" to 2
            )
        )

        questions.forEach { q ->
            db.collection("quiz_questions").document(q["id"] as String).set(q)
                .addOnSuccessListener { android.util.Log.d(tag, "✅ Question ${q["id"]} added") }
        }

        Toast.makeText(this, "🚀 Seeding successful! Check Logcat.", Toast.LENGTH_SHORT).show()
    }
}
