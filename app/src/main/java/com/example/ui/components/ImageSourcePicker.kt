package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

private enum class PendingSource { CAMERA, GALLERY }

private fun galleryPermission(): String =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
    else Manifest.permission.READ_EXTERNAL_STORAGE

private fun Context.hasPermission(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private fun createCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    val file = File.createTempFile("gate_${System.currentTimeMillis()}_", ".jpg", dir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

/**
 * Pemilih foto dengan dua sumber (Kamera / Galeri). Izin diminta DULU sebelum kamera
 * atau galeri dibuka. Mengembalikan fungsi `open()` yang dipanggil dari tombol.
 *
 * @param maxItems 1 = pilih satu foto; >1 = boleh pilih beberapa foto dari galeri.
 */
@Composable
fun rememberImageSourcePicker(
    maxItems: Int = 1,
    onImagesPicked: (List<Uri>) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val latestCallback by rememberUpdatedState(onImagesPicked)

    var showChooser by rememberSaveable { mutableStateOf(false) }
    var deniedSource by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraUri by rememberSaveable { mutableStateOf<String?>(null) }

    val singleGallery = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) latestCallback(listOf(uri))
    }

    // PickMultipleVisualMedia mensyaratkan maxItems > 1
    val multiGallery = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems.coerceAtLeast(2))
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) latestCallback(uris)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val uriString = pendingCameraUri
        pendingCameraUri = null
        if (success && uriString != null) latestCallback(listOf(Uri.parse(uriString)))
    }

    fun launchGallery() {
        val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        try {
            if (maxItems > 1) multiGallery.launch(request) else singleGallery.launch(request)
        } catch (_: Exception) {
            deniedSource = PendingSource.GALLERY.name
        }
    }

    fun launchCamera() {
        try {
            val uri = createCameraUri(context)
            pendingCameraUri = uri.toString()
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            pendingCameraUri = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) launchCamera() else deniedSource = PendingSource.CAMERA.name
    }

    val galleryPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) launchGallery() else deniedSource = PendingSource.GALLERY.name
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            title = { Text("Pilih Sumber Foto") },
            text = { Text("Ambil foto langsung dengan kamera atau pilih dari galeri HP.") },
            confirmButton = {
                TextButton(onClick = {
                    showChooser = false
                    if (context.hasPermission(Manifest.permission.CAMERA)) launchCamera()
                    else try {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    } catch (_: Exception) {
                        deniedSource = PendingSource.CAMERA.name
                    }
                }) { Text("Kamera") }
            },
            dismissButton = {
                Row2Buttons(
                    onGallery = {
                        showChooser = false
                        val perm = galleryPermission()
                        if (context.hasPermission(perm)) launchGallery()
                        else try {
                            galleryPermissionLauncher.launch(perm)
                        } catch (_: Exception) {
                            launchGallery()
                        }
                    },
                    onCancel = { showChooser = false }
                )
            }
        )
    }

    deniedSource?.let { source ->
        val label = if (source == PendingSource.CAMERA.name) "kamera" else "galeri"
        AlertDialog(
            onDismissRequest = { deniedSource = null },
            title = { Text("Izin $label diperlukan") },
            text = {
                Text("Aplikasi memerlukan izin $label untuk menambahkan foto. Aktifkan izin di Pengaturan aplikasi, lalu coba lagi.")
            },
            confirmButton = {
                TextButton(onClick = {
                    deniedSource = null
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }) { Text("Buka Pengaturan") }
            },
            dismissButton = {
                TextButton(onClick = { deniedSource = null }) { Text("Batal") }
            }
        )
    }

    return { showChooser = true }
}

@Composable
private fun Row2Buttons(onGallery: () -> Unit, onCancel: () -> Unit) {
    androidx.compose.foundation.layout.Row {
        TextButton(onClick = onGallery) { Text("Galeri") }
        TextButton(onClick = onCancel) { Text("Batal") }
    }
}
