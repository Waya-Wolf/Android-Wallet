package com.brainwallet.tools.security

import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import com.brainwallet.R
import com.brainwallet.tools.util.Wwc3LocaleHelper
import timber.log.Timber

object BiometricAuthHelper {

    fun isBiometricAvailable(context: Context): Boolean {
        return runCatching {
            val manager = context.getSystemService(BiometricManager::class.java) ?: return false
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            } else {
                @Suppress("DEPRECATION")
                manager.canAuthenticate()
            }
            result == BiometricManager.BIOMETRIC_SUCCESS
        }.getOrDefault(false)
    }

    fun authenticate(
        context: Context,
        title: String? = null,
        subtitle: String? = null,
        negativeText: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit = {}
    ): CancellationSignal? {
        if (!isBiometricAvailable(context)) {
            onError(Wwc3LocaleHelper.getString(context, R.string.ww3_bio_unavailable))
            return null
        }

        val resolvedTitle = title ?: Wwc3LocaleHelper.getString(context, R.string.ww3_bio_default_title)
        val resolvedSubtitle = subtitle ?: Wwc3LocaleHelper.getString(context, R.string.ww3_bio_default_sub)
        val resolvedNegative = negativeText ?: Wwc3LocaleHelper.getString(context, R.string.ww3_bio_use_pin)

        val cancellationSignal = CancellationSignal()
        return runCatching {
            val executor = context.mainExecutor
            val builder = BiometricPrompt.Builder(context)
                .setTitle(resolvedTitle)
                .setSubtitle(resolvedSubtitle)
                .setNegativeButton(resolvedNegative, executor) { _, _ -> }

            builder.build().authenticate(
                cancellationSignal,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                            errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                        ) {
                            onError(errString?.toString().orEmpty())
                        }
                    }
                }
            )
            cancellationSignal
        }.onFailure {
            Timber.w(it, "BiometricPrompt failed")
            onError(it.localizedMessage.orEmpty())
        }.getOrNull()
    }
}
