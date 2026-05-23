package com.example.aksharadeepa.tutor.adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aksharadeepa.tutor.databinding.ItemProgressSubjectBinding
import com.example.aksharadeepa.tutor.models.Subject

class ProgressSubjectAdapter(
    private val subjects: List<Subject>,
    private val progressMap: Map<String, Int>
) : RecyclerView.Adapter<ProgressSubjectAdapter.ViewHolder>() {

    private val emojiMap = mapOf(
        "Mathematics" to "📐",
        "Science" to "🔬",
        "English" to "📖",
        "Social Studies" to "🌍",
        "Tamil" to "📜",
        "Hindi" to "🇮🇳",
        "Kannada" to "🏛️"
    )

    inner class ViewHolder(val binding: ItemProgressSubjectBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProgressSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]
        val progress = progressMap[subject.id] ?: 0
        
        with(holder.binding) {
            val emoji = emojiMap[subject.name] ?: "📚"
            tvSubjectName.text = "$emoji ${subject.name}"
            tvPercent.text = "$progress%"
            progressBar.progress = progress
            
            try {
                val color = Color.parseColor(subject.colorHex)
                tvPercent.setTextColor(color)
                progressBar.progressTintList = ColorStateList.valueOf(color)
            } catch (e: Exception) {
                // Keep defaults
            }
        }
    }

    override fun getItemCount() = subjects.size
}
