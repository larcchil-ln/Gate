package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.ui.components.GateCard
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestDark
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.util.GateLocalSettingsManager
import com.example.util.LocalAdminProfile
import com.example.util.PhotoEncodingHelper

@Composable
fun AppLockScreen(
    adminProfile: LocalAdminProfile,
    biometricEnabled: Boolean,
    settingsManager: GateLocalSettingsManager,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val colors = GateThemeColors.current

    var usePasswordMode by rememberSaveable { mutableStateOf(false) }
    var secretInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var biometricPromptTriggered by rememberSaveable { mutableStateOf(false) }

    val triggerBiometric: () -> Unit = {
        if (activity != null && biometricEnabled) {
            settingsManager.authenticateWithBiometric(
                activity = activity,
                title = "Buka Kunci GATE",
                subtitle = "Verifikasi biometrik Admin ${adminProfile.name}",
                onSuccess = onUnlocked,
                onError = { msg -> errorMessage = msg }
            )
        }
    }

    LaunchedEffect(biometricEnabled, activity) {
        if (biometricEnabled && activity != null && !biometricPromptTriggered) {
            biometricPromptTriggered = true
            triggerBiometric()
        }
    }

    val attemptUnlock: () -> Unit = {
        val candidate = secretInput.trim()
        val ok = if (usePasswordMode && adminProfile.hasPassword) {
            settingsManager.verifyLocalPassword(candidate)
        } else {
            settingsManager.verifyPin(candidate)
        }
        if (ok) {
            errorMessage = null
            onUnlocked()
        } else {
            errorMessage = if (usePasswordMode) {
                "Password Admin salah. Silakan coba lagi."
            } else {
                "PIN salah. Masukkan PIN Admin yang benar."
            }
        }
    }

    val avatarBitmap = remember(adminProfile.photoBase64) {
        PhotoEncodingHelper.decodeBase64ToImageBitmap(adminProfile.photoBase64)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GateForestDark, GateForestMid, colors.background)
                )
            )
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                color = GateForestDark.copy(alpha = 0.9f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GateWhite.copy(alpha = 0.22f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_splash_logo),
                    contentDescription = "Logo GATE",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(64.dp)
                        .padding(10.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "GATE Terkunci",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = GateWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Management Folding Gate • Offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = GateWhite.copy(alpha = 0.8f)
                )
            }

            GateCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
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
                                color = colors.textPrimary
                            )
                            Text(
                                text = "@${adminProfile.username} • Admin Tunggal",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.accentGreen
                        )
                    }

                    OutlinedTextField(
                        value = secretInput,
                        onValueChange = { next ->
                            secretInput = if (!usePasswordMode) {
                                next.filter { it.isDigit() }.take(8)
                            } else {
                                next
                            }
                            errorMessage = null
                        },
                        label = {
                            Text(if (usePasswordMode) "Password Admin" else "PIN Admin (4–8 angka)")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (usePasswordMode) Icons.Rounded.Password else Icons.Rounded.Pin,
                                contentDescription = null,
                                tint = colors.accentGreen
                            )
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (usePasswordMode) KeyboardType.Password else KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { attemptUnlock() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentGreen,
                            unfocusedBorderColor = colors.outline,
                            focusedLabelColor = colors.accentGreen,
                            cursorColor = colors.accentGreen
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_lock_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.dangerText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = attemptUnlock,
                        enabled = secretInput.trim().length >= 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GateEmerald,
                            contentColor = GateCharcoal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("app_lock_unlock_button")
                    ) {
                        Text(
                            text = "Buka Aplikasi",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    if (biometricEnabled && activity != null) {
                        OutlinedButton(
                            onClick = triggerBiometric,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.accentGreen.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("app_lock_biometric_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = colors.accentGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Gunakan Biometrik",
                                color = colors.accentGreen,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (adminProfile.hasPassword) {
                        TextButton(
                            onClick = {
                                usePasswordMode = !usePasswordMode
                                secretInput = ""
                                errorMessage = null
                            }
                        ) {
                            Text(
                                text = if (usePasswordMode) "Kembali ke PIN" else "Buka dengan Password Lokal",
                                color = colors.accentGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}
