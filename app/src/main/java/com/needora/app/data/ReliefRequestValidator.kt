package com.needora.app.data

import com.needora.app.model.ReliefCategory
import com.needora.app.model.RequestUrgency

data class ReliefFormErrors(
    val requesterNameError: String? = null,
    val phoneError: String? = null,
    val locationError: String? = null,
    val titleError: String? = null,
    val detailsError: String? = null,
    val peopleCountError: String? = null
) {
    val missingFields: List<String>
        get() = buildList {
            if (requesterNameError != null) add("Full name")
            if (phoneError != null) add("Contact phone")
            if (locationError != null) add("Location / landmark")
            if (titleError != null) add("Request summary")
            if (detailsError != null) add("Situation details")
            if (peopleCountError != null) add("People count")
        }

    val isValid: Boolean
        get() = missingFields.isEmpty()

    val summaryMessage: String?
        get() = when {
            isValid -> null
            missingFields.size == 1 -> "Missing detail: please complete ${missingFields.first()} before submitting."
            else -> "Please complete ${missingFields.size} missing details: ${missingFields.joinToString(", ")}."
        }
}

object ReliefRequestValidator {

    fun validate(
        category: ReliefCategory,
        requesterName: String,
        contactPhone: String,
        location: String,
        title: String,
        peopleCount: Int,
        notes: String = "",
        urgency: RequestUrgency = RequestUrgency.MEDIUM,
        requireDetails: Boolean = false
    ): ReliefFormErrors {
        val cleanName = requesterName.trim()
        val digits = contactPhone.filter { it.isDigit() }
        val cleanLocation = location.trim()
        val cleanTitle = title.trim()
        val cleanNotes = notes.trim()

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

        val needsSituationDetails = requireDetails ||
            urgency == RequestUrgency.CRITICAL ||
            category == ReliefCategory.RESCUE
        val detailsError = when {
            needsSituationDetails && cleanNotes.length < 8 ->
                "Add short details (8+ chars) so responders can act safely"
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
            detailsError = detailsError,
            peopleCountError = peopleError
        )
    }

    fun validateQuickRequest(title: String, location: String): ReliefFormErrors {
        val cleanTitle = title.trim()
        val cleanLocation = location.trim()
        return ReliefFormErrors(
            titleError = when {
                cleanTitle.isEmpty() -> "Request summary is required"
                cleanTitle.length < 4 -> "Enter at least 4 characters"
                else -> null
            },
            locationError = when {
                cleanLocation.isEmpty() -> "Location or landmark is required"
                cleanLocation.length < 4 -> "Provide a clearer location"
                else -> null
            }
        )
    }
}
