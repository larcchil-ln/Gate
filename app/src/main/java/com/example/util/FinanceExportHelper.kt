package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.model.ExpenseCategoryBreakdown
import com.example.model.FinanceTransaction
import com.example.model.FinanceType
import com.example.model.GateBackupSnapshot
import com.example.model.MaterialItem
import com.example.model.PayrollEntry
import com.example.model.ProgressReport
import com.example.model.ProjectFinanceSummary
import com.example.model.ReportPeriod
import com.example.model.WorkOrder
import com.example.model.Worker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object FinanceExportHelper {

    private val fullDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    private val shortDateFormat = SimpleDateFormat("dd/MM/yy", Locale.forLanguageTag("id-ID"))

    private data class PdfColumn(
        val title: String,
        val width: Float,
        val alignRight: Boolean = false
    )

    suspend fun exportPdfReport(
        context: Context,
        uri: Uri,
        period: ReportPeriod,
        periodLabel: String,
        totalIncome: Long,
        totalExpense: Long,
        cashBalance: Long,
        transactions: List<FinanceTransaction>,
        projectSummaries: List<ProjectFinanceSummary>,
        topExpenseCategories: List<ExpenseCategoryBreakdown>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pdf = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 32f
            val contentWidth = pageWidth - margin * 2f // 531f
            val footerY = pageHeight - 24f
            val bottomLimit = pageHeight - 44f

            // Palette paints
            val charcoalBgPaint = Paint().apply {
                color = Color.parseColor("#101714")
                style = Paint.Style.FILL
            }
            val emeraldBarPaint = Paint().apply {
                color = Color.parseColor("#00C875")
                style = Paint.Style.FILL
            }
            val tableHeaderBgPaint = Paint().apply {
                color = Color.parseColor("#008C52")
                style = Paint.Style.FILL
            }
            val zebraBgPaint = Paint().apply {
                color = Color.parseColor("#F5F7F6")
                style = Paint.Style.FILL
            }
            val whiteBgPaint = Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
            val kpiCardBgPaint = Paint().apply {
                color = Color.parseColor("#F7FAF8")
                style = Paint.Style.FILL
            }
            val borderPaint = Paint().apply {
                color = Color.parseColor("#CFDAD4")
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            }
            val strongBorderPaint = Paint().apply {
                color = Color.parseColor("#008C52")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            // Text paints
            val bannerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 16.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bannerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B9CBC3")
                textSize = 9.5f
            }
            val bannerBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#00C875")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#101714")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#5B6762")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#17211D")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 8.8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val tdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#17211D")
                textSize = 8.5f
            }
            val tdBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#17211D")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val tdGreenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#008C52")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val tdRedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C73441")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#78837D")
                textSize = 8.2f
            }

            fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
                val clean = text.replace("\n", " ").trim()
                if (paint.measureText(clean) <= maxWidth) return clean
                var end = clean.length
                while (end > 0 && paint.measureText(clean.substring(0, end) + "…") > maxWidth) {
                    end--
                }
                return if (end <= 0) "" else clean.substring(0, end) + "…"
            }

            fun drawCellText(
                c: Canvas,
                text: String,
                x: Float,
                width: Float,
                baselineY: Float,
                paint: Paint,
                alignRight: Boolean
            ) {
                val pad = 6f
                val maxTextWidth = (width - pad * 2f).coerceAtLeast(10f)
                val clipped = ellipsize(text, paint, maxTextWidth)
                if (alignRight) {
                    val textW = paint.measureText(clipped)
                    c.drawText(clipped, x + width - pad - textW, baselineY, paint)
                } else {
                    c.drawText(clipped, x + pad, baselineY, paint)
                }
            }

            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = 32f

            fun drawPageFooter() {
                canvas.drawLine(margin, footerY - 12f, pageWidth - margin, footerY - 12f, borderPaint)
                canvas.drawText(
                    "GATE — Sistem Operasional & Keuangan Bengkel Folding Gate",
                    margin,
                    footerY,
                    footerPaint
                )
                val pageLabel = "Halaman $pageNumber"
                val lw = footerPaint.measureText(pageLabel)
                canvas.drawText(pageLabel, pageWidth - margin - lw, footerY, footerPaint)
            }

            fun nextPage() {
                drawPageFooter()
                pdf.finishPage(page)
                pageNumber += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 34f
            }

            fun ensureSpace(needed: Float, onPageBreak: (() -> Unit)? = null) {
                if (y + needed > bottomLimit) {
                    nextPage()
                    onPageBreak?.invoke()
                }
            }

            fun drawSectionHeader(title: String) {
                ensureSpace(34f)
                canvas.drawRect(margin, y, margin + 4f, y + 13f, emeraldBarPaint)
                canvas.drawText(title, margin + 10f, y + 11f, sectionTitlePaint)
                y += 20f
            }

            fun drawTableHeader(columns: List<PdfColumn>) {
                val headerH = 22f
                canvas.drawRect(margin, y, margin + contentWidth, y + headerH, tableHeaderBgPaint)
                var cx = margin
                columns.forEach { col ->
                    drawCellText(canvas, col.title, cx, col.width, y + 14.5f, thPaint, col.alignRight)
                    cx += col.width
                }
                canvas.drawRect(margin, y, margin + contentWidth, y + headerH, strongBorderPaint)
                y += headerH
            }

            fun drawTableRow(
                columns: List<PdfColumn>,
                cells: List<Pair<String, Paint?>>,
                isZebra: Boolean
            ) {
                val rowH = 20f
                val bg = if (isZebra) zebraBgPaint else whiteBgPaint
                canvas.drawRect(margin, y, margin + contentWidth, y + rowH, bg)
                var cx = margin
                columns.forEachIndexed { idx, col ->
                    val (text, customPaint) = cells.getOrNull(idx) ?: ("" to null)
                    drawCellText(
                        c = canvas,
                        text = text,
                        x = cx,
                        width = col.width,
                        baselineY = y + 13.5f,
                        paint = customPaint ?: tdPaint,
                        alignRight = col.alignRight
                    )
                    if (idx > 0) {
                        canvas.drawLine(cx, y, cx, y + rowH, borderPaint)
                    }
                    cx += col.width
                }
                canvas.drawRect(margin, y, margin + contentWidth, y + rowH, borderPaint)
                y += rowH
            }

            // 1. Branded Header Banner
            val bannerRect = RectF(margin, y, margin + contentWidth, y + 66f)
            canvas.drawRoundRect(bannerRect, 8f, 8f, charcoalBgPaint)
            canvas.drawRect(margin, y + 6f, margin + 5f, y + 60f, emeraldBarPaint)
            canvas.drawText("GATE • LAPORAN KEUANGAN BENGKEL", margin + 16f, y + 26f, bannerTitlePaint)
            canvas.drawText(
                "Periode ${period.label}: $periodLabel   •   Dicetak: ${fullDateFormat.format(Date())}",
                margin + 16f,
                y + 45f,
                bannerSubPaint
            )
            canvas.drawText("DATA LOKAL OFFLINE", margin + contentWidth - 14f, y + 26f, bannerBadgePaint)
            y += 80f

            // 2. 4-Column KPI Summary Grid
            val netProfit = totalIncome - totalExpense
            val kpiGap = 8f
            val kpiW = (contentWidth - kpiGap * 3f) / 4f
            val kpiH = 50f
            val kpis = listOf(
                Triple("TOTAL PEMASUKAN", FormatUtils.formatRupiah(totalIncome), Color.parseColor("#008C52")),
                Triple("TOTAL PENGELUARAN", FormatUtils.formatRupiah(totalExpense), Color.parseColor("#C73441")),
                Triple(
                    "LABA / RUGI",
                    FormatUtils.formatRupiah(netProfit),
                    if (netProfit >= 0L) Color.parseColor("#008C52") else Color.parseColor("#C73441")
                ),
                Triple("SALDO KAS", FormatUtils.formatRupiah(cashBalance), Color.parseColor("#17211D"))
            )
            kpis.forEachIndexed { idx, (label, value, valColor) ->
                val kx = margin + idx * (kpiW + kpiGap)
                val rect = RectF(kx, y, kx + kpiW, y + kpiH)
                canvas.drawRoundRect(rect, 6f, 6f, kpiCardBgPaint)
                canvas.drawRoundRect(rect, 6f, 6f, borderPaint)
                canvas.drawText(ellipsize(label, kpiLabelPaint, kpiW - 14f), kx + 8f, y + 17f, kpiLabelPaint)
                kpiValuePaint.color = valColor
                canvas.drawText(ellipsize(value, kpiValuePaint, kpiW - 14f), kx + 8f, y + 37f, kpiValuePaint)
            }
            y += kpiH + 20f

            // 3. Tabel Keuangan Per Proyek
            if (projectSummaries.isNotEmpty()) {
                val projCols = listOf(
                    PdfColumn("Kode", 66f),
                    PdfColumn("Pelanggan & Pemegang", 165f),
                    PdfColumn("Pembayaran", 100f, alignRight = true),
                    PdfColumn("Total Biaya", 100f, alignRight = true),
                    PdfColumn("Laba / Rugi", 100f, alignRight = true)
                )
                drawSectionHeader("KEUANGAN PER PROYEK (${projectSummaries.size} Order)")
                drawTableHeader(projCols)

                projectSummaries.forEachIndexed { idx, p ->
                    ensureSpace(22f) {
                        drawTableHeader(projCols)
                    }
                    val leadSuffix = if (p.order.effectiveLeadName.isNotBlank()) " (${p.order.effectiveLeadName})" else ""
                    val profitPaint = if (p.profit >= 0L) tdGreenPaint else tdRedPaint
                    drawTableRow(
                        columns = projCols,
                        cells = listOf(
                            p.order.orderCode to tdBoldPaint,
                            "${p.order.customerName}$leadSuffix" to tdPaint,
                            FormatUtils.formatRupiah(p.customerPayments) to tdGreenPaint,
                            FormatUtils.formatRupiah(p.totalCosts) to tdPaint,
                            FormatUtils.formatRupiah(p.profit) to profitPaint
                        ),
                        isZebra = idx % 2 == 1
                    )
                }

                // Total Row for Projects
                val totalProjPay = projectSummaries.sumOf { it.customerPayments }
                val totalProjCost = projectSummaries.sumOf { it.totalCosts }
                val totalProjProfit = projectSummaries.sumOf { it.profit }
                ensureSpace(24f)
                drawTableRow(
                    columns = projCols,
                    cells = listOf(
                        "TOTAL" to tdBoldPaint,
                        "${projectSummaries.size} Proyek" to tdBoldPaint,
                        FormatUtils.formatRupiah(totalProjPay) to tdGreenPaint,
                        FormatUtils.formatRupiah(totalProjCost) to tdBoldPaint,
                        FormatUtils.formatRupiah(totalProjProfit) to (if (totalProjProfit >= 0L) tdGreenPaint else tdRedPaint)
                    ),
                    isZebra = true
                )
                y += 18f
            }

            // 4. Tabel Pengeluaran Terbesar per Kategori
            if (topExpenseCategories.isNotEmpty()) {
                val expCols = listOf(
                    PdfColumn("Kategori Pengeluaran", 271f),
                    PdfColumn("Total Pengeluaran", 150f, alignRight = true),
                    PdfColumn("Porsi (%)", 110f, alignRight = true)
                )
                drawSectionHeader("PENGELUARAN TERBESAR PER KATEGORI")
                drawTableHeader(expCols)

                topExpenseCategories.forEachIndexed { idx, item ->
                    ensureSpace(22f) {
                        drawTableHeader(expCols)
                    }
                    val pct = String.format(Locale.US, "%.1f%%", item.percentage * 100f)
                    drawTableRow(
                        columns = expCols,
                        cells = listOf(
                            item.category.label to tdPaint,
                            FormatUtils.formatRupiah(item.amount) to tdRedPaint,
                            pct to tdBoldPaint
                        ),
                        isZebra = idx % 2 == 1
                    )
                }
                y += 18f
            }

            // 5. Tabel Rincian Transaksi
            val txCols = listOf(
                PdfColumn("Tanggal", 64f),
                PdfColumn("Kategori / Order", 132f),
                PdfColumn("Metode", 68f),
                PdfColumn("Keterangan", 162f),
                PdfColumn("Nominal", 105f, alignRight = true)
            )
            drawSectionHeader("RINCIAN TRANSAKSI (${transactions.size})")
            drawTableHeader(txCols)

            if (transactions.isEmpty()) {
                ensureSpace(22f)
                drawTableRow(
                    columns = txCols,
                    cells = listOf(
                        "-" to tdPaint,
                        "Tidak ada transaksi pada periode ini" to tdPaint,
                        "-" to tdPaint,
                        "-" to tdPaint,
                        "Rp 0" to tdPaint
                    ),
                    isZebra = false
                )
            } else {
                transactions.forEachIndexed { idx, tx ->
                    ensureSpace(22f) {
                        drawTableHeader(txCols)
                    }
                    val dateStr = shortDateFormat.format(Date(tx.transactionDateMillis))
                    val orderTag = if (tx.orderCode.isNotBlank()) " [${tx.orderCode}]" else ""
                    val isIncome = tx.typeEnum == FinanceType.PEMASUKAN
                    val sign = if (isIncome) "+" else "-"
                    val nominalPaint = if (isIncome) tdGreenPaint else tdRedPaint
                    drawTableRow(
                        columns = txCols,
                        cells = listOf(
                            dateStr to tdPaint,
                            "${tx.categoryEnum.label}$orderTag" to tdBoldPaint,
                            tx.paymentMethodEnum.label to tdPaint,
                            tx.note.ifBlank { tx.materialName.ifBlank { "-" } } to tdPaint,
                            "$sign${FormatUtils.formatRupiah(tx.amount)}" to nominalPaint
                        ),
                        isZebra = idx % 2 == 1
                    )
                }
            }

            drawPageFooter()
            pdf.finishPage(page)

            context.contentResolver.openOutputStream(uri)?.use { out ->
                pdf.writeTo(out)
            } ?: error("Tidak dapat membuka lokasi file untuk menyimpan PDF.")
            pdf.close()
        }
    }

    suspend fun exportExcelXlsx(
        context: Context,
        uri: Uri,
        period: ReportPeriod,
        periodLabel: String,
        totalIncome: Long,
        totalExpense: Long,
        cashBalance: Long,
        transactions: List<FinanceTransaction>,
        projectSummaries: List<ProjectFinanceSummary>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val summaryRows = listOf(
                listOf("LAPORAN KEUANGAN GATE", ""),
                listOf("Periode (${period.label})", periodLabel),
                listOf("Dicetak", fullDateFormat.format(Date())),
                listOf("Total Pemasukan", totalIncome.toString()),
                listOf("Total Pengeluaran", totalExpense.toString()),
                listOf("Laba / Rugi Periode", (totalIncome - totalExpense).toString()),
                listOf("Saldo Kas Keseluruhan", cashBalance.toString())
            )

            val txHeader = listOf("Tanggal", "Tipe", "Kategori", "Nominal (Rp)", "Metode", "Order", "Bahan", "Keterangan")
            val txRows = listOf(txHeader) + transactions.map { tx ->
                listOf(
                    fullDateFormat.format(Date(tx.transactionDateMillis)),
                    tx.typeEnum.label,
                    tx.categoryEnum.label,
                    tx.amount.toString(),
                    tx.paymentMethodEnum.label,
                    listOf(tx.orderCode, tx.orderTitle).filter { it.isNotBlank() }.joinToString(" - "),
                    tx.materialName,
                    tx.note
                )
            }

            val projHeader = listOf("Kode Order", "Pelanggan", "Pemegang Proyek", "Pembayaran Pelanggan", "Biaya Bahan", "Biaya Tenaga Kerja", "Biaya Operasional", "Total Biaya", "Keuntungan")
            val projRows = listOf(projHeader) + projectSummaries.map { p ->
                listOf(
                    p.order.orderCode,
                    p.order.customerName,
                    p.order.effectiveLeadName,
                    p.customerPayments.toString(),
                    p.materialCosts.toString(),
                    p.laborCosts.toString(),
                    p.operationalCosts.toString(),
                    p.totalCosts.toString(),
                    p.profit.toString()
                )
            }

            val xlsxBytes = buildMinimalXlsx(
                sheets = listOf(
                    "Ringkasan" to summaryRows,
                    "Transaksi" to txRows,
                    "Per Proyek" to projRows
                )
            )
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(xlsxBytes)
            } ?: error("Tidak dapat membuka lokasi file untuk menyimpan Excel.")
        }
    }

    suspend fun exportBackupJson(
        context: Context,
        uri: Uri,
        snapshot: GateBackupSnapshot
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject().apply {
                put("app", "GATE")
                put("version", 3)
                put("exportedAt", System.currentTimeMillis())

                put("workers", JSONArray().apply {
                    snapshot.workers.forEach { w ->
                        put(JSONObject().apply {
                            put("id", w.id)
                            put("name", w.name)
                            put("role", w.role)
                            put("phone", w.phone)
                            put("payScheme", w.payScheme)
                            put("baseRate", w.baseRate)
                            put("active", w.active)
                            put("createdAt", w.createdAt)
                            put("updatedAt", w.updatedAt)
                        })
                    }
                })

                put("workOrders", JSONArray().apply {
                    snapshot.workOrders.forEach { o ->
                        put(JSONObject().apply {
                            put("id", o.id)
                            put("orderCode", o.orderCode)
                            put("customerName", o.customerName)
                            put("customerPhone", o.customerPhone)
                            put("address", o.address)
                            put("stage", o.stage)
                            put("assigneeId", o.assigneeId)
                            put("assigneeName", o.assigneeName)
                            put("projectLeadId", o.projectLeadId)
                            put("projectLeadName", o.projectLeadName)
                            put("teamWorkerIds", o.teamWorkerIds)
                            put("teamWorkerNames", o.teamWorkerNames)
                            put("targetDate", o.targetDate)
                            put("widthCm", o.widthCm)
                            put("heightCm", o.heightCm)
                            put("gateModel", o.gateModel)
                            put("railType", o.railType)
                            put("openingSide", o.openingSide)
                            put("surveyNotes", o.surveyNotes)
                            put("locationPhotoBase64", o.locationPhotoBase64 ?: JSONObject.NULL)
                            put("latestProgressNote", o.latestProgressNote)
                            put("createdAt", o.createdAt)
                            put("updatedAt", o.updatedAt)
                        })
                    }
                })

                put("progressReports", JSONArray().apply {
                    snapshot.progressReports.forEach { r ->
                        put(JSONObject().apply {
                            put("id", r.id)
                            put("orderId", r.orderId)
                            put("orderTitle", r.orderTitle)
                            put("workerName", r.workerName)
                            put("stage", r.stage)
                            put("note", r.note)
                            put("photoBase64", r.photoBase64 ?: JSONObject.NULL)
                            put("createdAt", r.createdAt)
                            put("updatedAt", r.updatedAt)
                        })
                    }
                })

                put("materials", JSONArray().apply {
                    snapshot.materials.forEach { m ->
                        put(JSONObject().apply {
                            put("id", m.id)
                            put("name", m.name)
                            put("category", m.category)
                            put("quantity", m.quantity)
                            put("minThreshold", m.minThreshold)
                            put("unit", m.unit)
                            put("storageLocation", m.storageLocation)
                            put("createdAt", m.createdAt)
                            put("updatedAt", m.updatedAt)
                        })
                    }
                })

                put("payrollEntries", JSONArray().apply {
                    snapshot.payrollEntries.forEach { p ->
                        put(JSONObject().apply {
                            put("id", p.id)
                            put("workerId", p.workerId)
                            put("workerName", p.workerName)
                            put("entryType", p.entryType)
                            put("amount", p.amount)
                            put("quantityLabel", p.quantityLabel)
                            put("orderId", p.orderId)
                            put("orderRefTitle", p.orderRefTitle)
                            put("note", p.note)
                            put("settled", p.settled)
                            put("dateLabel", p.dateLabel)
                            put("createdAt", p.createdAt)
                            put("updatedAt", p.updatedAt)
                        })
                    }
                })

                put("financeTransactions", JSONArray().apply {
                    snapshot.financeTransactions.forEach { f ->
                        put(JSONObject().apply {
                            put("id", f.id)
                            put("type", f.type)
                            put("category", f.category)
                            put("amount", f.amount)
                            put("transactionDateMillis", f.transactionDateMillis)
                            put("paymentMethod", f.paymentMethod)
                            put("orderId", f.orderId)
                            put("orderCode", f.orderCode)
                            put("orderTitle", f.orderTitle)
                            put("materialId", f.materialId)
                            put("materialName", f.materialName)
                            put("linkedPayrollId", f.linkedPayrollId)
                            put("note", f.note)
                            put("proofPhotoBase64", f.proofPhotoBase64 ?: JSONObject.NULL)
                            put("createdAt", f.createdAt)
                            put("updatedAt", f.updatedAt)
                        })
                    }
                })
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Tidak dapat membuka file untuk backup.")
        }
    }

    suspend fun parseBackupJson(context: Context, uri: Uri): Result<GateBackupSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                val jsonText = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Tidak dapat membaca file backup.")

                val root = JSONObject(jsonText)
                require(root.optString("app") == "GATE") { "File bukan backup valid aplikasi GATE." }

                val workers = buildList {
                    val arr = root.optJSONArray("workers") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            Worker(
                                id = o.getString("id"),
                                name = o.optString("name"),
                                role = o.optString("role"),
                                phone = o.optString("phone"),
                                payScheme = o.optString("payScheme"),
                                baseRate = o.optLong("baseRate"),
                                active = o.optBoolean("active", true),
                                createdAt = o.optLong("createdAt"),
                                updatedAt = o.optLong("updatedAt")
                            )
                        )
                    }
                }

                val orders = buildList {
                    val arr = root.optJSONArray("workOrders") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val assigneeId = o.optString("assigneeId")
                        val assigneeName = o.optString("assigneeName")
                        add(
                            WorkOrder(
                                id = o.getString("id"),
                                orderCode = o.optString("orderCode"),
                                customerName = o.optString("customerName"),
                                customerPhone = o.optString("customerPhone"),
                                address = o.optString("address"),
                                stage = o.optString("stage"),
                                assigneeId = assigneeId,
                                assigneeName = assigneeName,
                                projectLeadId = o.optString("projectLeadId", assigneeId),
                                projectLeadName = o.optString("projectLeadName", assigneeName),
                                teamWorkerIds = o.optString("teamWorkerIds", assigneeId),
                                teamWorkerNames = o.optString("teamWorkerNames", assigneeName),
                                targetDate = o.optString("targetDate"),
                                widthCm = o.optDouble("widthCm", 0.0),
                                heightCm = o.optDouble("heightCm", 0.0),
                                gateModel = o.optString("gateModel"),
                                railType = o.optString("railType"),
                                openingSide = o.optString("openingSide"),
                                surveyNotes = o.optString("surveyNotes"),
                                locationPhotoBase64 = if (o.isNull("locationPhotoBase64")) null else o.optString("locationPhotoBase64"),
                                latestProgressNote = o.optString("latestProgressNote"),
                                createdAt = o.optLong("createdAt"),
                                updatedAt = o.optLong("updatedAt")
                            )
                        )
                    }
                }

                val reports = buildList {
                    val arr = root.optJSONArray("progressReports") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            ProgressReport(
                                id = o.getString("id"),
                                orderId = o.optString("orderId"),
                                orderTitle = o.optString("orderTitle"),
                                workerName = o.optString("workerName"),
                                stage = o.optString("stage"),
                                note = o.optString("note"),
                                photoBase64 = if (o.isNull("photoBase64")) null else o.optString("photoBase64"),
                                createdAt = o.optLong("createdAt"),
                                updatedAt = o.optLong("updatedAt")
                            )
                        )
                    }
                }

                val materials = buildList {
                    val arr = root.optJSONArray("materials") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            MaterialItem(
                                id = o.getString("id"),
                                name = o.optString("name"),
                                category = o.optString("category"),
                                quantity = o.optDouble("quantity", 0.0),
                                minThreshold = o.optDouble("minThreshold", 5.0),
                                unit = o.optString("unit"),
                                storageLocation = o.optString("storageLocation"),
                                createdAt = o.optLong("createdAt"),
                                updatedAt = o.optLong("updatedAt")
                            )
                        )
                    }
                }

                val payrolls = buildList {
                    val arr = root.optJSONArray("payrollEntries") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            PayrollEntry(
                                id = o.getString("id"),
                                workerId = o.optString("workerId"),
                                workerName = o.optString("workerName"),
                                entryType = o.optString("entryType"),
                                amount = o.optLong("amount"),
                                quantityLabel = o.optString("quantityLabel"),
                                orderId = o.optString("orderId", ""),
                                orderRefTitle = o.optString("orderRefTitle"),
                                note = o.optString("note"),
                                settled = o.optBoolean("settled", false),
                                dateLabel = o.optString("dateLabel"),
                                createdAt = o.optLong("createdAt"),
                                updatedAt = o.optLong("updatedAt")
                            )
                        )
                    }
                }

                val finances = buildList {
                    val arr = root.optJSONArray("financeTransactions") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            FinanceTransaction(
                                id = o.getString("id"),
                                type = o.optString("type"),
                                category = o.optString("category"),
                                amount = o.optLong("amount"),
                                transactionDateMillis = o.optLong("transactionDateMillis"),
                                paymentMethod = o.optString("paymentMethod"),
                                orderId = o.optString("orderId"),
                                orderCode = o.optString("orderCode"),
                                orderTitle = o.optString("orderTitle"),
                                materialId = o.optString("materialId"),
                                materialName = o.optString("materialName"),
                                linkedPayrollId = o.optString("linkedPayrollId"),
                                note = o.optString("note"),
                                proofPhotoBase64 = if (o.isNull("proofPhotoBase64")) null else o.optString("proofPhotoBase64"),
                                createdAt = o.optLong("createdAt"),
                                updatedAt = o.optLong("updatedAt")
                            )
                        )
                    }
                }

                GateBackupSnapshot(
                    workers = workers,
                    workOrders = orders,
                    progressReports = reports,
                    materials = materials,
                    payrollEntries = payrolls,
                    financeTransactions = finances
                )
            }
        }

    // Pure-Kotlin standard OpenXML .xlsx generator (no external dependencies)
    private fun buildMinimalXlsx(sheets: List<Pair<String, List<List<String>>>>): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            fun putXml(path: String, xml: String) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(xml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val sheetOverrides = sheets.indices.joinToString("\n") { idx ->
                """<Override PartName="/xl/worksheets/sheet${idx + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>"""
            }
            putXml(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  $sheetOverrides
</Types>"""
            )

            putXml(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            )

            val sheetEntries = sheets.mapIndexed { idx, (name, _) ->
                """<sheet name="${escapeXml(name)}" sheetId="${idx + 1}" r:id="rId${idx + 1}"/>"""
            }.joinToString("\n")
            putXml(
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    $sheetEntries
  </sheets>
</workbook>"""
            )

            val wbRels = sheets.indices.joinToString("\n") { idx ->
                """<Relationship Id="rId${idx + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${idx + 1}.xml"/>"""
            }
            putXml(
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  $wbRels
</Relationships>"""
            )

            sheets.forEachIndexed { idx, (_, rows) ->
                val rowsXml = rows.mapIndexed { rIdx, row ->
                    val rNum = rIdx + 1
                    val cells = row.mapIndexed { cIdx, cellVal ->
                        val colName = columnRef(cIdx) + rNum
                        val numeric = cellVal.toLongOrNull()
                        if (numeric != null && rIdx > 0) {
                            """<c r="$colName"><v>$numeric</v></c>"""
                        } else {
                            """<c r="$colName" t="inlineStr"><is><t>${escapeXml(cellVal)}</t></is></c>"""
                        }
                    }.joinToString("")
                    """<row r="$rNum">$cells</row>"""
                }.joinToString("\n")

                putXml(
                    "xl/worksheets/sheet${idx + 1}.xml",
                    """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
    $rowsXml
  </sheetData>
</worksheet>"""
                )
            }
        }
        return baos.toByteArray()
    }

    private fun columnRef(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.append(('A' + (n % 26)))
            n = n / 26 - 1
        }
        return sb.reverse().toString()
    }

    private fun escapeXml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
