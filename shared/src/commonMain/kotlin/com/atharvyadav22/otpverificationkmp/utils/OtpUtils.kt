package com.atharvyadav22.otpverificationkmp.utils

enum class OtpShape { Underline, RoundedBox, Circle }

/** Verification state for an OTP field. Pass a value to OtpTextField to manage it externally. */
sealed class OtpState {
    data object Idle : OtpState()
    data object Loading : OtpState()
    data object Success : OtpState()
    data object Error : OtpState()
}


