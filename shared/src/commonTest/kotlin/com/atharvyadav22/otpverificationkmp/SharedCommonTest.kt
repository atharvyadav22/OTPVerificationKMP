package com.atharvyadav22.otpverificationkmp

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
}
