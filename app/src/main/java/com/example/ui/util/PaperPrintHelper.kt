package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.model.GeneratedExamPaper
import com.example.data.model.QuestionType

object PaperPrintHelper {

    fun escapeHtml(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&#39;")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun generateHtml(paper: GeneratedExamPaper, includeSolutions: Boolean = false): String {
        val sb = StringBuilder()
        val safeSchool = escapeHtml(paper.schoolName)
        val safeCity = escapeHtml(paper.cityTown)
        val safeExamTitle = escapeHtml(paper.examTitle)
        val safeSubject = escapeHtml(paper.subject)
        val safeStd = escapeHtml(paper.standard)
        val safeChapters = escapeHtml(paper.chapters)
        val safeDate = escapeHtml(paper.examDate)
        val safeTime = escapeHtml(paper.timeDuration)
        val safeDiff = escapeHtml(paper.difficulty.gujaratiLabel)

        sb.append(
            """
            <!DOCTYPE html>
            <html lang="gu">
            <head>
                <meta charset="UTF-8">
                <title>$safeSchool - $safeSubject</title>
                <style>
                    @page {
                        size: A4;
                        margin: 15mm 15mm 15mm 15mm;
                    }
                    body {
                        font-family: 'Shruti', 'Noto Sans Gujarati', 'Lohit Gujarati', 'Arial', sans-serif;
                        color: #111827;
                        line-height: 1.5;
                        padding: 10px;
                        background: #ffffff;
                        margin: 0;
                    }
                    .school-header {
                        text-align: center;
                        font-size: 22px;
                        font-weight: 800;
                        letter-spacing: 0.5px;
                        margin-bottom: 4px;
                    }
                    .exam-title {
                        text-align: center;
                        font-size: 15px;
                        font-weight: 600;
                        color: #4b5563;
                        margin-bottom: 12px;
                    }
                    .meta-table {
                        width: 100%;
                        border-collapse: collapse;
                        font-size: 14px;
                        margin-bottom: 10px;
                    }
                    .meta-table td {
                        padding: 4px 6px;
                        vertical-align: top;
                    }
                    .instructions-box {
                        background: #fffbeb;
                        border: 1px solid #fde68a;
                        border-radius: 6px;
                        padding: 8px 12px;
                        font-size: 12.5px;
                        margin-bottom: 10px;
                    }
                    .instructions-box ul {
                        margin: 4px 0 0 18px;
                        padding: 0;
                    }
                    .divider {
                        border-top: 1.5px solid #1f2937;
                        margin: 10px 0;
                    }
                    .section-header {
                        font-size: 15px;
                        font-weight: 700;
                        margin-top: 14px;
                        margin-bottom: 8px;
                        display: flex;
                        justify-content: space-between;
                        align-items: baseline;
                        page-break-after: avoid;
                    }
                    .question-block {
                        margin-bottom: 12px;
                        font-size: 14px;
                        break-inside: avoid;
                    }
                    .question-num {
                        font-weight: 700;
                        display: inline-block;
                        width: 28px;
                    }
                    .options-grid {
                        display: grid;
                        grid-template-columns: 1fr 1fr;
                        column-gap: 20px;
                        row-gap: 4px;
                        margin-top: 4px;
                        margin-left: 28px;
                        font-size: 13.5px;
                    }
                    .solution-box {
                        background: #f0fdf4;
                        border-left: 3px solid #16a34a;
                        padding: 4px 8px;
                        margin-top: 4px;
                        margin-left: 28px;
                        font-size: 12.5px;
                        color: #15803d;
                        font-weight: 600;
                    }
                    .footer-notes {
                        margin-top: 24px;
                        text-align: center;
                        font-size: 13px;
                        font-weight: bold;
                        border-top: 1px dashed #9ca3af;
                        padding-top: 8px;
                    }
                </style>
            </head>
            <body>
                <div class="school-header">$safeSchool ${if (safeCity.isNotBlank()) "– $safeCity" else ""}</div>
                <div class="exam-title">$safeExamTitle</div>
                
                <table class="meta-table">
                    <tr>
                        <td><strong>Subject:</strong> $safeSubject</td>
                        <td style="text-align: right;"><strong>Standard:</strong> $safeStd</td>
                    </tr>
                    <tr>
                        <td><strong>Chapter:</strong> $safeChapters</td>
                        <td style="text-align: right;"><strong>તારીખ (Date):</strong> $safeDate</td>
                    </tr>
                    <tr>
                        <td><strong>સમય (Time):</strong> $safeTime</td>
                        <td style="text-align: right;"><strong>કુલ ગુણ (Total Marks):</strong> ${paper.totalMarks}</td>
                    </tr>
                    <tr>
                        <td><strong>કઠિનતા સ્તર (Difficulty):</strong> $safeDiff</td>
                        <td style="text-align: right;"><strong>પેટર્ન:</strong> ગુજરાત બોર્ડ GSEB</td>
                    </tr>
                </table>
            """.trimIndent()
        )

        if (paper.instructions.isNotEmpty()) {
            sb.append("""<div class="instructions-box"><strong>સામાન્ય સૂચનાઓ (Instructions):</strong><ul>""")
            for (instr in paper.instructions) {
                sb.append("<li>${escapeHtml(instr)}</li>")
            }
            sb.append("</ul></div>")
        }

        sb.append("""<div class="divider"></div>""")

        var globalQuestionCounter = 1

        for (section in paper.sections) {
            val marksBadge = "[${section.questions.size}×${section.marksPerQuestion} = ${section.totalSectionMarks.toString().padStart(2, '0')}]"
            sb.append(
                """
                <div class="section-header">
                    <span>${escapeHtml(section.sectionLetter)} - ${escapeHtml(section.title)}</span>
                    <span style="white-space: nowrap; margin-left: 12px;">$marksBadge</span>
                </div>
                """.trimIndent()
            )

            for (q in section.questions) {
                val qNumFormatted = globalQuestionCounter.toString().padStart(2, '0')
                sb.append(
                    """
                    <div class="question-block">
                        <span class="question-num">$qNumFormatted.</span>
                        <span>${escapeHtml(q.questionText)}</span>
                    """.trimIndent()
                )

                if (q.type == QuestionType.MCQ && q.options.isNotEmpty()) {
                    val optLetters = listOf("A", "B", "C", "D")
                    sb.append("""<div class="options-grid">""")
                    for ((idx, opt) in q.options.take(4).withIndex()) {
                        val letter = optLetters.getOrElse(idx) { "" }
                        sb.append("""<div><strong>$letter.</strong> ${escapeHtml(opt)}</div>""")
                    }
                    sb.append("""</div>""")
                }

                if (includeSolutions) {
                    sb.append(
                        """
                        <div class="solution-box">
                            <strong>સાચો ઉત્તર / ઉકેલ:</strong> ${escapeHtml(q.correctAnswer)}
                            <br/><small>સ્રોત: ${escapeHtml(q.chapter)} (${q.marks} ગુણ)</small>
                        </div>
                        """.trimIndent()
                    )
                }

                sb.append("</div>")
                globalQuestionCounter++
            }
        }

        sb.append(
            """
                <div class="footer-notes">
                    ✨ તમામ વિદ્યાર્થી મિત્રોને પરીક્ષા માટે હાર્દિક શુભેચ્છાઓ! ✨
                </div>
            </body>
            </html>
            """.trimIndent()
        )

        return sb.toString()
    }

    fun printPaper(context: Context, paper: GeneratedExamPaper, includeSolutions: Boolean = false) {
        val html = generateHtml(paper, includeSolutions)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null) {
                    val printAdapter = webView.createPrintDocumentAdapter("${paper.schoolName}_${paper.subject}_Paper")
                    val printAttributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build()
                    printManager.print("${paper.schoolName} - ${paper.subject}", printAdapter, printAttributes)
                } else {
                    Toast.makeText(context, "પ્રિન્ટિંગ સેવા ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun generateShareText(paper: GeneratedExamPaper, includeSolutions: Boolean = false): String {
        val sb = StringBuilder()
        sb.append("📄 *${paper.schoolName} ${if (paper.cityTown.isNotBlank()) "– ${paper.cityTown}" else ""}*\n")
        sb.append("🎯 *${paper.examTitle}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("📚 *વિષય:* ${paper.subject}\n")
        sb.append("🏫 *ધોરણ:* ${paper.standard}\n")
        sb.append("📖 *પ્રકરણ:* ${paper.chapters}\n")
        sb.append("⚡ *કઠિનતા સ્તર:* ${paper.difficulty.badge}\n")
        sb.append("📅 *તારીખ:* ${paper.examDate} | ⏱️ *સમય:* ${paper.timeDuration}\n")
        sb.append("💯 *કુલ ગુણ:* ${paper.totalMarks}\n")
        if (paper.instructions.isNotEmpty()) {
            sb.append("📌 *સૂચનાઓ:*\n")
            paper.instructions.forEachIndexed { idx, instr ->
                sb.append("   ${idx + 1}. $instr\n")
            }
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━\n\n")

        var counter = 1
        for (section in paper.sections) {
            sb.append("*${section.sectionLetter} - ${section.title}* [${section.questions.size}×${section.marksPerQuestion} = ${section.totalSectionMarks} ગુણ]\n\n")
            for (q in section.questions) {
                val numStr = counter.toString().padStart(2, '0')
                sb.append("$numStr. ${q.questionText}\n")
                if (q.type == QuestionType.MCQ && q.options.isNotEmpty()) {
                    val letters = listOf("A", "B", "C", "D")
                    val optsStr = q.options.mapIndexed { idx, opt ->
                        "${letters.getOrElse(idx) { "" }}. $opt"
                    }.chunked(2).joinToString("\n") { row -> "    " + row.joinToString("    ") }
                    sb.append("$optsStr\n")
                }
                if (includeSolutions) {
                    sb.append("   ✅ _જવાબ:_ ${q.correctAnswer}\n")
                }
                sb.append("\n")
                counter++
            }
            sb.append("┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈┈\n\n")
        }

        sb.append("🌟 *શુભેચ્છાઓ! સારથી સ્માર્ટ સ્ટડી એપ દ્વારા તૈયાર કરેલ પ્રશ્નપત્ર.*")
        return sb.toString()
    }

    fun sharePaper(context: Context, paper: GeneratedExamPaper, includeSolutions: Boolean = false) {
        val shareText = generateShareText(paper, includeSolutions)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${paper.schoolName} - ${paper.subject} પ્રશ્નપત્ર")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "પ્રશ્નપત્ર શેર કરો (Share Exam Paper)"))
    }
}
