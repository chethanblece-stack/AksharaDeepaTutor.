package com.example.aksharadeepa.tutor.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aksharadeepa.tutor.activities.SubjectActivity
import com.example.aksharadeepa.tutor.adapters.SubjectAdapter
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.FragmentSubjectsBinding
import com.example.aksharadeepa.tutor.utils.Constants
import kotlinx.coroutines.launch

class SubjectsFragment : Fragment() {
    private var _binding: FragmentSubjectsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentSubjectsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvSubjects.layoutManager = GridLayoutManager(requireContext(), 2)
        
        lifecycleScope.launch {
            try {
                val subjects = FirestoreHelper.getAllSubjects()
                android.util.Log.d("SubjectsFragment", "Loaded ${subjects.size} subjects")
                
                binding.rvSubjects.adapter = SubjectAdapter(subjects) { subject ->
                    startActivity(Intent(requireContext(), SubjectActivity::class.java).apply {
                        putExtra(Constants.KEY_SUBJECT_ID, subject.id)
                        putExtra(Constants.KEY_SUBJECT_NAME, subject.name)
                    })
                }
            } catch (e: Exception) {
                android.util.Log.e("SubjectsFragment", "Error fetching subjects", e)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}