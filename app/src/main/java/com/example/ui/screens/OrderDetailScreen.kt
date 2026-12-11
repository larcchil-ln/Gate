package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.OrderStage
import com.example.model.ProgressReport
import com.example.model.WorkOrder
import com.example.model.Worker
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GateBlueprintDiagram
import com.example.ui.components.GateCard
import com.example.ui.components.GateEmeraldTopHeader
import com.example.ui.components.GatePillTab
import com.example.ui.components.MultiPhotoGalleryRow
import com.example.ui.components.StageBadge
import com.example.ui.components.StagePipelineStepper
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.FormatUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    order: WorkOrder?,
    reports: List<ProgressReport>,
    workers: List<Worker>,
    leadNameSuggestions: List<String> = emptyList(),
    onBack: () -> Unit,
    onUpdateOrder: (WorkOrder) -> Unit,
    onQuickAddWorker: (Worker, (Worker) -> Unit) -> Unit,
    onUpdateSurvey: (
        order: WorkOrder,
        widthCm: Double,
        heightCm: Double,
        gateModel: String,
        railType: String,
        openingSide: String,
        surveyNotes: String,
        locationPhotoBase64: String?
    ) -> Unit,
    onSubmitProgress: (WorkOrder, OrderStage, String, String, String?) -> Unit,
    onDeleteOrder: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = GateThemeColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditOrderDialog by remember { mutableStateOf(false) }
    var showEditSurveyDialog by remember { mutableStateOf(false) }
    var showAddProgressDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (order == null) {
        Scaffold(
            containerColor = colors.background
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                GateEmeraldTopHeader(
                    title = "Detail Order",
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = GateWhite)
                        }
                    }
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Order tidak ditemukan atau sudah dihapus.", color = colors.textPrimary)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) { Text("Kembali") }
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            GateEmeraldTopHeader(
                title = order.customerName,
                subtitle = "${order.orderCode} • Pemegang: ${order.leadDisplay}",
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = GateWhite)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showEditOrderDialog = true },
                        modifier = Modifier.testTag("edit_order_action")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit order", tint = GateWhite)
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_order_action")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus order", tint = GateWhite)
                    }
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GatePillTab(
                    label = "Progres Kerja",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )
                GatePillTab(
                    label = "Ukuran Survei",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        GateCard {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Alur Pekerjaan", style = MaterialTheme.typography.titleMedium)
                                        val nextStage = order.stageEnum.nextStageOrNull()
                                        Text(
                                            text = if (nextStage != null) {
                                                "Langkah berikutnya: ${nextStage.label}"
                                            } else {
                                                "Semua tahap pengerjaan selesai"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    StageBadge(stage = order.stageEnum)
                                }
                                Spacer(Modifier.height(16.dp))
                                StagePipelineStepper(currentStage = order.stageEnum)
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { showAddProgressDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GateEmerald,
                                        contentColor = GateCharcoal
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("detail_add_progress_button")
                                ) {
                                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Update Progres & Upload Foto")
                                }
                            }
                        }
                    }

                    item {
                        GateCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Info Pelanggan, Pemegang & Tim", style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = colors.accentGreen, modifier = Modifier.size(19.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(order.address.ifBlank { "Alamat belum diisi" }, style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.accentGreen, modifier = Modifier.size(19.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Pemegang Proyek: ${order.leadDisplay}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                                val teamNames = order.teamWorkerNameList
                                if (teamNames.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Rounded.Group, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(19.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Tim Pekerja (${teamNames.size}): ${teamNames.joinToString(", ")}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                if (order.targetDate.isNotBlank()) {
                                    Text(
                                        text = "Target Selesai: ${order.targetDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.accentGreen
                                    )
                                }

                                val waUrl = FormatUtils.formatWhatsAppUrl(order.customerPhone)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        enabled = order.address.isNotBlank(),
                                        onClick = {
                                            val mapIntent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("geo:0,0?q=${Uri.encode(order.address)}")
                                            )
                                            runCatching { context.startActivity(mapIntent) }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Peta", maxLines = 1)
                                    }
                                    if (order.customerPhone.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                val dialIntent = Intent(
                                                    Intent.ACTION_DIAL,
                                                    Uri.parse("tel:${Uri.encode(order.customerPhone)}")
                                                )
                                                runCatching { context.startActivity(dialIntent) }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Telepon", maxLines = 1)
                                        }
                                    }
                                    if (waUrl != null) {
                                        Button(
                                            onClick = {
                                                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
                                                runCatching { context.startActivity(waIntent) }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GateEmerald,
                                                contentColor = GateCharcoal
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                            modifier = Modifier.weight(1.1f).testTag("whatsapp_customer_button")
                                        ) {
                                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("WhatsApp", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Riwayat Laporan Progres (${reports.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }

                    if (reports.isEmpty()) {
                        item {
                            GateCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Belum ada laporan progres untuk order ini. Tekan tombol di atas untuk mencatat hasil survei, potong, las, atau pemasangan.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(reports, key = { it.id }) { report ->
                            GateCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = report.workerName,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        StageBadge(stage = report.stageEnum)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = FormatUtils.formatTimestamp(report.createdAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = report.note,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    val reportPhotos = report.photos
                                    if (reportPhotos.isNotEmpty()) {
                                        Spacer(Modifier.height(10.dp))
                                        MultiPhotoGalleryRow(
                                            photos = reportPhotos,
                                            contentDescriptionPrefix = "Foto hasil kerja",
                                            onPhotoClick = { idx, b64 ->
                                                previewPhoto = b64 to "${report.stageEnum.label} • ${report.workerName} (Foto ${idx + 1})"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        GateBlueprintDiagram(
                            widthCm = order.widthCm,
                            heightCm = order.heightCm,
                            gateModel = order.gateModel,
                            openingSide = order.openingSide,
                            railType = order.railType
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DimensionMetricCard(
                                label = "LEBAR BUKAAN",
                                value = if (order.widthCm > 0.0) "${FormatUtils.formatQuantity(order.widthCm)} cm" else "-",
                                modifier = Modifier.weight(1f)
                            )
                            DimensionMetricCard(
                                label = "TINGGI BUKAAN",
                                value = if (order.heightCm > 0.0) "${FormatUtils.formatQuantity(order.heightCm)} cm" else "-",
                                modifier = Modifier.weight(1f)
                            )
                            DimensionMetricCard(
                                label = "LUAS TOTAL",
                                value = if (order.areaSqMeters > 0.0) String.format(Locale.US, "%.2f m²", order.areaSqMeters) else "-",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        GateCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Catatan Teknis Tim Bengkel", style = MaterialTheme.typography.titleMedium)
                                    FilledTonalButton(
                                        onClick = { showEditSurveyDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = colors.emeraldSoft,
                                            contentColor = colors.accentGreen
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("edit_survey_button")
                                    ) {
                                        Icon(Icons.Rounded.Straighten, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ubah Ukuran")
                                    }
                                }
                                Text(
                                    text = order.surveyNotes.ifBlank { "Belum ada catatan survei khusus." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (order.surveyNotes.isBlank()) colors.textSecondary else colors.textPrimary
                                )
                            }
                        }
                    }

                    item {
                        GateCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                val surveyPhotos = order.locationPhotos
                                Text(
                                    text = if (surveyPhotos.isNotEmpty()) "Foto Lokasi Survei (${surveyPhotos.size})" else "Foto Lokasi Survei",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (surveyPhotos.isNotEmpty()) {
                                    MultiPhotoGalleryRow(
                                        photos = surveyPhotos,
                                        contentDescriptionPrefix = "Foto lokasi survei ${order.customerName}",
                                        onPhotoClick = { idx, b64 ->
                                            previewPhoto = b64 to "Lokasi Survei • ${order.customerName} (Foto ${idx + 1})"
                                        }
                                    )
                                } else {
                                    Text(
                                        text = "Belum ada foto lokasi yang diunggah saat survei.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showEditSurveyDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (surveyPhotos.isEmpty()) "Unggah Foto Lokasi (Bisa > 1)" else "Kelola Foto / Edit Survei")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditOrderDialog) {
        CreateEditOrderDialog(
            initialOrder = order,
            workers = workers,
            leadNameSuggestions = leadNameSuggestions,
            onQuickAddWorker = onQuickAddWorker,
            onDismiss = { showEditOrderDialog = false },
            onSave = { updated ->
                onUpdateOrder(updated)
                showEditOrderDialog = false
            }
        )
    }

    if (showEditSurveyDialog) {
        EditSurveyDialog(
            order = order,
            onDismiss = { showEditSurveyDialog = false },
            onSave = { w, h, model, rail, side, notes, photo ->
                onUpdateSurvey(order, w, h, model, rail, side, notes, photo)
                showEditSurveyDialog = false
            }
        )
    }

    if (showAddProgressDialog) {
        AddProgressReportDialog(
            order = order,
            workers = workers,
            onQuickAddWorker = onQuickAddWorker,
            onDismiss = { showAddProgressDialog = false },
            onSubmit = { stage, workerName, note, photo ->
                onSubmitProgress(order, stage, workerName, note, photo)
                showAddProgressDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Order ${order.orderCode}?") },
            text = { Text("Order milik ${order.customerName} akan dihapus permanen.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteOrder(order.id)
                    }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            }
        )
    }

    previewPhoto?.let { (b64, title) ->
        FullScreenPhotoDialog(
            base64 = b64,
            title = title,
            onDismiss = { previewPhoto = null }
        )
    }
}

@Composable
private fun DimensionMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = GateThemeColors.current
    GateCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.accentGreen
            )
        }
    }
}
