package com.example.aksharadeepa.tutor.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aksharadeepa.tutor.R
import com.example.aksharadeepa.tutor.databinding.ItemChapterBinding
import com.example.aksharadeepa.tutor.models.Chapter

class ChapterAdapter(
    private val chapters: List<Chapter>,
    private val completedIds: Set<String>,
    private val onClick: (Chapter) -> Unit
) : RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder>() {

    inner class ChapterViewHolder(val binding: ItemChapterBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChapterViewHolder {
        val binding = ItemChapterBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return ChapterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChapterViewHolder, position: Int) {
        val chapter = chapters[position]
        val isCompleted = completedIds.contains(chapter.id)

        with(holder.binding) {
            tvChapterNumber.text = (position + 1).toString()
            tvChapterTitle.text = chapter.title
            tvChapterDuration.text = "⏱ ${chapter.duration}"

            ivHasPdf.visibility = if (chapter.pdfUrl.isNotEmpty()) 
                android.view.View.VISIBLE else android.view.View.GONE

            if (isCompleted) {
                ivCompleted.setImageResource(android.R.drawable.checkbox_on_background)
                ivCompleted.setColorFilter(
                    ContextCompat.getColor(root.context, R.color.success))
            } else {
                ivCompleted.setImageResource(android.R.drawable.checkbox_off_background)
                ivCompleted.clearColorFilter()
            }

            root.setOnClickListener { onClick(chapter) }
        }
    }

    override fun getItemCount() = chapters.size
}