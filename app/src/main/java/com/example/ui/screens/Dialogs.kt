package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.model.OrderStage
import com.example.model.PayScheme
import com.example.model.PayrollEntry
import com.example.model.PayrollEntryType
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.model.WorkerRole
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.theme.GateThemeColors
import com.example.util.FormatUtils
import com.example.util.PhotoEncodingHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateEditOrderDialog(
    initialOrder: WorkOrder? = null,
    workers: List<Worker>,
    onDismiss: () -> Unit,
    onSave: (WorkOrder) -> Unit
) {
    var orderCode by remember { mutableStateOf(initialOrder?.orderCode ?: "") }
    var customerName by remember { mutableStateOf(initialOrder?.customerName ?: "") }
    var customerPhone by remember { mutableStateOf(initialOrder?.customerPhone ?: "") }
    var address by remember { mutableStateOf(initialOrder?.address ?: "") }
    var targetDate by remember { mutableStateOf(initialOrder?.targetDate ?: FormatUtils.formatTodayLabel()) }
    var stage by remember { mutableStateOf(initialOrder?.stageEnum ?: OrderStage.SURVEI) }
    var selectedWorkerId by remember { mutableStateOf(initialOrder?.assigneeId ?: workers.firstOrNull()?.id.orEmpty()) }
    var widthText by remember { mutableStateOf(if ((initialOrder?.widthCm ?: 0.0) > 0) initialOrder!!.widthCm.toString() else "") }
    var heightText by remember { mutableStateOf(if ((initialOrder?.heightCm ?: 0.0) > 0) initialOrder!!.heightCm.toString() else "") }
    var gateModel by remember { mutableStateOf(initialOrder?.gateModel ?: "Super 0.8mm") }
    var railType by remember { mutableStateOf(initialOrder?.railType ?: "Rel Tanam") }
    var openingSide by remember { mutableStateOf(initialOrder?.openingSide ?: "Tengah (2 Arah)") }
    var surveyNotes by remember { mutableStateOf(initialOrder?.surveyNotes ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialOrder == null) "Order Folding Gate Baru" else "Edit Order ${initialOrder.orderCode}")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it; errorText = null },
                    label = { Text("Nama Pelanggan / Proyek *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("order_customer_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = orderCode,
                        onValueChange = { orderCode = it },
                        label = { Text("Kode (opsional)") },
                        placeholder = { Text("FG-205") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetDate,
                        onValueChange = { targetDate = it },
                        label = { Text("Target") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; errorText = null },
                    label = { Text("Alamat Pemasangan / Survei *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("order_address_input")
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("No. HP / WhatsApp Pelanggan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tahap Kerja", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OrderStage.entries.forEach { item ->
                        FilterChip(
                            selected = stage == item,
                            onClick = { stage = item },
                            label = { Text(item.shortLabel) }
                        )
                    }
                }

                if (workers.isNotEmpty()) {
                    Text("Pegawai Bertugas", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        workers.forEach { worker ->
                            FilterChip(
                                selected = selectedWorkerId == worker.id,
                                onClick = { selectedWorkerId = worker.id },
                                label = { Text(worker.name) }
                            )
                        }
                    }
                }

                Text("Ukuran Awal (cm)", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widthText,
                        onValueChange = { widthText = it },
                        label = { Text("Lebar (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Tinggi (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = gateModel,
                    onValueChange = { gateModel = it },
                    label = { Text("Model & Ketebalan Daun") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = railType,
                        onValueChange = { railType = it },
                        label = { Text("Jenis Rel") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = openingSide,
                        onValueChange = { openingSide = it },
                        label = { Text("Arah Buka") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = surveyNotes,
                    onValueChange = { surveyNotes = it },
                    label = { Text("Catatan Lapangan / Bengkel") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customerName.isBlank() || address.isBlank()) {
                        errorText = "Nama pelanggan dan alamat wajib diisi."
                        return@Button
                    }
                    val chosenWorker = workers.firstOrNull { it.id == selectedWorkerId }
                    val w = widthText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val h = heightText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    onSave(
                        (initialOrder ?: WorkOrder()).copy(
                            orderCode = orderCode.trim(),
                            customerName = customerName.trim(),
                            customerPhone = customerPhone.trim(),
                            address = address.trim(),
                            stage = stage.name,
                            assigneeId = chosenWorker?.id ?: "",
                            assigneeName = chosenWorker?.name ?: (initialOrder?.assigneeName ?: "Tim Bengkel"),
                            targetDate = targetDate.trim(),
                            widthCm = w,
                            heightCm = h,
                            gateModel = gateModel.trim().ifEmpty { "Standar 0.5mm" },
                            railType = railType.trim().ifEmpty { "Rel Tanam" },
                            openingSide = openingSide.trim().ifEmpty { "Tengah (2 Arah)" },
                            surveyNotes = surveyNotes.trim(),
                            latestProgressNote = initialOrder?.latestProgressNote?.ifBlank { "Order dibuat" } ?: "Order dibuat"
                        )
                    )
                },
                modifier = Modifier.testTag("save_order_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditSurveyDialog(
    order: WorkOrder,
    onDismiss: () -> Unit,
    onSave: (
        widthCm: Double,
        heightCm: Double,
        gateModel: String,
        railType: String,
        openingSide: String,
        surveyNotes: String,
        locationPhotoBase64: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var widthText by remember { mutableStateOf(if (order.widthCm > 0) order.widthCm.toString() else "") }
    var heightText by remember { mutableStateOf(if (order.heightCm > 0) order.heightCm.toString() else "") }
    var gateModel by remember { mutableStateOf(order.gateModel) }
    var railType by remember { mutableStateOf(order.railType) }
    var openingSide by remember { mutableStateOf(order.openingSide) }
    var surveyNotes by remember { mutableStateOf(order.surveyNotes) }
    var photoBase64 by remember { mutableStateOf(order.locationPhotoBase64) }
    var isEncodingPhoto by remember { mutableStateOf(false) }

    val modelPresets = listOf("Standar 0.5mm", "Super 0.8mm", "Extra Heavy 1.2mm", "Harmonikas")
    val railPresets = listOf("Rel Tanam", "Rel Tempel", "Rel Gantung")
    val openingPresets = listOf("Tengah (2 Arah)", "Kiri", "Kanan")

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isEncodingPhoto = true
            scope.launch {
                val encoded = PhotoEncodingHelper.encodeUriToBase64(context, uri)
                if (encoded != null) photoBase64 = encoded
                isEncodingPhoto = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catatan Ukuran Survei") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widthText,
                        onValueChange = { widthText = it },
                        label = { Text("Lebar (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("survey_width_input")
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Tinggi (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("survey_height_input")
                    )
                }

                Text("Model Folding Gate", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    modelPresets.forEach { preset ->
                        FilterChip(
                            selected = gateModel == preset,
                            onClick = { gateModel = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                OutlinedTextField(
                    value = gateModel,
                    onValueChange = { gateModel = it },
                    label = { Text("Spesifikasi Model") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Jenis Rel & Bukaan", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    railPresets.forEach { preset ->
                        FilterChip(
                            selected = railType == preset,
                            onClick = { railType = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    openingPresets.forEach { preset ->
                        FilterChip(
                            selected = openingSide == preset,
                            onClick = { openingSide = preset },
                            label = { Text(preset) }
                        )
                    }
                }

                OutlinedTextField(
                    value = surveyNotes,
                    onValueChange = { surveyNotes = it },
                    label = { Text("Catatan Teknis (lantai, kolom, tumpuk daun)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Foto Lokasi Survei", style = MaterialTheme.typography.labelMedium)
                if (photoBase64 != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Base64PhotoThumbnail(
                            base64 = photoBase64,
                            contentDescription = "Foto lokasi survei",
                            modifier = Modifier.size(72.dp)
                        )
                        TextButton(onClick = { photoBase64 = null }) {
                            Icon(Icons.Rounded.Delete, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Hapus")
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isEncodingPhoto,
                    modifier = Modifier.fillMaxWidth().testTag("pick_survey_photo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEncodingPhoto) "Memproses foto..." else "Pilih Foto Lokasi")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = widthText.replace(",", ".").toDoubleOrNull() ?: order.widthCm
                    val h = heightText.replace(",", ".").toDoubleOrNull() ?: order.heightCm
                    onSave(w, h, gateModel, railType, openingSide, surveyNotes, photoBase64)
                },
                enabled = !isEncodingPhoto,
                modifier = Modifier.testTag("save_survey_button")
            ) {
                Text("Simpan Survei")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddProgressReportDialog(
    order: WorkOrder,
    workers: List<Worker>,
    onDismiss: () -> Unit,
    onSubmit: (stage: OrderStage, workerName: String, note: String, photoBase64: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val defaultNextStage = order.stageEnum.nextStageOrNull() ?: order.stageEnum
    var selectedStage by remember { mutableStateOf(defaultNextStage) }
    var workerName by remember { mutableStateOf(order.assigneeName) }
    var note by remember { mutableStateOf("") }
    var photoBase64 by remember { mutableStateOf<String?>(null) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isEncodingPhoto = true
            scope.launch {
                val encoded = PhotoEncodingHelper.encodeUriToBase64(context, uri)
                if (encoded != null) photoBase64 = encoded
                isEncodingPhoto = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Laporan Progres & Foto") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Update Tahap Pekerjaan", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OrderStage.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStage == st,
                            onClick = { selectedStage = st },
                            label = { Text(st.shortLabel) }
                        )
                    }
                }
                if (workers.isNotEmpty()) {
                    Text("Pelapor", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        workers.forEach { w ->
                            FilterChip(
                                selected = workerName == w.name,
                                onClick = { workerName = w.name },
                                label = { Text(w.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = workerName,
                    onValueChange = { workerName = it },
                    label = { Text("Nama Pegawai") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it; errorText = null },
                    label = { Text("Catatan Hasil Kerja / Pemasangan *") },
                    placeholder = { Text("Contoh: Rel sudah ditanam rapi, lanjut pasang daun") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("progress_note_input")
                )
                if (photoBase64 != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Base64PhotoThumbnail(
                            base64 = photoBase64,
                            contentDescription = "Preview foto progres",
                            modifier = Modifier.size(72.dp)
                        )
                        TextButton(onClick = { photoBase64 = null }) {
                            Text("Hapus Foto")
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isEncodingPhoto,
                    modifier = Modifier.fillMaxWidth().testTag("pick_progress_photo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEncodingPhoto) "Mengompres foto..." else "Upload Foto Hasil Kerja")
                }
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (note.isBlank()) {
                        errorText = "Isi catatan progres pekerjaan terlebih dahulu."
                        return@Button
                    }
                    onSubmit(selectedStage, workerName, note.trim(), photoBase64)
                },
                enabled = !isEncodingPhoto,
                modifier = Modifier.testTag("submit_progress_button")
            ) {
                Text("Kirim Laporan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditMaterialDialog(
    initialItem: MaterialItem? = null,
    onDismiss: () -> Unit,
    onSave: (MaterialItem) -> Unit
) {
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.categoryEnum ?: MaterialCategory.BESI_HOLLOW) }
    var quantityText by remember { mutableStateOf(if (initialItem != null) FormatUtils.formatQuantity(initialItem.quantity) else "") }
    var minThresholdText by remember { mutableStateOf(if (initialItem != null) FormatUtils.formatQuantity(initialItem.minThreshold) else "5") }
    var unit by remember { mutableStateOf(initialItem?.unit ?: "batang") }
    var storageLocation by remember { mutableStateOf(initialItem?.storageLocation ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) "Tambah Stok Bahan" else "Edit Bahan") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text("Nama Bahan *") },
                    placeholder = { Text("Hollow 4x4 Galvanis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("material_name_input")
                )
                Text("Kategori", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MaterialCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Stok Saat Ini *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minThresholdText,
                        onValueChange = { minThresholdText = it },
                        label = { Text("Batas Minimum *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Satuan *") },
                        placeholder = { Text("batang / pcs / kaleng") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = storageLocation,
                        onValueChange = { storageLocation = it },
                        label = { Text("Lokasi Rak") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityText.replace(",", ".").toDoubleOrNull()
                    val min = minThresholdText.replace(",", ".").toDoubleOrNull()
                    if (name.isBlank() || unit.isBlank() || qty == null || min == null) {
                        errorText = "Nama, satuan, stok, dan batas minimum wajib valid."
                        return@Button
                    }
                    onSave(
                        (initialItem ?: MaterialItem()).copy(
                            name = name.trim(),
                            category = category.name,
                            quantity = qty.coerceAtLeast(0.0),
                            minThreshold = min.coerceAtLeast(0.0),
                            unit = unit.trim(),
                            storageLocation = storageLocation.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("save_material_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditWorkerDialog(
    initialWorker: Worker? = null,
    onDismiss: () -> Unit,
    onSave: (Worker) -> Unit
) {
    var name by remember { mutableStateOf(initialWorker?.name ?: "") }
    var role by remember { mutableStateOf(initialWorker?.roleEnum ?: WorkerRole.LAS) }
    var phone by remember { mutableStateOf(initialWorker?.phone ?: "") }
    var payScheme by remember { mutableStateOf(initialWorker?.paySchemeEnum ?: PayScheme.HARIAN) }
    var baseRateText by remember { mutableStateOf((initialWorker?.baseRate ?: 175000L).toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialWorker == null) "Tambah Pegawai Bengkel" else "Edit Pegawai") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorText = null },
                    label = { Text("Nama Pegawai *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("worker_name_input")
                )
                Text("Peran Utama", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WorkerRole.entries.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r.label) }
                        )
                    }
                }
                Text("Skema Upah", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PayScheme.entries.forEach { scheme ->
                        FilterChip(
                            selected = payScheme == scheme,
                            onClick = { payScheme = scheme },
                            label = { Text(scheme.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = baseRateText,
                    onValueChange = { baseRateText = it },
                    label = {
                        Text(
                            if (payScheme == PayScheme.HARIAN) "Tarif Harian (Rp)"
                            else "Tarif Borongan per m² (Rp)"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("No. HP / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rate = baseRateText.toLongOrNull() ?: 0L
                    if (name.isBlank()) {
                        errorText = "Nama pegawai wajib diisi."
                        return@Button
                    }
                    onSave(
                        (initialWorker ?: Worker()).copy(
                            name = name.trim(),
                            role = role.name,
                            phone = phone.trim(),
                            payScheme = payScheme.name,
                            baseRate = rate.coerceAtLeast(0L),
                            active = true
                        )
                    )
                },
                modifier = Modifier.testTag("save_worker_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPayrollEntryDialog(
    workers: List<Worker>,
    orders: List<WorkOrder>,
    initialWorkerId: String? = null,
    initialType: PayrollEntryType = PayrollEntryType.UPAH_HARIAN,
    onDismiss: () -> Unit,
    onSave: (PayrollEntry) -> Unit
) {
    var selectedWorker by remember {
        mutableStateOf(workers.firstOrNull { it.id == initialWorkerId } ?: workers.firstOrNull())
    }
    var entryType by remember { mutableStateOf(initialType) }
    var unitCountText by remember { mutableStateOf("1") }
    var rateText by remember { mutableStateOf((selectedWorker?.baseRate ?: 175000L).toString()) }
    var manualAmountText by remember { mutableStateOf("") }
    var orderRefId by remember { mutableStateOf("") }
    var orderRefTitle by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf(FormatUtils.formatTodayLabel()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val isWageType = entryType == PayrollEntryType.UPAH_HARIAN || entryType == PayrollEntryType.UPAH_BORONGAN
    val calculatedAmount = if (isWageType) {
        val units = unitCountText.replace(",", ".").toDoubleOrNull() ?: 0.0
        val rate = rateText.toLongOrNull() ?: 0L
        (units * rate).toLong()
    } else {
        manualAmountText.toLongOrNull() ?: 0L
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Upah / Kasbon") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pegawai", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    workers.forEach { worker ->
                        FilterChip(
                            selected = selectedWorker?.id == worker.id,
                            onClick = {
                                selectedWorker = worker
                                rateText = worker.baseRate.toString()
                                if (entryType == PayrollEntryType.UPAH_HARIAN || entryType == PayrollEntryType.UPAH_BORONGAN) {
                                    entryType = if (worker.paySchemeEnum == PayScheme.BORONGAN) {
                                        PayrollEntryType.UPAH_BORONGAN
                                    } else {
                                        PayrollEntryType.UPAH_HARIAN
                                    }
                                }
                            },
                            label = { Text(worker.name) }
                        )
                    }
                }

                Text("Jenis Transaksi", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PayrollEntryType.entries.forEach { t ->
                        FilterChip(
                            selected = entryType == t,
                            onClick = { entryType = t },
                            label = { Text(t.label) }
                        )
                    }
                }

                if (isWageType) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = unitCountText,
                            onValueChange = { unitCountText = it },
                            label = {
                                Text(if (entryType == PayrollEntryType.UPAH_HARIAN) "Jumlah Hari" else "Luas (m²) / Unit")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { rateText = it },
                            label = { Text("Tarif (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Total: ${FormatUtils.formatRupiah(calculatedAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = GateThemeColors.current.accentGreen
                    )
                } else {
                    OutlinedTextField(
                        value = manualAmountText,
                        onValueChange = { manualAmountText = it; errorText = null },
                        label = { Text("Nominal (Rp) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("kasbon_amount_input")
                    )
                }

                if (orders.isNotEmpty() && isWageType) {
                    Text("Terkait Order (opsional)", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        orders.take(5).forEach { o ->
                            FilterChip(
                                selected = orderRefId == o.id,
                                onClick = {
                                    if (orderRefId == o.id) {
                                        orderRefId = ""
                                        orderRefTitle = ""
                                    } else {
                                        orderRefId = o.id
                                        orderRefTitle = o.customerName
                                    }
                                },
                                label = { Text("${o.orderCode} • ${o.customerName}") }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text("Tanggal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Keterangan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val worker = selectedWorker
                    if (worker == null) {
                        errorText = "Tambahkan pegawai terlebih dahulu."
                        return@Button
                    }
                    if (calculatedAmount <= 0L) {
                        errorText = "Nominal harus lebih dari Rp 0."
                        return@Button
                    }
                    val qtyLabel = when (entryType) {
                        PayrollEntryType.UPAH_HARIAN -> "$unitCountText hari × ${FormatUtils.formatRupiah(rateText.toLongOrNull() ?: 0L)}"
                        PayrollEntryType.UPAH_BORONGAN -> "$unitCountText m² × ${FormatUtils.formatRupiah(rateText.toLongOrNull() ?: 0L)}"
                        PayrollEntryType.KASBON -> "Pinjaman kasbon"
                        PayrollEntryType.BAYAR_KASBON -> "Pelunasan kasbon"
                    }
                    onSave(
                        PayrollEntry(
                            workerId = worker.id,
                            workerName = worker.name,
                            entryType = entryType.name,
                            amount = calculatedAmount,
                            quantityLabel = qtyLabel,
                            orderId = orderRefId,
                            orderRefTitle = orderRefTitle.trim(),
                            note = note.trim(),
                            settled = false,
                            dateLabel = dateLabel.trim().ifEmpty { FormatUtils.formatTodayLabel() }
                        )
                    )
                },
                modifier = Modifier.testTag("save_payroll_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
