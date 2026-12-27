package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.Chapter
import com.example.data.model.GujaratiStudyMaterialItem
import com.example.data.model.Subject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates multi-page Gujarati-medium A4 PDFs (Chapter Notes, Textbook Compilations,
 * and Formula Sheets) using native Android PdfDocument + StaticLayout.
 */
object StudyMaterialPdfGenerator {

    private const val TAG = "StudyMaterialPdf"
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 36f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - 72) // 523 px
    private const val BOTTOM_LIMIT = 790f

    private fun getPdfDirectory(context: Context): File {
        val dir = File(context.filesDir, "study_pdfs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun sanitizeFileName(raw: String): String {
        val cleaned = raw
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .replace(Regex("\\s+"), "_")
            .trim('_')
        return (if (cleaned.isBlank()) "Sarthi_Study_Material" else cleaned).take(60)
    }

    fun getItemPdfFileName(item: GujaratiStudyMaterialItem): String {
        return "${sanitizeFileName(item.id)}.pdf"
    }

    fun getExistingPdf(context: Context, fileName: String): File? {
        val f = File(getPdfDirectory(context), fileName)
        return if (f.exists() && f.length() > 0L) f else null
    }

    fun listDownloadedPdfNames(context: Context): Set<String> {
        val dir = File(context.filesDir, "study_pdfs")
        if (!dir.exists()) return emptySet()
        return dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".pdf") && it.length() > 0L }
            ?.map { it.name }
            ?.toSet()
            ?: emptySet()
    }

    data class PdfSectionBlock(
        val heading: String,
        val formulas: List<String> = emptyList(),
        val body: String = "",
        val keyPoints: List<String> = emptyList()
    )

    fun generateItemPdf(
        context: Context,
        item: GujaratiStudyMaterialItem
    ): File? {
        val block = PdfSectionBlock(
            heading = "${item.chapterTitle} — ${item.title}",
            formulas = item.keyFormulas,
            body = item.content,
            keyPoints = item.keyPoints
        )
        return writeMultiPagePdf(
            context = context,
            fileName = getItemPdfFileName(item),
            bannerTitle = item.subjectName,
            bannerSubtitle = "${item.standard} • ${item.category.gujaratiLabel} • ${item.subtitle}",
            sections = listOf(block)
        )
    }

    fun generateSubjectBundlePdf(
        context: Context,
        fileName: String,
        standard: String,
        subjectName: String,
        bundleSubtitle: String,
        items: List<GujaratiStudyMaterialItem>
    ): File? {
        val sections = items.map { item ->
            PdfSectionBlock(
                heading = "${item.chapterTitle}: ${item.title}",
                formulas = item.keyFormulas,
                body = item.content,
                keyPoints = item.keyPoints
            )
        }
        return writeMultiPagePdf(
            context = context,
            fileName = fileName,
            bannerTitle = "$standard • $subjectName",
            bannerSubtitle = bundleSubtitle,
            sections = sections
        )
    }

    fun generateChapterPdf(
        context: Context,
        subject: Subject,
        chapter: Chapter,
        swadhyayList: List<Pair<String, String>>
    ): File? {
        val blocks = mutableListOf<PdfSectionBlock>()
        chapter.topics.forEachIndexed { idx, topic ->
            blocks.add(
                PdfSectionBlock(
                    heading = "${idx + 1}. ${topic.name}",
                    body = topic.content,
                    keyPoints = topic.keyPoints
                )
            )
        }
        if (swadhyayList.isNotEmpty()) {
            val qaBody = swadhyayList.mapIndexed { idx, (q, a) ->
                "પ્રશ્ન ${idx + 1}: $q\nઉત્તર: $a"
            }.joinToString("\n\n")
            blocks.add(
                PdfSectionBlock(
                    heading = "પાઠ્યપુસ્તક સ્વાધ્યાય પ્રશ્નોત્તર (${swadhyayList.size} પ્રશ્નો)",
                    body = qaBody
                )
            )
        }
        val fileName = "${sanitizeFileName("${subject.id}_${chapter.id}")}.pdf"
        return writeMultiPagePdf(
            context = context,
            fileName = fileName,
            bannerTitle = "${subject.standard} • ${subject.name}",
            bannerSubtitle = "${chapter.title} — સંપૂર્ણ પ્રકરણ નોંધ અને સ્વાધ્યાય PDF",
            sections = blocks
        )
    }

    /**
     * Generates a printable A4 summary notes PDF sheet for a 3D Full-Chapter course.
     */
    fun generateCourseSummaryPdf(
        context: Context,
        courseTitle: String,
        standard: String,
        subjectName: String,
        completedCount: Int,
        totalEpisodes: Int,
        formulas: List<String>,
        summaryPoints: List<String>,
        bookmarkNotes: List<String>
    ): File? {
        val blocks = mutableListOf<PdfSectionBlock>()
        if (formulas.isNotEmpty()) {
            blocks.add(
                PdfSectionBlock(
                    heading = "મુખ્ય સૂત્રો અને નિયમો (Key Formulas)",
                    formulas = formulas
                )
            )
        }
        if (summaryPoints.isNotEmpty()) {
            blocks.add(
                PdfSectionBlock(
                    heading = "પ્રકરણનો અંતિમ સારાંશ (Revision Notes)",
                    keyPoints = summaryPoints
                )
            )
        }
        if (bookmarkNotes.isNotEmpty()) {
            blocks.add(
                PdfSectionBlock(
                    heading = "મારા સાચવેલા બુકમાર્ક મુદ્દા (${bookmarkNotes.size})",
                    body = bookmarkNotes.mapIndexed { idx, n -> "${idx + 1}. $n" }.joinToString("\n\n")
                )
            )
        }
        if (blocks.isEmpty()) {
            blocks.add(
                PdfSectionBlock(
                    heading = courseTitle,
                    body = "આ પ્રકરણનો સંપૂર્ણ 3D કોર્સ ($completedCount/$totalEpisodes ભાગ પૂર્ણ)."
                )
            )
        }
        val fileName = "3D_Summary_${sanitizeFileName(courseTitle)}.pdf"
        return writeMultiPagePdf(
            context = context,
            fileName = fileName,
            bannerTitle = "$standard • $subjectName",
            bannerSubtitle = "$courseTitle — પ્રિન્ટેબલ સારાંશ શીટ ($completedCount/$totalEpisodes ભાગ પૂર્ણ)",
            sections = blocks
        )
    }

    private fun writeMultiPagePdf(
        context: Context,
        fileName: String,
        bannerTitle: String,
        bannerSubtitle: String,
        sections: List<PdfSectionBlock>
    ): File? {
        val document = PdfDocument()
        val dateText = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        val headerGradient = Paint().apply {
            shader = LinearGradient(
                0f, 0f, PAGE_WIDTH.toFloat(), 112f,
                Color.rgb(67, 56, 202),
                Color.rgb(15, 118, 110),
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        val titleTextPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subTextPaint = TextPaint().apply {
            color = Color.rgb(224, 242, 254)
            textSize = 10.5f
            isAntiAlias = true
        }
        val sectionHeadingPaint = TextPaint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val labelPaint = TextPaint().apply {
            color = Color.rgb(79, 70, 229)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val formulaPaint = TextPaint().apply {
            color = Color.rgb(120, 53, 15)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = TextPaint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10.5f
            isAntiAlias = true
        }
        val pointPaint = TextPaint().apply {
            color = Color.rgb(21, 128, 61)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val footerPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.5f
            isAntiAlias = true
        }
        val formulaBoxBg = Paint().apply {
            color = Color.rgb(254, 243, 199)
            isAntiAlias = true
        }
        val formulaBoxBorder = Paint().apply {
            color = Color.rgb(245, 158, 11)
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1f
        }

        var pageNum = 1
        var currentPage = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        )
        var canvas: Canvas = currentPage.canvas

        // First page banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 108f, headerGradient)
        drawWrappedText(
            canvas = canvas,
            text = bannerTitle,
            paint = titleTextPaint,
            x = MARGIN_H,
            y = 22f,
            width = CONTENT_WIDTH
        )
        drawWrappedText(
            canvas = canvas,
            text = bannerSubtitle,
            paint = subTextPaint,
            x = MARGIN_H,
            y = 52f,
            width = CONTENT_WIDTH
        )
        canvas.drawText("અભ્યાસ સારથી (GSEB ગુજરાતી માધ્યમ)  •  તારીખ: $dateText", MARGIN_H, 92f, subTextPaint)

        var currentY = 126f

        fun finishCurrentAndStartNextPage() {
            drawPageFooter(canvas, pageNum, footerPaint, dividerPaint)
            document.finishPage(currentPage)
            pageNum++
            currentPage = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            )
            canvas = currentPage.canvas
            canvas.drawText(
                "$bannerTitle (ચાલુ...)",
                MARGIN_H,
                28f,
                footerPaint
            )
            canvas.drawLine(MARGIN_H, 34f, PAGE_WIDTH - MARGIN_H, 34f, dividerPaint)
            currentY = 48f
        }

        fun ensureSpace(neededHeight: Float) {
            if (currentY + neededHeight > BOTTOM_LIMIT) {
                finishCurrentAndStartNextPage()
            }
        }

        sections.forEachIndexed { idx, block ->
            if (idx > 0) {
                ensureSpace(36f)
                canvas.drawLine(MARGIN_H, currentY, PAGE_WIDTH - MARGIN_H, currentY, dividerPaint)
                currentY += 14f
            }

            // Section Heading
            val headingLayout = buildStaticLayout(block.heading, sectionHeadingPaint, CONTENT_WIDTH)
            ensureSpace(headingLayout.height + 10f)
            canvas.save()
            canvas.translate(MARGIN_H, currentY)
            headingLayout.draw(canvas)
            canvas.restore()
            currentY += headingLayout.height + 8f

            // Formulas box
            if (block.formulas.isNotEmpty()) {
                val formulaText = block.formulas.joinToString("\n") { "• $it" }
                val fLayout = buildStaticLayout(formulaText, formulaPaint, CONTENT_WIDTH - 20)
                val boxHeight = fLayout.height + 32f
                ensureSpace(boxHeight)

                val rect = RectF(MARGIN_H, currentY, PAGE_WIDTH - MARGIN_H, currentY + boxHeight)
                canvas.drawRoundRect(rect, 8f, 8f, formulaBoxBg)
                canvas.drawRoundRect(rect, 8f, 8f, formulaBoxBorder)

                canvas.drawText("મહત્વપૂર્ણ સૂત્રો / સમીકરણો:", MARGIN_H + 10f, currentY + 16f, labelPaint)
                canvas.save()
                canvas.translate(MARGIN_H + 10f, currentY + 22f)
                fLayout.draw(canvas)
                canvas.restore()
                currentY += boxHeight + 10f
            }

            // Body paragraphs line-by-line so long textbook/formula content paginates cleanly
            val paragraphs = block.body.split("\n")
            paragraphs.forEach { rawLine ->
                val line = rawLine.trimEnd()
                if (line.isBlank()) {
                    currentY += 6f
                } else {
                    val pLayout = buildStaticLayout(line, bodyPaint, CONTENT_WIDTH)
                    ensureSpace(pLayout.height + 4f)
                    canvas.save()
                    canvas.translate(MARGIN_H, currentY)
                    pLayout.draw(canvas)
                    canvas.restore()
                    currentY += pLayout.height + 3f
                }
            }

            // Key Points
            if (block.keyPoints.isNotEmpty()) {
                currentY += 6f
                ensureSpace(24f)
                canvas.drawText("પરીક્ષા માટે ખાસ મુદ્દાઓ (Key Points):", MARGIN_H, currentY + 12f, labelPaint)
                currentY += 18f

                block.keyPoints.forEach { pt ->
                    val ptLayout = buildStaticLayout("✓ $pt", pointPaint, CONTENT_WIDTH - 8)
                    ensureSpace(ptLayout.height + 4f)
                    canvas.save()
                    canvas.translate(MARGIN_H + 6f, currentY)
                    ptLayout.draw(canvas)
                    canvas.restore()
                    currentY += ptLayout.height + 4f
                }
            }
            currentY += 10f
        }

        drawPageFooter(canvas, pageNum, footerPaint, dividerPaint)
        document.finishPage(currentPage)

        return try {
            val outFile = File(getPdfDirectory(context), fileName)
            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
                fos.flush()
            }
            document.close()
            outFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save study PDF: ${e.localizedMessage}", e)
            document.close()
            null
        }
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, maxOf(100, width))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.15f)
            .setIncludePad(false)
            .build()
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int
    ) {
        val layout = buildStaticLayout(text, paint, width)
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawPageFooter(
        canvas: Canvas,
        pageNumber: Int,
        footerPaint: Paint,
        dividerPaint: Paint
    ) {
        canvas.drawLine(MARGIN_H, 804f, PAGE_WIDTH - MARGIN_H, 804f, dividerPaint)
        canvas.drawText("સારથી સ્માર્ટ સ્ટડી • GSEB ગુજરાતી માધ્યમ PDF", MARGIN_H, 822f, footerPaint)
        val rightPaint = Paint(footerPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("પૃષ્ઠ $pageNumber", PAGE_WIDTH - MARGIN_H, 822f, rightPaint)
    }

    fun getFileProviderUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun openPdf(context: Context, pdfFile: File, title: String) {
        try {
            val uri = getFileProviderUri(context, pdfFile)
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(viewIntent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "PDF તૈયાર છે! ખોલવા માટે શેર / સેવ વિકલ્પ ખુલી રહ્યો છે...",
                Toast.LENGTH_SHORT
            ).show()
            sharePdf(context, pdfFile, title)
        } catch (e: Exception) {
            Log.e(TAG, "Unable to open PDF: ${e.localizedMessage}", e)
            sharePdf(context, pdfFile, title)
        }
    }

    fun sharePdf(context: Context, pdfFile: File, title: String) {
        try {
            val uri = getFileProviderUri(context, pdfFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "સારથી સ્માર્ટ સ્ટડી PDF: $title")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "ગુજરાતી માધ્યમ અભ્યાસ સામગ્રી PDF: $title (સારથી સ્માર્ટ સ્ટડી એપ)"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(shareIntent, "PDF ખોલો અથવા શેર કરો").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e(TAG, "Error sharing PDF: ${e.localizedMessage}", e)
            Toast.makeText(context, "PDF શેર કરવામાં ભૂલ: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyPdfToUri(context: Context, sourceFile: File, destinationUri: Uri): Boolean {
        return try {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(out)
                }
            } != null
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing PDF to document Uri: ${e.localizedMessage}", e)
            false
        }
    }
}
