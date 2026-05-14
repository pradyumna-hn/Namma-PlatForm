package com.nammaplatform.app.ui.auth

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.nammaplatform.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: FirebaseUser) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<Result<FirebaseUser>>()
    val loginState: LiveData<Result<FirebaseUser>> = _loginState

    private val _registerState = MutableLiveData<Result<FirebaseUser>>()
    val registerState: LiveData<Result<FirebaseUser>> = _registerState

    private val _uiState = MutableLiveData<AuthUiState>(AuthUiState.Idle)
    val uiState: LiveData<AuthUiState> = _uiState

    fun loginUser(email: String, password: String) {
        validateLogin(email, password)?.let { message ->
            val result = Result.failure<FirebaseUser>(IllegalArgumentException(message))
            _loginState.value = result
            _uiState.value = AuthUiState.Error(message)
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.loginUser(email.trim(), password)
            _loginState.value = result
            _uiState.value = result.fold(
                onSuccess = { AuthUiState.Success(it) },
                onFailure = { AuthUiState.Error(it.localizedMessage ?: ERROR_LOGIN) }
            )
        }
    }

    fun registerUser(name: String, email: String, password: String, confirmPassword: String) {
        validateRegister(name, email, password, confirmPassword)?.let { message ->
            val result = Result.failure<FirebaseUser>(IllegalArgumentException(message))
            _registerState.value = result
            _uiState.value = AuthUiState.Error(message)
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.registerUser(name.trim(), email.trim(), password)
            _registerState.value = result
            _uiState.value = result.fold(
                onSuccess = { AuthUiState.Success(it) },
                onFailure = { AuthUiState.Error(it.localizedMessage ?: ERROR_REGISTER) }
            )
        }
    }

    private fun validateLogin(email: String, password: String): String? {
        return when {
            email.isBlank() || password.isBlank() -> ERROR_REQUIRED
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> ERROR_EMAIL
            else -> null
        }
    }

    private fun validateRegister(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {
        return when {
            name.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> ERROR_REQUIRED
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> ERROR_EMAIL
            password.length < 6 -> ERROR_PASSWORD_LENGTH
            password != confirmPassword -> ERROR_PASSWORD_MATCH
            else -> null
        }
    }

    companion object {
        private const val ERROR_REQUIRED = "ಎಲ್ಲಾ ವಿವರಗಳನ್ನು ನಮೂದಿಸಿ."
        private const val ERROR_EMAIL = "ಸರಿಯಾದ ಇಮೇಲ್ ನಮೂದಿಸಿ."
        private const val ERROR_PASSWORD_LENGTH = "ಪಾಸ್‌ವರ್ಡ್ ಕನಿಷ್ಠ ೬ ಅಕ್ಷರಗಳಿರಬೇಕು."
        private const val ERROR_PASSWORD_MATCH = "ಪಾಸ್‌ವರ್ಡ್‌ಗಳು ಹೊಂದಿಕೆಯಾಗುತ್ತಿಲ್ಲ."
        private const val ERROR_LOGIN = "ಲಾಗಿನ್ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
        private const val ERROR_REGISTER = "ನೋಂದಣಿ ವಿಫಲವಾಗಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ."
    }
}
