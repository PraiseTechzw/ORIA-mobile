package com.example.core.security

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent

/**
 * Optional zero-dependency device credential / biometric privacy lock helper using Android's
 * built-in KeyguardManager. Does not require extra biometric libraries or store any user PIN.
 */
object OriaAppLockHelper {

    fun isDeviceSecure(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
        return km.isDeviceSecure
    }

    @Suppress("DEPRECATION")
    fun createUnlockIntent(context: Context, title: String, subtitle: String): Intent? {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return null
        if (!km.isDeviceSecure) return null
        return km.createConfirmDeviceCredentialIntent(title, subtitle)
    }
}
