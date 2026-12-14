package com.atharvyadav22.otpverificationkmp

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.os.BundleCompat
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status

private const val TAG = "SmsReader"

@Composable
actual fun SmsReader(
    otpLength: Int,
    enabled: Boolean,
    restartKey: Any?,
    onOtpReceived: (String) -> Unit
) {
    val context = LocalContext.current
    val currentOnOtpReceived by rememberUpdatedState(onOtpReceived)
    val currentOtpLength by rememberUpdatedState(otpLength)

    val smsConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val message = result.data?.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE) ?: return@rememberLauncherForActivityResult
        val otp = Regex("\\b\\d{$currentOtpLength}\\b").find(message)?.value
        if (otp != null) {
            currentOnOtpReceived(otp)
        }
    }

    val smsVerificationReceiver = remember(smsConsentLauncher) {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (SmsRetriever.SMS_RETRIEVED_ACTION != intent.action) return
                val extras = intent.extras ?: return
                val status = BundleCompat.getParcelable(extras, SmsRetriever.EXTRA_STATUS, Status::class.java)

                when (status?.statusCode) {
                    CommonStatusCodes.SUCCESS -> {
                        val consentIntent = BundleCompat.getParcelable(
                            extras,
                            SmsRetriever.EXTRA_CONSENT_INTENT,
                            Intent::class.java
                        ) ?: return
                        try {
                            smsConsentLauncher.launch(consentIntent)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to launch SMS consent prompt", e)
                        }
                    }

                    CommonStatusCodes.TIMEOUT -> {
                        Log.w(TAG, "SMS consent listener timed out after 5 minutes")
                    }
                }
            }
        }
    }

    DisposableEffect(context, enabled, restartKey) {
        if (!enabled) {
            return@DisposableEffect onDispose {}
        }

        ContextCompat.registerReceiver(
            context,
            smsVerificationReceiver,
            IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION),
            SmsRetriever.SEND_PERMISSION,
            null,
            ContextCompat.RECEIVER_EXPORTED
        )

        SmsRetriever.getClient(context)
            .startSmsUserConsent(null)
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to start SMS User Consent client", e)
            }

        onDispose {
            try {
                context.unregisterReceiver(smsVerificationReceiver)
            } catch (_: IllegalArgumentException) {
                // Receiver was already unregistered.
            }
        }
    }
}
