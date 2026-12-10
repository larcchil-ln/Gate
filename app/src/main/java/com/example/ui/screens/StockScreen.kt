package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StageSelesaiColor
import com.example.util.FormatUtils

@Composable
fun StockScreen(
    materials: List<MaterialItem>,
    selectedCategory: MaterialCategory?,
    onSelectCategory: (MaterialCategory?) -> Unit,
    onAdjustQuantity: (MaterialItem, Double) -> Unit,
    onSaveMaterial: (MaterialItem) -> Unit,
    onDeleteMaterial: (String) -> Unit
) {
    var editingMaterial by remember { mutableStateOf<MaterialItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val lowStockItems = remember(materials) { materials.filter { it.lowStock } }
    val filtered = remember(materials, selectedCategory) {
        if (selectedCategory == null) materials
        else materials.filter { it.categoryEnum == selectedCategory }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Bahan") },
                modifier = Modifier.testTag("fab_add_material")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (lowStockItems.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("stock_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = "Peringatan stok menipis",
                            tint = AlertCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Peringatan: ${lowStockItems.size} Bahan Menipis",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = lowStockItems.joinToString(" • ") { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("Semua (${materials.size})") }
                )
                MaterialCategory.entries.forEach { cat ->
                    val count = materials.count { it.categoryEnum == cat }
                    if (count > 0 || selectedCategory == cat) {
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                onSelectCategory(if (selectedCategory == cat) null else cat)
                            },
                            label = { Text("${cat.label} ($count)") }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyWorkshopState(
                    title = "Daftar Stok Bahan Kosong",
                    subtitle = "Tambahkan besi hollow, rel, roda bearing, cat, dan aksesoris agar bengkel mendapat peringatan otomatis saat stok menipis.",
                    actionLabel = "Tambah Bahan Pertama",
                    onAction = { showCreateDialog = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        MaterialStockCard(
                            item = item,
                            onMinusOne = { onAdjustQuantity(item, -1.0) },
                            onPlusOne = { onAdjustQuantity(item, 1.0) },
                            onPlusFive = { onAdjustQuantity(item, 5.0) },
                            onEdit = { editingMaterial = item },
                            onDelete = { onDeleteMaterial(item.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AddEditMaterialDialog(
            onDismiss = { showCreateDialog = false },
            onSave = {
                onSaveMaterial(it)
                showCreateDialog = false
            }
        )
    }

    editingMaterial?.let { current ->
        AddEditMaterialDialog(
            initialItem = current,
            onDismiss = { editingMaterial = null },
            onSave = { updated ->
                onSaveMaterial(updated)
                editingMaterial = null
            }
        )
    }
}

@Composable
private fun MaterialStockCard(
    item: MaterialItem,
    onMinusOne: () -> Unit,
    onPlusOne: () -> Unit,
    onPlusFive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isLow = item.lowStock
    val statusColor = if (isLow) AlertCrimson else StageSelesaiColor
    val targetFull = (item.minThreshold * 2.0).coerceAtLeast(10.0)
    val progress = (item.quantity / targetFull).toFloat().coerceIn(0f, 1f)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isLow) 1.5.dp else 1.dp,
            color = if (isLow) AlertCrimson.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = item.categoryEnum.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (isLow) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = AlertCrimson.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "MENIPIS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AlertCrimson,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (item.storageLocation.isNotBlank()) {
                        Text(
                            text = "Lokasi: ${item.storageLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${item.name}", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus ${item.name}", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${FormatUtils.formatQuantity(item.quantity)} ${item.unit}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = statusColor
                )
                Text(
                    text = "Min: ${FormatUtils.formatQuantity(item.minThreshold)} ${item.unit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onMinusOne,
                    enabled = item.quantity > 0.0,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Kurangi stok 1")
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(
                    onClick = onPlusOne,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah stok 1")
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onPlusFive) {
                    Text("+5 ${item.unit}")
                }
            }
        }
    }
}
