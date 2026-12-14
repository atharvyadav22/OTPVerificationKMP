package com.atharvyadav22.otpverificationkmp

import androidx.compose.runtime.Composable

@Composable
expect fun SmsReader(
    otpLength: Int = 6,
    enabled: Boolean = true,
    restartKey: Any? = Unit,
    onOtpReceived: (String) -> Unit
)