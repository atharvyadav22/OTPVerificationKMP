package com.atharvyadav22.otpverificationkmp

import com.atharvyadav22.otpverificationkmp.presentation.ui.sanitizeOtpInput
import com.atharvyadav22.otpverificationkmp.utils.OtpShape
import com.atharvyadav22.otpverificationkmp.utils.OtpState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class SharedCommonTest {

    @Test
    fun otpShapesAndStatesAreAccessible() {
        assertEquals(
            listOf(OtpShape.Underline, OtpShape.RoundedBox, OtpShape.Circle),
            OtpShape.entries
        )
        val idle: OtpState = OtpState.Idle
        val success: OtpState = OtpState.Success
        val error: OtpState = OtpState.Error
        assertNotEquals(idle, success)
        assertNotEquals(success, error)
    }

    @Test
    fun sanitizeOtpInputFiltersNonDigitsAndClampsLength() {
        assertEquals("123456", sanitizeOtpInput("Code: 123-456", 6))
        assertEquals("123456", sanitizeOtpInput("123 456", 6))
        assertEquals("1234", sanitizeOtpInput("1234567", 4))
        assertEquals("123", sanitizeOtpInput("12a3", 6))
        assertEquals("", sanitizeOtpInput("1234", 0))
    }
}
