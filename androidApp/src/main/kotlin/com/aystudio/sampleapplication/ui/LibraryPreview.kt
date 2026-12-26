package com.aystudio.sampleapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.atharvyadav22.otpverificationkmp.presentation.ui.OtpTextField
import com.atharvyadav22.otpverificationkmp.utils.OtpInputMode
import com.atharvyadav22.otpverificationkmp.utils.OtpShape
import com.atharvyadav22.otpverificationkmp.utils.OtpState

@Composable
fun LibraryPreview(innerPadding: PaddingValues) {

    var otpValue1 by remember { mutableStateOf("") }
    var controlledOtp by remember { mutableStateOf("") }
    var controlledStatus by remember { mutableStateOf<OtpState>(OtpState.Idle) }
    var smsAutofillEnabled by remember { mutableStateOf(true) }
    var smsRestartKey by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.TopCenter
    ) {

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            //Default
            OtpTextField(
                otpValue = otpValue1, onOtpValueChange = { otpValue1 = it },
                verifyOtp = {
                    /*

                    ----Option 1- Dummy Api Call----
                    val wasSuccessful: Boolean = dummyApiCall.checkOtpOnServer(userPhoneNumber, enteredOtp)
                    return@OtpTextField wasSuccessful

                    ----Option 2- Dummy Verification----
                    return@OtpTextField otpValue == "1234" //Boolean Call

                */

//              **** return@OtpTextField (Boolean) ****
                    return@OtpTextField true
                })

//         ******** Customizable Options ********

//      -------- Example 1: Circle Shape --------
            var otpValue2 by remember { mutableStateOf("") }

            OtpTextField(
                otpValue = otpValue2,
                onOtpValueChange = { otpValue2 = it },
                onSuccess = {
                    //Navigate To Screen
                },
                onError = {
                    //Retry Logic or Message
                },
                otpLength = 4,
                shape = OtpShape.Circle,
                maskChar = '•',
                modifier = Modifier,
                textStyle = MaterialTheme.typography.titleMedium.copy(Color.Black),
                borderSize = 2.dp,
                verifyOtp = { return@OtpTextField false })

            Text("ViewModel-controlled verification")
            OtpTextField(
                otpValue = controlledOtp,
                onOtpValueChange = { controlledOtp = it },
                otpLength = 6,
                status = controlledStatus,
                enableSmsAutofill = smsAutofillEnabled,
                smsRestartKey = smsRestartKey,
                verifyOtp = { true }
            )
            BoxWithConstraints {
                val buttons: @Composable () -> Unit = {
                    Button(onClick = {
                        controlledStatus = if (controlledStatus == OtpState.Loading) {
                            OtpState.Idle
                        } else {
                            OtpState.Loading
                        }
                    }) {
                        Text(if (controlledStatus == OtpState.Loading) "Reset" else "Start loading")
                    }
                    Button(onClick = { smsAutofillEnabled = !smsAutofillEnabled }) {
                        Text(if (smsAutofillEnabled) "Disable SMS" else "Enable SMS")
                    }
                    Button(onClick = { smsRestartKey++ }) {
                        Text("Resend")
                    }
                }
                if (maxWidth < 420.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = { buttons() })
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = { buttons() })
                }
            }

//      -------- Example 2: Underline Shape --------
            var otpValue3 by remember { mutableStateOf("") }

            OtpTextField(
                otpValue = otpValue3,
                onOtpValueChange = { otpValue3 = it },
                onSuccess = {},
                onError = {},
                otpLength = 6,
                shape = OtpShape.Underline,
                inputMode = OtpInputMode.Alphanumeric,
                separator = { Text("·", style = MaterialTheme.typography.titleMedium) },
                modifier = Modifier,
                textStyle = MaterialTheme.typography.titleMedium.copy(Color.Black),
                borderSize = 2.dp,
                verifyOtp = { return@OtpTextField false })

            var customOtp by remember { mutableStateOf("") }
            Text("Custom cells")
            OtpTextField(
                otpValue = customOtp,
                onOtpValueChange = { customOtp = it },
                otpLength = 4,
                inputMode = OtpInputMode.Alphanumeric,
                cellContent = { cell ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (cell.isFocused) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(cell.value)
                    }
                },
                verifyOtp = { true }
            )
        }
    }
}