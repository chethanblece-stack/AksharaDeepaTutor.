package com.example.aksharadeepa.tutor.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aksharadeepa.tutor.databinding.ActivityLoginBinding
import com.example.aksharadeepa.tutor.firebase.FirebaseManager
import com.example.aksharadeepa.tutor.utils.PrefsManager
import com.example.aksharadeepa.tutor.utils.hide
import com.example.aksharadeepa.tutor.utils.show
import com.example.aksharadeepa.tutor.utils.toast
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PrefsManager(this)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.tvForgotPassword.setOnClickListener { handleForgotPassword() }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInputs(email, password)) return

        showLoading(true)
        lifecycleScope.launch {
            try {
                val result = FirebaseManager.loginUser(email, password)
                val user = result.user ?: return@launch
                prefs.userId = user.uid
                prefs.userEmail = email
                prefs.isLoggedIn = true
                navigateToHome()
            } catch (e: Exception) {
                showLoading(false)
                if (e is kotlinx.coroutines.CancellationException) {
                    // Task was cancelled, likely by the system or Play Services.
                    // We don't want to show a generic "Login failed" toast here 
                    // if it's a normal lifecycle cancellation.
                    return@launch
                }
                toast("Login failed: ${e.localizedMessage}")
            }
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        return when {
            email.isEmpty() || password.isEmpty() -> {
                toast(getString(com.example.aksharadeepa.tutor.R.string.error_fill_all))
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = getString(com.example.aksharadeepa.tutor.R.string.error_invalid_email)
                false
            }
            password.length < 6 -> {
                binding.tilPassword.error = getString(com.example.aksharadeepa.tutor.R.string.error_password_short)
                false
            }
            else -> {
                binding.tilEmail.error = null
                binding.tilPassword.error = null
                true
            }
        }
    }

    private fun handleForgotPassword() {
        val email = binding.etEmail.text.toString().trim()
        if (email.isEmpty()) {
            toast("Enter your email first")
            return
        }
        FirebaseManager.auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { toast("Reset email sent!") }
            .addOnFailureListener { toast("Error: ${it.localizedMessage}") }
    }

    private fun showLoading(loading: Boolean) {
        if (loading) {
            binding.progressBar.show()
            binding.btnLogin.isEnabled = false
        } else {
            binding.progressBar.hide()
            binding.btnLogin.isEnabled = true
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}