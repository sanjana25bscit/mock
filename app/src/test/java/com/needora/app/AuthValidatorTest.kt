package com.needora.app

import com.needora.app.data.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun validateEmail_acceptsValidAndRejectsInvalid() {
        assertNull(AuthValidator.validateEmail("sanjana@needora.app"))
        assertNotNull(AuthValidator.validateEmail(""))
        assertNotNull(AuthValidator.validateEmail("not-an-email"))
        assertNotNull(AuthValidator.validateEmail("user@domain"))
    }

    @Test
    fun validateName_enforcesLengthAndCharacters() {
        assertNull(AuthValidator.validateName("Sanjana Nair"))
        assertNotNull(AuthValidator.validateName(""))
        assertNotNull(AuthValidator.validateName("A"))
        assertNotNull(AuthValidator.validateName("12345"))
    }

    @Test
    fun validatePhone_checksDigitCount() {
        assertNull(AuthValidator.validatePhone("+91 98765 43210"))
        assertNotNull(AuthValidator.validatePhone("12345"))
        assertNotNull(AuthValidator.validatePhone(""))
    }

    @Test
    fun validateStrongPassword_enforcesComplexity() {
        assertNull(AuthValidator.validateStrongPassword("Needora@123"))
        assertNotNull(AuthValidator.validateStrongPassword("short1!"))
        assertNotNull(AuthValidator.validateStrongPassword("lowercase@123"))
        assertNotNull(AuthValidator.validateStrongPassword("UPPERCASE@123"))
        assertNotNull(AuthValidator.validateStrongPassword("NoDigits@Here"))
        assertNotNull(AuthValidator.validateStrongPassword("NoSpecial1234"))
    }

    @Test
    fun validateRegistration_reportsValidityCorrectly() {
        val valid = AuthValidator.validateRegistration(
            fullName = "Sanjana Nair",
            email = "sanjana@needora.app",
            phone = "+91 98765 43210",
            password = "Needora@123",
            confirmPassword = "Needora@123"
        )
        assertTrue(valid.isValid)

        val invalid = AuthValidator.validateRegistration(
            fullName = "",
            email = "bad",
            phone = "123",
            password = "weak",
            confirmPassword = "other"
        )
        assertFalse(invalid.isValid)
        assertNotNull(invalid.nameError)
        assertNotNull(invalid.emailError)
        assertNotNull(invalid.phoneError)
        assertNotNull(invalid.passwordError)
        assertNotNull(invalid.confirmPasswordError)
    }
}
