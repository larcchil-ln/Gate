package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.GateBlueprintDiagram
import com.example.ui.components.StageBadge
import com.example.ui.components.StagePipelineStepper
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.FormatUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    order: WorkOrder?,
    reports: List<ProgressReport>,
    workers: List<Worker>,
    onBack: () -> Unit,
    onUpdateOrder: (WorkOrder) -> Unit,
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
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditOrderDialog by remember { mutableStateOf(false) }
    var showEditSurveyDialog by remember { mutableStateOf(false) }
    var showAddProgressDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var previewPhoto by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (order == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detail Order") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Order tidak ditemukan atau sudah dihapus.")
                Spacer(Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Kembali") }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(order.customerName, maxLines = 1)
                        Text(
                            text = "${order.orderCode} • ${order.assigneeName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showEditOrderDialog = true },
                        modifier = Modifier.testTag("edit_order_action")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit order")
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_order_action")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus order")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Progres & Info") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Ukuran Survei") }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Alur Pekerjaan", style = MaterialTheme.typography.titleMedium)
                                    StageBadge(stage = order.stageEnum)
                                }
                                Spacer(Modifier.height(14.dp))
                                StagePipelineStepper(currentStage = order.stageEnum)
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { showAddProgressDialog = true },
                                    modifier = Modifier.fillMaxWidth().testTag("detail_add_progress_button")
                                ) {
                                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Update Progres & Upload Foto")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Info Pelanggan & Lokasi", style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(order.address, style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Penanggung Jawab: ${order.assigneeName}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val mapIntent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("geo:0,0?q=${Uri.encode(order.address)}")
                                            )
                                            runCatching { context.startActivity(mapIntent) }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Buka Peta")
                                    }
                                    if (order.customerPhone.isNotBlank()) {
                                        FilledTonalButton(
                                            onClick = {
                                                val dialIntent = Intent(
                                                    Intent.ACTION_DIAL,
                                                    Uri.parse("tel:${Uri.encode(order.customerPhone)}")
                                                )
                                                runCatching { context.startActivity(dialIntent) }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Hubungi")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Riwayat Laporan Progres (${reports.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (reports.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Belum ada laporan progres untuk order ini. Tekan tombol di atas untuk mencatat hasil survei, potong, las, atau pemasangan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(reports, key = { it.id }) { report ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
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
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = report.note,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (report.photoBase64 != null) {
                                        Spacer(Modifier.height(10.dp))
                                        Base64PhotoThumbnail(
                                            base64 = report.photoBase64,
                                            contentDescription = "Foto hasil kerja",
                                            modifier = Modifier.fillMaxWidth().height(170.dp),
                                            onClick = {
                                                previewPhoto = report.photoBase64 to "${report.stageEnum.label} • ${report.workerName}"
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
                    contentPadding = PaddingValues(16.dp),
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
                                value = "${FormatUtils.formatQuantity(order.widthCm)} cm",
                                modifier = Modifier.weight(1f)
                            )
                            DimensionMetricCard(
                                label = "TINGGI BUKAAN",
                                value = "${FormatUtils.formatQuantity(order.heightCm)} cm",
                                modifier = Modifier.weight(1f)
                            )
                            DimensionMetricCard(
                                label = "LUAS TOTAL",
                                value = String.format(Locale.US, "%.2f m²", order.areaSqMeters),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Catatan Teknis Tim Bengkel", style = MaterialTheme.typography.titleMedium)
                                    FilledTonalButton(
                                        onClick = { showEditSurveyDialog = true },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("edit_survey_button")
                                    ) {
                                        Icon(Icons.Filled.Straighten, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ubah Ukuran")
                                    }
                                }
                                Text(
                                    text = order.surveyNotes.ifBlank { "Belum ada catatan survei khusus." },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (order.surveyNotes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Foto Lokasi Survei", style = MaterialTheme.typography.titleMedium)
                                if (order.locationPhotoBase64 != null) {
                                    Base64PhotoThumbnail(
                                        base64 = order.locationPhotoBase64,
                                        contentDescription = "Foto lokasi survei ${order.customerName}",
                                        modifier = Modifier.fillMaxWidth().height(200.dp),
                                        onClick = {
                                            previewPhoto = order.locationPhotoBase64 to "Lokasi Survei • ${order.customerName}"
                                        }
                                    )
                                } else {
                                    Text(
                                        text = "Belum ada foto lokasi yang diunggah saat survei.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showEditSurveyDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (order.locationPhotoBase64 == null) "Unggah Foto Lokasi" else "Ganti Foto / Edit Survei")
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
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
