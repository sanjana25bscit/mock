package com.needora.app.data

data class AuthUser(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val memberSince: String = "Member since 2026"
)

data class LoginValidationErrors(
    val emailError: String? = null,
    val passwordError: String? = null
) {
    val isValid: Boolean get() = emailError == null && passwordError == null
}

data class RegisterValidationErrors(
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null &&
            emailError == null &&
            phoneError == null &&
            passwordError == null &&
            confirmPasswordError == null
}

sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data class Error(val message: String) : AuthResult
}

object AuthValidator {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$"
    )
    private val NAME_REGEX = Regex("^[A-Za-z][A-Za-z .'\\-]{1,59}$")
    private val UPPER_REGEX = Regex("[A-Z]")
    private val LOWER_REGEX = Regex("[a-z]")
    private val DIGIT_REGEX = Regex("[0-9]")
    private val SPECIAL_REGEX = Regex("[^A-Za-z0-9\\s]")

    fun validateName(rawName: String): String? {
        val name = rawName.trim()
        return when {
            name.isEmpty() -> "Full name is required"
            name.length < 2 -> "Enter at least 2 characters"
            !NAME_REGEX.matches(name) -> "Use letters and spaces only"
            else -> null
        }
    }

    fun validateEmail(rawEmail: String): String? {
        val email = rawEmail.trim()
        return when {
            email.isEmpty() -> "Email address is required"
            !EMAIL_REGEX.matches(email) -> "Enter a valid email address"
            else -> null
        }
    }

    fun validatePhone(rawPhone: String): String? {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            rawPhone.trim().isEmpty() -> "Phone number is required"
            digits.length < 10 || digits.length > 15 -> "Enter a valid 10–15 digit phone number"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    fun validateStrongPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < 8 -> "Use at least 8 characters"
            !UPPER_REGEX.containsMatchIn(password) -> "Include at least one uppercase letter"
            !LOWER_REGEX.containsMatchIn(password) -> "Include at least one lowercase letter"
            !DIGIT_REGEX.containsMatchIn(password) -> "Include at least one number"
            !SPECIAL_REGEX.containsMatchIn(password) -> "Include at least one special character (e.g. @, #, !)"
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Please confirm your password"
            confirmPassword != password -> "Passwords do not match"
            else -> null
        }
    }

    fun validateLogin(email: String, password: String): LoginValidationErrors =
        LoginValidationErrors(
            emailError = validateEmail(email),
            passwordError = validateLoginPassword(password)
        )

    fun validateRegistration(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): RegisterValidationErrors = RegisterValidationErrors(
        nameError = validateName(fullName),
        emailError = validateEmail(email),
        phoneError = validatePhone(phone),
        passwordError = validateStrongPassword(password),
        confirmPasswordError = validateConfirmPassword(password, confirmPassword)
    )
}
