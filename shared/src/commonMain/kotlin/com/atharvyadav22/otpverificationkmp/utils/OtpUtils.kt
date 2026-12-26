package com.atharvyadav22.otpverificationkmp.utils

enum class OtpShape { Underline, RoundedBox, Circle }

enum class OtpInputMode { DigitsOnly, Alphanumeric }

/** Verification state for an OTP field. Pass a value to OtpTextField to manage it externally. */
sealed class OtpState {
    data object Idle : OtpState()
    data object Loading : OtpState()
    data object Success : OtpState()
    data object Error : OtpState()
}

/** State passed to a custom OTP cell composable. [value] is the displayed, possibly masked value. */
data class OtpCellState(
    val index: Int,
    val value: String,
    val isFocused: Boolean,
    val isFilled: Boolean,
    val status: OtpState
)


