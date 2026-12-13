package com.hutoto.karam

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

internal fun appLockEnabled(context: Context): Boolean = context.getSharedPreferences("karam_security", Context.MODE_PRIVATE).getBoolean("enabled", false)
internal fun saveAppLock(context: Context, enabled: Boolean) {
    context.getSharedPreferences("karam_security", Context.MODE_PRIVATE).edit().putBoolean("enabled", enabled).apply()
    if (enabled) context.getSystemService(android.app.NotificationManager::class.java).cancelAll()
    refreshKaramWidgets(context)
}
internal fun authenticateKaram(activity: FragmentActivity, result: (Boolean) -> Unit) {
    val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    if (BiometricManager.from(activity).canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) { result(false); return }
    val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(value: BiometricPrompt.AuthenticationResult) { result(true) }
        override fun onAuthenticationError(code: Int, message: CharSequence) { result(false) }
    })
    prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("باز کردن کارام").setAllowedAuthenticators(authenticators).build())
}
