package com.needora.app.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

class AuthManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        ensureSeedAccount()
    }

    fun getCurrentUser(): AuthUser? {
        val activeEmail = prefs.getString(KEY_SESSION_EMAIL, null) ?: return null
        val record = loadAccounts().firstOrNull { it.email.equals(activeEmail, ignoreCase = true) }
        return record?.toPublicUser()
    }

    fun login(rawEmail: String, password: String): AuthResult {
        val email = rawEmail.trim().lowercase()
        val validation = AuthValidator.validateLogin(email, password)
        if (!validation.isValid) {
            return AuthResult.Error(
                validation.emailError ?: validation.passwordError ?: "Invalid credentials"
            )
        }

        val record = loadAccounts().firstOrNull { it.email.equals(email, ignoreCase = true) }
            ?: return AuthResult.Error("No account found for this email. Please register first.")

        val candidateHash = hashPassword(password, record.salt)
        val expectedBytes = Base64.decode(record.passwordHash, Base64.NO_WRAP)
        val candidateBytes = Base64.decode(candidateHash, Base64.NO_WRAP)

        if (!MessageDigest.isEqual(expectedBytes, candidateBytes)) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }

        prefs.edit().putString(KEY_SESSION_EMAIL, record.email).apply()
        return AuthResult.Success(record.toPublicUser())
    }

    fun register(
        rawName: String,
        rawEmail: String,
        rawPhone: String,
        password: String,
        confirmPassword: String
    ): AuthResult {
        val fullName = rawName.trim()
        val email = rawEmail.trim().lowercase()
        val phone = rawPhone.trim()

        val validation = AuthValidator.validateRegistration(
            fullName = fullName,
            email = email,
            phone = phone,
            password = password,
            confirmPassword = confirmPassword
        )
        if (!validation.isValid) {
            val firstError = listOfNotNull(
                validation.nameError,
                validation.emailError,
                validation.phoneError,
                validation.passwordError,
                validation.confirmPasswordError
            ).firstOrNull() ?: "Please check your registration details."
            return AuthResult.Error(firstError)
        }

        val existing = loadAccounts().toMutableList()
        if (existing.any { it.email.equals(email, ignoreCase = true) }) {
            return AuthResult.Error("An account with this email already exists. Please sign in.")
        }

        val salt = generateSalt()
        val newAccount = StoredAccount(
            id = "usr_${UUID.randomUUID().toString().take(8)}",
            fullName = fullName,
            email = email,
            phone = phone,
            salt = salt,
            passwordHash = hashPassword(password, salt),
            memberSince = "Member since 2026"
        )
        existing.add(newAccount)
        saveAccounts(existing)
        prefs.edit().putString(KEY_SESSION_EMAIL, newAccount.email).apply()
        return AuthResult.Success(newAccount.toPublicUser())
    }

    fun logout() {
        prefs.edit().remove(KEY_SESSION_EMAIL).apply()
    }

    private fun ensureSeedAccount() {
        if (loadAccounts().isNotEmpty()) return
        val salt = generateSalt()
        val demo = StoredAccount(
            id = "usr_demo",
            fullName = "Sanjana Nair",
            email = DEMO_EMAIL,
            phone = "+91 98765 43210",
            salt = salt,
            passwordHash = hashPassword(DEMO_PASSWORD, salt),
            memberSince = "Member since 2026"
        )
        saveAccounts(listOf(demo))
    }

    private fun loadAccounts(): List<StoredAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        StoredAccount(
                            id = obj.getString("id"),
                            fullName = obj.getString("fullName"),
                            email = obj.getString("email"),
                            phone = obj.getString("phone"),
                            salt = obj.getString("salt"),
                            passwordHash = obj.getString("passwordHash"),
                            memberSince = obj.optString("memberSince", "Member since 2026")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveAccounts(accounts: List<StoredAccount>) {
        val array = JSONArray()
        accounts.forEach { acc ->
            array.put(
                JSONObject().apply {
                    put("id", acc.id)
                    put("fullName", acc.fullName)
                    put("email", acc.email)
                    put("phone", acc.phone)
                    put("salt", acc.salt)
                    put("passwordHash", acc.passwordHash)
                    put("memberSince", acc.memberSince)
                }
            )
        }
        prefs.edit().putString(KEY_ACCOUNTS, array.toString()).apply()
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(Base64.decode(saltBase64, Base64.NO_WRAP))
        val hashed = digest.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }

    private data class StoredAccount(
        val id: String,
        val fullName: String,
        val email: String,
        val phone: String,
        val salt: String,
        val passwordHash: String,
        val memberSince: String
    ) {
        fun toPublicUser() = AuthUser(
            id = id,
            fullName = fullName,
            email = email,
            phone = phone,
            memberSince = memberSince
        )
    }

    companion object {
        private const val PREFS_NAME = "needora_auth_prefs"
        private const val KEY_ACCOUNTS = "registered_accounts"
        private const val KEY_SESSION_EMAIL = "active_session_email"
        const val DEMO_EMAIL = "sanjana@needora.app"
        const val DEMO_PASSWORD = "Needora@123"
    }
}
