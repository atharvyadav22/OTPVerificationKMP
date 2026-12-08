package com.atharvyadav22.otpverificationkmp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.atharvyadav22.otpverificationkmp.presentation.ui.OtpTextField
import com.atharvyadav22.otpverificationkmp.utils.OtpShape

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "OTPVerificationKMP",
    ) {
        MaterialTheme {
            var otpValue1 by remember { mutableStateOf("") }
            var otpValue2 by remember { mutableStateOf("") }
            var otpValue3 by remember { mutableStateOf("") }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OtpTextField(
                        otpValue = otpValue1,
                        onOtpValueChange = { otpValue1 = it },
                        verifyOtp = { true }
                    )

                    OtpTextField(
                        otpValue = otpValue2,
                        onOtpValueChange = { otpValue2 = it },
                        otpLength = 4,
                        shape = OtpShape.Circle,
                        textStyle = MaterialTheme.typography.titleMedium.copy(Color.Black),
                        borderSize = 2.dp,
                        verifyOtp = { false }
                    )

                    OtpTextField(
                        otpValue = otpValue3,
                        onOtpValueChange = { otpValue3 = it },
                        otpLength = 6,
                        shape = OtpShape.Underline,
                        textStyle = MaterialTheme.typography.titleMedium.copy(Color.Black),
                        borderSize = 2.dp,
                        verifyOtp = { false }
                    )
                }
            }
        }
    }
}
