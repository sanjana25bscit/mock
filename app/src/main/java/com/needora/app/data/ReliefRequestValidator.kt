package com.needora.app.data

import com.needora.app.model.ReliefCategory

data class ReliefFormErrors(
    val requesterNameError: String? = null,
    val phoneError: String? = null,
    val locationError: String? = null,
    val titleError: String? = null,
    val peopleCountError: String? = null
) {
    val isValid: Boolean
        get() = requesterNameError == null &&
            phoneError == null &&
            locationError == null &&
            titleError == null &&
            peopleCountError == null
}

object ReliefRequestValidator {

    fun validate(
        category: ReliefCategory,
        requesterName: String,
        contactPhone: String,
        location: String,
        title: String,
        peopleCount: Int
    ): ReliefFormErrors {
        val cleanName = requesterName.trim()
        val digits = contactPhone.filter { it.isDigit() }
        val cleanLocation = location.trim()
        val cleanTitle = title.trim()

        val nameError = when {
            cleanName.isEmpty() -> "Full name is required"
            cleanName.length < 2 -> "Enter at least 2 characters"
            else -> null
        }

        val phoneError = when {
            contactPhone.trim().isEmpty() -> "Contact phone is required"
            digits.length < 10 || digits.length > 15 -> "Enter a valid 10–15 digit phone number"
            else -> null
        }

        val locationError = when {
            cleanLocation.isEmpty() -> "Location or landmark is required"
            cleanLocation.length < 4 -> "Provide a clearer address or landmark"
            else -> null
        }

        val titleError = when {
            cleanTitle.isEmpty() -> "Brief request summary is required"
            cleanTitle.length < 4 -> "Enter at least 4 characters describing ${category.label.lowercase()}"
            else -> null
        }

        val peopleError = when {
            peopleCount < 1 -> "At least 1 person is required"
            peopleCount > 50 -> "Maximum 50 people per single request"
            else -> null
        }

        return ReliefFormErrors(
            requesterNameError = nameError,
            phoneError = phoneError,
            locationError = locationError,
            titleError = titleError,
            peopleCountError = peopleError
        )
    }
}
