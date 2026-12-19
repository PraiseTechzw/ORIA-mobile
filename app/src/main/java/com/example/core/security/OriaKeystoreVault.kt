package com.example.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val TAG = "OriaKeystoreVault"
private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "oria_private_journal_aes256_v1"
private const val TRANSFORMATION = "AES/GCM/NoPadding"
private const val GCM_TAG_BITS = 128
private const val PREFIX_ENC = "ENC_V1:"

/**
 * Hardware-backed AES-256-GCM encryption utility using Android Keystore for sensitive local data
 * (such as private prayer journal entries). Never hardcodes keys or secrets.
 */
object OriaKeystoreVault {

    fun isKeystoreAvailable(): Boolean {
        return try {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE)
            ks.load(null)
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    /**
     * Encrypts plaintext using Android Keystore AES-256-GCM.
     * Returns pair(payload, didEncrypt). If Android Keystore is unavailable on host JVM tests,
     * returns plaintext transparently with didEncrypt = false so no user data is lost or corrupted.
     */
    fun encryptIfAvailable(plaintext: String): Pair<String, Boolean> {
        if (plaintext.isBlank()) return plaintext to false
        if (plaintext.startsWith(PREFIX_ENC)) return plaintext to true
        return try {
            val secretKey = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(1 + iv.size + ciphertext.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(ciphertext, 0, combined, 1 + iv.size, ciphertext.size)
            val encoded = Base64.encodeToString(combined, Base64.NO_WRAP)
            "$PREFIX_ENC$encoded" to true
        } catch (e: Throwable) {
            Log.w(TAG, "Android Keystore unavailable; keeping entry unencrypted", e)
            plaintext to false
        }
    }

    /**
     * Decrypts a payload produced by [encryptIfAvailable]. Returns plaintext unchanged if not encrypted.
     */
    fun decryptIfNeeded(storedValue: String, isEncrypted: Boolean): String {
        if (!isEncrypted && !storedValue.startsWith(PREFIX_ENC)) return storedValue
        val raw = storedValue.removePrefix(PREFIX_ENC)
        return try {
            val combined = Base64.decode(raw, Base64.NO_WRAP)
            if (combined.size < 14) return storedValue
            val ivLength = combined[0].toInt() and 0xFF
            if (combined.size <= 1 + ivLength) return storedValue
            val iv = combined.copyOfRange(1, 1 + ivLength)
            val ciphertext = combined.copyOfRange(1 + ivLength, combined.size)
            val secretKey = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to decrypt Keystore-protected entry", e)
            "[Protected entry could not be unlocked on this device]"
        }
    }

    /**
     * Permanently removes the encryption key from Android Keystore. Call only after
     * confirming deletion of all protected prayer journal entries.
     */
    fun wipeKey(): Boolean {
        return try {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(KEY_ALIAS)) {
                ks.deleteEntry(KEY_ALIAS)
            }
            true
        } catch (e: Throwable) {
            Log.w(TAG, "Could not delete Keystore alias", e)
            false
        }
    }
}
