package com.example.data.backup

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class PdfReportSection(
    val heading: String,
    val rows: List<String>
)

data class PdfReportData(
    val fileName: String,
    val title: String,
    val subtitle: String,
    val summaryItems: List<Pair<String, String>>,
    val sections: List<PdfReportSection>
)

object PdfReportGenerator {
    private const val PAGE_WIDTH = 595 // A4 width in points
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN = 40f

    suspend fun generateAndShare(context: Context, data: PdfReportData): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
                val safeName = data.fileName.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                val outFile = File(reportsDir, "$safeName.pdf")

                val bodyFont = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT
                val titleFont = ResourcesCompat.getFont(context, R.font.amiri) ?: bodyFont

                val roseColor = Color.parseColor("#B75D73")
                val roseLight = Color.parseColor("#FBEFF2")
                val goldColor = Color.parseColor("#C59B5F")
                val inkColor = Color.parseColor("#3B242B")
                val mutedInk = Color.parseColor("#755A62")
                val dividerColor = Color.parseColor("#EAD7DC")

                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = roseColor
                    textSize = 24f
                    typeface = Typeface.create(titleFont, Typeface.BOLD)
                }
                val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = mutedInk
                    textSize = 11.5f
                    typeface = bodyFont
                }
                val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = roseColor
                    textSize = 14f
                    typeface = Typeface.create(bodyFont, Typeface.BOLD)
                }
                val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = 11f
                    typeface = bodyFont
                }
                val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkColor
                    textSize = 11f
                    typeface = Typeface.create(bodyFont, Typeface.BOLD)
                }
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                }

                val contentWidth = (PAGE_WIDTH - MARGIN * 2).toInt()
                val pdf = PdfDocument()
                var pageNumber = 1
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                var canvas: Canvas = page.canvas
                var cursorY = MARGIN

                fun drawPageFooter(c: Canvas, num: Int) {
                    strokePaint.color = dividerColor
                    strokePaint.strokeWidth = 1f
                    c.drawLine(MARGIN, PAGE_HEIGHT - 38f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 38f, strokePaint)
                    val footerLayout = rtlLayout("تطبيق محبة القرآن • صفحة $num", subtitlePaint, contentWidth)
                    c.save()
                    c.translate(MARGIN, PAGE_HEIGHT - 32f)
                    footerLayout.draw(c)
                    c.restore()
                }

                fun newPage() {
                    drawPageFooter(canvas, pageNumber)
                    pdf.finishPage(page)
                    pageNumber++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    cursorY = MARGIN
                }

                fun ensureSpace(neededHeight: Float) {
                    if (cursorY + neededHeight > PAGE_HEIGHT - 56f) {
                        newPage()
                    }
                }

                // Header Card
                val headerRect = RectF(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + 86f)
                fillPaint.color = roseLight
                canvas.drawRoundRect(headerRect, 14f, 14f, fillPaint)
                strokePaint.color = goldColor
                strokePaint.strokeWidth = 1.5f
                canvas.drawRoundRect(headerRect, 14f, 14f, strokePaint)

                val tLayout = rtlLayout(data.title, titlePaint, contentWidth - 28)
                canvas.save()
                canvas.translate(MARGIN + 14f, cursorY + 14f)
                tLayout.draw(canvas)
                canvas.restore()

                val sLayout = rtlLayout(data.subtitle, subtitlePaint, contentWidth - 28)
                canvas.save()
                canvas.translate(MARGIN + 14f, cursorY + 54f)
                sLayout.draw(canvas)
                canvas.restore()
                cursorY += 104f

                // Summary Strip
                if (data.summaryItems.isNotEmpty()) {
                    val cols = data.summaryItems.size.coerceAtMost(4)
                    val gap = 8f
                    val boxW = (contentWidth - gap * (cols - 1)) / cols
                    val chunked = data.summaryItems.chunked(cols)
                    for (row in chunked) {
                        ensureSpace(58f)
                        row.forEachIndexed { idx, (label, value) ->
                            // RTL ordering: first item on right
                            val rightIndex = (row.size - 1 - idx)
                            val left = MARGIN + rightIndex * (boxW + gap)
                            val rect = RectF(left, cursorY, left + boxW, cursorY + 48f)
                            fillPaint.color = Color.parseColor("#FFF8F6")
                            canvas.drawRoundRect(rect, 10f, 10f, fillPaint)
                            strokePaint.color = dividerColor
                            strokePaint.strokeWidth = 1f
                            canvas.drawRoundRect(rect, 10f, 10f, strokePaint)

                            val valLayout = rtlLayout(value, headingPaint, (boxW - 12).toInt(), Layout.Alignment.ALIGN_CENTER)
                            canvas.save()
                            canvas.translate(left + 6f, cursorY + 6f)
                            valLayout.draw(canvas)
                            canvas.restore()

                            val lblLayout = rtlLayout(label, subtitlePaint, (boxW - 12).toInt(), Layout.Alignment.ALIGN_CENTER)
                            canvas.save()
                            canvas.translate(left + 6f, cursorY + 26f)
                            lblLayout.draw(canvas)
                            canvas.restore()
                        }
                        cursorY += 60f
                    }
                }

                // Sections
                for (section in data.sections) {
                    ensureSpace(46f)
                    val hLayout = rtlLayout(section.heading, headingPaint, contentWidth)
                    canvas.save()
                    canvas.translate(MARGIN, cursorY)
                    hLayout.draw(canvas)
                    canvas.restore()
                    cursorY += hLayout.height + 6f

                    strokePaint.color = goldColor
                    strokePaint.strokeWidth = 1.2f
                    canvas.drawLine(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY, strokePaint)
                    cursorY += 10f

                    if (section.rows.isEmpty()) {
                        val emptyL = rtlLayout("لا توجد سجلات في هذه الفترة.", subtitlePaint, contentWidth)
                        ensureSpace(emptyL.height + 12f)
                        canvas.save()
                        canvas.translate(MARGIN, cursorY)
                        emptyL.draw(canvas)
                        canvas.restore()
                        cursorY += emptyL.height + 16f
                    } else {
                        section.rows.forEachIndexed { idx, rowText ->
                            val rLayout = rtlLayout(rowText, rowPaint, contentWidth - 20)
                            val boxH = rLayout.height + 14f
                            ensureSpace(boxH + 6f)
                            if (idx % 2 == 0) {
                                fillPaint.color = Color.parseColor("#FCF6F7")
                                canvas.drawRoundRect(
                                    RectF(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + boxH),
                                    8f, 8f, fillPaint
                                )
                            }
                            canvas.save()
                            canvas.translate(MARGIN + 10f, cursorY + 7f)
                            rLayout.draw(canvas)
                            canvas.restore()
                            cursorY += boxH + 4f
                        }
                        cursorY += 12f
                    }
                }

                drawPageFooter(canvas, pageNumber)
                pdf.finishPage(page)

                outFile.outputStream().use { pdf.writeTo(it) }
                pdf.close()
                outFile
            }.onSuccess { file ->
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, data.title)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "مشاركة أو حفظ التقرير PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }

    private fun rtlLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(alignment)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(2f, 1.1f)
            .setIncludePad(false)
            .build()
    }
}
