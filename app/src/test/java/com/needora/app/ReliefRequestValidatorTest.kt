package com.needora.app

import com.needora.app.data.ReliefRequestValidator
import com.needora.app.model.ReliefCategory
import com.needora.app.model.RequestUrgency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReliefRequestValidatorTest {

    @Test
    fun validate_acceptsCompleteValidRequest() {
        val result = ReliefRequestValidator.validate(
            category = ReliefCategory.MEDICAL,
            requesterName = "Sanjana Nair",
            contactPhone = "+91 98765 43210",
            location = "18 MG Road, Central Ward",
            title = "Need first-aid and insulin",
            peopleCount = 2
        )
        assertTrue(result.isValid)
        assertTrue(result.missingFields.isEmpty())
        assertNull(result.summaryMessage)
    }

    @Test
    fun validate_rejectsMissingRequiredFieldsWithSummary() {
        val result = ReliefRequestValidator.validate(
            category = ReliefCategory.FOOD_WATER,
            requesterName = "",
            contactPhone = "123",
            location = "ab",
            title = "",
            peopleCount = 0
        )
        assertFalse(result.isValid)
        assertNotNull(result.requesterNameError)
        assertNotNull(result.phoneError)
        assertNotNull(result.locationError)
        assertNotNull(result.titleError)
        assertNotNull(result.peopleCountError)
        assertEquals(5, result.missingFields.size)
        assertNotNull(result.summaryMessage)
        assertTrue(result.summaryMessage!!.contains("5 missing details"))
    }

    @Test
    fun validate_requiresSituationDetailsForCriticalOrRescue() {
        val missing = ReliefRequestValidator.validate(
            category = ReliefCategory.RESCUE,
            requesterName = "Arjun Menon",
            contactPhone = "+91 98451 22019",
            location = "East Valley, Lane 2",
            title = "Need rescue boat",
            peopleCount = 2,
            notes = "",
            urgency = RequestUrgency.CRITICAL
        )
        assertFalse(missing.isValid)
        assertNotNull(missing.detailsError)
        assertTrue(missing.missingFields.contains("Situation details"))

        val complete = ReliefRequestValidator.validate(
            category = ReliefCategory.RESCUE,
            requesterName = "Arjun Menon",
            contactPhone = "+91 98451 22019",
            location = "East Valley, Lane 2",
            title = "Need rescue boat",
            peopleCount = 2,
            notes = "Two elderly residents on ground floor",
            urgency = RequestUrgency.CRITICAL
        )
        assertTrue(complete.isValid)
    }

    @Test
    fun validateQuickRequest_detectsMissingTitleAndLocation() {
        val invalid = ReliefRequestValidator.validateQuickRequest("", "a")
        assertFalse(invalid.isValid)
        assertEquals(2, invalid.missingFields.size)

        val valid = ReliefRequestValidator.validateQuickRequest("Need drinking water", "MG Road Block B")
        assertTrue(valid.isValid)
    }
}
