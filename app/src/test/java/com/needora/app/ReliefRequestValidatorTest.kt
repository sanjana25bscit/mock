package com.needora.app

import com.needora.app.data.ReliefRequestValidator
import com.needora.app.model.ReliefCategory
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
    }

    @Test
    fun validate_rejectsMissingRequiredFields() {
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
    }
}
