package com.atharvyadav22.otpverificationkmp

import androidx.compose.runtime.Composable

@Composable
actual fun SmsReader(
    otpLength: Int,
    enabled: Boolean,
    restartKey: Any?,
    onOtpReceived: (String) -> Unit
) {
}
