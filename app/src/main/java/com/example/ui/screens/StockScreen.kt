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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MaterialCategory
import com.example.model.MaterialItem
import com.example.ui.components.EmptyWorkshopState
import com.example.ui.components.GateCard
import com.example.ui.components.GateEmeraldTopHeader
import com.example.ui.components.GatePillTab
import com.example.ui.theme.GateCharcoal
import com.example.ui.theme.GateEmerald
import com.example.ui.theme.GateForestMid
import com.example.ui.theme.GateThemeColors
import com.example.ui.theme.GateWhite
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
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val lowStockItems = remember(materials) { materials.filter { it.lowStock } }
    val filtered = remember(materials, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        materials.filter { item ->
            val matchCat = selectedCategory == null || item.categoryEnum == selectedCategory
            val matchQ = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.storageLocation.lowercase().contains(q) ||
                item.categoryEnum.label.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    Scaffold(
        containerColor = colors.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = if (colors.isOledDark) GateEmerald else GateForestMid,
                contentColor = if (colors.isOledDark) GateCharcoal else GateWhite,
                shape = RoundedCornerShape(99.dp),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Tambah Stok", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("fab_add_material")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            GateEmeraldTopHeader(
                title = "Stok",
                subtitle = "Besi hollow, rel, roda, cat & pengingat otomatis",
                badgeText = "${materials.size} Jenis",
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah bahan",
                            tint = GateWhite
                        )
                    }
                },
                bottomContent = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari bahan, kategori, atau lokasi...") },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colors.accentGreen
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.surface,
                            unfocusedContainerColor = colors.surface,
                            focusedBorderColor = GateEmerald,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GatePillTab(
                    label = "Semua (${materials.size})",
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) }
                )
                MaterialCategory.entries.forEach { cat ->
                    val count = materials.count { it.categoryEnum == cat }
                    if (count > 0 || selectedCategory == cat) {
                        GatePillTab(
                            label = "${cat.label} ($count)",
                            selected = selectedCategory == cat,
                            onClick = {
                                onSelectCategory(if (selectedCategory == cat) null else cat)
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = lowStockItems.isNotEmpty()) {
                GateCard(
                    containerColor = colors.dangerSoft,
                    borderColor = colors.danger.copy(alpha = 0.35f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 10.dp)
                        .testTag("stock_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Stok Menipis",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.dangerText
                            )
                            Text(
                                text = lowStockItems.joinToString(", ") { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.dangerText.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = colors.danger.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${lowStockItems.size} item",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.dangerText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyWorkshopState(
                    title = if (materials.isEmpty()) "Daftar Stok Bahan Kosong" else "Bahan Tidak Ditemukan",
                    subtitle = if (materials.isEmpty()) {
                        "Tambahkan besi hollow, rel, roda bearing, cat, dan aksesoris agar bengkel mendapat peringatan otomatis saat stok menipis."
                    } else {
                        "Ubah kata kunci pencarian atau pilih kategori bahan lainnya."
                    },
                    actionLabel = "Tambah Bahan Pertama",
                    onAction = { showCreateDialog = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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

private fun materialCategoryIcon(category: MaterialCategory): ImageVector = when (category) {
    MaterialCategory.BESI_HOLLOW -> Icons.Rounded.Straighten
    MaterialCategory.REL -> Icons.Rounded.Build
    MaterialCategory.RODA -> Icons.Rounded.Settings
    MaterialCategory.CAT -> Icons.Rounded.FormatPaint
    MaterialCategory.DAUN_PLAT -> Icons.Rounded.Layers
    MaterialCategory.KUNCI_AKSESORIS -> Icons.Rounded.Lock
    MaterialCategory.LAINNYA -> Icons.Rounded.Inventory2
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
    val isOut = item.quantity <= 0.0
    val isLow = item.lowStock
    val badgeBg = when {
        isOut -> colors.dangerSoft
        isLow -> colors.warningSoft
        else -> colors.emeraldSoft
    }
    val badgeFg = when {
        isOut -> colors.dangerText
        isLow -> colors.warningText
        else -> colors.accentGreen
    }
    val statusLabel = when {
        isOut -> "Habis"
        isLow -> "Menipis"
        else -> "Aman"
    }
    val indicatorColor = when {
        isOut -> colors.danger
        isLow -> colors.warning
        else -> colors.emerald
    }
    val targetFull = (item.minThreshold * 2.0).coerceAtLeast(10.0)
    val progress = (item.quantity / targetFull).toFloat().coerceIn(0f, 1f)

    GateCard(
        borderColor = if (isLow) colors.danger.copy(alpha = 0.4f) else colors.outline,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = materialCategoryIcon(item.categoryEnum),
                        contentDescription = item.categoryEnum.label,
                        tint = badgeFg,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            item.categoryEnum.label,
                            item.storageLocation.takeIf { it.isNotBlank() }?.let { "Lokasi: $it" }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${FormatUtils.formatQuantity(item.quantity)} ${item.unit}  (Min: ${FormatUtils.formatQuantity(item.minThreshold)})",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isLow) colors.danger else colors.textPrimary
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = indicatorColor,
                trackColor = colors.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit ${item.name}", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus ${item.name}", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onMinusOne,
                        enabled = item.quantity > 0.0,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = colors.surfaceVariant,
                            contentColor = colors.textPrimary
                        ),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Kurangi stok 1", modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    FilledTonalIconButton(
                        onClick = onPlusOne,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = GateEmerald,
                            contentColor = GateCharcoal
                        ),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Tambah stok 1", modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    TextButton(onClick = onPlusFive) {
                        Text("+5 ${item.unit}", color = colors.accentGreen)
                    }
                }
            }
        }
    }
}
