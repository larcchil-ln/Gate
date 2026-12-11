package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.GateThemeColors

/** Warna kolom input modern: isi putih/surface, garis tipis lembut, fokus hijau emerald. */
@Composable
fun gateFieldColors(): TextFieldColors {
    val c = GateThemeColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = c.surface,
        unfocusedContainerColor = c.surface,
        disabledContainerColor = c.surface,
        focusedBorderColor = c.accentGreen,
        unfocusedBorderColor = c.outline.copy(alpha = if (c.isOledDark) 0.9f else 0.7f),
        focusedLabelColor = c.accentGreen,
        unfocusedLabelColor = c.textSecondary,
        cursorColor = c.accentGreen,
        focusedPlaceholderColor = c.textSecondary.copy(alpha = 0.7f),
        unfocusedPlaceholderColor = c.textSecondary.copy(alpha = 0.7f)
    )
}

/** OutlinedTextField dengan gaya GATE (sudut 14dp, warna modern). Parameter sama dengan bawaan. */
@Composable
fun GateOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = RoundedCornerShape(14.dp),
    colors: TextFieldColors = gateFieldColors()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = colors
    )
}

private fun Context.hasContactsPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) ==
        PackageManager.PERMISSION_GRANTED

/** Ambil HANYA nomornya (angka dan "+" di depan) dari kontak yang dipilih. */
private fun readPhoneNumber(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            null,
            null,
            null
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val raw = cursor.getString(0)?.trim().orEmpty()
            val cleaned = raw.filterIndexed { index, ch -> ch.isDigit() || (index == 0 && ch == '+') }
            cleaned.ifBlank { null }
        }
    } catch (_: Exception) {
        null
    }
}

/**
 * Pemilih nomor dari kontak HP. Izin READ_CONTACTS diminta dulu, lalu daftar kontak dibuka.
 * Nomor yang dipilih dikirim ke [onNumberPicked] (hanya nomornya). Mengembalikan fungsi `open()`.
 */
@Composable
fun rememberContactNumberPicker(onNumberPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val latestCallback by rememberUpdatedState(onNumberPicked)
    var showDenied by rememberSaveable { mutableStateOf(false) }

    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            readPhoneNumber(context, uri)?.let { latestCallback(it) }
        }
    }

    fun launchPicker() {
        try {
            pickLauncher.launch(
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            )
        } catch (_: Exception) {
            showDenied = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) launchPicker() else showDenied = true
    }

    if (showDenied) {
        AlertDialog(
            onDismissRequest = { showDenied = false },
            title = { Text("Izin kontak diperlukan") },
            text = {
                Text("Aplikasi memerlukan izin kontak untuk mengambil nomor dari daftar kontak HP. Aktifkan izin di Pengaturan aplikasi, lalu coba lagi.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showDenied = false
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    try { context.startActivity(intent) } catch (_: Exception) {}
                }) { Text("Buka Pengaturan") }
            },
            dismissButton = {
                TextButton(onClick = { showDenied = false }) { Text("Batal") }
            }
        )
    }

    return {
        if (context.hasContactsPermission()) {
            launchPicker()
        } else {
            try {
                permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            } catch (_: Exception) {
                showDenied = true
            }
        }
    }
}

/**
 * Kolom No. HP / WhatsApp dengan tombol ikon kontak di kanan. Tekan ikon untuk memilih
 * kontak HP; nomornya otomatis terisi ke kolom.
 */
@Composable
fun GatePhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null
) {
    val openContacts = rememberContactNumberPicker { number -> onValueChange(number) }
    GateOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        trailingIcon = {
            IconButton(onClick = openContacts) {
                Icon(
                    imageVector = Icons.Rounded.Contacts,
                    contentDescription = "Pilih dari kontak",
                    tint = GateThemeColors.current.accentGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        modifier = modifier
    )
}
