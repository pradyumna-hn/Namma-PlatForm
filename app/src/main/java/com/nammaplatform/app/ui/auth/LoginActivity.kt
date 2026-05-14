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

class LoginActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val root = findViewById<View>(android.R.id.content)
        val email = findViewById<TextInputEditText>(R.id.editEmail)
        val password = findViewById<TextInputEditText>(R.id.editPassword)
        val loginButton = findViewById<MaterialButton>(R.id.buttonLogin)
        val registerLink = findViewById<MaterialButton>(R.id.buttonRegisterLink)
        val progress = findViewById<ProgressBar>(R.id.progressLogin)

        loginButton.setOnClickListener {
            viewModel.loginUser(
                email.text?.toString().orEmpty(),
                password.text?.toString().orEmpty()
            )
        }

        registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        viewModel.uiState.observe(this) { state ->
            val loading = state is AuthUiState.Loading
            progress.visibility = if (loading) View.VISIBLE else View.GONE
            loginButton.isEnabled = !loading
        }

        viewModel.loginState.observe(this) { result ->
            result.onSuccess {
                openHome()
            }.onFailure {
                Snackbar.make(
                    root,
                    it.localizedMessage ?: getString(R.string.error_login),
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
