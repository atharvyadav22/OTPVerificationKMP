package com.atharvyadav22.otpverificationkmp.presentation.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.atharvyadav22.otpverificationkmp.SmsReader
import com.atharvyadav22.otpverificationkmp.utils.OtpShape
import com.atharvyadav22.otpverificationkmp.utils.OtpState
import kotlin.math.roundToInt

/**
 * A composable function that provides a highly customizable OTP input field.
 * It handles user input, verification state, and error animations automatically.
 *
 * Features:
 * - Supports different shapes: RoundedBox, Circle, Underline.
 * - Adaptive spacing: evenly spaced by default, optionally customizable.
 * - Customizable box size, border size, and text style.
 * - Shake animation on error with configurable magnitude, duration, and repetitions.
 * - Success and error state callbacks.
 * - Optional SMS auto-fill integration.
 *
 * @param otpValue The current value of the OTP field.
 * @param onOtpValueChange A callback invoked when the OTP value changes.
 * @param otpLength The total number of digits in the OTP.
 * @param verifyOtp A suspend function called when the OTP is completely filled.
 *                  Should return `true` for a valid OTP and `false` otherwise.
 * @param onSuccess Callback invoked when OTP verification succeeds.
 * @param onError Callback invoked when OTP verification fails.
 * @param shape Visual shape of each OTP box (RoundedBox, Circle, Underline).
 * @param modifier Modifier to be applied to the entire OTP field layout.
 * @param boxSize Size of each OTP box (width & height).
 * @param borderSize Thickness of the border around each box.
 * @param spacing Optional horizontal spacing between boxes. Defaults to evenly distributed.
 * @param textStyle Text style for OTP digits.
 * @param shakeMagnitude Magnitude of shake animation when OTP verification fails.
 * @param shakeDuration Duration of each shake movement in milliseconds.
 * @param shakeIterations Number of shake repetitions when OTP verification fails.
 */


@Composable
fun OtpTextField(
    otpValue: String,
    onOtpValueChange: (String) -> Unit,
    otpLength: Int = 4,
    onSuccess: () -> Unit = {},
    onError: () -> Unit = {},
    shape: OtpShape = OtpShape.RoundedBox,
    modifier: Modifier = Modifier,
    boxSize: Dp = 48.dp,
    borderSize: Dp = 2.dp,
    spacing: Dp? = null, // Optional custom spacing
    textStyle: TextStyle = MaterialTheme.typography.titleMedium.copy(Color.Black),
    shakeMagnitude: Float = 20f,
    shakeDuration: Int = 100,
    shakeIterations: Int = 3,
    verifyOtp: suspend (String) -> Boolean // backend verification
) {
    SmsReader(otpLength = otpLength) { receivedOtp ->
        onOtpValueChange(receivedOtp)
    }

    var state by remember { mutableStateOf<OtpState>(OtpState.Idle) }
    val shakeXOffset = remember { Animatable(0f) }

    // Trigger backend verification once OTP is complete
    LaunchedEffect(otpValue) {
        if (otpValue.length == otpLength && state != OtpState.Success) {
            state = if (verifyOtp(otpValue)) OtpState.Success else OtpState.Error
        }
    }

    // Shake & callbacks
    LaunchedEffect(state) {
        when (state) {
            is OtpState.Error -> {
                onOtpValueChange("") // clear input
                shakeXOffset.animateTo(
                    targetValue = shakeMagnitude,
                    animationSpec = repeatable(
                        iterations = shakeIterations,
                        animation = tween(shakeDuration),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                shakeXOffset.snapTo(0f)
                state = OtpState.Idle
                onError()
            }
            is OtpState.Success -> onSuccess()
            else -> Unit
        }
    }

    BasicTextField(
        value = otpValue,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() } && newValue.length <= otpLength && state != OtpState.Success) {
                onOtpValueChange(newValue)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = {
            Box(modifier = modifier.offset { IntOffset(shakeXOffset.value.roundToInt(), 0) }) {
                OtpBoxes(
                    value = otpValue,
                    otpLength = otpLength,
                    shape = shape,
                    state = state,
                    textStyle = textStyle,
                    borderSize = borderSize,
                    boxSize = boxSize,
                    spacing = spacing
                )
            }
        }
    )
}

@Composable
private fun OtpBoxes(
    value: String,
    otpLength: Int,
    shape: OtpShape,
    state: OtpState,
    textStyle: TextStyle,
    borderSize: Dp,
    boxSize: Dp,
    spacing: Dp?
) {
    val borderColor = when (state) {
        is OtpState.Success -> Color(0xFF81C784)
        is OtpState.Error -> Color(0xFFE57373)
        else -> Color.Black
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (spacing != null) {
            Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
        } else {
            Arrangement.SpaceEvenly
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(otpLength) { index ->
            val digit = value.getOrNull(index)?.toString() ?: ""
            OtpBox(
                digit = digit,
                borderColor = borderColor,
                borderSize = borderSize,
                boxSize = boxSize,
                shape = shape,
                textStyle = textStyle
            )
        }
    }
}

@Composable
private fun OtpBox(
    digit: String,
    borderColor: Color,
    borderSize: Dp,
    boxSize: Dp,
    shape: OtpShape,
    textStyle: TextStyle,
    modifier: Modifier = Modifier
) {
    when (shape) {
        OtpShape.Underline -> Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.width(boxSize)
        ) {
            Text(digit, style = textStyle)
            Box(
                modifier = Modifier
                    .height(borderSize)
                    .fillMaxWidth()
                    .background(borderColor, RoundedCornerShape(50))
            )
        }
        OtpShape.RoundedBox -> Box(
            modifier = modifier.size(boxSize).border(borderSize, borderColor, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) { Text(digit, style = textStyle) }

        OtpShape.Circle -> Box(
            modifier = modifier.size(boxSize).border(borderSize, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text(digit, style = textStyle) }
    }
}

