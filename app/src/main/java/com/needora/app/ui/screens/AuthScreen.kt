package com.needora.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.needora.app.data.AuthManager
import com.needora.app.data.AuthResult
import com.needora.app.data.AuthUser
import com.needora.app.data.AuthValidator
import com.needora.app.data.LoginValidationErrors
import com.needora.app.data.RegisterValidationErrors
import com.needora.app.ui.theme.BlueBright
import com.needora.app.ui.theme.BlueDeep
import com.needora.app.ui.theme.BlueMid
import com.needora.app.ui.theme.BlueSky
import com.needora.app.ui.theme.StatusCritical
import com.needora.app.ui.theme.StatusSafe

private enum class AuthMode { LOGIN, REGISTER }

@Composable
fun AuthScreen(
    authManager: AuthManager,
    signedOutNotice: Boolean,
    onDismissSignedOutNotice: () -> Unit,
    onAuthenticated: (AuthUser) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Blue & White Brand Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(BlueDeep, BlueMid, BlueBright)
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Needora",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Disaster Relief & Emergency Support",
                            style = MaterialTheme.typography.labelSmall,
                            color = BlueSky
                        )
                    }
                }

                Text(
                    text = if (mode == AuthMode.LOGIN) "Welcome back" else "Create your safety account",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = if (mode == AuthMode.LOGIN) {
                        "Sign in to access live alerts, open shelters, and submit rapid relief requests."
                    } else {
                        "Register once to sync your emergency contacts, Safety ID, and priority requests."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDBEAFE)
                )
            }
        }

        // Signed-out confirmation banner
        if (signedOutNotice) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StatusSafe.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, StatusSafe.copy(alpha = 0.30f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusSafe,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "You have been logged out safely.",
                            style = MaterialTheme.typography.labelLarge,
                            color = StatusSafe
                        )
                    }
                    TextButton(onClick = onDismissSignedOutNotice) {
                        Text("OK")
                    }
                }
            }
        }

        // Mode Switcher Tabs (Sign In / Register)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AuthTabButton(
                    label = "Sign In",
                    selected = mode == AuthMode.LOGIN,
                    onClick = { mode = AuthMode.LOGIN },
                    modifier = Modifier.weight(1f)
                )
                AuthTabButton(
                    label = "Register",
                    selected = mode == AuthMode.REGISTER,
                    onClick = { mode = AuthMode.REGISTER },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Animated Login / Registration Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 1.dp
        ) {
            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "auth_mode_switch"
            ) { currentMode ->
                when (currentMode) {
                    AuthMode.LOGIN -> LoginForm(
                        authManager = authManager,
                        onAuthenticated = onAuthenticated,
                        onSwitchToRegister = { mode = AuthMode.REGISTER }
                    )

                    AuthMode.REGISTER -> RegistrationForm(
                        authManager = authManager,
                        onAuthenticated = onAuthenticated,
                        onSwitchToLogin = { mode = AuthMode.LOGIN }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun AuthTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LoginForm(
    authManager: AuthManager,
    onAuthenticated: (AuthUser) -> Unit,
    onSwitchToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errors by remember { mutableStateOf(LoginValidationErrors()) }
    var authError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Sign in to Needora",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (authError != null) {
            AuthErrorBanner(message = authError!!)
        }

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                authError = null
                if (errors.emailError != null) {
                    errors = errors.copy(emailError = AuthValidator.validateEmail(it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email address") },
            placeholder = { Text("you@example.com") },
            singleLine = true,
            isError = errors.emailError != null,
            supportingText = errors.emailError?.let { msg -> { Text(msg) } },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                authError = null
                if (errors.passwordError != null) {
                    errors = errors.copy(passwordError = AuthValidator.validateLoginPassword(it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            isError = errors.passwordError != null,
            supportingText = errors.passwordError?.let { msg -> { Text(msg) } },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        Button(
            onClick = {
                val validation = AuthValidator.validateLogin(email, password)
                errors = validation
                if (validation.isValid) {
                    when (val result = authManager.login(email, password)) {
                        is AuthResult.Success -> onAuthenticated(result.user)
                        is AuthResult.Error -> authError = result.message
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("Sign In", style = MaterialTheme.typography.labelLarge)
        }

        // Handy demo account pill with tap-to-fill
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                    email = AuthManager.DEMO_EMAIL
                    password = AuthManager.DEMO_PASSWORD
                    errors = LoginValidationErrors()
                    authError = null
                },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Demo account (tap to autofill)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${AuthManager.DEMO_EMAIL} · ${AuthManager.DEMO_PASSWORD}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "New to Needora?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onSwitchToRegister) {
                Text("Create account")
            }
        }
    }
}

@Composable
private fun RegistrationForm(
    authManager: AuthManager,
    onAuthenticated: (AuthUser) -> Unit,
    onSwitchToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var errors by remember { mutableStateOf(RegisterValidationErrors()) }
    var authError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Create your account",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (authError != null) {
            AuthErrorBanner(message = authError!!)
        }

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                authError = null
                if (errors.nameError != null) {
                    errors = errors.copy(nameError = AuthValidator.validateName(it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Full name") },
            placeholder = { Text("Sanjana Nair") },
            singleLine = true,
            isError = errors.nameError != null,
            supportingText = errors.nameError?.let { msg -> { Text(msg) } },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                authError = null
                if (errors.emailError != null) {
                    errors = errors.copy(emailError = AuthValidator.validateEmail(it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email address") },
            placeholder = { Text("you@example.com") },
            singleLine = true,
            isError = errors.emailError != null,
            supportingText = errors.emailError?.let { msg -> { Text(msg) } },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it
                authError = null
                if (errors.phoneError != null) {
                    errors = errors.copy(phoneError = AuthValidator.validatePhone(it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Phone number") },
            placeholder = { Text("+91 98765 43210") },
            singleLine = true,
            isError = errors.phoneError != null,
            supportingText = errors.phoneError?.let { msg -> { Text(msg) } },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                authError = null
                if (errors.passwordError != null) {
                    errors = errors.copy(passwordError = AuthValidator.validateStrongPassword(it))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            singleLine = true,
            isError = errors.passwordError != null,
            supportingText = {
                Text(
                    errors.passwordError
                        ?: "8+ chars with uppercase, lowercase, number & symbol"
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                authError = null
                if (errors.confirmPasswordError != null) {
                    errors = errors.copy(
                        confirmPasswordError = AuthValidator.validateConfirmPassword(password, it)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Confirm password") },
            singleLine = true,
            isError = errors.confirmPasswordError != null,
            supportingText = errors.confirmPasswordError?.let { msg -> { Text(msg) } },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                    Icon(
                        imageVector = if (showConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (showConfirmPassword) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors()
        )

        Button(
            onClick = {
                val validation = AuthValidator.validateRegistration(
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    password = password,
                    confirmPassword = confirmPassword
                )
                errors = validation
                if (validation.isValid) {
                    when (val result = authManager.register(fullName, email, phone, password, confirmPassword)) {
                        is AuthResult.Success -> onAuthenticated(result.user)
                        is AuthResult.Error -> authError = result.message
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("Create Account", style = MaterialTheme.typography.labelLarge)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already registered?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onSwitchToLogin) {
                Text("Sign in")
            }
        }
    }
}

@Composable
private fun AuthErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StatusCritical.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, StatusCritical.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = StatusCritical,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = StatusCritical
            )
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
)
