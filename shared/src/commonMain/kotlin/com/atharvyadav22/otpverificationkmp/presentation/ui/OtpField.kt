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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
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

private val BoxCornerShape = RoundedCornerShape(8.dp)
private val UnderlineCornerShape = RoundedCornerShape(50)
private val SuccessBorderColor = Color(0xFF81C784)
private val ErrorBorderColor = Color(0xFFE57373)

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
 * @param verifyOtp A suspend function called when the OTP is completely filled.
 *                  Should return `true` for a valid OTP and `false` otherwise.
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
    spacing: Dp? = null,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium.copy(color = LocalContentColor.current),
    shakeMagnitude: Float = 20f,
    shakeDuration: Int = 100,
    shakeIterations: Int = 3,
    verifyOtp: suspend (String) -> Boolean
) {
    val currentOnOtpValueChange by rememberUpdatedState(onOtpValueChange)
    val currentVerifyOtp by rememberUpdatedState(verifyOtp)
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val currentOnError by rememberUpdatedState(onError)

    var verifiedOtp by rememberSaveable { mutableStateOf<String?>(null) }
    var state by remember {
        mutableStateOf<OtpState>(
            if (otpLength > 0 && verifiedOtp == otpValue && otpValue.length == otpLength) {
                OtpState.Success
            } else {
                OtpState.Idle
            }
        )
    }
    var isVerifying by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    val shakeXOffset = remember { Animatable(0f) }

    fun submitInput(rawInput: String) {
        if (state != OtpState.Idle || isVerifying) return
        val sanitized = sanitizeOtpInput(rawInput, otpLength)
        if (sanitized != otpValue) {
            currentOnOtpValueChange(sanitized)
        }
    }

    SmsReader(otpLength = otpLength, onOtpReceived = ::submitInput)

    LaunchedEffect(otpValue, otpLength) {
        if (verifiedOtp != null && (otpValue != verifiedOtp || otpValue.length != otpLength)) {
            verifiedOtp = null
            if (state == OtpState.Success) state = OtpState.Idle
        }
        if (otpLength > 0 && otpValue.length == otpLength && state == OtpState.Idle) {
            isVerifying = true
            val isVerified = try {
                currentVerifyOtp(otpValue)
            } finally {
                isVerifying = false
            }
            if (isVerified) {
                verifiedOtp = otpValue
                state = OtpState.Success
                currentOnSuccess()
            } else {
                state = OtpState.Error
            }
        }
    }

    LaunchedEffect(state) {
        if (state !is OtpState.Error) return@LaunchedEffect
        shakeXOffset.shakeError(
            magnitude = shakeMagnitude,
            durationMillis = shakeDuration,
            iterations = shakeIterations
        )
        currentOnOtpValueChange("")
        state = OtpState.Idle
        currentOnError()
    }

    BasicTextField(
        value = otpValue,
        onValueChange = ::submitInput,
        modifier = Modifier.onFocusChanged { isFocused = it.hasFocus },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = {
            Box(modifier = modifier.offset { IntOffset(shakeXOffset.value.roundToInt(), 0) }) {
                OtpBoxes(
                    value = otpValue,
                    otpLength = otpLength,
                    shape = shape,
                    state = state,
                    isFocused = isFocused,
                    isVerifying = isVerifying,
                    textStyle = textStyle,
                    borderSize = borderSize,
                    boxSize = boxSize,
                    spacing = spacing
                )
            }
        }
    )
}

private suspend fun Animatable<Float, *>.shakeError(
    magnitude: Float,
    durationMillis: Int,
    iterations: Int
) {
    animateTo(
        targetValue = magnitude,
        animationSpec = repeatable(
            iterations = iterations,
            animation = tween(durationMillis),
            repeatMode = RepeatMode.Reverse
        )
    )
    snapTo(0f)
}

@Composable
private fun OtpBoxes(
    value: String,
    otpLength: Int,
    shape: OtpShape,
    state: OtpState,
    isFocused: Boolean,
    isVerifying: Boolean,
    textStyle: TextStyle,
    borderSize: Dp,
    boxSize: Dp,
    spacing: Dp?
) {
    val idleBorderColor = MaterialTheme.colorScheme.outline
    val focusedBorderColor = MaterialTheme.colorScheme.primary
    val activeIndex = if (isFocused && state == OtpState.Idle && !isVerifying && otpLength > 0) {
        value.length.coerceIn(0, otpLength - 1)
    } else {
        -1
    }
    val horizontalArrangement = if (spacing != null) {
        Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
    } else {
        Arrangement.SpaceEvenly
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(otpLength.coerceAtLeast(0)) { index ->
            val digit = value.getOrNull(index)?.toString().orEmpty()
            val borderColor = when {
                state is OtpState.Success -> SuccessBorderColor
                state is OtpState.Error -> ErrorBorderColor
                isVerifying || index == activeIndex -> focusedBorderColor
                else -> idleBorderColor
            }
            val slotModifier = Modifier
                .weight(1f, fill = false)
                .then(if (spacing == null) Modifier.padding(horizontal = 3.dp) else Modifier)

            OtpBox(
                digit = digit,
                borderColor = borderColor,
                borderSize = borderSize,
                boxSize = boxSize,
                shape = shape,
                textStyle = textStyle,
                modifier = slotModifier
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
    if (shape == OtpShape.Underline) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.width(boxSize)
        ) {
            Text(digit, style = textStyle, maxLines = 1, softWrap = false)
            Box(
                modifier = Modifier
                    .height(borderSize)
                    .fillMaxWidth()
                    .background(borderColor, UnderlineCornerShape)
            )
        }
        return
    }

    val boxShape = if (shape == OtpShape.Circle) CircleShape else BoxCornerShape
    Box(
        modifier = modifier
            .width(boxSize)
            .aspectRatio(1f)
            .border(borderSize, borderColor, boxShape),
        contentAlignment = Alignment.Center
    ) {
        Text(digit, style = textStyle, maxLines = 1, softWrap = false)
    }
}

/** Filters pasted or typed OTP input to digits only and clamps to [maxLength]. */
internal fun sanitizeOtpInput(input: String, maxLength: Int): String {
    if (maxLength <= 0) return ""
    return buildString(maxLength) {
        for (ch in input) {
            if (ch.isDigit()) {
                append(ch)
                if (length == maxLength) break
            }
        }
    }
}
