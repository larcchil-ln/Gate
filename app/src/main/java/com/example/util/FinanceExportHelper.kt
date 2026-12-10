package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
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
            val margin = 40f

            val titlePaint = Paint().apply {
                color = Color.parseColor("#101714")
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.parseColor("#008C52")
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#17211D")
                textSize = 10.5f
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#78837D")
                textSize = 9.5f
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#E0E7E3")
                strokeWidth = 1f
            }

            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = 48f

            fun ensureSpace(needed: Float) {
                if (y + needed > pageHeight - 44f) {
                    pdf.finishPage(page)
                    pageNumber += 1
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 48f
                }
            }

            // Header
            canvas.drawText("LAPORAN KEUANGAN GATE", margin, y, titlePaint)
            y += 18f
            canvas.drawText("Periode ${period.label}: $periodLabel  •  Dicetak: ${fullDateFormat.format(Date())}", margin, y, mutedPaint)
            y += 14f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 22f

            // Summary section
            canvas.drawText("ARUS KAS & LABA RUGI PERIODE", margin, y, sectionPaint)
            y += 18f
            val netProfit = totalIncome - totalExpense
            canvas.drawText("Total Pemasukan      : ${FormatUtils.formatRupiah(totalIncome)}", margin, y, bodyPaint)
            y += 15f
            canvas.drawText("Total Pengeluaran    : ${FormatUtils.formatRupiah(totalExpense)}", margin, y, bodyPaint)
            y += 15f
            canvas.drawText("Laba / Rugi Periode  : ${FormatUtils.formatRupiah(netProfit)}", margin, y, bodyPaint)
            y += 15f
            canvas.drawText("Saldo Kas Keseluruhan: ${FormatUtils.formatRupiah(cashBalance)}", margin, y, bodyPaint)
            y += 22f

            // Top Expenses
            if (topExpenseCategories.isNotEmpty()) {
                ensureSpace(80f)
                canvas.drawText("KATEGORI PENGELUARAN TERBESAR", margin, y, sectionPaint)
                y += 16f
                topExpenseCategories.take(6).forEach { item ->
                    ensureSpace(16f)
                    val pct = (item.percentage * 100).toInt()
                    canvas.drawText("- ${item.category.label}: ${FormatUtils.formatRupiah(item.amount)} ($pct%)", margin, y, bodyPaint)
                    y += 14f
                }
                y += 12f
            }

            // Project Summary
            if (projectSummaries.isNotEmpty()) {
                ensureSpace(60f)
                canvas.drawText("KEUANGAN PER PROYEK", margin, y, sectionPaint)
                y += 16f
                projectSummaries.forEach { p ->
                    ensureSpace(34f)
                    canvas.drawText(
                        "${p.order.orderCode} - ${p.order.customerName} | Bayar: ${FormatUtils.formatRupiah(p.customerPayments)} | Biaya: ${FormatUtils.formatRupiah(p.totalCosts)} | Laba: ${FormatUtils.formatRupiah(p.profit)}",
                        margin,
                        y,
                        bodyPaint
                    )
                    y += 15f
                }
                y += 12f
            }

            // Transactions
            ensureSpace(50f)
            canvas.drawText("RINCIAN TRANSAKSI (${transactions.size})", margin, y, sectionPaint)
            y += 16f
            transactions.forEach { tx ->
                ensureSpace(32f)
                val dateStr = fullDateFormat.format(Date(tx.transactionDateMillis))
                val sign = if (tx.typeEnum == FinanceType.PEMASUKAN) "+" else "-"
                val orderPart = if (tx.orderCode.isNotBlank()) " [${tx.orderCode}]" else ""
                canvas.drawText(
                    "$dateStr | ${tx.categoryEnum.label}$orderPart | $sign${FormatUtils.formatRupiah(tx.amount)} (${tx.paymentMethodEnum.label})",
                    margin,
                    y,
                    bodyPaint
                )
                y += 13f
                if (tx.note.isNotBlank()) {
                    canvas.drawText("   Ket: ${tx.note.take(75)}", margin, y, mutedPaint)
                    y += 13f
                }
            }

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

            val projHeader = listOf("Kode Order", "Pelanggan", "Pembayaran Pelanggan", "Biaya Bahan", "Biaya Tenaga Kerja", "Biaya Operasional", "Total Biaya", "Keuntungan")
            val projRows = listOf(projHeader) + projectSummaries.map { p ->
                listOf(
                    p.order.orderCode,
                    p.order.customerName,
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
                put("version", 2)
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
                        add(
                            WorkOrder(
                                id = o.getString("id"),
                                orderCode = o.optString("orderCode"),
                                customerName = o.optString("customerName"),
                                customerPhone = o.optString("customerPhone"),
                                address = o.optString("address"),
                                stage = o.optString("stage"),
                                assigneeId = o.optString("assigneeId"),
                                assigneeName = o.optString("assigneeName"),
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
