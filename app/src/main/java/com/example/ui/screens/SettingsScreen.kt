package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.model.GateBackupSnapshot
import com.example.ui.components.GateCard
import com.example.ui.components.GateEmeraldTopHeader
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestDark
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.util.BiometricAvailability
import com.example.util.FinanceExportHelper
import com.example.util.GateLocalSettingsManager
import com.example.util.GateThemeMode
import com.example.util.LocalAdminProfile
import com.example.util.PhotoEncodingHelper
import com.example.viewmodel.GateWorkspaceData
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ActiveSettingsDialog {
    THEME,
    WALLPAPER,
    APP_LOCK,
    ADMIN_PROFILE,
    BACKUP_RESTORE,
    ABOUT
}

@Composable
fun SettingsScreen(
    data: GateWorkspaceData,
    themeMode: GateThemeMode,
    adminProfile: LocalAdminProfile,
    customWallpaperBitmap: ImageBitmap?,
    appLockEnabled: Boolean,
    biometricEnabled: Boolean,
    settingsManager: GateLocalSettingsManager,
    onBack: () -> Unit,
    onThemeModeChange: (GateThemeMode) -> Unit,
    onWallpaperUpdated: () -> Unit,
    onAppLockStateChanged: (Boolean, Boolean) -> Unit,
    onAdminProfileUpdated: () -> Unit,
    onLockNow: () -> Unit,
    onBuildBackupSnapshot: suspend () -> Result<GateBackupSnapshot>,
    onRestoreBackupSnapshot: (GateBackupSnapshot, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = GateThemeColors.current

    var activeDialog by remember { mutableStateOf<ActiveSettingsDialog?>(null) }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val ok = settingsManager.saveHomeWallpaperFromUri(uri)
                if (ok) {
                    onWallpaperUpdated()
                    onShowMessage("Wallpaper beranda berhasil diperbarui.")
                } else {
                    onShowMessage("Gagal memuat foto wallpaper. Coba gambar lain.")
                }
            }
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val snapRes = onBuildBackupSnapshot()
                if (snapRes.isSuccess) {
                    val writeRes = FinanceExportHelper.exportBackupJson(context, uri, snapRes.getOrThrow())
                    onShowMessage(
                        if (writeRes.isSuccess) "Backup data GATE berhasil disimpan offline."
                        else writeRes.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan file backup."
                    )
                } else {
                    onShowMessage(snapRes.exceptionOrNull()?.localizedMessage ?: "Gagal menyiapkan data backup.")
                }
            }
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val parsed = FinanceExportHelper.parseBackupJson(context, uri)
                if (parsed.isSuccess) {
                    onRestoreBackupSnapshot(parsed.getOrThrow()) {
                        activeDialog = null
                    }
                } else {
                    onShowMessage(parsed.exceptionOrNull()?.localizedMessage ?: "File backup tidak valid.")
                }
            }
        }
    }

    val avatarBitmap = remember(adminProfile.photoBase64) {
        PhotoEncodingHelper.decodeBase64ToImageBitmap(adminProfile.photoBase64)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        GateEmeraldTopHeader(
            title = "Pengaturan",
            subtitle = "Tema, tampilan, keamanan & backup offline",
            badgeText = "Offline",
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = GateWhite
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Single Local Admin Summary Card
            item {
                GateCard(
                    onClick = { activeDialog = ActiveSettingsDialog.ADMIN_PROFILE },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_admin_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(colors.emeraldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap,
                                    contentDescription = "Foto Profil Admin",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = adminProfile.name.firstOrNull()?.uppercase() ?: "A",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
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
                                text = "@${adminProfile.username} • Pemilik Bengkel",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                color = colors.emeraldSoft,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = colors.accentGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Admin Tunggal • Lokal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.accentGreen
                                    )
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Ubah Profil Admin",
                            tint = colors.textSecondary
                        )
                    }
                }
            }

            // Main Settings List matching reference layout
            item {
                GateCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SettingsMenuRow(
                        icon = Icons.Outlined.Palette,
                        title = "Tema aplikasi",
                        subtitle = "Terang, gelap, otomatis",
                        trailingBadge = themeMode.label,
                        onClick = { activeDialog = ActiveSettingsDialog.THEME },
                        modifier = Modifier.testTag("settings_item_theme")
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        icon = Icons.Outlined.Image,
                        title = "Wallpaper beranda",
                        subtitle = "Ambil foto dari galeri HP",
                        trailingBadge = if (customWallpaperBitmap != null) "Kustom" else null,
                        onClick = { activeDialog = ActiveSettingsDialog.WALLPAPER },
                        modifier = Modifier.testTag("settings_item_wallpaper")
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        icon = Icons.Outlined.Lock,
                        title = "Kunci aplikasi",
                        subtitle = "PIN dan biometrik jika tersedia",
                        trailingBadge = if (appLockEnabled) "Aktif" else null,
                        onClick = { activeDialog = ActiveSettingsDialog.APP_LOCK },
                        modifier = Modifier.testTag("settings_item_lock")
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        icon = Icons.Outlined.Person,
                        title = "Profil Admin",
                        subtitle = "Nama, username, foto profil, password",
                        trailingBadge = null,
                        onClick = { activeDialog = ActiveSettingsDialog.ADMIN_PROFILE },
                        modifier = Modifier.testTag("settings_item_profile")
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        icon = Icons.Outlined.Storage,
                        title = "Backup & Restore",
                        subtitle = "Simpan dan pulihkan data secara offline",
                        trailingBadge = null,
                        onClick = { activeDialog = ActiveSettingsDialog.BACKUP_RESTORE },
                        modifier = Modifier.testTag("settings_item_backup")
                    )
                    SettingsRowDivider()
                    SettingsMenuRow(
                        icon = Icons.Outlined.Info,
                        title = "Tentang GATE",
                        subtitle = "Versi dan informasi aplikasi",
                        trailingBadge = "v${BuildConfig.VERSION_NAME}",
                        onClick = { activeDialog = ActiveSettingsDialog.ABOUT },
                        modifier = Modifier.testTag("settings_item_about")
                    )
                }
            }

            if (appLockEnabled || adminProfile.isRegistered) {
                item {
                    OutlinedButton(
                        onClick = onLockNow,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.accentGreen.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_lock_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.accentGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (adminProfile.isRegistered) "Keluar ke Layar Login" else "Kunci Aplikasi Sekarang",
                            color = colors.accentGreen,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "GATE 100% Offline • Tanpa Internet & Server",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Seluruh pengaturan & database tersimpan aman di perangkat ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }

    when (activeDialog) {
        ActiveSettingsDialog.THEME -> {
            ThemeSettingsDialog(
                currentMode = themeMode,
                onSelect = { selected ->
                    onThemeModeChange(selected)
                    activeDialog = null
                    onShowMessage("Tema diubah ke ${selected.label}.")
                },
                onDismiss = { activeDialog = null }
            )
        }

        ActiveSettingsDialog.WALLPAPER -> {
            WallpaperSettingsDialog(
                customWallpaperBitmap = customWallpaperBitmap,
                onPickFromGallery = {
                    wallpaperPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onResetDefault = {
                    settingsManager.resetHomeWallpaper()
                    onWallpaperUpdated()
                    onShowMessage("Wallpaper beranda dikembalikan ke foto default bengkel.")
                },
                onDismiss = { activeDialog = null }
            )
        }

        ActiveSettingsDialog.APP_LOCK -> {
            AppLockSettingsDialog(
                appLockEnabled = appLockEnabled,
                biometricEnabled = biometricEnabled,
                settingsManager = settingsManager,
                onSaved = { lockOn, bioOn, msg ->
                    onAppLockStateChanged(lockOn, bioOn)
                    onShowMessage(msg)
                    activeDialog = null
                },
                onDismiss = { activeDialog = null }
            )
        }

        ActiveSettingsDialog.ADMIN_PROFILE -> {
            AdminProfileEditorDialog(
                profile = adminProfile,
                settingsManager = settingsManager,
                onSaved = { msg ->
                    onAdminProfileUpdated()
                    onShowMessage(msg)
                    activeDialog = null
                },
                onDismiss = { activeDialog = null }
            )
        }

        ActiveSettingsDialog.BACKUP_RESTORE -> {
            BackupRestoreDialog(
                data = data,
                onExport = {
                    val dateStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                    backupExportLauncher.launch("GATE_Backup_$dateStamp.json")
                },
                onRestore = {
                    backupRestoreLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                },
                onDismiss = { activeDialog = null }
            )
        }

        ActiveSettingsDialog.ABOUT -> {
            AboutGateDialog(onDismiss = { activeDialog = null })
        }

        null -> Unit
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingBadge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = GateThemeColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accentGreen,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!trailingBadge.isNullOrBlank()) {
            Surface(
                color = colors.emeraldSoft,
                shape = RoundedCornerShape(99.dp)
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accentGreen,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    val colors = GateThemeColors.current
    HorizontalDivider(
        color = colors.outline.copy(alpha = 0.7f),
        thickness = 0.8.dp
    )
}

@Composable
private fun ThemeSettingsDialog(
    currentMode: GateThemeMode,
    onSelect: (GateThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = GateThemeColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Tema Aplikasi",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GateThemeMode.entries.forEach { mode ->
                    val selected = mode == currentMode
                    Surface(
                        onClick = { onSelect(mode) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) colors.emeraldSoft else colors.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accentGreen else colors.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_mode_${mode.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelect(mode) },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.accentGreen)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = colors.accentGreen)
            }
        }
    )
}

@Composable
private fun WallpaperSettingsDialog(
    customWallpaperBitmap: ImageBitmap?,
    onPickFromGallery: () -> Unit,
    onResetDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = GateThemeColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Wallpaper Beranda",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GateForestDark)
                ) {
                    if (customWallpaperBitmap != null) {
                        Image(
                            bitmap = customWallpaperBitmap,
                            contentDescription = "Preview wallpaper beranda",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_workshop_banner),
                            contentDescription = "Wallpaper default bengkel",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        color = GateCharcoal.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (customWallpaperBitmap != null) "Wallpaper Galeri Aktif" else "Foto Default Bengkel",
                            style = MaterialTheme.typography.labelSmall,
                            color = GateWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "Pilih foto dari galeri HP sebagai latar banner Beranda. Foto disimpan offline di perangkat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Button(
                    onClick = onPickFromGallery,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("wallpaper_pick_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pilih Foto dari Galeri", fontWeight = FontWeight.Bold)
                }

                if (customWallpaperBitmap != null) {
                    OutlinedButton(
                        onClick = onResetDefault,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wallpaper_reset_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.danger)
                        Spacer(Modifier.width(8.dp))
                        Text("Kembalikan Wallpaper Default", color = colors.danger)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Selesai", color = colors.accentGreen)
            }
        }
    )
}

@Composable
private fun AppLockSettingsDialog(
    appLockEnabled: Boolean,
    biometricEnabled: Boolean,
    settingsManager: GateLocalSettingsManager,
    onSaved: (Boolean, Boolean, String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = GateThemeColors.current
    val biometricAvailability = remember { settingsManager.canUseBiometric() }
    val hasExistingPin = remember { settingsManager.hasPin() }

    var lockToggle by remember { mutableStateOf(appLockEnabled) }
    var bioToggle by remember { mutableStateOf(biometricEnabled) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var showPinEditor by remember { mutableStateOf(!hasExistingPin) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Kunci Aplikasi",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aktifkan Kunci Aplikasi",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Minta PIN saat membuka GATE",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = lockToggle,
                            onCheckedChange = { checked ->
                                lockToggle = checked
                                if (checked && !hasExistingPin) {
                                    showPinEditor = true
                                }
                                if (!checked) {
                                    bioToggle = false
                                }
                                errorMsg = null
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GateCharcoal,
                                checkedTrackColor = GateEmerald
                            )
                        )
                    }
                }

                if (hasExistingPin) {
                    OutlinedButton(
                        onClick = { showPinEditor = !showPinEditor },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accentGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (showPinEditor) "Batal Ubah PIN" else "Ubah PIN Admin",
                            color = colors.accentGreen
                        )
                    }
                }

                if (showPinEditor) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            newPin = it.filter { ch -> ch.isDigit() }.take(8)
                            errorMsg = null
                        },
                        label = { Text(if (hasExistingPin) "PIN Baru (4–8 angka)" else "Buat PIN (4–8 angka)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentGreen,
                            unfocusedBorderColor = colors.outline,
                            focusedLabelColor = colors.accentGreen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = {
                            confirmPin = it.filter { ch -> ch.isDigit() }.take(8)
                            errorMsg = null
                        },
                        label = { Text("Ulangi PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentGreen,
                            unfocusedBorderColor = colors.outline,
                            focusedLabelColor = colors.accentGreen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = colors.accentGreen
                            )
                            Column {
                                Text(
                                    text = "Kunci Biometrik",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = biometricAvailability.statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        Switch(
                            checked = bioToggle && biometricAvailability == BiometricAvailability.AVAILABLE,
                            enabled = biometricAvailability == BiometricAvailability.AVAILABLE,
                            onCheckedChange = { bioToggle = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GateCharcoal,
                                checkedTrackColor = GateEmerald
                            )
                        )
                    }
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
                    val enteringNewPin = newPin.isNotBlank() || confirmPin.isNotBlank() || (lockToggle && !hasExistingPin)
                    if (enteringNewPin) {
                        if (newPin.length !in 4..8) {
                            errorMsg = "PIN harus terdiri dari 4–8 angka."
                            return@Button
                        }
                        if (newPin != confirmPin) {
                            errorMsg = "Konfirmasi PIN tidak cocok."
                            return@Button
                        }
                        if (!settingsManager.setPin(newPin)) {
                            errorMsg = "Gagal menyimpan PIN."
                            return@Button
                        }
                    }
                    val finalLock = lockToggle && settingsManager.hasPin()
                    val finalBio = bioToggle && biometricAvailability == BiometricAvailability.AVAILABLE
                    settingsManager.setAppLockEnabled(finalLock)
                    settingsManager.setBiometricEnabled(finalBio)
                    val msg = when {
                        finalLock && finalBio -> "Kunci PIN & Biometrik aktif."
                        finalLock -> "Kunci aplikasi PIN aktif."
                        finalBio -> "Login Biometrik diaktifkan."
                        else -> "Pengaturan kunci diperbarui."
                    }
                    onSaved(finalLock, finalBio, msg)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GateEmerald,
                    contentColor = GateCharcoal
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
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
private fun AdminProfileEditorDialog(
    profile: LocalAdminProfile,
    settingsManager: GateLocalSettingsManager,
    onSaved: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = GateThemeColors.current

    var name by remember { mutableStateOf(profile.name) }
    var username by remember { mutableStateOf(profile.username) }
    var photoBase64 by remember { mutableStateOf(profile.photoBase64) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val encoded = PhotoEncodingHelper.encodeUriToBase64(context, uri)
                if (encoded != null) {
                    photoBase64 = encoded
                } else {
                    errorMsg = "Gagal memproses foto profil."
                }
            }
        }
    }

    val avatarBitmap = remember(photoBase64) {
        PhotoEncodingHelper.decodeBase64ToImageBitmap(photoBase64)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Profil Admin Lokal",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = colors.emeraldSoft,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Hanya ada 1 akun Admin (pemilik bengkel) tersimpan secara lokal di HP ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.accentGreen,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(colors.emeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarBitmap != null) {
                            Image(
                                bitmap = avatarBitmap,
                                contentDescription = "Avatar Admin",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = name.trim().firstOrNull()?.uppercase() ?: "A",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentGreen
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Pilih Foto Profil", color = colors.accentGreen)
                        }
                        if (!photoBase64.isNullOrBlank()) {
                            Text(
                                text = "Hapus Foto",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.danger,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { photoBase64 = null }
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = null
                    },
                    label = { Text("Nama Akun (tampil di Beranda)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentGreen,
                        unfocusedBorderColor = colors.outline,
                        focusedLabelColor = colors.accentGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it.replace(" ", "_")
                        errorMsg = null
                    },
                    label = { Text("Username") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentGreen,
                        unfocusedBorderColor = colors.outline,
                        focusedLabelColor = colors.accentGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f))

                Text(
                    text = if (profile.hasPassword) "Ubah Password Lokal (Opsional)" else "Atur Password Lokal (Opsional)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMsg = null
                    },
                    label = { Text("Password Baru (min. 4 karakter)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentGreen,
                        unfocusedBorderColor = colors.outline,
                        focusedLabelColor = colors.accentGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (newPassword.isNotBlank()) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMsg = null
                        },
                        label = { Text("Ulangi Password Baru") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentGreen,
                            unfocusedBorderColor = colors.outline,
                            focusedLabelColor = colors.accentGreen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                var regeneratedCode by remember { mutableStateOf<String?>(null) }
                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f))
                Text(
                    text = "Pemulihan Akses Lokal",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                )
                OutlinedButton(
                    onClick = {
                        regeneratedCode = settingsManager.regenerateRecoveryCode()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = colors.accentGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buat Kode Pemulihan Baru", color = colors.accentGreen)
                }
                regeneratedCode?.let { code ->
                    Surface(
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Kode Pemulihan Baru (Simpan Baik-Baik):",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = code,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.accentGreen
                            )
                        }
                    }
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
                    val cleanName = name.trim()
                    if (cleanName.isBlank()) {
                        errorMsg = "Nama akun tidak boleh kosong."
                        return@Button
                    }
                    if (newPassword.isNotBlank()) {
                        if (newPassword.trim().length < 4) {
                            errorMsg = "Password lokal minimal 4 karakter."
                            return@Button
                        }
                        if (newPassword.trim() != confirmPassword.trim()) {
                            errorMsg = "Konfirmasi password tidak cocok."
                            return@Button
                        }
                        settingsManager.setLocalPassword(newPassword)
                    }
                    settingsManager.saveAdminProfile(cleanName, username, photoBase64)
                    onSaved("Profil Admin lokal berhasil diperbarui.")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GateEmerald,
                    contentColor = GateCharcoal
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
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
private fun BackupRestoreDialog(
    data: GateWorkspaceData,
    onExport: () -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = GateThemeColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Backup & Restore Offline",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Simpan seluruh database bengkel sebagai file .json di penyimpanan HP, atau pulihkan data dari file backup kapan saja tanpa internet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Data Tercakup:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "• ${data.workOrders.size} Order & ${data.progressReports.size} Laporan Progres",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "• ${data.materials.size} Stok Bahan & Alat",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "• ${data.workers.size} Pegawai & ${data.payrollEntries.size} Catatan Upah/Kasbon",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "• ${data.financeTransactions.size} Transaksi Keuangan",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Button(
                    onClick = onExport,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_backup_export_button")
                ) {
                    Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Backup ke HP (.json)", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRestore,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_backup_restore_button")
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = colors.accentGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Pulihkan Data dari File", color = colors.accentGreen)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun AboutGateDialog(onDismiss: () -> Unit) {
    val colors = GateThemeColors.current
    val features = remember {
        listOf(
            "Manajemen Order & Pemegang Proyek",
            "Survei Lapangan, Sketsa Ukuran Real-time & Multi Foto",
            "Stok Bahan & Peringatan Menipis",
            "Upah Pegawai, Borongan & Kasbon",
            "Keuangan, Arus Kas, Laba Rugi & Ekspor PDF/Excel",
            "Backup & Restore Offline + Kunci PIN/Biometrik"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = GateForestDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GateEmerald.copy(alpha = 0.45f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_splash_logo),
                        contentDescription = "Logo GATE",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(44.dp)
                            .padding(6.dp)
                    )
                }
                Column {
                    Text(
                        text = "GATE",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Management Folding Gate • v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentGreen
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Aplikasi manajemen bengkel & lapangan Folding Gate yang berjalan 100% offline tanpa memerlukan internet, server, atau login online.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Ringkasan Fitur:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    features.forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colors.accentGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = feat,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f))

                Surface(
                    color = colors.emeraldSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Dibuat oleh: oel",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.accentGreen
                        )
                        Text(
                            text = "Seluruh data dan pengaturan tersimpan secara lokal hanya di perangkat Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GateEmerald,
                    contentColor = GateCharcoal
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        }
    )
}
