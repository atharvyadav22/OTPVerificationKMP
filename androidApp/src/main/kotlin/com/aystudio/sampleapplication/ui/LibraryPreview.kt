package com.aystudio.sampleapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.atharvyadav22.otpverificationkmp.presentation.ui.OtpTextField

@Composable
fun LibraryPreview(innerPadding: PaddingValues) {
    var otp by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Standard OTP", style = MaterialTheme.typography.titleLarge)
            Text(
                "A six-digit code with a simple verification callback.",
                style = MaterialTheme.typography.bodyMedium
            )
            OtpTextField(
                otpValue = otp,
                onOtpValueChange = { otp = it },
                otpLength = 6,
                verifyOtp = { enteredOtp -> enteredOtp == "123456" }
            )

            Text("Masked PIN", style = MaterialTheme.typography.titleLarge)
            Text(
                "A common customization for private code entry.",
                style = MaterialTheme.typography.bodyMedium
            )
            OtpTextField(
                otpValue = pin,
                onOtpValueChange = { pin = it },
                otpLength = 4,
                maskChar = '•',
                verifyOtp = { enteredPin -> enteredPin == "2580" }
            )
        }
    }
}
