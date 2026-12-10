package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.ui.components.GateCard
import com.example.ui.components.GatePillTab
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestDark
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.BiometricAvailability
import com.example.util.GateLocalSettingsManager
import com.example.util.GateRecoveryQuestions
import com.example.util.LocalAdminProfile
import com.example.util.PhotoEncodingHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AdminRegistrationScreen(
    settingsManager: GateLocalSettingsManager,
    onRegistrationComplete: (LocalAdminProfile) -> Unit
) {
    val colors = GateThemeColors.current
    val clipboard = LocalClipboardManager.current
    val biometricAvailability = remember { settingsManager.canUseBiometric() }
    val initialProfile = remember { settingsManager.getAdminProfile() }

    var fullName by rememberSaveable { mutableStateOf(if (initialProfile.name != "Admin") initialProfile.name else "") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var optionalPin by rememberSaveable { mutableStateOf("") }
    var selectedQuestion by rememberSaveable { mutableStateOf(GateRecoveryQuestions.defaults.first()) }
    var recoveryAnswer by rememberSaveable { mutableStateOf("") }
    var enableBiometric by rememberSaveable { mutableStateOf(biometricAvailability == BiometricAvailability.AVAILABLE) }

    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showConfirmPassword by rememberSaveable { mutableStateOf(false) }
    var showQuestionMenu by remember { mutableStateOf(false) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }

    var generatedRecoveryCode by rememberSaveable { mutableStateOf<String?>(null) }
    var copiedCode by remember { mutableStateOf(false) }

    val submitRegistration: () -> Unit = {
        val cleanName = fullName.trim()
        val cleanUser = username.trim().lowercase().replace(" ", "_")
        val cleanPwd = password.trim()
        val cleanConfirm = confirmPassword.trim()
        val cleanPin = optionalPin.trim()
        val cleanAns = recoveryAnswer.trim()

        when {
            cleanName.isBlank() -> errorMsg = "Nama lengkap wajib diisi."
            cleanUser.length < 3 -> errorMsg = "Username minimal 3 karakter."
            cleanPwd.length < 4 -> errorMsg = "Password minimal 4 karakter."
            cleanPwd != cleanConfirm -> errorMsg = "Konfirmasi password tidak cocok."
            cleanPin.isNotEmpty() && cleanPin.length !in 4..8 ->
                errorMsg = "PIN keamanan opsional harus 4–8 angka."
            cleanAns.length < 2 ->
                errorMsg = "Isi jawaban pemulihan (min. 2 karakter) untuk jaga-jaga jika lupa password."
            else -> {
                val code = settingsManager.registerFirstAdmin(
                    fullName = cleanName,
                    username = cleanUser,
                    password = cleanPwd,
                    optionalPin = cleanPin.ifBlank { null },
                    securityQuestion = selectedQuestion,
                    securityAnswer = cleanAns,
                    enableBiometric = enableBiometric
                )
                if (code != null) {
                    errorMsg = null
                    generatedRecoveryCode = code
                } else {
                    errorMsg = "Gagal menyimpan akun Admin. Periksa kembali isian Anda."
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GateForestDark, GateForestMid, colors.background, colors.background)
                )
            )
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Brand
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = GateForestDark.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GateEmerald.copy(alpha = 0.5f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_splash_logo),
                        contentDescription = "Logo GATE",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(52.dp)
                            .padding(8.dp)
                    )
                }
                Column {
                    Text(
                        text = "Registrasi Admin Pertama",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GateWhite
                    )
                    Text(
                        text = "Satu akun Admin utama • 100% tersimpan lokal",
                        style = MaterialTheme.typography.bodySmall,
                        color = GateWhite.copy(alpha = 0.84f)
                    )
                }
            }

            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = colors.accentGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Hanya dibuat sekali saat instalasi pertama. Akun ini memiliki akses penuh ke seluruh fitur GATE.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textPrimary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            errorMsg = null
                        },
                        label = { Text("Nama Lengkap") },
                        placeholder = { Text("Contoh: Budi Santoso") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = colors.accentGreen)
                        },
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_name_input")
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it.replace(" ", "_")
                            errorMsg = null
                        },
                        label = { Text("Username") },
                        placeholder = { Text("Contoh: admin_bengkel") },
                        leadingIcon = {
                            Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = colors.accentGreen)
                        },
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_username_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMsg = null
                        },
                        label = { Text("Password (min. 4 karakter)") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.accentGreen)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPassword) "Sembunyikan password" else "Tampilkan password",
                                    tint = colors.textSecondary
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_password_input")
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMsg = null
                        },
                        label = { Text("Konfirmasi Password") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.accentGreen)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                Icon(
                                    imageVector = if (showConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showConfirmPassword) "Sembunyikan konfirmasi" else "Tampilkan konfirmasi",
                                    tint = colors.textSecondary
                                )
                            }
                        },
                        visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_confirm_password_input")
                    )

                    OutlinedTextField(
                        value = optionalPin,
                        onValueChange = {
                            optionalPin = it.filter { ch -> ch.isDigit() }.take(8)
                            errorMsg = null
                        },
                        label = { Text("PIN Keamanan Opsional (4–8 angka)") },
                        placeholder = { Text("Kosongkan jika belum perlu PIN") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Pin, contentDescription = null, tint = colors.accentGreen)
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_pin_input")
                    )

                    HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))

                    Text(
                        text = "Pemulihan Akses Lokal (Jika Lupa Password)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { showQuestionMenu = true },
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.HelpOutline,
                                        contentDescription = null,
                                        tint = colors.accentGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = selectedQuestion,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Pilih pertanyaan pemulihan",
                                    tint = colors.textSecondary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showQuestionMenu,
                            onDismissRequest = { showQuestionMenu = false }
                        ) {
                            GateRecoveryQuestions.defaults.forEach { q ->
                                DropdownMenuItem(
                                    text = { Text(q, style = MaterialTheme.typography.bodySmall) },
                                    onClick = {
                                        selectedQuestion = q
                                        showQuestionMenu = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = recoveryAnswer,
                        onValueChange = {
                            recoveryAnswer = it
                            errorMsg = null
                        },
                        label = { Text("Jawaban Pertanyaan Pemulihan") },
                        placeholder = { Text("Tulis jawaban singkat yang mudah diingat") },
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_recovery_answer_input")
                    )

                    if (biometricAvailability == BiometricAvailability.AVAILABLE) {
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = null,
                                        tint = colors.accentGreen
                                    )
                                    Column {
                                        Text(
                                            text = "Aktifkan Login Biometrik",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "Masuk cepat dengan sidik jari / wajah",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = enableBiometric,
                                    onCheckedChange = { enableBiometric = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = GateCharcoal,
                                        checkedTrackColor = GateEmerald
                                    )
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = !errorMsg.isNullOrBlank()) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.dangerText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = submitRegistration,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GateEmerald,
                            contentColor = GateCharcoal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("reg_submit_button")
                    ) {
                        Text(
                            text = "Simpan & Buat Admin Utama",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }

    // One-time Recovery Code Confirmation Dialog after Registration
    generatedRecoveryCode?.let { recoveryCode ->
        AlertDialog(
            onDismissRequest = {},
            containerColor = colors.surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = colors.accentGreen
                    )
                    Text(
                        text = "Simpan Kode Pemulihan",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Akun Admin berhasil dibuat secara offline. Simpan kode cadangan ini untuk memulihkan akses jika sewaktu-waktu lupa password atau PIN:",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Surface(
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.accentGreen.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = recoveryCode,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.accentGreen
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(recoveryCode))
                                    copiedCode = true
                                }
                            ) {
                                Icon(
                                    imageVector = if (copiedCode) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                    contentDescription = "Salin kode pemulihan",
                                    tint = colors.accentGreen
                                )
                            }
                        }
                    }
                    if (copiedCode) {
                        Text(
                            text = "Kode pemulihan disalin ke clipboard.",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accentGreen
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        generatedRecoveryCode = null
                        onRegistrationComplete(settingsManager.getAdminProfile())
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("reg_recovery_continue_button")
                ) {
                    Text("Lanjut ke Login", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

private enum class LoginSubmitPhase {
    IDLE,
    VERIFYING,
    SUCCESS
}

@Composable
fun GateLoginScreen(
    adminProfile: LocalAdminProfile,
    biometricEnabled: Boolean,
    settingsManager: GateLocalSettingsManager,
    onLoginSuccess: (String) -> Unit,
    onProfileUpdated: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findAuthFragmentActivity() }
    val scope = rememberCoroutineScope()
    val colors = GateThemeColors.current

    val hasPin = remember(adminProfile) { settingsManager.hasPin() }
    val bioAvailable = remember { settingsManager.canUseBiometric() == BiometricAvailability.AVAILABLE }
    val canBiometricLogin = biometricEnabled && bioAvailable && activity != null

    var usePinMode by rememberSaveable { mutableStateOf(false) }
    var usernameInput by rememberSaveable { mutableStateOf(adminProfile.username) }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var pinInput by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }
    var submitPhase by remember { mutableStateOf(LoginSubmitPhase.IDLE) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var autoBioTriggered by rememberSaveable { mutableStateOf(false) }

    val completeLoginAnimation: () -> Unit = {
        scope.launch {
            submitPhase = LoginSubmitPhase.SUCCESS
            delay(520L)
            onLoginSuccess("Selamat datang kembali, ${adminProfile.name}!")
        }
    }

    val triggerBiometric: () -> Unit = {
        if (activity != null && canBiometricLogin && submitPhase == LoginSubmitPhase.IDLE) {
            settingsManager.authenticateWithBiometric(
                activity = activity,
                title = "Masuk ke GATE",
                subtitle = "Verifikasi biometrik untuk ${adminProfile.name}",
                negativeText = if (usePinMode) "Gunakan PIN" else "Gunakan Password",
                onSuccess = {
                    errorMsg = null
                    completeLoginAnimation()
                },
                onError = { msg -> errorMsg = msg }
            )
        }
    }

    LaunchedEffect(canBiometricLogin) {
        if (canBiometricLogin && !autoBioTriggered) {
            autoBioTriggered = true
            triggerBiometric()
        }
    }

    val submitLogin: () -> Unit = {
        if (submitPhase == LoginSubmitPhase.IDLE) {
            scope.launch {
                submitPhase = LoginSubmitPhase.VERIFYING
                delay(220L)
                val valid = if (usePinMode) {
                    settingsManager.verifyPin(pinInput)
                } else {
                    settingsManager.verifyLoginCredentials(usernameInput, passwordInput)
                }
                if (valid) {
                    errorMsg = null
                    completeLoginAnimation()
                } else {
                    submitPhase = LoginSubmitPhase.IDLE
                    errorMsg = if (usePinMode) {
                        "PIN salah. Periksa kembali PIN Admin Anda."
                    } else {
                        "Username atau password salah."
                    }
                }
            }
        }
    }

    val buttonScale by animateFloatAsState(
        targetValue = when (submitPhase) {
            LoginSubmitPhase.IDLE -> 1f
            LoginSubmitPhase.VERIFYING -> 0.98f
            LoginSubmitPhase.SUCCESS -> 1.02f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "login_button_scale"
    )

    val avatarBitmap = remember(adminProfile.photoBase64) {
        PhotoEncodingHelper.decodeBase64ToImageBitmap(adminProfile.photoBase64)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GateForestDark, GateForestMid, colors.background, colors.background)
                )
            )
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Logo & Title Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = GateForestDark.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, GateEmerald.copy(alpha = 0.5f)),
                    shadowElevation = 10.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_splash_logo),
                        contentDescription = "Logo GATE",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(68.dp)
                            .padding(11.dp)
                    )
                }

                Text(
                    text = buildAnnotatedString {
                        append("Masuk ke GATE")
                        withStyle(SpanStyle(color = GateEmerald)) {
                            append(".")
                        }
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = GateWhite
                )
                Text(
                    text = "Management Folding Gate • 100% Offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = GateWhite.copy(alpha = 0.82f)
                )
            }

            // Main Login Card
            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Single Admin Identity Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(colors.emeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap,
                                    contentDescription = "Foto Admin",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = adminProfile.name.firstOrNull()?.uppercase() ?: "A",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.accentGreen
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = adminProfile.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@${adminProfile.username} • Admin Utama",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = colors.emeraldSoft,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = "Offline",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentGreen,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Auth Method Tabs: Password vs PIN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GatePillTab(
                            label = "Username & Password",
                            selected = !usePinMode,
                            onClick = {
                                usePinMode = false
                                errorMsg = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("login_tab_password")
                        )
                        GatePillTab(
                            label = "Login PIN",
                            selected = usePinMode,
                            onClick = {
                                usePinMode = true
                                errorMsg = null
                            },
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("login_tab_pin")
                        )
                    }

                    AnimatedContent(
                        targetState = usePinMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "login_mode_switch"
                    ) { pinMode ->
                        if (!pinMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = {
                                        usernameInput = it.replace(" ", "_")
                                        errorMsg = null
                                    },
                                    label = { Text("Username") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.AlternateEmail,
                                            contentDescription = null,
                                            tint = colors.accentGreen
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    colors = authFieldColors(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_username_input")
                                )

                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = {
                                        passwordInput = it
                                        errorMsg = null
                                    },
                                    label = { Text("Password") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = colors.accentGreen
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { showPassword = !showPassword },
                                            modifier = Modifier.testTag("login_toggle_password")
                                        ) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (showPassword) "Sembunyikan password" else "Tampilkan password",
                                                tint = colors.textSecondary
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                                    colors = authFieldColors(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_password_input")
                                )
                            }
                        } else {
                            if (hasPin) {
                                OutlinedTextField(
                                    value = pinInput,
                                    onValueChange = {
                                        pinInput = it.filter { ch -> ch.isDigit() }.take(8)
                                        errorMsg = null
                                    },
                                    label = { Text("Masukkan PIN Admin (4–8 angka)") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.Pin,
                                            contentDescription = null,
                                            tint = colors.accentGreen
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (showPassword) "Sembunyikan PIN" else "Tampilkan PIN",
                                                tint = colors.textSecondary
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.NumberPassword,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                                    colors = authFieldColors(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_pin_input")
                                )
                            } else {
                                Surface(
                                    color = colors.surfaceVariant,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, colors.outline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "PIN keamanan belum diatur. Masuk dengan Password lalu aktifkan PIN di Pengaturan -> Kunci aplikasi, atau atur melalui Pemulihan Akses.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = !errorMsg.isNullOrBlank()) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.dangerText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Animated Submit Button
                    val canSubmit = if (usePinMode) hasPin && pinInput.length >= 4
                    else usernameInput.trim().isNotBlank() && passwordInput.isNotBlank()

                    Button(
                        onClick = submitLogin,
                        enabled = canSubmit && submitPhase == LoginSubmitPhase.IDLE,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GateEmerald,
                            contentColor = GateCharcoal,
                            disabledContainerColor = GateEmerald.copy(alpha = 0.42f),
                            disabledContentColor = GateCharcoal.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .scale(buttonScale)
                            .testTag("login_submit_button")
                    ) {
                        AnimatedContent(
                            targetState = submitPhase,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "login_btn_state"
                        ) { phase ->
                            when (phase) {
                                LoginSubmitPhase.IDLE -> Text(
                                    text = "Masuk",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )

                                LoginSubmitPhase.VERIFYING -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = GateCharcoal,
                                        strokeWidth = 2.2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Memeriksa...",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                LoginSubmitPhase.SUCCESS -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Selamat Datang, ${adminProfile.name}!",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (canBiometricLogin) {
                        OutlinedButton(
                            onClick = triggerBiometric,
                            enabled = submitPhase == LoginSubmitPhase.IDLE,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.accentGreen.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("login_biometric_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = colors.accentGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Masuk dengan Biometrik",
                                color = colors.accentGreen,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = { showRecoveryDialog = true },
                            modifier = Modifier.testTag("login_forgot_access_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = colors.accentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Lupa Password atau PIN?",
                                color = colors.accentGreen,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        LocalAccessRecoveryDialog(
            settingsManager = settingsManager,
            activity = activity,
            canBiometric = canBiometricLogin,
            onDismiss = { showRecoveryDialog = false },
            onRecoveryResetDone = { msg ->
                showRecoveryDialog = false
                onProfileUpdated()
                passwordInput = ""
                pinInput = ""
                errorMsg = null
                onLoginSuccess(msg)
            }
        )
    }
}

@Composable
private fun LocalAccessRecoveryDialog(
    settingsManager: GateLocalSettingsManager,
    activity: FragmentActivity?,
    canBiometric: Boolean,
    onDismiss: () -> Unit,
    onRecoveryResetDone: (String) -> Unit
) {
    val colors = GateThemeColors.current
    val hasQuestion = remember { settingsManager.hasSecurityQuestion() }
    val questionText = remember { settingsManager.getSecurityQuestion().orEmpty() }
    val hasCode = remember { settingsManager.hasRecoveryCode() }

    // 0 = security question, 1 = recovery code
    var methodTab by remember { mutableIntStateOf(if (hasQuestion) 0 else 1) }
    var answerInput by remember { mutableStateOf("") }
    var codeInput by remember { mutableStateOf("") }
    var isVerified by remember { mutableStateOf(false) }

    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var showNewPwd by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = if (!isVerified) "Pemulihan Akses Lokal" else "Buat Akses Baru",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isVerified) {
                    Text(
                        text = "Verifikasi identitas Admin secara offline menggunakan pertanyaan keamanan, kode pemulihan, atau biometrik perangkat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )

                    if (hasQuestion && hasCode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GatePillTab(
                                label = "Pertanyaan",
                                selected = methodTab == 0,
                                onClick = {
                                    methodTab = 0
                                    errorMsg = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                            GatePillTab(
                                label = "Kode Pemulihan",
                                selected = methodTab == 1,
                                onClick = {
                                    methodTab = 1
                                    errorMsg = null
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (methodTab == 0 && hasQuestion) {
                        Surface(
                            color = colors.emeraldSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = questionText,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        OutlinedTextField(
                            value = answerInput,
                            onValueChange = {
                                answerInput = it
                                errorMsg = null
                            },
                            label = { Text("Jawaban Pemulihan") },
                            singleLine = true,
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (hasCode) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = {
                                codeInput = it.uppercase()
                                errorMsg = null
                            },
                            label = { Text("Kode Pemulihan (GATE-XXXX-XXXX)") },
                            singleLine = true,
                            colors = authFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = "Metode pertanyaan/kode belum tersedia. Gunakan biometrik jika aktif.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }

                    if (canBiometric && activity != null) {
                        OutlinedButton(
                            onClick = {
                                settingsManager.authenticateWithBiometric(
                                    activity = activity,
                                    title = "Pemulihan Akses GATE",
                                    subtitle = "Verifikasi biometrik pemilik perangkat",
                                    negativeText = "Batal",
                                    onSuccess = {
                                        isVerified = true
                                        errorMsg = null
                                    },
                                    onError = { msg -> errorMsg = msg }
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = colors.accentGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("Verifikasi via Biometrik", color = colors.accentGreen)
                        }
                    }
                } else {
                    Text(
                        text = "Verifikasi berhasil. Silakan atur password baru dan PIN baru (opsional).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.accentGreen
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            errorMsg = null
                        },
                        label = { Text("Password Baru (min. 4 karakter)") },
                        trailingIcon = {
                            IconButton(onClick = { showNewPwd = !showNewPwd }) {
                                Icon(
                                    imageVector = if (showNewPwd) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Tampilkan password",
                                    tint = colors.textSecondary
                                )
                            }
                        },
                        visualTransformation = if (showNewPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = authFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = confirmNewPassword,
                        onValueChange = {
                            confirmNewPassword = it
                            errorMsg = null
                        },
                        label = { Text("Konfirmasi Password Baru") },
                        visualTransformation = if (showNewPwd) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = authFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            newPin = it.filter { ch -> ch.isDigit() }.take(8)
                            errorMsg = null
                        },
                        label = { Text("PIN Baru Opsional (4–8 angka)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = authFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.dangerText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isVerified) {
                        val verified = if (methodTab == 0 && hasQuestion) {
                            settingsManager.verifySecurityAnswer(answerInput)
                        } else {
                            settingsManager.verifyRecoveryCode(codeInput)
                        }
                        if (verified) {
                            isVerified = true
                            errorMsg = null
                        } else {
                            errorMsg = if (methodTab == 0) {
                                "Jawaban keamanan tidak cocok."
                            } else {
                                "Kode pemulihan tidak cocok."
                            }
                        }
                    } else {
                        val pwd = newPassword.trim()
                        val confirm = confirmNewPassword.trim()
                        val pin = newPin.trim()
                        when {
                            pwd.length < 4 -> errorMsg = "Password baru minimal 4 karakter."
                            pwd != confirm -> errorMsg = "Konfirmasi password tidak cocok."
                            pin.isNotEmpty() && pin.length !in 4..8 ->
                                errorMsg = "PIN harus 4–8 angka."
                            else -> {
                                settingsManager.setLocalPassword(pwd)
                                if (pin.isNotEmpty()) {
                                    settingsManager.setPin(pin)
                                    settingsManager.setAppLockEnabled(true)
                                }
                                onRecoveryResetDone("Akses berhasil dipulihkan. Selamat datang kembali!")
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GateEmerald,
                    contentColor = GateCharcoal
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (!isVerified) "Verifikasi" else "Simpan & Masuk",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GateThemeColors.current.accentGreen,
    unfocusedBorderColor = GateThemeColors.current.outline,
    focusedLabelColor = GateThemeColors.current.accentGreen,
    cursorColor = GateThemeColors.current.accentGreen
)

private tailrec fun Context.findAuthFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findAuthFragmentActivity()
    else -> null
}
