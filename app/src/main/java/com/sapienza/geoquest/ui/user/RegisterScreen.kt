package com.sapienza.geoquest.ui.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sapienza.geoquest.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val authenticated by viewModel.authenticated.collectAsState()

    var username by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var usernameTouched by remember { mutableStateOf(false) }
    var firstNameTouched by remember { mutableStateOf(false) }
    var lastNameTouched by remember { mutableStateOf(false) }
    var emailTouched by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }
    var confirmPasswordTouched by remember { mutableStateOf(false) }

    LaunchedEffect(authenticated) {
        if (authenticated) {
            onRegisterSuccess()
        }
    }

    fun validateUsername(value: String): String? {
        return when {
            value.isBlank() -> "Username is required"
            value.length < 3 -> "Username must be at least 3 characters"
            value.length > 20 -> "Username must be at most 20 characters"
            !value.matches(Regex("^[a-zA-Z0-9_]+$")) ->
                "Use only letters, numbers and underscore"
            else -> null
        }
    }

    fun validateName(value: String, fieldName: String): String? {
        return when {
            value.isBlank() -> "$fieldName is required"
            value.length < 2 -> "$fieldName must be at least 2 characters"
            value.length > 30 -> "$fieldName must be at most 30 characters"
            !value.matches(Regex("^[\\p{L}][\\p{L} '\\-]*$")) ->
                "$fieldName contains invalid characters"
            else -> null
        }
    }

    fun validateEmail(value: String): String? {
        return when {
            value.isBlank() -> "Email is required"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches() ->
                "Enter a valid email address"
            else -> null
        }
    }

    fun validatePassword(value: String): String? {
        return when {
            value.isBlank() -> "Password is required"
            value.length < 8 -> "Password must be at least 8 characters"
            value.length > 64 -> "Password must be at most 64 characters"
            !value.any { it.isUpperCase() } ->
                "Password must contain an uppercase letter"
            !value.any { it.isLowerCase() } ->
                "Password must contain a lowercase letter"
            !value.any { it.isDigit() } ->
                "Password must contain a number"
            else -> null
        }
    }

    fun validateConfirmPassword(value: String): String? {
        return when {
            value.isBlank() -> "Please confirm your password"
            value != password -> "Passwords do not match"
            else -> null
        }
    }

    val usernameError =
        if (usernameTouched) validateUsername(username) else null

    val firstNameError =
        if (firstNameTouched) validateName(firstName, "First name") else null

    val lastNameError =
        if (lastNameTouched) validateName(lastName, "Last name") else null

    val emailError =
        if (emailTouched) validateEmail(email) else null

    val passwordError =
        if (passwordTouched) validatePassword(password) else null

    val confirmPasswordError =
        if (confirmPasswordTouched) {
            validateConfirmPassword(confirmPassword)
        } else {
            null
        }

    val formValid =
        validateUsername(username) == null &&
                validateName(firstName, "First name") == null &&
                validateName(lastName, "Last name") == null &&
                validateEmail(email) == null &&
                validatePassword(password) == null &&
                validateConfirmPassword(confirmPassword) == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B1020),
                        Color(0xFF111A35),
                        Color(0xFF18264A)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 28.dp,
                    vertical = 32.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⚡",
                fontSize = 48.sp
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "GEOQUEST",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 3.sp,
                color = Color.White
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "CREATE ACCOUNT",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                color = Color.White
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Start your adventure.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(26.dp)
            )

            RegisterField(
                value = username,
                onValueChange = {
                    username = it
                    usernameTouched = true
                    viewModel.clearError()
                },
                label = "Username",
                error = usernameError
            )

            RegisterField(
                value = firstName,
                onValueChange = {
                    firstName = it
                    firstNameTouched = true
                    viewModel.clearError()
                },
                label = "First name",
                error = firstNameError
            )

            RegisterField(
                value = lastName,
                onValueChange = {
                    lastName = it
                    lastNameTouched = true
                    viewModel.clearError()
                },
                label = "Last name",
                error = lastNameError
            )

            RegisterField(
                value = email,
                onValueChange = {
                    email = it
                    emailTouched = true
                    viewModel.clearError()
                },
                label = "Email",
                error = emailError
            )

            RegisterField(
                value = password,
                onValueChange = {
                    password = it
                    passwordTouched = true
                    viewModel.clearError()
                },
                label = "Password",
                error = passwordError,
                password = true
            )

            RegisterField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    confirmPasswordTouched = true
                    viewModel.clearError()
                },
                label = "Confirm password",
                error = confirmPasswordError,
                password = true
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            if (error != null) {
                Text(
                    text = error ?: "",
                    color = Color(0xFFFF6B6B),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )
            }

            Button(
                onClick = {
                    usernameTouched = true
                    firstNameTouched = true
                    lastNameTouched = true
                    emailTouched = true
                    passwordTouched = true
                    confirmPasswordTouched = true

                    if (formValid) {
                        viewModel.register(
                            username = username.trim(),
                            firstName = firstName.trim(),
                            lastName = lastName.trim(),
                            email = email.trim(),
                            password = password
                        )
                    }
                },
                enabled = !loading && formValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF111827),
                    disabledContainerColor = Color.White.copy(alpha = 0.35f),
                    disabledContentColor = Color(0xFF111827).copy(alpha = 0.5f)
                )
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(22.dp),
                        color = Color(0xFF111827)
                    )
                } else {
                    Text(
                        text = "CREATE ACCOUNT",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            OutlinedButton(
                onClick = onBackToLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "BACK TO LOGIN",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = Color.White
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "EXPLORE • COMPLETE • CONQUER",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.8.sp,
                color = Color.White.copy(alpha = 0.35f)
            )
        }
    }
}

@Composable
private fun RegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    password: Boolean = false
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(label)
            },
            singleLine = true,
            isError = error != null,
            visualTransformation =
                if (password) {
                    PasswordVisualTransformation()
                } else {
                    androidx.compose.ui.text.input.VisualTransformation.None
                },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                errorTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                errorBorderColor = Color(0xFFFF6B6B),
                focusedLabelColor = Color.White,
                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                errorLabelColor = Color(0xFFFF6B6B),
                cursorColor = Color.White
            )
        )

        if (error != null) {
            Text(
                text = error,
                color = Color(0xFFFF6B6B),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 4.dp,
                        top = 5.dp
                    )
            )
        }

        Spacer(
            modifier = Modifier.height(
                if (error != null) 10.dp else 12.dp
            )
        )
    }
}