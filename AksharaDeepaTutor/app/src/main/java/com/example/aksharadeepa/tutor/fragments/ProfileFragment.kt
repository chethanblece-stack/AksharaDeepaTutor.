package com.example.aksharadeepa.tutor.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aksharadeepa.tutor.activities.LoginActivity
import com.example.aksharadeepa.tutor.database.FirestoreHelper
import com.example.aksharadeepa.tutor.databinding.FragmentProfileBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.progress.ProgressManager
import com.example.aksharadeepa.tutor.utils.Constants
import com.example.aksharadeepa.tutor.utils.PrefsManager
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())
        loadProfile()
        setupClickListeners()
    }

    private fun loadProfile() {

        val uid = FirebaseManager.currentUser?.uid ?: return

        viewLifecycleOwner.lifecycleScope.launch {

            val user = FirebaseManager.getUserProfile(uid)

            if (_binding == null) return@launch

            user?.let {
                binding.tvProfileName.text = it.name.ifEmpty { "Student" }
                binding.tvProfileEmail.text = it.email
                binding.tvProfileGrade.text = "Grade: ${it.grade}"
            }

            val scores = FirestoreHelper.getUserScores(uid)

            if (_binding == null) return@launch

            binding.tvStatQuizzes.text = scores.size.toString()

            if (scores.isNotEmpty()) {
                val avg = scores.map {
                    it.score * 100 / it.totalQuestions
                }.average().toInt()

                binding.tvStatAvgScore.text = "$avg%"
            }

            val progress = ProgressManager.getOverallProgress(uid)

            if (_binding == null) return@launch

            binding.tvStatChapters.text =
                progress.completedChapters.toString()
        }

        val langMap = mapOf(
            Constants.LANG_ENGLISH to "English",
            Constants.LANG_TAMIL to "தமிழ்",
            Constants.LANG_HINDI to "हिंदी",
            Constants.LANG_KANNADA to "ಕನ್ನಡ"
        )

        binding.tvCurrentLanguage.text =
            langMap[prefs.selectedLanguage] ?: "English"
    }

    private fun setupClickListeners() {
        binding.cardLanguage.setOnClickListener { showLanguageDialog() }
        binding.btnLogout.setOnClickListener { confirmLogout() }
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "தமிழ் (Tamil)", "हिंदी (Hindi)", "ಕನ್ನಡ (Kannada)")
        val codes = arrayOf(Constants.LANG_ENGLISH, Constants.LANG_TAMIL,
            Constants.LANG_HINDI, Constants.LANG_KANNADA)

        AlertDialog.Builder(requireContext())
            .setTitle("Select Language")
            .setItems(languages) { _, which ->
                prefs.selectedLanguage = codes[which]
                binding.tvCurrentLanguage.text = languages[which].split(" ")[0]
                applyLocale(codes[which])
            }
            .show()
    }

    private fun applyLocale(langCode: String) {
        val locale = java.util.Locale(langCode)
        java.util.Locale.setDefault(locale)
        val config = android.content.res.Configuration()
        config.setLocale(locale)
        requireContext().resources.updateConfiguration(config,
            requireContext().resources.displayMetrics)
        requireActivity().recreate()
    }

    private fun confirmLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                FirebaseManager.logout()
                prefs.clearAll()
                startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}