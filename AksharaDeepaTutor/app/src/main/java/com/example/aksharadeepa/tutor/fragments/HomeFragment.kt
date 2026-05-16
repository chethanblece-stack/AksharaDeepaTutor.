package com.example.aksharadeepa.tutor.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aksharadeepa.tutor.activities.QuizActivity
import com.example.aksharadeepa.tutor.adapters.SubjectAdapter
import com.example.aksharadeepa.tutor.chatbot.ChatActivity
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.FragmentHomeBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.progress.ProgressManager
import com.example.aksharadeepa.tutor.utils.PrefsManager
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())
        
        // Initialize RecyclerView early to avoid "No adapter attached" warning
        binding.rvSubjects.layoutManager = GridLayoutManager(requireContext(), 2)
        
        setupGreeting()
        setupClickListeners()
        loadSubjects()
        loadProgress()
    }

    private fun setupGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good Morning,"
            hour < 17 -> "Good Afternoon,"
            else -> "Good Evening,"
        }
        binding.tvUserName.text = "${prefs.userName.ifEmpty { "Student" }}! 👋"
    }

    private fun setupClickListeners() {
        binding.cardAiTutor.setOnClickListener {
            startActivity(Intent(requireContext(), ChatActivity::class.java))
        }

    }

    private fun loadSubjects() {
        val uid = FirebaseManager.currentUser?.uid ?: return
        lifecycleScope.launch {
            try {
                val subjects = FirestoreHelper.getAllSubjects()
                val progressMap = ProgressManager.getAllSubjectsProgress(uid)
                
                android.util.Log.d("HomeFragment", "Loaded ${subjects.size} subjects")
                
                binding.rvSubjects.adapter = SubjectAdapter(subjects, progressMap) { subject ->
                    val intent = Intent(requireContext(),
                        com.example.aksharadeepa.tutor.activities.SubjectActivity::class.java)
                    intent.putExtra(com.example.aksharadeepa.tutor.utils.Constants.KEY_SUBJECT_ID, subject.id)
                    intent.putExtra(com.example.aksharadeepa.tutor.utils.Constants.KEY_SUBJECT_NAME, subject.name)
                    startActivity(intent)
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "Error loading subjects", e)
            }
        }
    }

    private fun loadProgress() {
        val uid = FirebaseManager.currentUser?.uid ?: return
        lifecycleScope.launch {
            val scores = FirestoreHelper.getUserScores(uid)
            binding.tvQuizzesTaken.text = scores.size.toString()
            
            val progress = ProgressManager.getOverallProgress(uid)
            binding.tvChaptersCompleted.text = progress.completedChapters.toString()
            binding.tvProgressPercent.text = "${progress.percent}%"
            binding.pbOverall.progress = progress.percent
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}