package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.max
import kotlin.math.roundToInt

data class LocalAdminProfile(
    val name: String = "Admin",
    val username: String = "admin",
    val photoBase64: String? = null,
    val hasPassword: Boolean = false
)

enum class BiometricAvailability(val statusText: String) {
    AVAILABLE("Tersedia di perangkat ini"),
    NONE_ENROLLED("Belum ada sidik jari / wajah terdaftar di pengaturan HP"),
    UNAVAILABLE("Perangkat tidak mendukung biometrik")
}

class GateLocalSettingsManager(private val context: Context) {
    private val profilePrefs = context.getSharedPreferences("gate_admin_profile", Context.MODE_PRIVATE)
    private val lockPrefs = context.getSharedPreferences("gate_app_lock_prefs", Context.MODE_PRIVATE)
    private val pinManager = AdminPinManager(context)

    // --- Single Local Admin Profile ---

    fun getAdminProfile(): LocalAdminProfile {
        val rawName = profilePrefs.getString(KEY_ADMIN_NAME, "Admin")?.trim().orEmpty()
        val rawUser = profilePrefs.getString(KEY_ADMIN_USERNAME, "admin")?.trim().orEmpty()
        val photo = profilePrefs.getString(KEY_ADMIN_PHOTO_B64, null)?.takeIf { it.isNotBlank() }
        val hasPwd = !profilePrefs.getString(KEY_ADMIN_PWD_HASH, null).isNullOrBlank()
        return LocalAdminProfile(
            name = rawName.ifBlank { "Admin" },
            username = rawUser.ifBlank { "admin" },
            photoBase64 = photo,
            hasPassword = hasPwd
        )
    }

    fun saveAdminProfile(name: String, username: String, photoBase64: String?) {
        val cleanName = name.trim().ifBlank { "Admin" }
        val cleanUser = username.trim().lowercase().replace(" ", "_").ifBlank { "admin" }
        profilePrefs.edit()
            .putString(KEY_ADMIN_NAME, cleanName)
            .putString(KEY_ADMIN_USERNAME, cleanUser)
            .putString(KEY_ADMIN_PHOTO_B64, photoBase64?.takeIf { it.isNotBlank() })
            .apply()
    }

    fun setLocalPassword(password: String): Boolean {
        val clean = password.trim()
        if (clean.length < 4) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hash = sha256("$saltB64:$clean")
        profilePrefs.edit()
            .putString(KEY_ADMIN_PWD_SALT, saltB64)
            .putString(KEY_ADMIN_PWD_HASH, hash)
            .apply()
        return true
    }

    fun verifyLocalPassword(candidate: String): Boolean {
        val salt = profilePrefs.getString(KEY_ADMIN_PWD_SALT, null) ?: return false
        val savedHash = profilePrefs.getString(KEY_ADMIN_PWD_HASH, null) ?: return false
        val candidateHash = sha256("$salt:${candidate.trim()}")
        return MessageDigest.isEqual(savedHash.toByteArray(), candidateHash.toByteArray())
    }

    // --- App Lock (PIN & Biometric) ---

    fun hasPin(): Boolean = pinManager.hasPin()

    fun setPin(pin: String): Boolean = pinManager.setPin(pin)

    fun verifyPin(pin: String): Boolean = pinManager.verifyPin(pin)

    fun isAppLockEnabled(): Boolean = lockPrefs.getBoolean(KEY_APP_LOCK_ENABLED, false) && pinManager.hasPin()

    fun setAppLockEnabled(enabled: Boolean) {
        lockPrefs.edit().putBoolean(KEY_APP_LOCK_ENABLED, enabled).apply()
    }

    fun isBiometricEnabled(): Boolean =
        lockPrefs.getBoolean(KEY_BIOMETRIC_ENABLED, false) &&
            isAppLockEnabled() &&
            canUseBiometric() == BiometricAvailability.AVAILABLE

    fun setBiometricEnabled(enabled: Boolean) {
        lockPrefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun canUseBiometric(): BiometricAvailability {
        val manager = BiometricManager.from(context)
        val result = manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        return when (result) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NONE_ENROLLED
            else -> BiometricAvailability.UNAVAILABLE
        }
    }

    fun authenticateWithBiometric(
        activity: FragmentActivity,
        title: String = "Buka Kunci GATE",
        subtitle: String = "Gunakan sidik jari atau wajah untuk masuk ke aplikasi",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        onError(errString.toString())
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Biometrik tidak cocok. Silakan coba lagi atau gunakan PIN.")
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Gunakan PIN")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            .build()
        prompt.authenticate(promptInfo)
    }

    // --- Home Wallpaper (Offline Internal Storage) ---

    private fun wallpaperFile(): File = File(context.filesDir, WALLPAPER_FILE_NAME)

    fun hasCustomWallpaper(): Boolean = wallpaperFile().exists()

    fun getWallpaperRevision(): Long = lockPrefs.getLong(KEY_WALLPAPER_REV, 0L)

    suspend fun saveHomeWallpaperFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val origW = bounds.outWidth
            val origH = bounds.outHeight
            if (origW <= 0 || origH <= 0) return@withContext false

            var sampleSize = 1
            while (max(origW / sampleSize, origH / sampleSize) > WALLPAPER_MAX_PX * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext false

            val scale = WALLPAPER_MAX_PX.toFloat() / max(decoded.width, decoded.height).toFloat()
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).roundToInt().coerceAtLeast(1),
                    (decoded.height * scale).roundToInt().coerceAtLeast(1),
                    true
                ).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val tmpFile = File(context.filesDir, "$WALLPAPER_FILE_NAME.tmp")
            FileOutputStream(tmpFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 84, out)
            }
            scaled.recycle()

            val target = wallpaperFile()
            if (target.exists()) target.delete()
            val moved = tmpFile.renameTo(target)
            if (moved) {
                lockPrefs.edit().putLong(KEY_WALLPAPER_REV, System.currentTimeMillis()).apply()
            }
            moved
        } catch (_: Exception) {
            false
        }
    }

    fun loadHomeWallpaperBitmap(): ImageBitmap? {
        val file = wallpaperFile()
        if (!file.exists()) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun resetHomeWallpaper() {
        val file = wallpaperFile()
        if (file.exists()) {
            file.delete()
        }
        lockPrefs.edit().putLong(KEY_WALLPAPER_REV, System.currentTimeMillis()).apply()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val KEY_ADMIN_NAME = "admin_name"
        const val KEY_ADMIN_USERNAME = "admin_username"
        const val KEY_ADMIN_PHOTO_B64 = "admin_photo_b64"
        const val KEY_ADMIN_PWD_SALT = "admin_pwd_salt"
        const val KEY_ADMIN_PWD_HASH = "admin_pwd_hash"

        const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
        const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        const val KEY_WALLPAPER_REV = "home_wallpaper_rev"

        const val WALLPAPER_FILE_NAME = "gate_home_wallpaper.jpg"
        const val WALLPAPER_MAX_PX = 1280
    }
}
