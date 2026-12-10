package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import com.example.ui.components.GateCard
import com.example.ui.components.GateScreenHeader
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.PlusJakartaSansFamily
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
    val colors = GateThemeColors.current
    var editingMaterial by remember { mutableStateOf<MaterialItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val lowStockItems = remember(materials) { materials.filter { it.lowStock } }
    val filtered = remember(materials, selectedCategory) {
        if (selectedCategory == null) materials
        else materials.filter { it.categoryEnum == selectedCategory }
    }

    Scaffold(
        containerColor = colors.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = GateEmerald,
                contentColor = GateCharcoal,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Tambah Bahan") },
                modifier = Modifier.testTag("fab_add_material")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            GateScreenHeader(
                title = "Stok Bahan Bengkel",
                subtitle = "Atur sisa besi hollow, rel, roda, dan cat dengan pengingat otomatis",
                badgeText = "${materials.size} Jenis",
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 6.dp)
            )
            AnimatedVisibility(visible = lowStockItems.isNotEmpty()) {
                GateCard(
                    containerColor = colors.dangerSoft,
                    borderColor = colors.danger.copy(alpha = 0.35f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .testTag("stock_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.danger.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = "Peringatan stok menipis",
                                tint = colors.danger,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Peringatan: ${lowStockItems.size} Bahan Menipis",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.dangerText
                            )
                            Text(
                                text = lowStockItems.joinToString(" • ") { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.dangerText.copy(alpha = 0.85f),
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
                    .padding(horizontal = 18.dp, vertical = 8.dp),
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
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 92.dp),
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
    val colors = GateThemeColors.current
    val isLow = item.lowStock
    val statusColor = if (isLow) colors.danger else colors.accentGreen
    val indicatorColor = if (isLow) colors.danger else colors.emerald
    val targetFull = (item.minThreshold * 2.0).coerceAtLeast(10.0)
    val progress = (item.quantity / targetFull).toFloat().coerceIn(0f, 1f)

    GateCard(
        borderColor = if (isLow) colors.danger.copy(alpha = 0.45f) else colors.outline,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = colors.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.categoryEnum.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = if (isLow) colors.dangerSoft else colors.emeraldSoft,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isLow) "SEGERA BELI" else "AMAN",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isLow) colors.dangerText else colors.accentGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    if (item.storageLocation.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Lokasi: ${item.storageLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit ${item.name}", tint = colors.textSecondary, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${item.name}", tint = colors.textSecondary, modifier = Modifier.size(19.dp))
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${FormatUtils.formatQuantity(item.quantity)} ${item.unit}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = statusColor
                )
                Text(
                    text = "Batas min: ${FormatUtils.formatQuantity(item.minThreshold)} ${item.unit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = indicatorColor,
                trackColor = colors.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onMinusOne,
                    enabled = item.quantity > 0.0,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceVariant,
                        contentColor = colors.textPrimary
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Kurangi stok 1")
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(
                    onClick = onPlusOne,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = GateEmerald,
                        contentColor = GateCharcoal
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah stok 1")
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onPlusFive) {
                    Text("+5 ${item.unit}", color = colors.accentGreen)
                }
            }
        }
    }
}
