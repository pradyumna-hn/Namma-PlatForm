package com.nammaplatform.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.nammaplatform.app.R
import com.nammaplatform.app.ui.home.HomeActivity

class RegisterActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val root = findViewById<View>(android.R.id.content)
        val name = findViewById<TextInputEditText>(R.id.editName)
        val email = findViewById<TextInputEditText>(R.id.editEmail)
        val password = findViewById<TextInputEditText>(R.id.editPassword)
        val confirmPassword = findViewById<TextInputEditText>(R.id.editConfirmPassword)
        val registerButton = findViewById<MaterialButton>(R.id.buttonRegister)
        val loginLink = findViewById<MaterialButton>(R.id.buttonLoginLink)
        val progress = findViewById<ProgressBar>(R.id.progressRegister)

        registerButton.setOnClickListener {
            viewModel.registerUser(
                name.text?.toString().orEmpty(),
                email.text?.toString().orEmpty(),
                password.text?.toString().orEmpty(),
                confirmPassword.text?.toString().orEmpty()
            )
        }

        loginLink.setOnClickListener {
            finish()
        }

        viewModel.uiState.observe(this) { state ->
            val loading = state is AuthUiState.Loading
            progress.visibility = if (loading) View.VISIBLE else View.GONE
            registerButton.isEnabled = !loading
        }

        viewModel.registerState.observe(this) { result ->
            result.onSuccess {
                openHome()
            }.onFailure {
                Snackbar.make(
                    root,
                    it.localizedMessage ?: getString(R.string.error_register),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun openHome() {
        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
