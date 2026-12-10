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
    val hasPassword: Boolean = false,
    val isRegistered: Boolean = false,
    val securityQuestion: String? = null,
    val hasRecoveryCode: Boolean = false
)

enum class BiometricAvailability(val statusText: String) {
    AVAILABLE("Tersedia di perangkat ini"),
    NONE_ENROLLED("Belum ada sidik jari / wajah terdaftar di pengaturan HP"),
    UNAVAILABLE("Perangkat tidak mendukung biometrik")
}

object GateRecoveryQuestions {
    val defaults = listOf(
        "Apa nama bengkel atau usaha pertama Anda?",
        "Di kota mana Anda lahir?",
        "Siapa nama panggilan orang terdekat Anda?",
        "Apa makanan favorit Anda saat bekerja?"
    )
}

class GateLocalSettingsManager(private val context: Context) {
    private val profilePrefs = context.getSharedPreferences("gate_admin_profile", Context.MODE_PRIVATE)
    private val lockPrefs = context.getSharedPreferences("gate_app_lock_prefs", Context.MODE_PRIVATE)
    private val pinManager = AdminPinManager(context)

    // --- Onboarding State ---

    fun isOnboardingCompleted(): Boolean = lockPrefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun setOnboardingCompleted(completed: Boolean = true) {
        lockPrefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    // --- Single Local Admin Profile & Registration ---

    fun isAdminRegistered(): Boolean {
        val explicitFlag = profilePrefs.getBoolean(KEY_ADMIN_REGISTERED, false)
        val hasPwd = !profilePrefs.getString(KEY_ADMIN_PWD_HASH, null).isNullOrBlank()
        return explicitFlag || hasPwd
    }

    fun getAdminProfile(): LocalAdminProfile {
        val rawName = profilePrefs.getString(KEY_ADMIN_NAME, "Admin")?.trim().orEmpty()
        val rawUser = profilePrefs.getString(KEY_ADMIN_USERNAME, "admin")?.trim().orEmpty()
        val photo = profilePrefs.getString(KEY_ADMIN_PHOTO_B64, null)?.takeIf { it.isNotBlank() }
        val hasPwd = !profilePrefs.getString(KEY_ADMIN_PWD_HASH, null).isNullOrBlank()
        val question = profilePrefs.getString(KEY_RECOVERY_QUESTION, null)?.takeIf { it.isNotBlank() }
        val hasCode = !profilePrefs.getString(KEY_RECOVERY_CODE_HASH, null).isNullOrBlank()
        return LocalAdminProfile(
            name = rawName.ifBlank { "Admin" },
            username = rawUser.ifBlank { "admin" },
            photoBase64 = photo,
            hasPassword = hasPwd,
            isRegistered = isAdminRegistered(),
            securityQuestion = question,
            hasRecoveryCode = hasCode
        )
    }

    /**
     * Registers the sole local Admin account on first setup.
     * Returns the one-time generated offline recovery code (e.g. GATE-XXXX-XXXX) on success, or null on invalid input.
     */
    fun registerFirstAdmin(
        fullName: String,
        username: String,
        password: String,
        optionalPin: String?,
        securityQuestion: String,
        securityAnswer: String,
        enableBiometric: Boolean
    ): String? {
        val cleanName = fullName.trim()
        val cleanUser = normalizeUsername(username)
        val cleanPwd = password.trim()
        val cleanQuestion = securityQuestion.trim()
        val cleanAnswer = securityAnswer.trim().lowercase()
        val cleanPin = optionalPin?.trim().orEmpty()

        if (cleanName.isBlank() || cleanUser.length < 3 || cleanPwd.length < 4) return null
        if (cleanQuestion.isBlank() || cleanAnswer.length < 2) return null
        if (cleanPin.isNotEmpty() && cleanPin.length !in 4..8) return null

        val pwdSalt = randomSaltB64()
        val pwdHash = sha256("$pwdSalt:$cleanPwd")

        val ansSalt = randomSaltB64()
        val ansHash = sha256("$ansSalt:$cleanAnswer")

        val recoveryCode = generateRecoveryCode()
        val codeSalt = randomSaltB64()
        val codeHash = sha256("$codeSalt:${normalizeRecoveryCode(recoveryCode)}")

        profilePrefs.edit()
            .putBoolean(KEY_ADMIN_REGISTERED, true)
            .putString(KEY_ADMIN_NAME, cleanName)
            .putString(KEY_ADMIN_USERNAME, cleanUser)
            .putString(KEY_ADMIN_PWD_SALT, pwdSalt)
            .putString(KEY_ADMIN_PWD_HASH, pwdHash)
            .putString(KEY_RECOVERY_QUESTION, cleanQuestion)
            .putString(KEY_RECOVERY_ANSWER_SALT, ansSalt)
            .putString(KEY_RECOVERY_ANSWER_HASH, ansHash)
            .putString(KEY_RECOVERY_CODE_SALT, codeSalt)
            .putString(KEY_RECOVERY_CODE_HASH, codeHash)
            .apply()

        if (cleanPin.isNotEmpty()) {
            pinManager.setPin(cleanPin)
            lockPrefs.edit().putBoolean(KEY_APP_LOCK_ENABLED, true).apply()
        }

        val bioAvailable = canUseBiometric() == BiometricAvailability.AVAILABLE
        lockPrefs.edit()
            .putBoolean(KEY_BIOMETRIC_ENABLED, enableBiometric && bioAvailable)
            .apply()

        return recoveryCode
    }

    fun saveAdminProfile(name: String, username: String, photoBase64: String?) {
        val cleanName = name.trim().ifBlank { "Admin" }
        val cleanUser = normalizeUsername(username).ifBlank { "admin" }
        profilePrefs.edit()
            .putString(KEY_ADMIN_NAME, cleanName)
            .putString(KEY_ADMIN_USERNAME, cleanUser)
            .putString(KEY_ADMIN_PHOTO_B64, photoBase64?.takeIf { it.isNotBlank() })
            .apply()
    }

    fun setLocalPassword(password: String): Boolean {
        val clean = password.trim()
        if (clean.length < 4) return false
        val saltB64 = randomSaltB64()
        val hash = sha256("$saltB64:$clean")
        profilePrefs.edit()
            .putBoolean(KEY_ADMIN_REGISTERED, true)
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

    fun verifyLoginCredentials(username: String, password: String): Boolean {
        val savedUser = getAdminProfile().username
        if (!normalizeUsername(username).equals(savedUser, ignoreCase = true)) return false
        return verifyLocalPassword(password)
    }

    // --- Offline Access Recovery ---

    fun getSecurityQuestion(): String? =
        profilePrefs.getString(KEY_RECOVERY_QUESTION, null)?.takeIf { it.isNotBlank() }

    fun hasSecurityQuestion(): Boolean = !getSecurityQuestion().isNullOrBlank() &&
        !profilePrefs.getString(KEY_RECOVERY_ANSWER_HASH, null).isNullOrBlank()

    fun hasRecoveryCode(): Boolean =
        !profilePrefs.getString(KEY_RECOVERY_CODE_HASH, null).isNullOrBlank()

    fun verifySecurityAnswer(answer: String): Boolean {
        val salt = profilePrefs.getString(KEY_RECOVERY_ANSWER_SALT, null) ?: return false
        val savedHash = profilePrefs.getString(KEY_RECOVERY_ANSWER_HASH, null) ?: return false
        val candidateHash = sha256("$salt:${answer.trim().lowercase()}")
        return MessageDigest.isEqual(savedHash.toByteArray(), candidateHash.toByteArray())
    }

    fun updateSecurityQuestion(question: String, answer: String): Boolean {
        val cleanQ = question.trim()
        val cleanA = answer.trim().lowercase()
        if (cleanQ.isBlank() || cleanA.length < 2) return false
        val ansSalt = randomSaltB64()
        val ansHash = sha256("$ansSalt:$cleanA")
        profilePrefs.edit()
            .putString(KEY_RECOVERY_QUESTION, cleanQ)
            .putString(KEY_RECOVERY_ANSWER_SALT, ansSalt)
            .putString(KEY_RECOVERY_ANSWER_HASH, ansHash)
            .apply()
        return true
    }

    fun verifyRecoveryCode(code: String): Boolean {
        val salt = profilePrefs.getString(KEY_RECOVERY_CODE_SALT, null) ?: return false
        val savedHash = profilePrefs.getString(KEY_RECOVERY_CODE_HASH, null) ?: return false
        val candidateHash = sha256("$salt:${normalizeRecoveryCode(code)}")
        return MessageDigest.isEqual(savedHash.toByteArray(), candidateHash.toByteArray())
    }

    fun regenerateRecoveryCode(): String {
        val recoveryCode = generateRecoveryCode()
        val codeSalt = randomSaltB64()
        val codeHash = sha256("$codeSalt:${normalizeRecoveryCode(recoveryCode)}")
        profilePrefs.edit()
            .putString(KEY_RECOVERY_CODE_SALT, codeSalt)
            .putString(KEY_RECOVERY_CODE_HASH, codeHash)
            .apply()
        return recoveryCode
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
        negativeText: String = "Gunakan Password / PIN",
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
                    onError("Biometrik tidak cocok. Silakan coba lagi atau gunakan Password/PIN.")
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeText)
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

    private fun normalizeUsername(raw: String): String =
        raw.trim().lowercase().replace(" ", "_")

    private fun normalizeRecoveryCode(raw: String): String =
        raw.trim().uppercase().replace("-", "").replace(" ", "")

    private fun generateRecoveryCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        fun chunk(len: Int): String = buildString {
            repeat(len) { append(chars[rnd.nextInt(chars.length)]) }
        }
        return "GATE-${chunk(4)}-${chunk(4)}"
    }

    private fun randomSaltB64(): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

        const val KEY_ADMIN_REGISTERED = "admin_registered"
        const val KEY_ADMIN_NAME = "admin_name"
        const val KEY_ADMIN_USERNAME = "admin_username"
        const val KEY_ADMIN_PHOTO_B64 = "admin_photo_b64"
        const val KEY_ADMIN_PWD_SALT = "admin_pwd_salt"
        const val KEY_ADMIN_PWD_HASH = "admin_pwd_hash"

        const val KEY_RECOVERY_QUESTION = "recovery_question"
        const val KEY_RECOVERY_ANSWER_SALT = "recovery_answer_salt"
        const val KEY_RECOVERY_ANSWER_HASH = "recovery_answer_hash"
        const val KEY_RECOVERY_CODE_SALT = "recovery_code_salt"
        const val KEY_RECOVERY_CODE_HASH = "recovery_code_hash"

        const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
        const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        const val KEY_WALLPAPER_REV = "home_wallpaper_rev"

        const val WALLPAPER_FILE_NAME = "gate_home_wallpaper.jpg"
        const val WALLPAPER_MAX_PX = 1280
    }
}
