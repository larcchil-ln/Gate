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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.FinanceCategory
import com.example.model.FinanceTransaction
import com.example.model.FinanceType
import com.example.model.MaterialItem
import com.example.model.PaymentMethod
import com.example.model.WorkOrder
import com.example.ui.components.Base64PhotoThumbnail
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.util.AdminPinManager
import com.example.util.FormatUtils
import com.example.util.PhotoEncodingHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddEditFinanceDialog(
    initialTx: FinanceTransaction? = null,
    initialType: FinanceType = FinanceType.PEMASUKAN,
    preselectedOrderId: String? = null,
    orders: List<WorkOrder>,
    materials: List<MaterialItem>,
    onDismiss: () -> Unit,
    onSave: (tx: FinanceTransaction, stockDelta: Double) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isEdit = initialTx != null
    var selectedType by remember {
        mutableStateOf(initialTx?.typeEnum ?: initialType)
    }
    var selectedCategory by remember {
        mutableStateOf(
            initialTx?.categoryEnum ?: if (initialType == FinanceType.PEMASUKAN) {
                FinanceCategory.DP_PELANGGAN
            } else {
                FinanceCategory.PEMBELIAN_BAHAN
            }
        )
    }
    var amountText by remember {
        mutableStateOf(if (initialTx != null && initialTx.amount > 0L) initialTx.amount.toString() else "")
    }
    var dateMillis by remember {
        mutableLongStateOf(initialTx?.transactionDateMillis ?: System.currentTimeMillis())
    }
    var paymentMethod by remember {
        mutableStateOf(initialTx?.paymentMethodEnum ?: PaymentMethod.TUNAI)
    }
    var selectedOrderId by remember {
        mutableStateOf(initialTx?.orderId?.takeIf { it.isNotBlank() } ?: preselectedOrderId.orEmpty())
    }
    var selectedMaterialId by remember {
        mutableStateOf(initialTx?.materialId.orEmpty())
    }
    var stockQtyText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf(initialTx?.note ?: "") }
    var proofPhotoBase64 by remember { mutableStateOf(initialTx?.proofPhotoBase64) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val availableCategories = remember(selectedType) {
        if (selectedType == FinanceType.PEMASUKAN) {
            FinanceCategory.incomeCategories()
        } else {
            FinanceCategory.expenseCategories()
        }
    }

    val isMaterialCategory = selectedCategory == FinanceCategory.PEMBELIAN_BAHAN ||
        selectedCategory == FinanceCategory.PENJUALAN_BAHAN

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isEncodingPhoto = true
            scope.launch {
                val encoded = PhotoEncodingHelper.encodeUriToBase64(context, uri)
                if (encoded != null) proofPhotoBase64 = encoded
                isEncodingPhoto = false
            }
        }
    }

    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    isEdit -> "Edit Transaksi Keuangan"
                    selectedType == FinanceType.PEMASUKAN -> "Catat Pemasukan"
                    else -> "Catat Pengeluaran"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (initialTx?.linkedPayrollId?.isNotBlank() == true) {
                    val colors = GateThemeColors.current
                    Surface(
                        color = colors.emeraldSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = null,
                                tint = colors.accentGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Transaksi ini terhubung otomatis dengan modul Upah & Kasbon.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.accentGreen
                            )
                        }
                    }
                }

                Text("Jenis Transaksi", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FinanceType.entries.forEach { typeOption ->
                        FilterChip(
                            selected = selectedType == typeOption,
                            onClick = {
                                selectedType = typeOption
                                if (selectedCategory.type != typeOption) {
                                    selectedCategory = if (typeOption == FinanceType.PEMASUKAN) {
                                        FinanceCategory.DP_PELANGGAN
                                    } else {
                                        FinanceCategory.PEMBELIAN_BAHAN
                                    }
                                }
                            },
                            label = { Text(typeOption.label) },
                            modifier = Modifier.testTag("finance_type_${typeOption.name.lowercase()}")
                        )
                    }
                }

                Text("Kategori", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                val colors = GateThemeColors.current
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = raw.filter { it.isDigit() }
                        errorText = null
                    },
                    label = { Text("Nominal (Rp) *") },
                    placeholder = { Text("Contoh: 1500000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    supportingText = if (parsedAmount > 0L) {
                        {
                            Text(
                                text = FormatUtils.formatRupiah(parsedAmount),
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentGreen
                            )
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth().testTag("finance_amount_input")
                )

                Text("Tanggal Transaksi", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("finance_date_button")
                    ) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(FormatUtils.formatDateMillis(dateMillis))
                    }
                    FilterChip(
                        selected = FormatUtils.formatDateMillis(dateMillis) == FormatUtils.formatTodayLabel(),
                        onClick = { dateMillis = System.currentTimeMillis() },
                        label = { Text("Hari Ini") }
                    )
                }

                Text("Metode Pembayaran", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method.label) }
                        )
                    }
                }

                if (orders.isNotEmpty()) {
                    Text("Hubungkan ke Proyek / Order (Opsional)", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = selectedOrderId.isBlank(),
                            onClick = { selectedOrderId = "" },
                            label = { Text("Umum / Non-Order") }
                        )
                        orders.take(8).forEach { order ->
                            FilterChip(
                                selected = selectedOrderId == order.id,
                                onClick = {
                                    selectedOrderId = if (selectedOrderId == order.id) "" else order.id
                                },
                                label = { Text("${order.orderCode} • ${order.customerName}") }
                            )
                        }
                    }
                }

                if (isMaterialCategory && materials.isNotEmpty()) {
                    Text("Terkait Stok Bahan (Opsional)", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        materials.take(8).forEach { mat ->
                            FilterChip(
                                selected = selectedMaterialId == mat.id,
                                onClick = {
                                    selectedMaterialId = if (selectedMaterialId == mat.id) "" else mat.id
                                },
                                label = { Text("${mat.name} (${FormatUtils.formatQuantity(mat.quantity)} ${mat.unit})") }
                            )
                        }
                    }
                    if (!isEdit && selectedMaterialId.isNotBlank()) {
                        val matUnit = materials.firstOrNull { it.id == selectedMaterialId }?.unit ?: "unit"
                        val actionHint = if (selectedCategory == FinanceCategory.PEMBELIAN_BAHAN) {
                            "Tambah stok otomatis ($matUnit)"
                        } else {
                            "Kurangi stok otomatis ($matUnit)"
                        }
                        OutlinedTextField(
                            value = stockQtyText,
                            onValueChange = { stockQtyText = it },
                            label = { Text("$actionHint - Opsional") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Keterangan") },
                    placeholder = {
                        Text(
                            if (selectedType == FinanceType.PEMASUKAN) {
                                "Contoh: DP 50% pekerjaan ruko"
                            } else {
                                "Contoh: Beli bensin mobil angkut / nota toko besi"
                            }
                        )
                    },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("finance_note_input")
                )

                Text(
                    text = if (selectedType == FinanceType.PEMASUKAN) "Bukti Pembayaran (Opsional)" else "Foto Nota / Struk (Opsional)",
                    style = MaterialTheme.typography.labelMedium
                )
                if (proofPhotoBase64 != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Base64PhotoThumbnail(
                            base64 = proofPhotoBase64,
                            contentDescription = "Preview bukti transaksi",
                            modifier = Modifier.size(72.dp)
                        )
                        TextButton(onClick = { proofPhotoBase64 = null }) {
                            Icon(Icons.Rounded.Delete, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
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
                    modifier = Modifier.fillMaxWidth().testTag("pick_finance_photo_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isEncodingPhoto) "Mengompres foto..."
                        else if (selectedType == FinanceType.PEMASUKAN) "Upload Bukti Pembayaran"
                        else "Upload Foto Nota"
                    )
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsedAmount <= 0L) {
                        errorText = "Masukkan nominal transaksi yang valid (> Rp 0)."
                        return@Button
                    }
                    val order = orders.firstOrNull { it.id == selectedOrderId }
                    val material = materials.firstOrNull { it.id == selectedMaterialId }
                    val rawQty = stockQtyText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val stockDelta = if (!isEdit && material != null && rawQty > 0.0) {
                        if (selectedCategory == FinanceCategory.PEMBELIAN_BAHAN) rawQty else -rawQty
                    } else {
                        0.0
                    }

                    val tx = (initialTx ?: FinanceTransaction(id = "")).copy(
                        id = initialTx?.id ?: "",
                        type = selectedType.name,
                        category = selectedCategory.name,
                        amount = parsedAmount,
                        transactionDateMillis = dateMillis,
                        paymentMethod = paymentMethod.name,
                        orderId = order?.id ?: "",
                        orderCode = order?.orderCode ?: "",
                        orderTitle = order?.customerName ?: "",
                        materialId = material?.id ?: "",
                        materialName = material?.name ?: "",
                        note = note.trim(),
                        proofPhotoBase64 = proofPhotoBase64
                    )
                    onSave(tx, stockDelta)
                },
                enabled = !isEncodingPhoto,
                modifier = Modifier.testTag("save_finance_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun DeleteFinanceConfirmDialog(
    tx: FinanceTransaction,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = GateThemeColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = colors.danger
            )
        },
        title = { Text("Hapus Transaksi?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${tx.categoryEnum.label} sebesar ${FormatUtils.formatRupiah(tx.amount)} pada ${FormatUtils.formatDateMillis(tx.transactionDateMillis)} akan dihapus permanen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                if (tx.linkedPayrollId.isNotBlank()) {
                    Surface(
                        color = colors.warningSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Catatan: Transaksi ini berasal dari sinkronisasi modul Upah & Kasbon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.warningText,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.danger,
                    contentColor = GateWhite
                ),
                modifier = Modifier.testTag("confirm_delete_finance_button")
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun ChangeAdminPinDialog(
    pinManager: AdminPinManager,
    onDismiss: () -> Unit,
    onSuccess: (String) -> Unit
) {
    val colors = GateThemeColors.current
    val hasExisting = pinManager.hasPin()
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (hasExisting) "Ubah PIN Admin" else "Atur PIN Admin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PIN Admin melindungi seluruh laporan, transaksi, dan ekspor Keuangan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                if (hasExisting) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { currentPin = it.filter { c -> c.isDigit() }.take(8); errorText = null },
                        label = { Text("PIN Lama") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(8); errorText = null },
                    label = { Text("PIN Baru (4–8 angka)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it.filter { c -> c.isDigit() }.take(8); errorText = null },
                    label = { Text("Ulangi PIN Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = colors.danger,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (hasExisting && !pinManager.verifyPin(currentPin)) {
                        errorText = "PIN lama tidak sesuai."
                        return@Button
                    }
                    if (newPin.length !in 4..8) {
                        errorText = "PIN baru harus terdiri dari 4 sampai 8 angka."
                        return@Button
                    }
                    if (newPin != confirmPin) {
                        errorText = "Konfirmasi PIN baru tidak cocok."
                        return@Button
                    }
                    if (pinManager.setPin(newPin)) {
                        onSuccess("PIN Admin berhasil diperbarui.")
                    } else {
                        errorText = "Gagal menyimpan PIN."
                    }
                }
            ) {
                Text("Simpan PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun FinanceBackupDialog(
    onDismiss: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val colors = GateThemeColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Backup & Pulihkan Data GATE") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "File backup (.json) menyimpan seluruh data offline: Pegawai, Order & Survei, Laporan Progres, Stok Bahan, Upah & Kasbon, serta seluruh Transaksi Keuangan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Surface(
                    color = colors.warningSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Perhatian: Memulihkan (Restore) backup akan mengganti data lokal yang tersimpan di perangkat saat ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warningText,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Button(
                    onClick = {
                        onDismiss()
                        onExportBackup()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("backup_export_json_button")
                ) {
                    Icon(Icons.Rounded.Backup, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ekspor Backup (.json)")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onImportBackup()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("backup_restore_json_button")
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pulihkan Backup (.json)")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}
