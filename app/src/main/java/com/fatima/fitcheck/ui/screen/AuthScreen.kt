package com.fatima.fitcheck.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ui.UserProfile
import com.fatima.fitcheck.ui.components.GlowBackground
import com.fatima.fitcheck.ui.theme.DarkInk

@Composable
fun AuthScreen(
    loading: Boolean,
    error: String?,
    onSignUp: (name: String, phone: String, email: String, password: String) -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onBack: () -> Unit,
    onClearError: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val canSubmit = email.isNotBlank() && password.isNotBlank() &&
            (!isSignUp || (name.isNotBlank() && phone.isNotBlank())) && !loading

    GlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = DarkInk)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = if (isSignUp) "Create account" else "Welcome back",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DarkInk
            )
            Spacer(Modifier.height(24.dp))

            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password (min 6 characters)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            val shownError = localError ?: error
            if (shownError != null) {
                Spacer(Modifier.height(12.dp))
                Text(shownError, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }

            Spacer(Modifier.height(20.dp))
            Button(
                enabled = canSubmit,
                onClick = {
                    localError = when {
                        !email.contains("@") -> "Enter a valid email."
                        isSignUp && phone.count { it.isDigit() } < 10 ->
                            "Enter a valid 10 digit phone number."
                        password.length < 6 -> "Password must be at least 6 characters."
                        else -> null
                    }
                    if (localError == null) {
                        if (isSignUp) onSignUp(name.trim(), phone.trim(), email.trim(), password)
                        else onLogin(email.trim(), password)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(if (isSignUp) "Sign Up" else "Log in")
                }
            }

            TextButton(
                onClick = {
                    isSignUp = !isSignUp
                    localError = null
                    onClearError()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    if (isSignUp) "Already have an account? Log in"
                    else "New here? Create an account",
                    color = DarkInk
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    closetCount: Int,
    onBack: () -> Unit,
    onUpdateAnswer: (Int, String) -> Unit,
    onLogout: () -> Unit
) {
    var editing by remember { mutableStateOf<Int?>(null) }

    GlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = DarkInk)
                }
                Text(
                    "My information",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkInk
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                InfoRow("Name", listOf(profile?.name.orEmpty().ifBlank { "Guest" }))
                InfoRow("Phone", listOfNotNull(profile?.phone?.takeIf { it.isNotBlank() }))
                InfoRow("Email", listOfNotNull(profile?.email?.takeIf { it.isNotBlank() }))

                onboardingQuestions.forEachIndexed { i, q ->
                    InfoRow(
                        label = q.label,
                        values = listOfNotNull(profile?.answers?.get(i)),
                        onClick = { editing = i }
                    )
                }

                InfoRow("Items in closet", listOf(closetCount.toString()))

                Spacer(Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Log out", color = DarkInk) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    editing?.let { index ->
        EditAnswerDialog(
            question = onboardingQuestions[index],
            current = profile?.answers?.get(index),
            onSelect = {
                onUpdateAnswer(index, it)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun InfoRow(
    label: String,
    values: List<String>,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                fontWeight = FontWeight.Bold,
                color = DarkInk,
                modifier = Modifier.weight(1f)
            )
            if (onClick != null) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = DarkInk.copy(alpha = 0.5f)
                )
            }
        }
        if (values.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                values.forEach { value ->
                    Text(
                        text = value,
                        fontSize = 13.sp,
                        color = DarkInk,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
    HorizontalDivider(color = DarkInk.copy(alpha = 0.1f))
}

@Composable
private fun EditAnswerDialog(
    question: Question,
    current: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(question.title) },
        text = {
            Column {
                question.options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = option == current, onClick = { onSelect(option) })
                        Text(option)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}