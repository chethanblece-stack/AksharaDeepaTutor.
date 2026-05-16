package com.example.aksharadeepa.tutor.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aksharadeepa.tutor.R
import com.example.aksharadeepa.tutor.databinding.ActivityRegisterBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.models.User
import com.example.aksharadeepa.tutor.utils.PrefsManager
import com.example.aksharadeepa.tutor.utils.hide
import com.example.aksharadeepa.tutor.utils.show
import com.example.aksharadeepa.tutor.utils.toast
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PrefsManager(this)

        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun attemptRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val grade = binding.etGrade.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        if (!validateInputs(name, email, phone, grade, password, confirmPassword)) return

        showLoading(true)
        lifecycleScope.launch {
            try {
                val result = FirebaseManager.registerUser(email, password)
                val uid = result.user?.uid ?: return@launch

                val user = User(uid = uid, name = name, email = email,
                    phone = phone, grade = grade)
                val saved = FirebaseManager.saveUserProfile(user)

                if (!saved) {
                    showLoading(false)
                    toast("Failed to save profile. Please try again.")
                    return@launch
                }

                prefs.userId = uid
                prefs.userName = name
                prefs.userEmail = email
                prefs.isLoggedIn = true

                startActivity(Intent(this@RegisterActivity, HomeActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            } catch (e: Exception) {
                showLoading(false)
                if (e is kotlinx.coroutines.CancellationException) return@launch
                toast("Registration failed: ${e.localizedMessage}")
            }
        }
    }

    private fun validateInputs(name: String, email: String, phone: String,
                               grade: String, password: String, confirm: String): Boolean {
        var valid = true
        if (name.isEmpty()) { binding.tilName.error = "Required"; valid = false }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { binding.tilEmail.error = getString(R.string.error_invalid_email); valid = false }
        if (phone.isEmpty()) { binding.tilPhone.error = "Required"; valid = false }
        if (grade.isEmpty()) { binding.tilGrade.error = "Required"; valid = false }
        if (password.length < 6) { binding.tilPassword.error = getString(R.string.error_password_short); valid = false }
        if (password != confirm) { binding.tilConfirmPassword.error = getString(R.string.error_passwords_no_match); valid = false }
        return valid
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.apply { if (loading) show() else hide() }
        binding.btnRegister.isEnabled = !loading
    }
}