package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.database.BookmarkedTopic
import com.example.data.database.DoubtMessage
import com.example.data.database.QuizResult
import com.example.data.database.ScheduleItem
import com.example.data.database.UserAccount
import com.example.ai3d.Ai3dProgressSummary
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MonthlyReportPdfGenerator {

    private const val TAG = "MonthlyReportPdf"

    fun buildParentWhatsAppProgressSummary(
        studentName: String,
        standard: String,
        quizResults: List<QuizResult>,
        scheduleItems: List<ScheduleItem>,
        doubtMessages: List<DoubtMessage>,
        progressSummary: Ai3dProgressSummary? = null,
        weakTopics: List<String> = emptyList()
    ): String {
        val totalScored = quizResults.sumOf { it.score }
        val totalPossible = quizResults.sumOf { it.totalQuestions }
        val avgScore = if (totalPossible > 0) (totalScored * 100 / totalPossible) else 0
        val completedTasks = scheduleItems.count { it.isCompleted }
        val doubtsCount = doubtMessages.count { it.sender == "User" }
        val streak = progressSummary?.streakDays ?: 0
        val mastered = progressSummary?.masteredCoursesCount ?: 0
        val bestMcq = progressSummary?.bestMcqPercent ?: 0
        val weakLine = if (weakTopics.isNotEmpty()) weakTopics.take(3).joinToString(", ") else "બધા વિષયો સંતુલિત છે 👍"
        return buildString {
            appendLine("નમસ્તે વાલીશ્રી,")
            appendLine("સારથી સ્માર્ટ સ્ટડી — $studentName ($standard) પ્રગતિ સારાંશ:")
            appendLine("• સળંગ અભ્યાસ સ્ટ્રીક: $streak દિવસ 🔥")
            appendLine("• 3D માસ્ટરી બેજ: $mastered પ્રકરણો 🏆")
            appendLine("• શ્રેષ્ઠ 3D MCQ સ્કોર: $bestMcq%")
            appendLine("• કસોટી પરિણામ: ${quizResults.size} ટેસ્ટ (સરેરાશ $avgScore%)")
            appendLine("• ટાઇમટેબલ કાર્યો: $completedTasks / ${scheduleItems.size} પૂર્ણ")
            appendLine("• AI શંકા નિવારણ: $doubtsCount પ્રશ્નો")
            appendLine("• ધ્યાન આપવાના વિષયો: $weakLine")
        }.trim()
    }

    fun generateMonthlyProgressPdf(
        context: Context,
        user: UserAccount?,
        parentPhone: String,
        quizResults: List<QuizResult>,
        scheduleItems: List<ScheduleItem>,
        doubtMessages: List<DoubtMessage>,
        bookmarkedTopics: List<BookmarkedTopic>,
        progressSummary: Ai3dProgressSummary? = null,
        weakTopics: List<String> = emptyList()
    ): File? {
        val studentName = user?.name ?: "વિદ્યાર્થી"
        val studentPhone = user?.phoneNumber ?: "-"
        val standard = user?.standard ?: "ધોરણ ૧૦"
        val medium = user?.medium ?: "ગુજરાતી માધ્યમ"

        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("gu-IN"))
        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val currentMonth = monthFormat.format(Date())

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size: 595 x 842 pt
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Paints
        val primaryPaint = Paint().apply {
            color = Color.rgb(30, 27, 75) // Deep Indigo #1E1B4B
            isAntiAlias = true
        }

        val headerGradientPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 595f, 130f,
                Color.rgb(79, 70, 229), // Indigo #4F46E5
                Color.rgb(147, 51, 234), // Purple #9333EA
                Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }

        val cardBgPaint = Paint().apply {
            color = Color.rgb(248, 250, 252) // Slate 50
            isAntiAlias = true
        }

        val cardBorderPaint = Paint().apply {
            color = Color.rgb(226, 232, 240) // Slate 200
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        val textTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val textSubtitlePaint = Paint().apply {
            color = Color.rgb(224, 231, 255)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val sectionHeaderPaint = Paint().apply {
            color = Color.rgb(30, 27, 75)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val bodyTextPaint = Paint().apply {
            color = Color.rgb(51, 65, 85) // Slate 700
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        val boldTextPaint = Paint().apply {
            color = Color.rgb(15, 23, 42) // Slate 900
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val accentBadgePaint = Paint().apply {
            color = Color.rgb(240, 253, 244) // Emerald 50
            isAntiAlias = true
        }

        val accentBadgeBorder = Paint().apply {
            color = Color.rgb(34, 197, 94) // Emerald 500
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        val badgeTextPaint = Paint().apply {
            color = Color.rgb(21, 128, 61) // Emerald 700
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        // 1. Draw Top Header
        val headerRect = RectF(0f, 0f, 595f, 110f)
        canvas.drawRect(headerRect, headerGradientPaint)

        canvas.drawText("સારથી સ્માર્ટ સ્ટડી (SARTHI SMART STUDY)", 24f, 38f, textTitlePaint)
        canvas.drawText("ગુજરાત માધ્યમિક શિક્ષણ બોર્ડ (GSEB) - માસિક વિદ્યાર્થી પ્રગતિ અહેવાલ", 24f, 58f, textSubtitlePaint)
        canvas.drawText("માસ: $currentMonth  |  તારીખ: $currentDate", 24f, 76f, textSubtitlePaint)
        canvas.drawText("સુરક્ષિત વાલી મોનિટરિંગ રિપોર્ટ (Verified Parental Report)", 24f, 94f, textSubtitlePaint)

        // 2. Student & Parent Profile Card
        val profileRect = RectF(24f, 122f, 571f, 195f)
        canvas.drawRoundRect(profileRect, 10f, 10f, cardBgPaint)
        canvas.drawRoundRect(profileRect, 10f, 10f, cardBorderPaint)

        canvas.drawText("વિદ્યાર્થી વિગત (Student Profile)", 36f, 142f, sectionHeaderPaint)
        
        canvas.drawText("વિદ્યાર્થીનું નામ: $studentName", 36f, 162f, boldTextPaint)
        canvas.drawText("ધોરણ & માધ્યમ: $standard | $medium", 36f, 180f, bodyTextPaint)

        canvas.drawText("વિદ્યાર્થી નંબર: +91 $studentPhone", 310f, 162f, bodyTextPaint)
        val pPhoneText = if (parentPhone.isNotBlank()) "+91 $parentPhone" else "સેટ કરેલ નથી"
        canvas.drawText("વાલીનો નંબર: $pPhoneText", 310f, 180f, boldTextPaint)

        // 3. Summary Stat Boxes
        var currentY = 210f
        val statBoxWidth = 125f
        val statBoxHeight = 55f
        val statGap = 13f

        val totalQuizzes = quizResults.size
        val avgScore = if (quizResults.isNotEmpty()) {
            val totalScored = quizResults.sumOf { it.score }
            val totalPossible = quizResults.sumOf { it.totalQuestions }
            if (totalPossible > 0) (totalScored * 100 / totalPossible) else 0
        } else 0
        val totalDoubts = doubtMessages.count { it.sender == "User" }
        val completedTasks = scheduleItems.count { it.isCompleted }

        val stats = listOf(
            Triple("કસોટી આપી", "$totalQuizzes Tests", Color.rgb(238, 242, 255)),
            Triple("સરેરાશ સ્કોર", "$avgScore%", Color.rgb(240, 253, 244)),
            Triple("AI શંકા નિવારણ", "$totalDoubts પ્રશ્નો", Color.rgb(254, 243, 199)),
            Triple("ટાઇમટેબલ કાર્યો", "$completedTasks/${scheduleItems.size}", Color.rgb(255, 241, 242))
        )

        stats.forEachIndexed { index, (label, value, bgColor) ->
            val left = 24f + index * (statBoxWidth + statGap)
            val boxRect = RectF(left, currentY, left + statBoxWidth, currentY + statBoxHeight)
            val bgPaint = Paint().apply { color = bgColor }
            canvas.drawRoundRect(boxRect, 8f, 8f, bgPaint)
            canvas.drawRoundRect(boxRect, 8f, 8f, cardBorderPaint)

            val valPaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val lblPaint = Paint().apply {
                color = Color.rgb(100, 116, 139)
                textSize = 9f
                isAntiAlias = true
            }

            canvas.drawText(value, left + 12f, currentY + 24f, valPaint)
            canvas.drawText(label, left + 12f, currentY + 42f, lblPaint)
        }

        currentY += 72f

        // 4. Test Performance Table
        canvas.drawText("માસિક વિષયવાર કસોટી પરિણામો (Quiz Performance Record)", 24f, currentY, sectionHeaderPaint)
        currentY += 12f

        val tableHeaderRect = RectF(24f, currentY, 571f, currentY + 22f)
        val tableHeaderPaint = Paint().apply { color = Color.rgb(241, 245, 249) }
        canvas.drawRect(tableHeaderRect, tableHeaderPaint)
        canvas.drawRect(tableHeaderRect, cardBorderPaint)

        canvas.drawText("વિષય (Subject)", 32f, currentY + 15f, boldTextPaint)
        canvas.drawText("કસોટી શીર્ષક (Quiz Title)", 170f, currentY + 15f, boldTextPaint)
        canvas.drawText("મેળવેલ ગુણ (Score)", 390f, currentY + 15f, boldTextPaint)
        canvas.drawText("પરિણામ (Status)", 480f, currentY + 15f, boldTextPaint)

        currentY += 22f

        if (quizResults.isEmpty()) {
            val emptyRect = RectF(24f, currentY, 571f, currentY + 30f)
            canvas.drawRect(emptyRect, cardBgPaint)
            canvas.drawRect(emptyRect, cardBorderPaint)
            canvas.drawText("આ મહિને કોઈ કસોટી આપવામાં આવી નથી.", 180f, currentY + 18f, bodyTextPaint)
            currentY += 35f
        } else {
            val displayResults = quizResults.take(6)
            displayResults.forEach { qr ->
                val rowRect = RectF(24f, currentY, 571f, currentY + 22f)
                canvas.drawRect(rowRect, cardBgPaint)
                canvas.drawRect(rowRect, cardBorderPaint)

                canvas.drawText(qr.subject, 32f, currentY + 15f, bodyTextPaint)
                val safeTitle = if (qr.quizTitle.length > 28) qr.quizTitle.substring(0, 25) + "..." else qr.quizTitle
                canvas.drawText(safeTitle, 170f, currentY + 15f, bodyTextPaint)
                canvas.drawText("${qr.score} / ${qr.totalQuestions}", 390f, currentY + 15f, boldTextPaint)

                val percentage = if (qr.totalQuestions > 0) (qr.score * 100 / qr.totalQuestions) else 0
                val statusText = if (percentage >= 70) "ઉત્તમ (Pass) ⭐" else if (percentage >= 40) "સામાન્ય 👍" else "સુધારો જરૂરી"
                canvas.drawText(statusText, 480f, currentY + 15f, if (percentage >= 70) boldTextPaint else bodyTextPaint)

                currentY += 22f
            }
            currentY += 10f
        }

        // 5. AI Doubts, 3D Mastery, Streak & Weak Topics Summary
        val aiBoxRect = RectF(24f, currentY, 571f, currentY + 108f)
        canvas.drawRoundRect(aiBoxRect, 10f, 10f, cardBgPaint)
        canvas.drawRoundRect(aiBoxRect, 10f, 10f, cardBorderPaint)

        val streakDays = progressSummary?.streakDays ?: 0
        val masteredCount = progressSummary?.masteredCoursesCount ?: 0
        val bestMcqPct = progressSummary?.bestMcqPercent ?: 0
        val weakText = if (weakTopics.isNotEmpty()) weakTopics.take(3).joinToString(", ") else "બધા વિષયો સંતુલિત"

        canvas.drawText("3D માસ્ટરી, સ્ટ્રીક, AI શંકા નિવારણ & નબળા મુદ્દા", 36f, currentY + 19f, sectionHeaderPaint)
        canvas.drawText("• દૈનિક અભ્યાસ સ્ટ્રીક: $streakDays દિવસ  |  3D માસ્ટરી બેજ: $masteredCount પ્રકરણો  |  શ્રેષ્ઠ 3D MCQ: $bestMcqPct%", 36f, currentY + 38f, boldTextPaint)
        canvas.drawText("• વિદ્યાર્થીએ પૂછેલા AI પ્રશ્નો: $totalDoubts  |  બુકમાર્ક્સ: ${bookmarkedTopics.size} (+${progressSummary?.totalBookmarks ?: 0} 3D)", 36f, currentY + 56f, bodyTextPaint)
        canvas.drawText("• ટાઇમટેબલ નિયમિતતા: ${if (completedTasks > 0) "$completedTasks/${scheduleItems.size} કાર્યો પૂર્ણ — નિયમિત અભ્યાસ" else "વધુ નિયમિતતા રાખવાની સલાહ છે"}", 36f, currentY + 74f, bodyTextPaint)
        canvas.drawText("• વધુ ધ્યાન આપવાના પ્રકરણો (Weak Topics): $weakText", 36f, currentY + 93f, boldTextPaint)

        currentY += 118f

        // 6. Teacher & AI Evaluation Remarks
        val remarksRect = RectF(24f, currentY, 571f, currentY + 75f)
        val remarksBg = Paint().apply { color = Color.rgb(245, 243, 255) } // Lavender 50
        val remarksBorder = Paint().apply {
            color = Color.rgb(196, 181, 253)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(remarksRect, 10f, 10f, remarksBg)
        canvas.drawRoundRect(remarksRect, 10f, 10f, remarksBorder)

        val remarkHeaderPaint = Paint().apply {
            color = Color.rgb(91, 33, 182)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("શિક્ષક / સારથી AI માસિક અભિપ્રાય (Evaluation & Guidance)", 36f, currentY + 20f, remarkHeaderPaint)

        val feedback = if (avgScore >= 75) {
            "વિદ્યાર્થીનો અભ્યાસ ઉત્સાહવર્ધક છે. નિયમિત ટેસ્ટ આપવાથી બોર્ડ પરીક્ષામાં ઉત્કૃષ્ટ પરિણામ મળશે."
        } else if (avgScore >= 50) {
            "વિદ્યાર્થી સામાન્ય પ્રગતિ દર્શાવી રહ્યા છે. ગણિત અને વિજ્ઞાનના અઘરા પ્રશ્નોમાં વધુ અભ્યાસ જરૂરી છે."
        } else {
            "વિદ્યાર્થીને દરરોજ ઓછામાં ઓછો 1 કલાક નિયમિત સારથી એપ દ્વારા પ્રશ્નોત્તરીનો મહાવરો કરાવવો જરૂરી છે."
        }
        canvas.drawText(feedback, 36f, currentY + 40f, bodyTextPaint)
        canvas.drawText("વાલીની દેખરેખ: બાળકના દૈનિક લૉગ ઇન-આઉટ સમયનું ધ્યાન રાખવું અને પ્રગતિ ચકાસવી.", 36f, currentY + 58f, bodyTextPaint)

        currentY += 90f

        // 7. Footer Signatures & Authenticity Stamp
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }
        canvas.drawLine(40f, currentY + 30f, 200f, currentY + 30f, linePaint)
        canvas.drawText("વાલીની સહી (Parent Signature)", 48f, currentY + 44f, bodyTextPaint)

        canvas.drawLine(380f, currentY + 30f, 540f, currentY + 30f, linePaint)
        canvas.drawText("સારથી સ્માર્ટ સ્ટડી પ્રમાણીકરણ", 390f, currentY + 44f, boldTextPaint)

        currentY += 60f
        val footerPaint = Paint().apply {
            color = Color.rgb(148, 163, 184)
            textSize = 8f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("આ રિપોર્ટ સારથી સ્માર્ટ સ્ટડી એપ દ્વારા આપમેળે નિર્માણ થયેલ છે. વાલી સુરક્ષા સુવિધા ૨૦૨૬", 297f, currentY, footerPaint)

        pdfDocument.finishPage(page)

        // Save to file
        return try {
            val reportsDir = File(context.cacheDir, "reports")
            if (!reportsDir.exists()) reportsDir.mkdirs()

            val fileName = "Sarthi_Monthly_Report_${System.currentTimeMillis()}.pdf"
            val file = File(reportsDir, fileName)
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            fos.flush()
            fos.close()
            pdfDocument.close()
            Log.d(TAG, "Monthly PDF Report created at: ${file.absolutePath}")
            file
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create PDF Report: ${e.localizedMessage}", e)
            pdfDocument.close()
            null
        }
    }

    /**
     * Share generated PDF report via Android share sheet (WhatsApp, Drive, Gmail, etc.)
     */
    fun sharePdfReport(context: Context, pdfFile: File, studentName: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "સારથી સ્માર્ટ સ્ટડી - $studentName નો માસિક પ્રગતિ અહેવાલ")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "નમસ્તે વાલીશ્રી, આ સાથે ધોરણ ૧૦ ના વિદ્યાર્થી $studentName નો સારથી સ્માર્ટ સ્ટડી એપનો માસિક પ્રગતિ અહેવાલ (Monthly Progress PDF Report) જોડેલ છે."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "માસિક રિપોર્ટ વાલીને મોકલો / શેર કરો").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e(TAG, "Error sharing PDF: ${e.localizedMessage}", e)
            Toast.makeText(context, "પીડીએફ શેર કરવામાં ક્ષતિ: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
