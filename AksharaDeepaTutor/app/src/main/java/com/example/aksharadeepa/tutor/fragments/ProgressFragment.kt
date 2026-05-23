package com.example.aksharadeepa.tutor.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aksharadeepa.tutor.adapters.ProgressSubjectAdapter
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.FragmentProgressBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.progress.ProgressManager
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.launch

class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.rvSubjectProgress.layoutManager = LinearLayoutManager(requireContext())
        
        val uid = FirebaseManager.currentUser?.uid ?: return
        loadProgressData(uid)
        loadSubjectProgress(uid)
    }

    private fun loadProgressData(uid: String) {
        lifecycleScope.launch {
            val scores = FirestoreHelper.getUserScores(uid)
            val latestScores = scores.take(5).reversed()
            setupBarChart(latestScores.mapIndexed { i, s ->
                BarEntry(i.toFloat(), s.score.toFloat())
            })
            updateRecommendation(scores.firstOrNull()?.score ?: 0,
                scores.firstOrNull()?.totalQuestions ?: 10)
        }
    }

    private fun loadSubjectProgress(uid: String) {
        lifecycleScope.launch {
            try {
                val subjects = FirestoreHelper.getAllSubjects()
                val progressMap = ProgressManager.getAllSubjectsProgress(uid)
                binding.rvSubjectProgress.adapter = ProgressSubjectAdapter(subjects, progressMap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupBarChart(entries: List<BarEntry>) {
        val dataSet = BarDataSet(entries, "Quiz Scores").apply {
            color = Color.parseColor("#1565C0")
            valueTextColor = Color.parseColor("#1A1A2E")
            valueTextSize = 12f
        }
        binding.barChart.apply {
            data = BarData(dataSet).apply { barWidth = 0.4f }
            xAxis.valueFormatter = IndexAxisValueFormatter(
                entries.mapIndexed { i, _ -> "Quiz ${i+1}" })
            xAxis.granularity = 1f
            axisRight.isEnabled = false
            description.isEnabled = false
            animateY(1000)
            invalidate()
        }
    }

    private fun updateRecommendation(lastScore: Int, total: Int) {
        val pct = if (total > 0) (lastScore * 100) / total else 0
        binding.tvRecommendation.text = when {
            pct >= 90 -> "🌟 Excellent performance! Try advanced topics or help peers."
            pct >= 70 -> "📚 Good progress! Review weak areas and take more quizzes."
            pct >= 50 -> "💪 Keep going! Focus on chapters you haven't completed."
            else -> "🔄 Start with chapter summaries, then take quizzes to improve."
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}