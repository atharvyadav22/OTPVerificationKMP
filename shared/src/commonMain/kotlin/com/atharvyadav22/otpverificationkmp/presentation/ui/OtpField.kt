package com.atharvyadav22.otpverificationkmp.presentation.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.graphics.SolidColor
import com.atharvyadav22.otpverificationkmp.SmsReader
import com.atharvyadav22.otpverificationkmp.utils.OtpShape
import com.atharvyadav22.otpverificationkmp.utils.OtpState
import kotlin.math.roundToInt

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
 * @param status Optional externally managed status. When supplied, automatic callback verification is disabled.
 * @param enabled Whether the field accepts input.
 * @param enableSmsAutofill Whether Android SMS User Consent autofill is active.
 * @param smsRestartKey Change this value to restart the Android SMS listener.
 * @param focusedBorderColor Border color for the focused cell.
 * @param idleBorderColor Border color for idle cells.
 * @param successBorderColor Border color used for success.
 * @param errorBorderColor Border color used for errors.
 * @param containerColor Background color for each cell.
 * @param cornerRadius Corner radius for rounded cells.
 * @param placeholder Optional character shown in empty cells.
 * @param cursorColor Color of the blinking cursor.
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
    status: OtpState? = null,
    enabled: Boolean = true,
    enableSmsAutofill: Boolean = true,
    smsRestartKey: Any? = Unit,
    focusedBorderColor: Color = Color.Unspecified,
    idleBorderColor: Color = Color.Unspecified,
    successBorderColor: Color = SuccessBorderColor,
    errorBorderColor: Color = ErrorBorderColor,
    containerColor: Color = Color.Transparent,
    cornerRadius: Dp = 8.dp,
    placeholder: Char? = null,
    cursorColor: Color = Color.Unspecified,
    verifyOtp: suspend (String) -> Boolean = { true },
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

    val displayedState = status ?: state
    val inputEnabled = enabled && displayedState == OtpState.Idle

    fun submitInput(rawInput: String) {
        if (!inputEnabled || isVerifying) return
        val sanitized = sanitizeOtpInput(rawInput, otpLength)
        if (sanitized != otpValue) {
            currentOnOtpValueChange(sanitized)
        }
    }

    SmsReader(
        otpLength = otpLength,
        enabled = enableSmsAutofill && inputEnabled,
        restartKey = smsRestartKey,
        onOtpReceived = ::submitInput
    )

    LaunchedEffect(otpValue, otpLength, status, enabled) {
        if (verifiedOtp != null && (otpValue != verifiedOtp || otpValue.length != otpLength)) {
            verifiedOtp = null
            if (state == OtpState.Success) state = OtpState.Idle
        }
        if (status == null && enabled && otpLength > 0 && otpValue.length == otpLength && state == OtpState.Idle) {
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
        enabled = inputEnabled,
        cursorBrush = SolidColor(cursorColor.resolveColor(MaterialTheme.colorScheme.primary)),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = {
            Box(modifier = modifier.offset { IntOffset(shakeXOffset.value.roundToInt(), 0) }) {
                OtpBoxes(
                    value = otpValue,
                    otpLength = otpLength,
                    shape = shape,
                    state = displayedState,
                    isFocused = isFocused,
                    isVerifying = isVerifying || displayedState == OtpState.Loading,
                    enabled = inputEnabled,
                    textStyle = textStyle,
                    borderSize = borderSize,
                    boxSize = boxSize,
                    spacing = spacing,
                    idleBorderColor = idleBorderColor.resolveColor(MaterialTheme.colorScheme.outline),
                    focusedBorderColor = focusedBorderColor.resolveColor(MaterialTheme.colorScheme.primary),
                    successBorderColor = successBorderColor,
                    errorBorderColor = errorBorderColor,
                    containerColor = containerColor,
                    cornerRadius = cornerRadius,
                    placeholder = placeholder,
                    cursorColor = cursorColor.resolveColor(MaterialTheme.colorScheme.primary)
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
    enabled: Boolean,
    textStyle: TextStyle,
    borderSize: Dp,
    boxSize: Dp,
    spacing: Dp?,
    idleBorderColor: Color,
    focusedBorderColor: Color,
    successBorderColor: Color,
    errorBorderColor: Color,
    containerColor: Color,
    cornerRadius: Dp,
    placeholder: Char?,
    cursorColor: Color
) {
    val activeIndex = if (enabled && isFocused && state == OtpState.Idle && !isVerifying && otpLength > 0) {
        value.length.coerceIn(0, otpLength - 1)
    } else {
        -1
    }
    val count = otpLength.coerceAtLeast(0)
    if (count == 0) return

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val horizontalGaps = if (spacing != null) {
            spacing * (count - 1).toFloat()
        } else {
            6.dp * count.toFloat()
        }
        val availableBoxWidth = ((maxWidth - horizontalGaps) / count).coerceAtLeast(0.dp)
        val effectiveBoxSize = minOf(boxSize, availableBoxWidth)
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
            repeat(count) { index ->
                val digit = value.getOrNull(index)?.toString().orEmpty()
                val borderColor = when {
                    state is OtpState.Success -> successBorderColor
                    state is OtpState.Error -> errorBorderColor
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
                    boxSize = effectiveBoxSize,
                    shape = shape,
                    textStyle = textStyle,
                    containerColor = containerColor,
                    cornerRadius = cornerRadius,
                    placeholder = placeholder,
                    showCursor = index == activeIndex,
                    cursorColor = cursorColor,
                    modifier = slotModifier
                )
            }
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
    containerColor: Color,
    cornerRadius: Dp,
    placeholder: Char?,
    showCursor: Boolean,
    cursorColor: Color,
    modifier: Modifier = Modifier
) {
    if (shape == OtpShape.Underline) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.width(boxSize)
        ) {
            OtpBoxContent(digit, textStyle, placeholder, showCursor, cursorColor)
            Box(
                modifier = Modifier
                    .height(borderSize)
                    .fillMaxWidth()
                    .background(borderColor, UnderlineCornerShape)
            )
        }
        return
    }

    val boxShape = when (shape) {
        OtpShape.Circle -> CircleShape
        OtpShape.RoundedBox -> RoundedCornerShape(cornerRadius)
        OtpShape.Underline -> UnderlineCornerShape
    }
    Box(
        modifier = modifier
            .width(boxSize)
            .aspectRatio(1f)
            .background(containerColor, boxShape)
            .border(borderSize, borderColor, boxShape),
        contentAlignment = Alignment.Center
    ) {
        OtpBoxContent(digit, textStyle, placeholder, showCursor, cursorColor)
    }
}

@Composable
private fun OtpBoxContent(
    digit: String,
    textStyle: TextStyle,
    placeholder: Char?,
    showCursor: Boolean,
    cursorColor: Color
) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = digit.ifEmpty { placeholder?.toString().orEmpty() },
            style = textStyle,
            maxLines = 1,
            softWrap = false
        )
        if (showCursor) {
            val transition = rememberInfiniteTransition()
            val cursorAlpha by transition.animateFloat(
                initialValue = 1f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(tween(durationMillis = 500), repeatMode = RepeatMode.Reverse)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(textStyle.fontSize.value.dp)
                    .background(cursorColor.copy(alpha = cursorAlpha))
            )
        }
    }
}

private fun Color.resolveColor(fallback: Color): Color = if (this == Color.Unspecified) fallback else this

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
