package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.GateBlueprintDiagram
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.FormatUtils
import com.example.util.PhotoEncodingHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateEditOrderDialog(
    initialOrder: WorkOrder? = null,
    workers: List<Worker>,
    onQuickAddWorker: ((Worker, (Worker) -> Unit) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (WorkOrder) -> Unit
) {
    val colors = GateThemeColors.current
    var orderCode by remember { mutableStateOf(initialOrder?.orderCode ?: "") }
    var customerName by remember { mutableStateOf(initialOrder?.customerName ?: "") }
    var customerPhone by remember { mutableStateOf(initialOrder?.customerPhone ?: "") }
    var address by remember { mutableStateOf(initialOrder?.address ?: "") }
    var targetDateMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 3L * 86_400_000L) }
    var targetDate by remember {
        mutableStateOf(
            initialOrder?.targetDate?.takeIf { it.isNotBlank() }
                ?: FormatUtils.formatDateMillis(System.currentTimeMillis() + 3L * 86_400_000L)
        )
    }
    var showTargetDatePicker by remember { mutableStateOf(false) }

    var stage by remember { mutableStateOf(initialOrder?.stageEnum ?: OrderStage.SURVEI) }
    var projectLeadId by remember {
        mutableStateOf(
            initialOrder?.effectiveLeadId?.takeIf { it.isNotBlank() }
                ?: workers.firstOrNull()?.id.orEmpty()
        )
    }
    var selectedTeamIds by remember {
        mutableStateOf(
            initialOrder?.teamWorkerIdList?.toSet()?.takeIf { it.isNotEmpty() }
                ?: listOfNotNull(workers.firstOrNull()?.id).toSet()
        )
    }
    var showInlineAddWorker by remember { mutableStateOf(false) }
    var addWorkerTargetIsLead by remember { mutableStateOf(true) }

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
                OutlinedTextField(
                    value = orderCode,
                    onValueChange = { orderCode = it },
                    label = { Text("Kode Order (opsional, otomatis jika kosong)") },
                    placeholder = { Text("FG-205") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Target Selesai", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showTargetDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("order_target_date_button")
                    ) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = "Pilih tanggal target",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(targetDate.ifBlank { "Pilih Tanggal" })
                    }
                    FilterChip(
                        selected = false,
                        onClick = {
                            val plus7 = System.currentTimeMillis() + 7L * 86_400_000L
                            targetDateMillis = plus7
                            targetDate = FormatUtils.formatDateMillis(plus7)
                        },
                        label = { Text("+7 Hari") }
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
                    placeholder = { Text("Contoh: 081234567890") },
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

                // Pemegang Kerja / Project (PIC)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pemegang Kerja / Project",
                        style = MaterialTheme.typography.labelMedium
                    )
                    if (onQuickAddWorker != null) {
                        TextButton(
                            onClick = {
                                addWorkerTargetIsLead = true
                                showInlineAddWorker = true
                            },
                            modifier = Modifier.testTag("order_quick_add_lead_worker")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Pegawai", color = colors.accentGreen)
                        }
                    }
                }
                if (workers.isEmpty()) {
                    Surface(
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada data pegawai. Tekan '+ Tambah Pegawai' untuk menambahkan pemegang kerja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        workers.forEach { worker ->
                            val isSelected = projectLeadId == worker.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    projectLeadId = worker.id
                                    selectedTeamIds = selectedTeamIds + worker.id
                                },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                label = { Text(worker.name) }
                            )
                        }
                    }
                }

                // Multi-select Workers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pegawai Terlibat (Bisa Pilih Banyak)",
                        style = MaterialTheme.typography.labelMedium
                    )
                    if (onQuickAddWorker != null) {
                        TextButton(
                            onClick = {
                                addWorkerTargetIsLead = false
                                showInlineAddWorker = true
                            },
                            modifier = Modifier.testTag("order_quick_add_team_worker")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah", color = colors.accentGreen)
                        }
                    }
                }
                if (workers.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        workers.forEach { worker ->
                            val isMember = selectedTeamIds.contains(worker.id)
                            FilterChip(
                                selected = isMember,
                                onClick = {
                                    selectedTeamIds = if (isMember) {
                                        selectedTeamIds - worker.id
                                    } else {
                                        selectedTeamIds + worker.id
                                    }
                                },
                                leadingIcon = if (isMember) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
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
                    val leadWorker = workers.firstOrNull { it.id == projectLeadId }
                        ?: workers.firstOrNull { selectedTeamIds.contains(it.id) }
                    val finalTeamIds = (selectedTeamIds + listOfNotNull(leadWorker?.id)).toList()
                    val teamWorkers = finalTeamIds.mapNotNull { id -> workers.firstOrNull { it.id == id } }
                    val teamIdsCsv = teamWorkers.joinToString(",") { it.id }
                    val teamNamesCsv = teamWorkers.joinToString(", ") { it.name }

                    val w = widthText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val h = heightText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    onSave(
                        (initialOrder ?: WorkOrder()).copy(
                            orderCode = orderCode.trim(),
                            customerName = customerName.trim(),
                            customerPhone = customerPhone.trim(),
                            address = address.trim(),
                            stage = stage.name,
                            assigneeId = leadWorker?.id ?: "",
                            assigneeName = leadWorker?.name ?: (initialOrder?.assigneeName ?: "Tim Bengkel"),
                            projectLeadId = leadWorker?.id ?: "",
                            projectLeadName = leadWorker?.name ?: (initialOrder?.projectLeadName ?: ""),
                            teamWorkerIds = teamIdsCsv,
                            teamWorkerNames = teamNamesCsv,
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

    if (showTargetDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = targetDateMillis)
        DatePickerDialog(
            onDismissRequest = { showTargetDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            targetDateMillis = millis
                            targetDate = FormatUtils.formatDateMillis(millis)
                        }
                        showTargetDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showInlineAddWorker && onQuickAddWorker != null) {
        AddEditWorkerDialog(
            onDismiss = { showInlineAddWorker = false },
            onSave = { newWorker ->
                onQuickAddWorker(newWorker) { saved ->
                    if (addWorkerTargetIsLead || projectLeadId.isBlank()) {
                        projectLeadId = saved.id
                    }
                    selectedTeamIds = selectedTeamIds + saved.id
                    showInlineAddWorker = false
                }
            }
        )
    }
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
    var photoList by remember { mutableStateOf(order.locationPhotos) }
    var isEncodingPhoto by remember { mutableStateOf(false) }

    val modelPresets = listOf("Standar 0.5mm", "Super 0.8mm", "Extra Heavy 1.2mm", "Harmonikas")
    val railPresets = listOf("Rel Tanam", "Rel Tempel", "Rel Gantung")
    val openingPresets = listOf("Tengah (2 Arah)", "Kiri", "Kanan")

    val liveWidth = widthText.replace(",", ".").toDoubleOrNull() ?: order.widthCm
    val liveHeight = heightText.replace(",", ".").toDoubleOrNull() ?: order.heightCm

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            isEncodingPhoto = true
            scope.launch {
                val remaining = (PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM - photoList.size).coerceAtLeast(1)
                val encoded = PhotoEncodingHelper.encodeUrisToBase64List(context, uris, remaining)
                if (encoded.isNotEmpty()) {
                    photoList = (photoList + encoded).take(PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM)
                }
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

                // Live animated blueprint preview reacting in realtime
                GateBlueprintDiagram(
                    widthCm = liveWidth,
                    heightCm = liveHeight,
                    gateModel = gateModel,
                    openingSide = openingSide,
                    railType = railType,
                    compact = true
                )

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

                Text(
                    text = "Foto Lokasi Survei (${photoList.size}/${PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM})",
                    style = MaterialTheme.typography.labelMedium
                )
                MultiPhotoPickerRow(
                    photos = photoList,
                    onRemoveAt = { idx ->
                        photoList = photoList.filterIndexed { i, _ -> i != idx }
                    }
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isEncodingPhoto && photoList.size < PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM,
                    modifier = Modifier.fillMaxWidth().testTag("pick_survey_photo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            isEncodingPhoto -> "Memproses foto..."
                            photoList.isEmpty() -> "Pilih Foto Lokasi (Bisa > 1)"
                            photoList.size >= PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM -> "Maksimal 5 Foto"
                            else -> "Tambah Foto Lagi (${photoList.size}/${PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM})"
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = widthText.replace(",", ".").toDoubleOrNull() ?: order.widthCm
                    val h = heightText.replace(",", ".").toDoubleOrNull() ?: order.heightCm
                    onSave(
                        w,
                        h,
                        gateModel,
                        railType,
                        openingSide,
                        surveyNotes,
                        PhotoEncodingHelper.encodePhotoList(photoList)
                    )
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
    onQuickAddWorker: ((Worker, (Worker) -> Unit) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSubmit: (stage: OrderStage, workerName: String, note: String, photoBase64: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = GateThemeColors.current
    val defaultNextStage = order.stageEnum.nextStageOrNull() ?: order.stageEnum
    var selectedStage by remember { mutableStateOf(defaultNextStage) }
    var workerName by remember { mutableStateOf(order.effectiveLeadName) }
    var note by remember { mutableStateOf("") }
    var photoList by remember { mutableStateOf<List<String>>(emptyList()) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showInlineAddWorker by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            isEncodingPhoto = true
            scope.launch {
                val remaining = (PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM - photoList.size).coerceAtLeast(1)
                val encoded = PhotoEncodingHelper.encodeUrisToBase64List(context, uris, remaining)
                if (encoded.isNotEmpty()) {
                    photoList = (photoList + encoded).take(PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM)
                }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pelapor / Pegawai", style = MaterialTheme.typography.labelMedium)
                    if (onQuickAddWorker != null) {
                        TextButton(onClick = { showInlineAddWorker = true }) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Pegawai", color = colors.accentGreen)
                        }
                    }
                }
                if (workers.isNotEmpty()) {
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

                Text(
                    text = "Foto Hasil Kerja (${photoList.size}/${PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM})",
                    style = MaterialTheme.typography.labelMedium
                )
                MultiPhotoPickerRow(
                    photos = photoList,
                    onRemoveAt = { idx ->
                        photoList = photoList.filterIndexed { i, _ -> i != idx }
                    }
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isEncodingPhoto && photoList.size < PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM,
                    modifier = Modifier.fillMaxWidth().testTag("pick_progress_photo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            isEncodingPhoto -> "Mengompres foto..."
                            photoList.isEmpty() -> "Upload Foto Hasil Kerja (Bisa > 1)"
                            photoList.size >= PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM -> "Maksimal 5 Foto"
                            else -> "Tambah Foto Lagi (${photoList.size}/${PhotoEncodingHelper.MAX_PHOTOS_PER_ITEM})"
                        }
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
                    if (note.isBlank()) {
                        errorText = "Isi catatan progres pekerjaan terlebih dahulu."
                        return@Button
                    }
                    onSubmit(
                        selectedStage,
                        workerName,
                        note.trim(),
                        PhotoEncodingHelper.encodePhotoList(photoList)
                    )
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

    if (showInlineAddWorker && onQuickAddWorker != null) {
        AddEditWorkerDialog(
            onDismiss = { showInlineAddWorker = false },
            onSave = { newWorker ->
                onQuickAddWorker(newWorker) { saved ->
                    workerName = saved.name
                    showInlineAddWorker = false
                }
            }
        )
    }
}

@Composable
private fun MultiPhotoPickerRow(
    photos: List<String>,
    onRemoveAt: (Int) -> Unit
) {
    val colors = GateThemeColors.current
    if (photos.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        photos.forEachIndexed { index, b64 ->
            Box(modifier = Modifier.size(80.dp)) {
                Base64PhotoThumbnail(
                    base64 = b64,
                    contentDescription = "Foto ${index + 1}",
                    modifier = Modifier.size(80.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(GateCharcoal.copy(alpha = 0.86f))
                        .clickable { onRemoveAt(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus foto ${index + 1}",
                        tint = GateWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Surface(
                    color = colors.surface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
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
    val colors = GateThemeColors.current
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
                        color = colors.accentGreen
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
                    Text("Terkait Order / Proyek (sinkron tim)", style = MaterialTheme.typography.labelMedium)
                    val sortedOrders = remember(orders, selectedWorker) {
                        val wId = selectedWorker?.id.orEmpty()
                        orders.sortedByDescending { it.involvesWorker(wId) }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        sortedOrders.take(6).forEach { o ->
                            val isAssignedToWorker = selectedWorker?.let { o.involvesWorker(it.id) } ?: false
                            FilterChip(
                                selected = orderRefId == o.id,
                                onClick = {
                                    if (orderRefId == o.id) {
                                        orderRefId = ""
                                        orderRefTitle = ""
                                    } else {
                                        orderRefId = o.id
                                        orderRefTitle = o.customerName
                                        if (!o.involvesWorker(selectedWorker?.id.orEmpty()) && o.effectiveLeadId.isNotBlank()) {
                                            workers.firstOrNull { it.id == o.effectiveLeadId }?.let { lead ->
                                                selectedWorker = lead
                                                rateText = lead.baseRate.toString()
                                            }
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        if (isAssignedToWorker) "★ ${o.orderCode} • ${o.customerName}"
                                        else "${o.orderCode} • ${o.customerName}"
                                    )
                                }
                            )
                        }
                    }
                    if (orderRefId.isNotBlank()) {
                        orders.firstOrNull { it.id == orderRefId }?.let { chosenOrder ->
                            Surface(
                                color = colors.emeraldSoft,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, colors.emeraldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Pemegang: ${chosenOrder.effectiveLeadName} • Tim: ${chosenOrder.teamWorkerNameList.joinToString(", ").ifBlank { chosenOrder.effectiveLeadName }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.accentGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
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
