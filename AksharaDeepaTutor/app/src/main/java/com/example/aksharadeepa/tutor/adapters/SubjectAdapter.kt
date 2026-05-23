package com.example.aksharadeepa.tutor.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aksharadeepa.tutor.databinding.ItemSubjectBinding
import com.example.aksharadeepa.tutor.models.Subject

class SubjectAdapter(
    private val subjects: List<Subject>,
    private val progressMap: Map<String, Int> = emptyMap(),
    private val onClick: (Subject) -> Unit
) : RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder>() {

    private val emojiMap = mapOf(
        "Mathematics" to "📐",
        "Science" to "🔬",
        "English" to "📖",
        "Social Studies" to "🌍",
        "Tamil" to "📜",
        "Hindi" to "🇮🇳",
        "Kannada" to "🏛️",
        "Physics" to "⚛️",
        "Chemistry" to "🧪",
        "Biology" to "🌱",
        "Computer Science" to "💻",
        "History" to "🏺"
    )

    inner class SubjectViewHolder(val binding: ItemSubjectBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectViewHolder {
        val binding = ItemSubjectBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return SubjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SubjectViewHolder, position: Int) {
        val subject = subjects[position]
        with(holder.binding) {
            tvSubjectName.text = subject.name
            tvChapterCount.text = "${subject.totalChapters} Chapters"
            tvSubjectEmoji.text = emojiMap[subject.name] ?: "📚"
            
            val progress = progressMap[subject.id] ?: 0
            pbSubject.progress = progress

            try {
                llSubjectContainer.setBackgroundColor(Color.parseColor(subject.colorHex))
            } catch (e: Exception) {
                llSubjectContainer.setBackgroundColor(Color.parseColor("#1565C0"))
            }

            root.setOnClickListener { onClick(subject) }
        }
    }

    override fun getItemCount() = subjects.size
}