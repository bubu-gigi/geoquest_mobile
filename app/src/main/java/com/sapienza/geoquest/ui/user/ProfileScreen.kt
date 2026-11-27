
package com.sapienza.geoquest.ui.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sapienza.geoquest.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsState()
    val firstName by viewModel.firstName.collectAsState()
    val lastName by viewModel.lastName.collectAsState()
    val email by viewModel.email.collectAsState()

    val loading by viewModel.loading.collectAsState()
    val saving by viewModel.saving.collectAsState()
    val saved by viewModel.saved.collectAsState()
    val error by viewModel.error.collectAsState()

    val changingPassword by viewModel.changingPassword.collectAsState()
    val passwordChanged by viewModel.passwordChanged.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()

    var usernameTouched by remember { mutableStateOf(false) }
    var firstNameTouched by remember { mutableStateOf(false) }
    var lastNameTouched by remember { mutableStateOf(false) }

    var showPasswordDialog by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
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

    val usernameError = if (usernameTouched) validateUsername(username) else null
    val firstNameError = if (firstNameTouched) {
        validateName(firstName, "First name")
    } else null
    val lastNameError = if (lastNameTouched) {
        validateName(lastName, "Last name")
    } else null

    val formValid =
        validateUsername(username) == null &&
                validateName(firstName, "First name") == null &&
                validateName(lastName, "Last name") == null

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
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF4F7CFF),
                                        Color(0xFF7B61FF)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .width(38.dp)
                                .height(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (username.isNotBlank()) {
                            "@$username"
                        } else {
                            "GeoQuest Adventurer"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "YOUR ADVENTURE PROFILE",
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.5.sp,
                        color = Color.White.copy(alpha = 0.45f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "PROFILE",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (loading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                ProfileField(
                    value = username,
                    onValueChange = {
                        viewModel.updateUsername(it)
                        usernameTouched = true
                    },
                    label = "Username",
                    error = usernameError
                )

                ProfileField(
                    value = firstName,
                    onValueChange = {
                        viewModel.updateFirstName(it)
                        firstNameTouched = true
                    },
                    label = "First name",
                    error = firstNameError
                )

                ProfileField(
                    value = lastName,
                    onValueChange = {
                        viewModel.updateLastName(it)
                        lastNameTouched = true
                    },
                    label = "Last name",
                    error = lastNameError
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email address") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Read only"
                        )
                    },
                    supportingText = {
                        Text("Email address cannot be changed here")
                    },
                    singleLine = true,
                    readOnly = true,
                    enabled = false,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.White.copy(alpha = 0.65f),
                        disabledContainerColor = Color.White.copy(alpha = 0.04f),
                        disabledBorderColor = Color.White.copy(alpha = 0.18f),
                        disabledLabelColor = Color.White.copy(alpha = 0.45f),
                        disabledLeadingIconColor = Color.White.copy(alpha = 0.45f),
                        disabledTrailingIconColor = Color.White.copy(alpha = 0.45f),
                        disabledSupportingTextColor = Color.White.copy(alpha = 0.4f)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (saved) {
                    Text(
                        text = "✓ Profile updated successfully",
                        color = Color(0xFF66E6A5),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (error != null) {
                    Text(
                        text = error ?: "",
                        color = Color(0xFFFF6B6B),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                Button(
                    onClick = {
                        usernameTouched = true
                        firstNameTouched = true
                        lastNameTouched = true

                        if (formValid) {
                            viewModel.saveProfile()
                        }
                    },
                    enabled = !saving && formValid,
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
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(22.dp),
                            color = Color(0xFF111827)
                        )
                    } else {
                        Text(
                            text = "SAVE CHANGES",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.3.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {
                        currentPassword = ""
                        newPassword = ""
                        confirmPassword = ""
                        confirmPasswordError = null
                        viewModel.clearPasswordMessages()
                        showPasswordDialog = true
                    },
                    enabled = !changingPassword,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color.White
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "CHANGE PASSWORD",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "EXPLORE • COMPLETE • CONQUER",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.8.sp,
                    color = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!changingPassword) {
                    showPasswordDialog = false
                    viewModel.clearPasswordMessages()
                }
            },
            title = {
                Text("Change password")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (passwordChanged) {
                        Text(
                            text = "Your password has been updated successfully.",
                            color = Color(0xFF2E9D68)
                        )
                    } else {
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Current password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            )
                        )

                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                confirmPasswordError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("New password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            )
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                confirmPasswordError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Confirm new password") },
                            singleLine = true,
                            isError = confirmPasswordError != null,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            )
                        )

                        if (confirmPasswordError != null) {
                            Text(
                                text = confirmPasswordError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (passwordError != null) {
                            Text(
                                text = passwordError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (passwordChanged) {
                    TextButton(
                        onClick = {
                            showPasswordDialog = false
                            viewModel.clearPasswordMessages()
                        }
                    ) {
                        Text("CLOSE")
                    }
                } else {
                    TextButton(
                        onClick = {
                            confirmPasswordError = when {
                                currentPassword.isBlank() ->
                                    "Enter your current password"
                                newPassword.length < 6 ->
                                    "Password must contain at least 6 characters"
                                newPassword != confirmPassword ->
                                    "Passwords do not match"
                                else -> null
                            }

                            if (confirmPasswordError == null) {
                                viewModel.changePassword(
                                    currentPassword = currentPassword,
                                    newPassword = newPassword
                                )
                            }
                        },
                        enabled = !changingPassword
                    ) {
                        if (changingPassword) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("UPDATE PASSWORD")
                        }
                    }
                }
            },
            dismissButton = {
                if (!passwordChanged) {
                    TextButton(
                        onClick = {
                            showPasswordDialog = false
                            viewModel.clearPasswordMessages()
                        },
                        enabled = !changingPassword
                    ) {
                        Text("CANCEL")
                    }
                }
            }
        )
    }
}

@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            singleLine = true,
            isError = error != null,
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
                    .padding(start = 4.dp, top = 5.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(
                if (error != null) 10.dp else 12.dp
            )
        )
    }
}
