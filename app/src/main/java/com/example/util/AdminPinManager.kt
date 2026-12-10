package com.example.util

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

class AdminPinManager(context: Context) {
    private val prefs = context.getSharedPreferences("gate_admin_security", Context.MODE_PRIVATE)

    fun hasPin(): Boolean = !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank()

    fun setPin(pin: String): Boolean {
        val clean = pin.trim()
        if (clean.length < 4 || clean.length > 8) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hash = sha256("$saltB64:$clean")
        prefs.edit()
            .putString(KEY_PIN_SALT, saltB64)
            .putString(KEY_PIN_HASH, hash)
            .apply()
        return true
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val savedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val candidateHash = sha256("$salt:${pin.trim()}")
        return MessageDigest.isEqual(savedHash.toByteArray(), candidateHash.toByteArray())
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val KEY_PIN_SALT = "admin_pin_salt"
        const val KEY_PIN_HASH = "admin_pin_hash"
    }
}
