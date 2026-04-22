package com.example.sportsync.data


import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sportsync.data.User
import com.example.sportsync.AppDatabase
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()

    // Registration fields
    var fullName = mutableStateOf("")
    var email = mutableStateOf("")
    var username = mutableStateOf("")
    var password = mutableStateOf("")
    var confirmPassword = mutableStateOf("")

    // Login fields
    var loginUsername = mutableStateOf("")
    var loginPassword = mutableStateOf("")

    // Error and status messages
    var errorMessage = mutableStateOf("")
    var registrationSuccess = mutableStateOf(false)
    var loginSuccess = mutableStateOf(false)

    fun register(onSuccess: () -> Unit) {
        val fullNameVal = fullName.value.trim()
        val emailVal = email.value.trim()
        val usernameVal = username.value.trim()
        val passwordVal = password.value
        val confirmPasswordVal = confirmPassword.value

        // Validation
        if (fullNameVal.isEmpty() || emailVal.isEmpty() || usernameVal.isEmpty()
            || passwordVal.isEmpty() || confirmPasswordVal.isEmpty()
        ) {
            errorMessage.value = "All fields are required."
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailVal).matches()) {
            errorMessage.value = "Please enter a valid email address."
            return
        }

        if (passwordVal.length < 6) {
            errorMessage.value = "Password must be at least 6 characters."
            return
        }

        if (passwordVal != confirmPasswordVal) {
            errorMessage.value = "Passwords do not match."
            return
        }

        viewModelScope.launch {
            val existingUser = userDao.getUserByUsername(usernameVal)
            if (existingUser != null) {
                errorMessage.value = "Username already taken."
                return@launch
            }

            val existingEmail = userDao.getUserByEmail(emailVal)
            if (existingEmail != null) {
                errorMessage.value = "An account with this email already exists."
                return@launch
            }

            userDao.registerUser(
                User(
                    fullName = fullNameVal,
                    email = emailVal,
                    username = usernameVal,
                    password = passwordVal
                )
            )
            errorMessage.value = ""
            onSuccess()
        }
    }

    fun login(onSuccess: () -> Unit) {
        val usernameVal = loginUsername.value.trim()
        val passwordVal = loginPassword.value

        if (usernameVal.isEmpty() || passwordVal.isEmpty()) {
            errorMessage.value = "Please enter your username and password."
            return
        }

        viewModelScope.launch {
            val user = userDao.loginUser(usernameVal, passwordVal)
            if (user != null) {
                errorMessage.value = ""
                onSuccess()
            } else {
                errorMessage.value = "Incorrect username or password."
            }
        }
    }

    fun clearErrors() {
        errorMessage.value = ""
    }
}